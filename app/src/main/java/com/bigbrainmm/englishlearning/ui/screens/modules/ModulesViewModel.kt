package com.bigbrainmm.englishlearning.ui.screens.modules

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bigbrainmm.englishlearning.data.model.Chapter
import com.bigbrainmm.englishlearning.data.model.Lesson
import com.bigbrainmm.englishlearning.data.model.Module
import com.bigbrainmm.englishlearning.data.repository.LearningRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ModulesUiState(
    val modules: List<Module> = emptyList(),
    val selectedModule: Module? = null,
    val chapters: List<Chapter> = emptyList(),
    val lessons: List<Lesson> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class ModulesViewModel @Inject constructor(
    private val learningRepository: LearningRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(ModulesUiState())
    val uiState: StateFlow<ModulesUiState> = _uiState.asStateFlow()
    
    fun loadModules() {
        viewModelScope.launch {
            learningRepository.getAllModules().collect { modules ->
                _uiState.value = _uiState.value.copy(
                    modules = modules,
                    isLoading = false
                )
            }
        }
    }
    
    fun selectModule(moduleId: Int) {
        viewModelScope.launch {
            val module = learningRepository.getModuleById(moduleId)
            _uiState.value = _uiState.value.copy(selectedModule = module)
            
            if (module != null) {
                learningRepository.getChaptersByModule(moduleId).collect { chapters ->
                    _uiState.value = _uiState.value.copy(chapters = chapters)
                }
            }
        }
    }
    
    fun clearSelection() {
        _uiState.value = _uiState.value.copy(
            selectedModule = null,
            chapters = emptyList(),
            lessons = emptyList()
        )
    }
}
