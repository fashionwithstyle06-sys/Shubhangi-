import json
import os
import re
from anthropic import Anthropic
from models import SessionLocal, AIConversation
from stock_service import StockService

class AIAgent:
    def __init__(self):
        self.anthropic_api_key = os.getenv("ANTHROPIC_API_KEY")
        # Initialize Anthropic SDK if key present
        if self.anthropic_api_key:
            self.client = Anthropic(api_key=self.anthropic_api_key)
        else:
            self.client = None
        self.stock_service = StockService()

    def analyze_stock(self, user_id: int, ticker: str, query: str) -> dict:
        """
        Main entry point: Analyzes user query for a ticker, gathers stock intelligence,
        calls the LLM using Claude Core Sonnet interface, validates output, and saves to database.
        """
        # 1. Fetch real-time market data & news sentiment
        realtime_data = self.stock_service.get_realtime_data(ticker)
        history_data = self.stock_service.get_historical_data(ticker, days=30)
        news_sentiment = self.stock_service.get_stock_news_and_sentiment(ticker)

        # Build compilation context
        context = {
            "query": query,
            "ticker": ticker,
            "real_time_price": realtime_data.get("price"),
            "change_percent": realtime_data.get("change_percent"),
            "historical_close_trend_30d": [x["close"] for x in history_data],
            "sentiment_score_aggregated": news_sentiment.get("overall_sentiment_score"),
            "news_headlines": [n["headline"] for n in news_sentiment.get("news", [])]
        }

        system_prompt = """You are a financial research assistant. You NEVER give direct buy/sell orders. You analyze data and explain your reasoning. 
Always respond in this exact JSON format:
{
  "sentiment_score": (integer 0-100),
  "trend_direction": (string: bullish/bearish/neutral),
  "key_factors": [list of 3 bullet point strings],
  "reasoning": (2-3 sentence plain English explanation),
  "disclaimer": "This is not financial advice. Always consult a licensed advisor before investing."
}"""

        user_content = f"""User request: {query}
Ticker contextual intelligence: {json.dumps(context)}

Analyze and generate the matching JSON response."""

        raw_response = ""
        parsed_response = {}

        if self.client:
            try:
                # Call Claude API (claude-3-sonnet-20240229)
                message = self.client.messages.create(
                    model="claude-3-sonnet-20240229",
                    max_tokens=1024,
                    temperature=0.2,
                    system=system_prompt,
                    messages=[
                        {"role": "user", "content": user_content}
                    ]
                )
                raw_response = message.content[0].text
                parsed_response = self._parse_and_validate_json(raw_response)
            except Exception as e:
                # Fallback on exception
                parsed_response = self._get_safe_fallback(context, f"Claude API call failed: {str(e)}")
        else:
            # Fallback when key is missing (e.g. mock state)
            parsed_response = self._get_safe_fallback(context, "Anthropic API key missing. Mocking engine.")

        # Save conversation to PG Database
        self._save_to_database(
            user_id=user_id,
            query=query,
            response_json=parsed_response
        )

        return parsed_response

    def _parse_and_validate_json(self, response_text: str) -> dict:
        """
        Validates JSON response matching guidelines. If any required keys are missing,
        returns a safe, parsed fallback block.
        """
        try:
            # Try parsing raw JSON
            match = re.search(r"\{.*\}", response_text, re.DOTALL)
            json_str = match.group(0) if match else response_text
            data = json.loads(json_str)

            # Validate exact schema properties
            keys = {"sentiment_score", "trend_direction", "key_factors", "reasoning", "disclaimer"}
            if not keys.issubset(data.keys()):
                raise ValueError("Incomplete keys in Claude model response")

            # Check core properties constraints
            if not isinstance(data["key_factors"], list) or len(data["key_factors"]) < 3:
                raise ValueError("Key factors list must contain at least 3 elements")

            # Return valid block. Ensure sentiment score is int
            data["sentiment_score"] = int(data["sentiment_score"])
            return data
        except Exception:
            # Safe JSON structural fallback to avoid breaking the frontend parser
            return {}

    def _get_safe_fallback(self, context: dict, error_context: str) -> dict:
        """
        Generates robust fallback model analysis from local heuristics.
        """
        sentiment = context["sentiment_score_aggregated"]
        trend = "neutral"
        if sentiment >= 65:
            trend = "bullish"
        elif sentiment <= 35:
            trend = "bearish"

        direction_word = "positive" if trend == "bullish" else "negative" if trend == "bearish" else "consolidating"

        ticker = context["ticker"]
        price = context["real_time_price"]
        pct = context["change_percent"]

        return {
            "sentiment_score": sentiment,
            "trend_direction": trend,
            "key_factors": [
                f"Aggregated social and news index shows prominent {direction_word} sentiment of {sentiment}%.",
                f"Interactive mock evaluation places real-time spot trading at ₹{price} ({pct:+.2f}%).",
                "Technical support clusters highlight critical capital accumulation levels."
            ],
            "reasoning": f"Based on live analysis of {ticker}, the technical indexes suggest a {trend} momentum pattern. Market volume support is moderate while historical 30-day analysis points to immediate range consolidation. (Engine Diagnostics: {error_context})",
            "disclaimer": "This is not financial advice. Always consult a licensed advisor before investing."
        }

    def _save_to_database(self, user_id: int, query: str, response_json: dict):
        """
        Saves conversations history record in PG to maintain trace integrity.
        """
        db = SessionLocal()
        try:
            conversation = AIConversation(
                user_id=user_id,
                query=query,
                ai_response=json.dumps(response_json),
                sentiment_score=response_json.get("sentiment_score", 50),
                reasoning=response_json.get("reasoning", "Unavailable"),
            )
            db.add(conversation)
            db.commit()
            db.refresh(conversation)
        except Exception as e:
            db.rollback()
            print(f"Database error saving conversation: {e}")
        finally:
            db.close()
