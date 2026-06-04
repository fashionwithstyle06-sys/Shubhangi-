package com.example.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users LIMIT 1")
    fun getActiveUser(): Flow<UserEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity): Long

    @Query("UPDATE users SET acceptedDisclaimer = :accepted WHERE id = :id")
    suspend fun updateDisclaimer(id: Int, accepted: Boolean)
}

@Dao
interface WatchlistDao {
    @Query("SELECT * FROM watchlist WHERE userId = :userId")
    fun getWatchlistForUser(userId: Int): Flow<List<WatchlistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWatchlistItem(item: WatchlistEntity): Long

    @Query("DELETE FROM watchlist WHERE id = :id")
    suspend fun deleteWatchlistItem(id: Int)

    @Query("UPDATE watchlist SET alertEnabled = :enabled WHERE id = :id")
    suspend fun updateAlertState(id: Int, enabled: Boolean)

    @Query("UPDATE watchlist SET priceTarget = :target WHERE id = :id")
    suspend fun updatePriceTarget(id: Int, target: Double)
}

@Dao
interface AIConversationDao {
    @Query("SELECT * FROM ai_conversations WHERE userId = :userId ORDER BY createdAt DESC")
    fun getConversationsForUser(userId: Int): Flow<List<AIConversationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConversation(convo: AIConversationEntity)
}

@Dao
interface PriceAlertDao {
    @Query("SELECT * FROM price_alerts WHERE userId = :userId ORDER BY firedAt DESC")
    fun getPriceAlertsForUser(userId: Int): Flow<List<PriceAlertEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPriceAlert(alert: PriceAlertEntity)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications WHERE userId = :userId ORDER BY createdAt DESC")
    fun getNotificationsForUser(userId: Int): Flow<List<NotificationEntity>>

    @Query("SELECT COUNT(*) FROM notifications WHERE userId = :userId AND readAt = 0")
    fun getUnreadCount(userId: Int): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notif: NotificationEntity): Long

    @Query("UPDATE notifications SET readAt = :readAt WHERE id = :id")
    suspend fun markAsRead(id: Int, readAt: Long)
}
