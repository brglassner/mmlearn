package com.bigbrainmm.englishlearning.di

import android.content.Context
import androidx.room.Room
import com.bigbrainmm.englishlearning.data.database.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): BigBrainDatabase {
        return Room.databaseBuilder(
            context,
            BigBrainDatabase::class.java,
            "bigbrain_database"
        ).build()
    }
    
    @Provides
    fun provideModuleDao(database: BigBrainDatabase): ModuleDao = database.moduleDao()
    
    @Provides
    fun provideChapterDao(database: BigBrainDatabase): ChapterDao = database.chapterDao()
    
    @Provides
    fun provideLessonDao(database: BigBrainDatabase): LessonDao = database.lessonDao()
    
    @Provides
    fun provideUserDao(database: BigBrainDatabase): UserDao = database.userDao()
    
    @Provides
    fun provideAchievementDao(database: BigBrainDatabase): AchievementDao = database.achievementDao()
    
    @Provides
    fun provideDailyGoalDao(database: BigBrainDatabase): DailyGoalDao = database.dailyGoalDao()
}
