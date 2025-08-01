package com.bigbrainmm.englishlearning.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize
import android.os.Parcelable

@Entity(tableName = "modules")
@Parcelize
data class Module(
    @PrimaryKey val id: Int,
    val title: String,
    val titleMM: String, // Myanmar translation
    val description: String,
    val descriptionMM: String,
    val iconUrl: String,
    val isUnlocked: Boolean = false,
    val completedChapters: Int = 0,
    val totalChapters: Int = 9,
    val order: Int
) : Parcelable {
    val progress: Float
        get() = if (totalChapters > 0) completedChapters.toFloat() / totalChapters else 0f
    
    val isCompleted: Boolean
        get() = completedChapters >= totalChapters
}

@Entity(tableName = "chapters")
@Parcelize
data class Chapter(
    @PrimaryKey val id: Int,
    val moduleId: Int,
    val title: String,
    val titleMM: String,
    val description: String,
    val descriptionMM: String,
    val isUnlocked: Boolean = false,
    val completedLessons: Int = 0,
    val totalLessons: Int = 9,
    val order: Int
) : Parcelable {
    val progress: Float
        get() = if (totalLessons > 0) completedLessons.toFloat() / totalLessons else 0f
    
    val isCompleted: Boolean
        get() = completedLessons >= totalLessons
}

@Entity(tableName = "lessons")
@Parcelize
data class Lesson(
    @PrimaryKey val id: Int,
    val chapterId: Int,
    val title: String,
    val titleMM: String,
    val description: String,
    val descriptionMM: String,
    val content: String, // JSON content for the lesson
    val isUnlocked: Boolean = false,
    val isCompleted: Boolean = false,
    val score: Int = 0,
    val maxScore: Int = 100,
    val coinsEarned: Int = 0,
    val order: Int,
    val estimatedTimeMinutes: Int = 5
) : Parcelable
