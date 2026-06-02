package com.example.homeworkapp.ui.screens.home

import android.app.Application
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.Color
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
import kotlin.math.abs

@Stable
enum class FilterMode { ALL, PENDING, COMPLETED }

@Immutable
data class SubjectGroup(
    val name: String,
    val items: List<HomeworkEntity>,
    val color: Color,
    val completedCount: Int,
    val totalCount: Int
)

@Immutable
data class HomeUiState(
    val subjectGroups: List<SubjectGroup> = emptyList(),
    val filterMode: FilterMode = FilterMode.ALL,
    val isLoading: Boolean = true
)

// 各学科轻奢配色
private val subjectPalette = listOf(
    Color(0xFFC9A96E), // 香槟金
    Color(0xFFB8A5D0), // 薰衣草紫
    Color(0xFFA0B8C4), // 雾霾蓝
    Color(0xFFC4A89A), // 玫瑰棕
    Color(0xFFA4C4B2), // 鼠尾草绿
    Color(0xFFD4C0A4), // 暖麦色
    Color(0xFFC9B8A8), // 暖沙色
    Color(0xFFB0A8C0), // 紫罗兰灰
    Color(0xFFA8C0B8), // 薄荷绿
    Color(0xFFC8B4A0), // 奶茶色
)

private fun subjectColor(name: String): Color {
    return subjectPalette[abs(name.hashCode()) % subjectPalette.size]
}

private fun groupHomework(list: List<HomeworkEntity>): List<SubjectGroup> {
    val grouped = list.groupBy { it.subject.ifBlank { "未分类" } }
    return grouped.map { (subject, items) ->
        val sorted = items.sortedWith(
            compareBy<HomeworkEntity> { it.isCompleted }
                .thenBy { it.deadline ?: Long.MAX_VALUE }
        )
        SubjectGroup(
            name = subject,
            items = sorted,
            color = subjectColor(subject),
            completedCount = items.count { it.isCompleted },
            totalCount = items.size
        )
    }.sortedWith(
        compareBy<SubjectGroup> { it.name == "未分类" }
            .thenBy { it.name }
    )
}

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
                    subjectGroups = groupHomework(filtered),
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
