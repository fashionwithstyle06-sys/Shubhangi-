package com.example.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val email: String,
    val firebaseUid: String,
    val createdAt: Long = System.currentTimeMillis(),
    val planType: String = "free",
    val acceptedDisclaimer: Boolean = false
)

@Entity(tableName = "watchlist")
data class WatchlistEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val ticker: String,
    val addedAt: Long = System.currentTimeMillis(),
    val priceTarget: Double,
    val alertEnabled: Boolean = true
)

@Entity(tableName = "ai_conversations")
data class AIConversationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val query: String,
    val aiResponse: String,
    val sentimentScore: Int,
    val reasoning: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "price_alerts")
data class PriceAlertEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val ticker: String,
    val triggerType: String,
    val thresholdValue: Double,
    val firedAt: Long = 0L,
    val isActive: Boolean = true
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val title: String,
    val body: String,
    val type: String, // "instant_alert" or "weekly_digest"
    val readAt: Long = 0L,
    val createdAt: Long = System.currentTimeMillis()
)
