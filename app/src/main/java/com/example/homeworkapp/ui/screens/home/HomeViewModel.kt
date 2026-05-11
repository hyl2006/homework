package com.example.homeworkapp.ui.screens.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.homeworkapp.data.HomeworkEntity
import com.example.homeworkapp.data.HomeworkRepository
import com.example.homeworkapp.util.ReminderManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

enum class FilterMode { ALL, PENDING, COMPLETED }

data class HomeUiState(
    val homeworkList: List<HomeworkEntity> = emptyList(),
    val filterMode: FilterMode = FilterMode.ALL,
    val isLoading: Boolean = true
)

class HomeViewModel(
    application: Application,
    private val repository: HomeworkRepository
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _filterMode = MutableStateFlow(FilterMode.ALL)

    init {
        viewModelScope.launch {
            _filterMode.combine(repository.allHomework) { filter, list ->
                val filtered = when (filter) {
                    FilterMode.ALL -> list
                    FilterMode.PENDING -> list.filter { !it.isCompleted }
                    FilterMode.COMPLETED -> list.filter { it.isCompleted }
                }
                HomeUiState(
                    homeworkList = filtered,
                    filterMode = filter,
                    isLoading = false
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun setFilter(mode: FilterMode) {
        _filterMode.value = mode
    }

    fun deleteHomework(homework: HomeworkEntity) {
        viewModelScope.launch {
            ReminderManager.cancelReminder(getApplication(), homework.id)
            repository.deleteById(homework.id)
            deleteImageFiles(homework.imagePaths)
        }
    }

    private fun deleteImageFiles(imagePathsJson: String) {
        if (imagePathsJson.isBlank()) return
        try {
            val arr = org.json.JSONArray(imagePathsJson)
            for (i in 0 until arr.length()) {
                java.io.File(arr.getString(i)).delete()
            }
        } catch (_: Exception) {}
    }

    fun toggleComplete(homework: HomeworkEntity) {
        viewModelScope.launch {
            val updated = homework.copy(isCompleted = !homework.isCompleted)
            repository.update(updated)
            if (updated.isCompleted) {
                ReminderManager.cancelReminder(getApplication(), updated.id)
            }
        }
    }

    class Factory(
        private val application: Application,
        private val repository: HomeworkRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(application, repository) as T
        }
    }
}
