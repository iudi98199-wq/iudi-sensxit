package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.SensitivityProfile

@Entity(tableName = "sensitivity_profiles")
data class ProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String,
    val source: String,
    val deviceType: String,
    val playStyle: String,
    val general: Int,
    val redDot: Int,
    val scope2x: Int,
    val scope4x: Int,
    val awmScope: Int,
    val freeLook: Int,
    val dpi: Int,
    val fireButtonSize: Int,
    val isFavorite: Boolean,
    val createdAt: Long
) {
    fun toModel() = SensitivityProfile(
        id = id,
        name = name,
        description = description,
        source = source,
        deviceType = deviceType,
        playStyle = playStyle,
        general = general,
        redDot = redDot,
        scope2x = scope2x,
        scope4x = scope4x,
        awmScope = awmScope,
        freeLook = freeLook,
        dpi = dpi,
        fireButtonSize = fireButtonSize,
        isFavorite = isFavorite,
        createdAt = createdAt
    )

    companion object {
        fun fromModel(p: SensitivityProfile) = ProfileEntity(
            id = p.id,
            name = p.name,
            description = p.description,
            source = p.source,
            deviceType = p.deviceType,
            playStyle = p.playStyle,
            general = p.general,
            redDot = p.redDot,
            scope2x = p.scope2x,
            scope4x = p.scope4x,
            awmScope = p.awmScope,
            freeLook = p.freeLook,
            dpi = p.dpi,
            fireButtonSize = p.fireButtonSize,
            isFavorite = p.isFavorite,
            createdAt = p.createdAt
        )
    }
}

@Entity(tableName = "chat_sessions")
data class ChatSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val role: String, // "user" or "assistant"
    val content: String,
    val isPlaceholder: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val code: String,
    val title: String,
    val description: String,
    val category: String,
    val unlocked: Boolean = false,
    val unlockedAt: Long = 0L
)

@Entity(tableName = "app_notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val message: String,
    val type: String, // "update", "tip", "achievement"
    val isRead: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "training_records")
data class TrainingRecordEntity(
    @PrimaryKey val trainingType: String, // "capa", "reflex", "precision", "movement"
    val bestScore: Int = 0,
    val totalSessions: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)
