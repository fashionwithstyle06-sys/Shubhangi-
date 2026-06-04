package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.db.*
import com.example.repository.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed class AIChatUiState {
    object Idle : AIChatUiState()
    object Loading : AIChatUiState()
    data class Success(val result: AIAnalysisResult) : AIChatUiState()
    data class Error(val error: String) : AIChatUiState()
}

class StockViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val userDao = db.userDao()
    private val watchlistDao = db.watchlistDao()
    private val aiConversationDao = db.aiConversationDao()
    private val priceAlertDao = db.priceAlertDao()
    private val notificationDao = db.notificationDao()

    private val stockRepo = StockRepository()

    // Flag to force India trading simulations
    val forceMarketsOpen = MutableStateFlow(true)

    // Current screen stock detail
    val selectedTicker = MutableStateFlow("RELIANCE.NS")

    val activeUser = userDao.getActiveUser().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    // Collect watchlist entities
    val watchlist = activeUser.flatMapLatest { user ->
        if (user != null) {
            watchlistDao.getWatchlistForUser(user.id)
        } else {
            flowOf(emptyList())
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Collect notifications
    val notifications = activeUser.flatMapLatest { user ->
        if (user != null) {
            notificationDao.getNotificationsForUser(user.id)
        } else {
            flowOf(emptyList())
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Collect unread notifications count
    val unreadNotifCount = activeUser.flatMapLatest { user ->
        if (user != null) {
            notificationDao.getUnreadCount(user.id)
        } else {
            flowOf(0)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // Current list of calculated stock values
    val liveStocks = combine(forceMarketsOpen, watchlist) { forceOpen, wl ->
        // Retrieve simulated stock details
        val stocks = stockRepo.getStocks(forceOpen)
        stocks
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // AI Chat UI States
    val aiChatState = MutableStateFlow<AIChatUiState>(AIChatUiState.Idle)

    // Past conversations from DB
    val pastConversations = activeUser.flatMapLatest { user ->
        if (user != null) {
            aiConversationDao.getConversationsForUser(user.id)
        } else {
            flowOf(emptyList())
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        // Prepopulate single default user and watchlist assets for seamless first start experience
        viewModelScope.launch(Dispatchers.IO) {
            userDao.getActiveUser().firstOrNull()?.let { existingUser ->
                // User lives!
            } ?: run {
                // Seed User
                val userId = userDao.insertUser(
                    UserEntity(
                        email = "shubhanginikumari06@gmail.com",
                        firebaseUid = "firebase_demonstration_uid_88291f",
                        acceptedDisclaimer = false
                    )
                ).toInt()

                // Seed default watchlist
                watchlistDao.insertWatchlistItem(
                    WatchlistEntity(userId = userId, ticker = "RELIANCE.NS", priceTarget = 2600.00)
                )
                watchlistDao.insertWatchlistItem(
                    WatchlistEntity(userId = userId, ticker = "INFY.NS", priceTarget = 1500.00)
                )
                watchlistDao.insertWatchlistItem(
                    WatchlistEntity(userId = userId, ticker = "TCS.NS", priceTarget = 3900.00)
                )

                // Seed some notifications
                notificationDao.insertNotification(
                    NotificationEntity(
                        userId = userId,
                        title = "🚨 VOLATILITY BREAKOUT: INFY.NS",
                        body = "Infosys Limited traded within 3% of target metrics. Spot price: ₹1,422.00 (+3.12% in 60s). High institutional demand detected.",
                        type = "instant_alert"
                    )
                )
                notificationDao.insertNotification(
                    NotificationEntity(
                        userId = userId,
                        title = "📊 Weekly Market Digest",
                        body = "TCS and INFY are holding strong consolidation pivots above key support metrics. Sentiment index points to Neutral range targets.",
                        type = "weekly_digest"
                    )
                )
            }
        }

        // Active background price check simulator loop (Worker A emulation client side)
        viewModelScope.launch(Dispatchers.IO) {
            while (true) {
                delay(12000) // Ticks price triggers every 12 seconds
                val user = activeUser.value ?: continue
                val wlList = watchlist.value
                val stocks = liveStocks.value

                wlList.forEach { watchItem ->
                    val matchedStock = stocks.find { it.ticker == watchItem.ticker }
                    if (matchedStock != null && watchItem.alertEnabled) {
                        val price = matchedStock.currentPrice
                        val threshold = watchItem.priceTarget
                        
                        // Condition check: spot price is within 1% of designated target bounds
                        val drift = Math.abs(price - threshold) / threshold
                        if (drift <= 0.05) {
                            // Trigger Instant alerts
                            val alertTitle = "🚨 WATCHLIST TRIGGER: ${watchItem.ticker}"
                            val alertBody = "${matchedStock.name} trading at ₹$price is approaching target line of ₹$threshold! Action recommended."
                            
                            // Insert database records reactively
                            priceAlertDao.insertPriceAlert(
                                PriceAlertEntity(
                                    userId = user.id,
                                    ticker = watchItem.ticker,
                                    triggerType = "VOLUME_ALERT",
                                    thresholdValue = threshold,
                                    firedAt = System.currentTimeMillis()
                                )
                            )

                            notificationDao.insertNotification(
                                NotificationEntity(
                                    userId = user.id,
                                    title = alertTitle,
                                    body = alertBody,
                                    type = "instant_alert"
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    fun isMarketHours(): Boolean {
        return stockRepo.isIndiaMarketOpen()
    }

    fun getMarketStatusText(): String {
        return stockRepo.getIndiaMarketTimeStatus()
    }

    fun setDisclaimerAccepted(accepted: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            val user = activeUser.value
            if (user != null) {
                userDao.updateDisclaimer(user.id, accepted)
            }
        }
    }

    fun addToWatchlist(ticker: String, target: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            val user = activeUser.value ?: return@launch
            watchlistDao.insertWatchlistItem(
                WatchlistEntity(
                    userId = user.id,
                    ticker = ticker,
                    priceTarget = target,
                    alertEnabled = true
                )
            )
        }
    }

    fun toggleWatchlistAlert(id: Int, enabled: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            watchlistDao.updateAlertState(id, enabled)
        }
    }

    fun updateWatchlistPriceTarget(id: Int, target: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            watchlistDao.updatePriceTarget(id, target)
        }
    }

    fun deleteWatchlistItem(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            watchlistDao.deleteWatchlistItem(id)
        }
    }

    fun markNotificationRead(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            notificationDao.markAsRead(id, System.currentTimeMillis())
        }
    }

    fun runStockAIResearch(ticker: String, query: String) {
        viewModelScope.launch(Dispatchers.IO) {
            aiChatState.value = AIChatUiState.Loading
            try {
                val user = activeUser.value ?: throw Exception("Session inactive")
                val analysis = stockRepo.getAIAnalysis(ticker, query)
                
                // Construct DB record
                aiConversationDao.insertConversation(
                    AIConversationEntity(
                        userId = user.id,
                        query = query,
                        aiResponse = analysis.reasoning,
                        sentimentScore = analysis.sentimentScore,
                        reasoning = analysis.reasoning
                    )
                )

                aiChatState.value = AIChatUiState.Success(analysis)
            } catch (e: Exception) {
                aiChatState.value = AIChatUiState.Error(e.localizedMessage ?: "Unknown compilation error.")
            }
        }
    }

    fun clearAIChatState() {
        aiChatState.value = AIChatUiState.Idle
    }

    fun getNewsForSelectedTicker(ticker: String): List<NewsModel> {
        return stockRepo.getNewsForStock(ticker)
    }

    fun getHistoryForTicker(ticker: String): List<Double> {
        return stockRepo.getMockHistory(ticker)
    }
}
