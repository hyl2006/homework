package com.example.homeworkapp.ui.screens.detail

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.homeworkapp.data.HomeworkEntity
import com.example.homeworkapp.data.HomeworkRepository
import com.example.homeworkapp.util.ReminderManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class DetailUiState(
    val homework: HomeworkEntity? = null,
    val isLoading: Boolean = true,
    val isDeleted: Boolean = false
) {
    val formattedDeadline: String
        get() {
            val hw = homework ?: return ""
            val deadline = hw.deadline ?: return "未设置"
            val cal = java.util.Calendar.getInstance().apply { timeInMillis = deadline }
            val hasTime = cal.get(java.util.Calendar.HOUR_OF_DAY) != 23 || cal.get(java.util.Calendar.MINUTE) != 59
            val sdf = if (hasTime) SimpleDateFormat("yyyy年MM月dd日 HH:mm", Locale.CHINA)
                      else SimpleDateFormat("yyyy年MM月dd日", Locale.CHINA)
            return sdf.format(Date(deadline))
        }
}

class DetailViewModel(
    application: Application,
    private val repository: HomeworkRepository
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    fun loadHomework(id: Long) {
        viewModelScope.launch {
            val homework = repository.getById(id)
            _uiState.value = DetailUiState(
                homework = homework,
                isLoading = false
            )
        }
    }

    fun toggleComplete() {
        val hw = _uiState.value.homework ?: return
        viewModelScope.launch {
            val updated = hw.copy(isCompleted = !hw.isCompleted)
            repository.update(updated)
            _uiState.value = _uiState.value.copy(homework = updated)

            if (updated.isCompleted) {
                ReminderManager.cancelReminder(getApplication(), updated.id)
            } else if (updated.deadline != null && updated.reminderBeforeMinutes != null) {
                ReminderManager.scheduleReminder(
                    getApplication(),
                    updated.id,
                    updated.title,
                    updated.deadline,
                    updated.reminderBeforeMinutes
                )
            }
        }
    }

    fun deleteHomework() {
        val hw = _uiState.value.homework ?: return
        viewModelScope.launch {
            ReminderManager.cancelReminder(getApplication(), hw.id)
            repository.deleteById(hw.id)
            deleteImageFiles(hw.imagePaths)
            _uiState.value = _uiState.value.copy(isDeleted = true)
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
}
