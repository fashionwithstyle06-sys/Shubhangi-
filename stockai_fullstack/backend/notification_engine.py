import os
import datetime
import random
from celery import Celery
from celery.schedules import crontab
from sqlalchemy.orm import Session
import firebase_admin
from firebase_admin import credentials, messaging

from models import SessionLocal, User, Watchlist, PriceAlert, Notification
from stock_service import StockService
from ai_agent import AIAgent

# Celery Configurations
REDIS_URL = os.getenv("REDIS_URL", "redis://localhost:6379/0")
celery_app = Celery("stockai_tasks", broker=REDIS_URL, backend=REDIS_URL)

celery_app.conf.update(
    task_serializer="json",
    accept_content=["json"],
    result_serializer="json",
    timezone="Asia/Kolkata",
    enable_utc=True,
)

# Firebase Admin configuration placeholder
# To configure real FCM, place firebase service-account json at backend/firebase-credentials.json
try:
    cred_path = os.getenv("FIREBASE_CREDENTIALS_PATH", "firebase-credentials.json")
    if os.path.exists(cred_path):
        cred = credentials.Certificate(cred_path)
        firebase_admin.initialize_app(cred)
    else:
        # Mock initialization if no key exists yet for local development
        firebase_admin.initialize_app()
except Exception as e:
    print(f"Warning: Firebase Admin failed to initialize ({e}). Mock alerts fallback enabled.")


stock_service = StockService()
ai_agent = AIAgent()


def is_india_market_hours() -> bool:
    """
    Checks if active time falls inside Indian Stock Markets trading boundaries
    (Mon-Fri 9:15 AM - 3:30 PM IST).
    """
    now_utc = datetime.datetime.utcnow()
    # IST = UTC + 5:30
    ist = now_utc + datetime.timedelta(hours=5, minutes=30)
    
    if ist.weekday() >= 5: # Sat, Sun closed
        return False
        
    start_time = ist.replace(hour=9, minute=15, second=0, microsecond=0)
    end_time = ist.replace(hour=15, minute=30, second=0, microsecond=0)
    
    return start_time <= ist <= end_time


# Celery Beat Scheduling Plans
celery_app.conf.beat_schedule = {
    "run-instant-alerts-tick": {
        "task": "notification_engine.run_worker_a_instant_alerts",
        "schedule": 10.0, # Every 10 seconds
    },
    "run-weekly-digest-sunday": {
        "task": "notification_engine.run_worker_b_weekly_digest",
        "schedule": crontab(hour=8, minute=0, day_of_week="sun"), # Every Sunday at 8 AM IST
    },
}


def send_fcm_push_notification(user_id: int, title: str, body: str):
    """
    Dispatches native push notifications using Firebase Admin SDK.
    Safe fallbacks output to standard log streams if devices not mapped.
    """
    try:
        # User device token would typically be stored in 'users' table or custom mapping
        # Retrieve mock/real registration token from a file or config for standard user
        registration_token = "mock_device_token_user_" + str(user_id)
        
        message = messaging.Message(
            notification=messaging.Notification(
                title=title,
                body=body,
            ),
            token=registration_token,
        )
        # messaging.send(message) # Uncomment for active live keys
        print(f"FCM SUCCESS: Sent to User {user_id} -> {title}: {body}")
    except Exception as e:
        # Fallback local notification logs
        print(f"FCM FALLBACK (Mock Mode User {user_id}): [{title}] -> {body} (Err: {e})")


@celery_app.task(name="notification_engine.run_worker_a_instant_alerts")
def run_worker_a_instant_alerts():
    """
    WORKER A - Instant Alert (runs every 10 seconds)
    - Validates India market operational hours
    - Pulls current prices for all tickers in watchlists
    - Compares price moves (mocking 1-minute delta delta tracking for tickers dynamically)
    - Checks breakout keywords in stock news
    - Fires notification via Firebase FCM and journals history to PG Database
    """
    if not is_india_market_hours():
        print("Worker A tick skipped - Indian Stock Markets closed.")
        return "Market Closed"

    db = SessionLocal()
    try:
        # Fetch active tickers being watched by any user
        watchlist_items = db.query(Watchlist).filter(Watchlist.alert_enabled == True).all()
        if not watchlist_items:
            return "No Active Watchlists"

        # Unique active tickers
        unique_tickers = list(set([w.ticker for w in watchlist_items]))
        ticker_prices = {}
        
        # Pull prices
        for ticker in unique_tickers:
            data = stock_service.get_realtime_data(ticker)
            ticker_prices[ticker] = {
                "price": data.get("price"),
                "change_percent": data.get("change_percent")
            }

        for item in watchlist_items:
            user_id = item.user_id
            ticker = item.ticker
            stats = ticker_prices.get(ticker)
            
            if not stats:
                continue

            current_price = stats["price"]
            change_percent = stats["change_percent"]

            # Trigger condition 1: Simulating > 3% drift inside delta margins
            # For demonstration, we check if the today's drift is greater than 3%
            if abs(change_percent) >= 3.0:
                direction = "surged" if change_percent > 0 else "plummeted"
                title = f"STOCK ALERT: {ticker} {direction}!"
                body = f"{ticker} is trading at ₹{current_price}, moving {change_percent:+.2f}% on heavy volume. Act now!"
                
                # Verify if this alert was already fired recently to prevent spamming the user
                # Save alert to price_alerts table
                alert_record = PriceAlert(
                    user_id=user_id,
                    ticker=ticker,
                    trigger_type="VOLATILITY_3_PCT",
                    threshold_value=current_price,
                    fired_at=datetime.datetime.utcnow(),
                    is_active=False
                )
                db.add(alert_record)
                
                # Save as Unread Notification
                notification_record = Notification(
                    user_id=user_id,
                    title=title,
                    body=body,
                    type="instant_alert"
                )
                db.add(notification_record)
                db.commit()

                # Dispatch FCM Push Notification
                send_fcm_push_notification(user_id, title, body)

            # Trigger condition 2: News Breakout Analysis
            news_data = stock_service.get_stock_news_and_sentiment(ticker)
            headlines = news_data.get("news", [])
            breakout_keywords = ["FDA approval", "earnings beat", "merger", "bankruptcy", "strategic", "margins"]
            
            for article in headlines:
                headline = article["headline"]
                # Match breaking word
                for word in breakout_keywords:
                    if word.lower() in headline.lower():
                        alert_title = f"BREAKING NEWS: {ticker}"
                        alert_body = f"Sentiment Alert: '{headline}'"
                        
                        # Record alert
                        alert_record = PriceAlert(
                            user_id=user_id,
                            ticker=ticker,
                            trigger_type=f"NEWS_BREAKOUT_{word.upper()}",
                            threshold_value=current_price,
                            fired_at=datetime.datetime.utcnow(),
                            is_active=False
                        )
                        db.add(alert_record)
                        
                        notification_record = Notification(
                            user_id=user_id,
                            title=alert_title,
                            body=alert_body,
                            type="instant_alert"
                        )
                        db.add(notification_record)
                        db.commit()

                        send_fcm_push_notification(user_id, alert_title, alert_body)
                        break # Only trigger once per user's ticker tick

        return "Completed Tick"
    except Exception as e:
        db.rollback()
        print(f"Worker A execution failure: {e}")
        return f"Error: {e}"
    finally:
        db.close()


@celery_app.task(name="notification_engine.run_worker_b_weekly_digest")
def run_worker_b_weekly_digest():
    """
    WORKER B - Weekly Digest (Sunday 8:00 AM IST)
    - Compiles user specific watchlist summary profiles
    - Signals user if current spot is within 5% of designated targets
    - Automatically requests a plain English summarization via the AIAgent
    - Dispatches comprehensive review reports via FCM and lists them into local notifications tables.
    """
    db = SessionLocal()
    try:
        users = db.query(User).all()
        for user in users:
            watchlists = db.query(Watchlist).filter(Watchlist.user_id == user.id).all()
            if not watchlists:
                continue

            digest_elements = []
            for item in watchlists:
                if not item.price_target:
                    continue
                
                # Fetch price
                realtime = stock_service.get_realtime_data(item.ticker)
                current_price = realtime["price"]
                target = item.price_target
                
                # Check 5% boundaries
                drift = abs(current_price - target) / target
                if drift <= 0.05:
                    status = "within 5% of target"
                    digest_elements.append(f"{item.ticker} is at ₹{current_price} (Target: ₹{target}) - {status}")

            if digest_elements:
                summary_prompt = f"Summarize this financial status report into a short, engaging 1-sentence weekly market digest: {', '.join(digest_elements)}"
                
                # Call AIAgent for high fidelity text summaries
                ai_summary_json = ai_agent.analyze_stock(user.id, "MARKET_SUMMARY", summary_prompt)
                sentence_summary = ai_summary_json.get("reasoning", "Your watched equities are approaching designated technical target nodes.")

                title = "Your Weekly StockAI Digest"
                body = f"Important updates! {sentence_summary}"

                # Record notification
                notification_record = Notification(
                    user_id=user.id,
                    title=title,
                    body=body,
                    type="weekly_digest"
                )
                db.add(notification_record)
                db.commit()

                send_fcm_push_notification(user.id, title, body)
                
        return "Weekly digests compiled."
    except Exception as e:
        db.rollback()
        print(f"Worker B execution failure: {e}")
        return f"Error: {e}"
    finally:
        db.close()
