package com.bigbrainmm.englishlearning.data.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context
import com.bigbrainmm.englishlearning.data.model.*

@Database(
    entities = [
        Module::class,
        Chapter::class,
        Lesson::class,
        UserProfile::class,
        Achievement::class,
        DailyGoal::class
    ],
    version = 1,
    exportSchema = false
)
abstract class BigBrainDatabase : RoomDatabase() {
    abstract fun moduleDao(): ModuleDao
    abstract fun chapterDao(): ChapterDao
    abstract fun lessonDao(): LessonDao
    abstract fun userDao(): UserDao
    abstract fun achievementDao(): AchievementDao
    abstract fun dailyGoalDao(): DailyGoalDao
    
    companion object {
        @Volatile
        private var INSTANCE: BigBrainDatabase? = null
        
        fun getDatabase(context: Context): BigBrainDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BigBrainDatabase::class.java,
                    "bigbrain_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
