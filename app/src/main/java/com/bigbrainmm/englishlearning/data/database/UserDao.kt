package com.bigbrainmm.englishlearning.data.database

import androidx.room.*
import com.bigbrainmm.englishlearning.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun getUserProfile(): Flow<UserProfile?>
    
    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getUserProfileSync(): UserProfile?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(userProfile: UserProfile)
    
    @Update
    suspend fun updateUserProfile(userProfile: UserProfile)
    
    @Query("UPDATE user_profile SET totalCoins = totalCoins + :coins WHERE id = 1")
    suspend fun addCoins(coins: Int)
    
    @Query("UPDATE user_profile SET experience = experience + :exp WHERE id = 1")
    suspend fun addExperience(exp: Int)
    
    @Query("UPDATE user_profile SET currentStreak = :streak WHERE id = 1")
    suspend fun updateStreak(streak: Int)
    
    @Query("UPDATE user_profile SET totalLessonsCompleted = totalLessonsCompleted + 1 WHERE id = 1")
    suspend fun incrementLessonsCompleted()
    
    @Query("UPDATE user_profile SET totalTimeSpentMinutes = totalTimeSpentMinutes + :minutes WHERE id = 1")
    suspend fun addTimeSpent(minutes: Int)
}

@Dao
interface AchievementDao {
    @Query("SELECT * FROM achievements ORDER BY category ASC, id ASC")
    fun getAllAchievements(): Flow<List<Achievement>>
    
    @Query("SELECT * FROM achievements WHERE isUnlocked = 1 ORDER BY unlockedAt DESC")
    fun getUnlockedAchievements(): Flow<List<Achievement>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAchievement(achievement: Achievement)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAchievements(achievements: List<Achievement>)
    
    @Query("UPDATE achievements SET isUnlocked = 1, unlockedAt = :timestamp WHERE id = :id")
    suspend fun unlockAchievement(id: Int, timestamp: Long)
}

@Dao
interface DailyGoalDao {
    @Query("SELECT * FROM daily_goals WHERE date = :date")
    suspend fun getDailyGoal(date: String): DailyGoal?
    
    @Query("SELECT * FROM daily_goals WHERE date = :date")
    fun getDailyGoalFlow(date: String): Flow<DailyGoal?>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyGoal(dailyGoal: DailyGoal)
    
    @Update
    suspend fun updateDailyGoal(dailyGoal: DailyGoal)
    
    @Query("UPDATE daily_goals SET lessonsCompleted = lessonsCompleted + 1 WHERE date = :date")
    suspend fun incrementLessonsCompleted(date: String)
    
    @Query("UPDATE daily_goals SET minutesCompleted = minutesCompleted + :minutes WHERE date = :date")
    suspend fun addMinutesCompleted(date: String, minutes: Int)
    
    @Query("UPDATE daily_goals SET coinsEarned = coinsEarned + :coins WHERE date = :date")
    suspend fun addCoinsEarned(date: String, coins: Int)
}
