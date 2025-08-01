package com.bigbrainmm.englishlearning.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize
import android.os.Parcelable

@Entity(tableName = "user_profile")
@Parcelize
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val name: String = "",
    val email: String = "",
    val totalCoins: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val totalLessonsCompleted: Int = 0,
    val totalTimeSpentMinutes: Int = 0,
    val currentLevel: Int = 1,
    val experience: Int = 0,
    val avatarUrl: String = "",
    val languagePreference: String = "en", // "en" or "mm"
    val createdAt: Long = System.currentTimeMillis(),
    val lastActiveAt: Long = System.currentTimeMillis()
) : Parcelable {
    val experienceToNextLevel: Int
        get() = (currentLevel * 100) - (experience % (currentLevel * 100))
    
    val levelProgress: Float
        get() = (experience % (currentLevel * 100)).toFloat() / (currentLevel * 100)
}

@Entity(tableName = "achievements")
@Parcelize
data class Achievement(
    @PrimaryKey val id: Int,
    val title: String,
    val titleMM: String,
    val description: String,
    val descriptionMM: String,
    val iconUrl: String,
    val isUnlocked: Boolean = false,
    val unlockedAt: Long? = null,
    val coinReward: Int = 0,
    val experienceReward: Int = 0,
    val category: AchievementCategory = AchievementCategory.PROGRESS
) : Parcelable

enum class AchievementCategory {
    PROGRESS, STREAK, MASTERY, SPECIAL
}

@Entity(tableName = "daily_goals")
@Parcelize
data class DailyGoal(
    @PrimaryKey val date: String, // YYYY-MM-DD format
    val lessonsTarget: Int = 3,
    val lessonsCompleted: Int = 0,
    val minutesTarget: Int = 15,
    val minutesCompleted: Int = 0,
    val coinsEarned: Int = 0,
    val isCompleted: Boolean = false
) : Parcelable {
    val lessonProgress: Float
        get() = if (lessonsTarget > 0) lessonsCompleted.toFloat() / lessonsTarget else 0f
    
    val timeProgress: Float
        get() = if (minutesTarget > 0) minutesCompleted.toFloat() / minutesTarget else 0f
}
