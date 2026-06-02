package com.example.homeworkapp.ui.screens.addedit

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.homeworkapp.data.HomeworkEntity
import com.example.homeworkapp.data.HomeworkRepository
import com.example.homeworkapp.util.ReminderManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.File
import java.util.UUID

data class AddEditUiState(
    val title: String = "",
    val description: String = "",
    val subject: String = "",
    val deadline: Long? = null,
    val reminderBeforeMinutes: Int? = null, // null=不提醒, 360=6h, 1440=1d, 4320=3d, 其他正数=自定义
    val isEditing: Boolean = false,
    val editingId: Long = 0L,
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false,
    val titleError: Boolean = false,
    val savedImagePaths: List<String> = emptyList(),
    val newImageUris: List<Uri> = emptyList()
)

class AddEditViewModel(
    application: Application,
    private val repository: HomeworkRepository
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(AddEditUiState())
    val uiState: StateFlow<AddEditUiState> = _uiState.asStateFlow()

    private var _loadedEntity: HomeworkEntity? = null
    private var originalSavedPaths: List<String> = emptyList()

    fun loadHomework(id: Long) {
        viewModelScope.launch {
            val homework = repository.getById(id) ?: return@launch
            _loadedEntity = homework
            val paths = homework.imagePaths.fromJson()
            originalSavedPaths = paths
            _uiState.value = AddEditUiState(
                title = homework.title,
                description = homework.description,
                subject = homework.subject,
                deadline = homework.deadline,
                reminderBeforeMinutes = homework.reminderBeforeMinutes,
                isEditing = true,
                editingId = homework.id,
                savedImagePaths = paths
            )
        }
    }

    fun updateTitle(title: String) {
        _uiState.value = _uiState.value.copy(title = title, titleError = false)
    }

    fun updateDescription(desc: String) {
        _uiState.value = _uiState.value.copy(description = desc)
    }

    fun updateSubject(subject: String) {
        _uiState.value = _uiState.value.copy(subject = subject)
    }

    fun updateDeadline(deadline: Long) {
        _uiState.value = _uiState.value.copy(deadline = deadline)
    }

    fun clearDeadline() {
        _uiState.value = _uiState.value.copy(deadline = null, reminderBeforeMinutes = null)
    }

    fun updateReminder(minutes: Int?) {
        _uiState.value = _uiState.value.copy(reminderBeforeMinutes = minutes)
    }

    fun addImages(uris: List<Uri>) {
        val state = _uiState.value
        val remaining = 9 - (state.savedImagePaths.size + state.newImageUris.size)
        if (remaining <= 0) return
        _uiState.value = state.copy(newImageUris = state.newImageUris + uris.take(remaining))
    }

    fun removeNewImage(index: Int) {
        val state = _uiState.value
        _uiState.value = state.copy(
            newImageUris = state.newImageUris.filterIndexed { i, _ -> i != index }
        )
    }

    fun removeSavedImage(index: Int) {
        val state = _uiState.value
        _uiState.value = state.copy(
            savedImagePaths = state.savedImagePaths.filterIndexed { i, _ -> i != index }
        )
    }

    fun save() {
        val state = _uiState.value
        var hasError = false

        if (state.title.isBlank()) {
            _uiState.value = state.copy(titleError = true)
            hasError = true
        }
        if (hasError) return

        _uiState.value = state.copy(isSaving = true)

        viewModelScope.launch {
            val context = getApplication<Application>()
            val imageDir = File(context.filesDir, "homework_images")
            imageDir.mkdirs()

            val newPaths = withContext(Dispatchers.IO) {
                state.newImageUris.map { uri ->
                    val filename = "${UUID.randomUUID()}.jpg"
                    val file = File(imageDir, filename)
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        file.outputStream().use { output -> input.copyTo(output) }
                    }
                    file.absolutePath
                }
            }

            val allPaths = state.savedImagePaths + newPaths

            // Delete removed saved images
            val deletedPaths = originalSavedPaths - state.savedImagePaths.toSet()
            withContext(Dispatchers.IO) {
                deletedPaths.forEach { File(it).delete() }
            }

            val entity = if (state.isEditing) {
                val original = _loadedEntity ?: return@launch
                original.copy(
                    title = state.title.trim(),
                    description = state.description.trim(),
                    subject = state.subject.trim(),
                    deadline = state.deadline,
                    reminderBeforeMinutes = state.reminderBeforeMinutes,
                    imagePaths = allPaths.toJson()
                )
            } else {
                HomeworkEntity(
                    title = state.title.trim(),
                    description = state.description.trim(),
                    subject = state.subject.trim(),
                    deadline = state.deadline,
                    reminderBeforeMinutes = state.reminderBeforeMinutes,
                    imagePaths = allPaths.toJson()
                )
            }

            val id = if (state.isEditing) {
                repository.update(entity)
                state.editingId
            } else {
                repository.insert(entity)
            }

            // 调度提醒：有截止日期 + 有提醒设置
            val reminderMinutes = state.reminderBeforeMinutes
            if (state.deadline != null && reminderMinutes != null) {
                ReminderManager.scheduleReminder(
                    getApplication(),
                    id,
                    state.title.trim(),
                    state.deadline,
                    reminderMinutes
                )
            } else {
                ReminderManager.cancelReminder(getApplication(), id)
            }

            _uiState.value = _uiState.value.copy(isSaving = false, saveSuccess = true)
        }
    }

    fun resetSaveSuccess() {
        _uiState.value = _uiState.value.copy(saveSuccess = false)
    }

    private fun List<String>.toJson(): String {
        if (isEmpty()) return ""
        return JSONArray().apply { this@toJson.forEach { put(it) } }.toString()
    }

    private fun String.fromJson(): List<String> {
        if (isBlank()) return emptyList()
        val arr = JSONArray(this)
        return (0 until arr.length()).map { arr.getString(it) }
    }
}
