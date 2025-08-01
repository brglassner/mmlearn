package com.bigbrainmm.englishlearning.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bigbrainmm.englishlearning.data.model.Achievement
import com.bigbrainmm.englishlearning.data.model.DailyGoal
import com.bigbrainmm.englishlearning.data.model.UserProfile
import com.bigbrainmm.englishlearning.data.repository.LearningRepository
import com.bigbrainmm.englishlearning.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val userProfile: UserProfile? = null,
    val dailyGoal: DailyGoal? = null,
    val recentAchievements: List<Achievement> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val learningRepository: LearningRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    
    fun loadData() {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true)
                
                // Initialize default data if needed
                learningRepository.initializeDefaultData()
                
                // Check if user profile exists, create if not
                val existingProfile = userRepository.getUserProfileSync()
                if (existingProfile == null) {
                    userRepository.createUserProfile("New Learner", "")
                }
                
                // Combine all data flows
                combine(
                    userRepository.getUserProfile(),
                    userRepository.getTodaysDailyGoalFlow(),
                    userRepository.getUnlockedAchievements()
                ) { profile, dailyGoal, achievements ->
                    HomeUiState(
                        userProfile = profile,
                        dailyGoal = dailyGoal ?: userRepository.getTodaysDailyGoal(),
                        recentAchievements = achievements.take(3), // Show only recent 3
                        isLoading = false
                    )
                }.collect { state ->
                    _uiState.value = state
                }
                
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }
}
