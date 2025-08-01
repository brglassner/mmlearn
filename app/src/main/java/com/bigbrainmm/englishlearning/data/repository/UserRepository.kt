package com.bigbrainmm.englishlearning.data.repository

import com.bigbrainmm.englishlearning.data.database.*
import com.bigbrainmm.englishlearning.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(
    private val userDao: UserDao,
    private val achievementDao: AchievementDao,
    private val dailyGoalDao: DailyGoalDao
) {
    
    fun getUserProfile(): Flow<UserProfile?> = userDao.getUserProfile()
    
    suspend fun getUserProfileSync(): UserProfile? = userDao.getUserProfileSync()
    
    suspend fun createUserProfile(name: String, email: String): UserProfile {
        val profile = UserProfile(
            name = name,
            email = email,
            totalCoins = 100, // Starting coins
            currentLevel = 1,
            experience = 0
        )
        userDao.insertUserProfile(profile)
        initializeAchievements()
        return profile
    }
    
    suspend fun addCoins(amount: Int) {
        userDao.addCoins(amount)
        updateTodaysGoalCoins(amount)
        checkAchievements()
    }
    
    suspend fun addExperience(amount: Int) {
        val currentProfile = userDao.getUserProfileSync()
        currentProfile?.let { profile ->
            userDao.addExperience(amount)
            
            // Check for level up
            val newExperience = profile.experience + amount
            val newLevel = calculateLevel(newExperience)
            if (newLevel > profile.currentLevel) {
                // Level up! Award bonus coins
                val levelUpBonus = newLevel * 50
                userDao.addCoins(levelUpBonus)
                userDao.updateUserProfile(profile.copy(currentLevel = newLevel))
            }
        }
        checkAchievements()
    }
    
    suspend fun completeLessonProgress(timeSpentMinutes: Int) {
        userDao.incrementLessonsCompleted()
        userDao.addTimeSpent(timeSpentMinutes)
        updateTodaysGoalProgress()
        updateStreak()
        checkAchievements()
    }
    
    private fun calculateLevel(experience: Int): Int {
        // Each level requires (level * 100) experience
        var level = 1
        var totalExpNeeded = 0
        while (totalExpNeeded <= experience) {
            totalExpNeeded += level * 100
            if (totalExpNeeded <= experience) level++
        }
        return level
    }
    
    private suspend fun updateStreak() {
        val today = getCurrentDateString()
        val yesterday = getYesterdayDateString()
        
        val todayGoal = dailyGoalDao.getDailyGoal(today)
        val yesterdayGoal = dailyGoalDao.getDailyGoal(yesterday)
        
        val currentProfile = userDao.getUserProfileSync()
        currentProfile?.let { profile ->
            if (todayGoal?.isCompleted == true) {
                if (yesterdayGoal?.isCompleted == true) {
                    // Continue streak
                    val newStreak = profile.currentStreak + 1
                    userDao.updateStreak(newStreak)
                    if (newStreak > profile.longestStreak) {
                        userDao.updateUserProfile(profile.copy(longestStreak = newStreak))
                    }
                } else {
                    // Start new streak
                    userDao.updateStreak(1)
                }
            }
        }
    }
    
    fun getAllAchievements(): Flow<List<Achievement>> = achievementDao.getAllAchievements()
    
    fun getUnlockedAchievements(): Flow<List<Achievement>> = achievementDao.getUnlockedAchievements()
    
    suspend fun getTodaysDailyGoal(): DailyGoal {
        val today = getCurrentDateString()
        return dailyGoalDao.getDailyGoal(today) ?: run {
            val newGoal = DailyGoal(date = today)
            dailyGoalDao.insertDailyGoal(newGoal)
            newGoal
        }
    }
    
    fun getTodaysDailyGoalFlow(): Flow<DailyGoal?> {
        val today = getCurrentDateString()
        return dailyGoalDao.getDailyGoalFlow(today)
    }
    
    private suspend fun updateTodaysGoalProgress() {
        val today = getCurrentDateString()
        dailyGoalDao.incrementLessonsCompleted(today)
        
        val goal = dailyGoalDao.getDailyGoal(today)
        goal?.let {
            if (it.lessonsCompleted >= it.lessonsTarget && it.minutesCompleted >= it.minutesTarget) {
                dailyGoalDao.updateDailyGoal(it.copy(isCompleted = true))
            }
        }
    }
    
    private suspend fun updateTodaysGoalCoins(coins: Int) {
        val today = getCurrentDateString()
        dailyGoalDao.addCoinsEarned(today, coins)
    }
    
    private suspend fun checkAchievements() {
        val profile = userDao.getUserProfileSync() ?: return
        val achievements = achievementDao.getAllAchievements().first()
        
        achievements.forEach { achievement ->
            if (!achievement.isUnlocked) {
                val shouldUnlock = when (achievement.id) {
                    1 -> profile.totalLessonsCompleted >= 1 // First lesson
                    2 -> profile.totalLessonsCompleted >= 10 // 10 lessons
                    3 -> profile.totalLessonsCompleted >= 50 // 50 lessons
                    4 -> profile.currentStreak >= 3 // 3 day streak
                    5 -> profile.currentStreak >= 7 // 7 day streak
                    6 -> profile.currentLevel >= 5 // Level 5
                    7 -> profile.totalCoins >= 1000 // 1000 coins
                    else -> false
                }
                
                if (shouldUnlock) {
                    achievementDao.unlockAchievement(achievement.id, System.currentTimeMillis())
                    userDao.addCoins(achievement.coinReward)
                    userDao.addExperience(achievement.experienceReward)
                }
            }
        }
    }
    
    private suspend fun initializeAchievements() {
        val achievements = listOf(
            Achievement(1, "First Steps", "ပထမ ခြေလှမ်း", "Complete your first lesson", "သင့်ရဲ့ ပထမ သင်ခန်းစာ ပြီးမြောက်ပါ", "", coinReward = 50, experienceReward = 25),
            Achievement(2, "Getting Started", "စတင်နေပြီ", "Complete 10 lessons", "၁၀ သင်ခန်းစာ ပြီးမြောက်ပါ", "", coinReward = 100, experienceReward = 50),
            Achievement(3, "Dedicated Learner", "စေတနာရှိသော သင်ယူသူ", "Complete 50 lessons", "၅၀ သင်ခန်းစာ ပြီးမြောက်ပါ", "", coinReward = 250, experienceReward = 125),
            Achievement(4, "On Fire", "မီးလောင်နေတယ်", "Maintain a 3-day streak", "၃ ရက် ဆက်တိုက် သင်ယူပါ", "", coinReward = 75, experienceReward = 40),
            Achievement(5, "Unstoppable", "မရပ်နိုင်တော့ဘူး", "Maintain a 7-day streak", "၇ ရက် ဆက်တိုက် သင်ယူပါ", "", coinReward = 200, experienceReward = 100),
            Achievement(6, "Rising Star", "တောက်ပနေသော ကြယ်", "Reach level 5", "အဆင့် ၅ ရောက်ပါ", "", coinReward = 300, experienceReward = 150),
            Achievement(7, "Coin Collector", "ဒင်္ဂါး စုဆောင်းသူ", "Collect 1000 coins", "၁၀၀၀ ဒင်္ဂါး စုပါ", "", coinReward = 500, experienceReward = 200)
        )
        achievementDao.insertAchievements(achievements)
    }
    
    private fun getCurrentDateString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }
    
    private fun getYesterdayDateString(): String {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -1)
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)
    }
}
