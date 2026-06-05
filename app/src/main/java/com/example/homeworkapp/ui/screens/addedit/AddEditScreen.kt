package com.example.homeworkapp.ui.screens.addedit

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.homeworkapp.ui.components.AppInnerPanel
import com.example.homeworkapp.ui.components.AppSectionHeader
import com.example.homeworkapp.ui.components.AppSurfaceCard
import com.example.homeworkapp.ui.components.StatusPill
import com.example.homeworkapp.ui.components.StatusTone
import com.example.homeworkapp.ui.theme.AppPrimaryButtonHeight
import com.example.homeworkapp.ui.theme.AppScreenHorizontalPadding
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditScreen(
    viewModel: AddEditViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var showTimeChoice by remember { mutableStateOf(false) }
    var pendingYear by remember { mutableIntStateOf(0) }
    var pendingMonth by remember { mutableIntStateOf(0) }
    var pendingDay by remember { mutableIntStateOf(0) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.addImages(uris)
        }
    }

    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) {
            Toast.makeText(context, "保存成功", Toast.LENGTH_SHORT).show()
            onNavigateBack()
        }
    }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
        cursorColor = MaterialTheme.colorScheme.primary,
        focusedLabelColor = MaterialTheme.colorScheme.primary,
        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (uiState.isEditing) "编辑作业" else "新建作业",
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = AppScreenHorizontalPadding)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            AppSurfaceCard(highlight = MaterialTheme.colorScheme.primary.copy(alpha = 0.06f)) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    AppSectionHeader(
                        overline = "FOUNDATION",
                        title = "基础信息"
                    )
                    OutlinedTextField(
                        value = uiState.title,
                        onValueChange = viewModel::updateTitle,
                        label = { Text("作业标题 *") },
                        isError = uiState.titleError,
                        supportingText = if (uiState.titleError) {
                            { Text("请输入作业标题") }
                        } else {
                            null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        colors = textFieldColors
                    )
                    OutlinedTextField(
                        value = uiState.subject,
                        onValueChange = viewModel::updateSubject,
                        label = { Text("科目") },
                        placeholder = { Text("如：数学、语文") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        colors = textFieldColors
                    )
                    OutlinedTextField(
                        value = uiState.description,
                        onValueChange = viewModel::updateDescription,
                        label = { Text("作业描述") },
                        placeholder = { Text("把关键信息、要求或备注写在这里") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 4,
                        maxLines = 6,
                        shape = RoundedCornerShape(18.dp),
                        colors = textFieldColors
                    )
                }
            }

            AppSurfaceCard(highlight = MaterialTheme.colorScheme.primary.copy(alpha = 0.04f)) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    AppSectionHeader(
                        overline = "DEADLINE",
                        title = "截止时间",
                        trailing = {
                            StatusPill(
                                text = if (uiState.deadline != null) "已设置" else "可选",
                                tone = if (uiState.deadline != null) StatusTone.Gold else StatusTone.Neutral
                            )
                        }
                    )
                    AppInnerPanel {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = uiState.deadline?.let { formatEditDeadline(it) } ?: "还没有设置截止日期",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        val calendar = Calendar.getInstance()
                                        uiState.deadline?.let { calendar.timeInMillis = it }
                                        DatePickerDialog(
                                            context,
                                            { _, year, month, day ->
                                                pendingYear = year
                                                pendingMonth = month
                                                pendingDay = day
                                                showTimeChoice = true
                                            },
                                            calendar.get(Calendar.YEAR),
                                            calendar.get(Calendar.MONTH),
                                            calendar.get(Calendar.DAY_OF_MONTH)
                                        ).show()
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Icon(
                                        Icons.Default.CalendarToday,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("选择截止时间")
                                }
                                if (uiState.deadline != null) {
                                    OutlinedButton(
                                        onClick = { viewModel.clearDeadline() },
                                        shape = RoundedCornerShape(16.dp)
                                    ) {
                                        Text("清除")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            AppSurfaceCard(highlight = MaterialTheme.colorScheme.primary.copy(alpha = 0.04f)) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    AppSectionHeader(
                        overline = "REMINDER",
                        title = "提醒设置",
                        trailing = {
                            StatusPill(
                                text = uiState.reminderBeforeMinutes?.let { reminderLabel(it) } ?: "不提醒",
                                tone = if (uiState.reminderBeforeMinutes != null) StatusTone.Gold else StatusTone.Neutral
                            )
                        }
                    )
                    if (uiState.deadline != null) {
                        ReminderSelector(
                            selectedMinutes = uiState.reminderBeforeMinutes,
                            onSelect = viewModel::updateReminder
                        )
                    } else {
                        AppInnerPanel {
                            Text(
                                text = "先设置截止时间，之后就可以为这条作业添加提醒。",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }

            AppSurfaceCard(highlight = MaterialTheme.colorScheme.primary.copy(alpha = 0.04f)) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    val totalImages = uiState.savedImagePaths.size + uiState.newImageUris.size
                    AppSectionHeader(
                        overline = "ATTACHMENTS",
                        title = "图片附件",
                        trailing = {
                            StatusPill(text = "$totalImages/9", tone = StatusTone.Neutral)
                        }
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        itemsIndexed(
                            items = uiState.savedImagePaths,
                            key = { _, path -> path }
                        ) { index, path ->
                            AnimatedImageThumbnail(
                                model = File(path),
                                onRemove = { viewModel.removeSavedImage(index) }
                            )
                        }

                        itemsIndexed(
                            items = uiState.newImageUris,
                            key = { _, uri -> uri.toString() }
                        ) { index, uri ->
                            AnimatedImageThumbnail(
                                model = uri,
                                onRemove = { viewModel.removeNewImage(index) }
                            )
                        }

                        if (totalImages < 9) {
                            item {
                                OutlinedButton(
                                    onClick = { imagePickerLauncher.launch("image/*") },
                                    modifier = Modifier.size(88.dp),
                                    shape = RoundedCornerShape(18.dp),
                                    border = BorderStroke(
                                        1.2.dp,
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                                    ),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.18f)
                                    )
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            Icons.Default.AddAPhoto,
                                            contentDescription = "添加图片",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "添加",
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (showTimeChoice) {
                AlertDialog(
                    onDismissRequest = {
                        showTimeChoice = false
                        val calendar = Calendar.getInstance()
                        calendar.set(pendingYear, pendingMonth, pendingDay, 23, 59, 59)
                        calendar.set(Calendar.MILLISECOND, 0)
                        viewModel.updateDeadline(calendar.timeInMillis)
                    },
                    title = { Text("设置截止时间", fontWeight = FontWeight.SemiBold) },
                    text = { Text("是否需要设置具体时间？") },
                    confirmButton = {
                        TextButton(onClick = {
                            showTimeChoice = false
                            val calendar = Calendar.getInstance()
                            calendar.set(pendingYear, pendingMonth, pendingDay)
                            TimePickerDialog(
                                context,
                                { _, hour, minute ->
                                    calendar.set(Calendar.HOUR_OF_DAY, hour)
                                    calendar.set(Calendar.MINUTE, minute)
                                    calendar.set(Calendar.SECOND, 0)
                                    calendar.set(Calendar.MILLISECOND, 0)
                                    viewModel.updateDeadline(calendar.timeInMillis)
                                },
                                calendar.get(Calendar.HOUR_OF_DAY),
                                calendar.get(Calendar.MINUTE),
                                true
                            ).show()
                        }) {
                            Text("设置具体时间")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = {
                            showTimeChoice = false
                            val calendar = Calendar.getInstance()
                            calendar.set(pendingYear, pendingMonth, pendingDay, 23, 59, 59)
                            calendar.set(Calendar.MILLISECOND, 0)
                            viewModel.updateDeadline(calendar.timeInMillis)
                        }) {
                            Text("仅日期")
                        }
                    }
                )
            }

            Button(
                onClick = viewModel::save,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(AppPrimaryButtonHeight),
                enabled = !uiState.isSaving,
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp, pressedElevation = 10.dp)
            ) {
                if (uiState.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("保存中...")
                } else {
                    Icon(Icons.Default.TaskAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (uiState.isEditing) "保存修改" else "保存作业",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

private data class ReminderPreset(val minutes: Int?, val label: String)

private val reminderPresets = listOf(
    ReminderPreset(null, "不提醒"),
    ReminderPreset(360, "6小时前"),
    ReminderPreset(1440, "1天前"),
    ReminderPreset(4320, "3天前"),
    ReminderPreset(-1, "自定义")
)

private fun reminderLabel(minutes: Int): String {
    val preset = reminderPresets.find { it.minutes == minutes }
    if (preset != null) return preset.label
    return when {
        minutes >= 1440 -> "提前${minutes / 1440}天"
        minutes >= 60 -> "提前${minutes / 60}小时"
        else -> "提前${minutes}分钟"
    }
}

private fun formatEditDeadline(deadline: Long): String {
    val calendar = Calendar.getInstance().apply { timeInMillis = deadline }
    val hasTime = calendar.get(Calendar.HOUR_OF_DAY) != 23 || calendar.get(Calendar.MINUTE) != 59
    val formatter = if (hasTime) {
        SimpleDateFormat("yyyy年MM月dd日 HH:mm", Locale.CHINA)
    } else {
        SimpleDateFormat("yyyy年MM月dd日", Locale.CHINA)
    }
    return formatter.format(java.util.Date(deadline))
}

@Composable
private fun ReminderSelector(
    selectedMinutes: Int?,
    onSelect: (Int?) -> Unit
) {
    var showCustomDialog by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        AppInnerPanel {
            Text(
                text = "选择一个提醒时机，系统会在截止前自动通知你。",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
            )
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(reminderPresets) { _, preset ->
                val isSelected = if (preset.minutes == -1) {
                    selectedMinutes != null && reminderPresets.none {
                        it.minutes != null && it.minutes != -1 && it.minutes == selectedMinutes
                    }
                } else {
                    selectedMinutes == preset.minutes
                }

                FilterChip(
                    selected = isSelected,
                    onClick = {
                        if (preset.minutes == -1) {
                            showCustomDialog = true
                        } else {
                            onSelect(preset.minutes)
                        }
                    },
                    label = {
                        val displayLabel = if (preset.minutes == -1 && selectedMinutes != null
                            && reminderPresets.none {
                                it.minutes != null && it.minutes != -1 && it.minutes == selectedMinutes
                            }
                        ) {
                            reminderLabel(selectedMinutes)
                        } else {
                            preset.label
                        }
                        Text(displayLabel)
                    },
                    shape = RoundedCornerShape(20.dp),
                    border = null,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                        selectedLabelColor = MaterialTheme.colorScheme.primary,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.22f),
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
    }

    if (showCustomDialog) {
        CustomReminderDialog(
            currentMinutes = selectedMinutes,
            onDismiss = { showCustomDialog = false },
            onConfirm = { minutes ->
                onSelect(minutes)
                showCustomDialog = false
            }
        )
    }
}

@Composable
private fun CustomReminderDialog(
    currentMinutes: Int?,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var hoursInput by remember {
        mutableStateOf(
            if (currentMinutes != null && currentMinutes > 0) {
                (currentMinutes / 60).toString()
            } else {
                "2"
            }
        )
    }
    var error by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("自定义提醒时间", fontWeight = FontWeight.SemiBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = "设置在截止前多久提醒。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = hoursInput,
                        onValueChange = {
                            hoursInput = it.filter { char -> char.isDigit() }
                            error = false
                        },
                        label = { Text("小时数") },
                        isError = error,
                        supportingText = if (error) {
                            { Text("请输入有效数字") }
                        } else {
                            null
                        },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("小时前")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val hours = hoursInput.toIntOrNull()
                if (hours != null && hours > 0) {
                    onConfirm(hours * 60)
                } else {
                    error = true
                }
            }) {
                Text("确定")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}

@Composable
private fun AnimatedImageThumbnail(
    model: Any?,
    onRemove: () -> Unit
) {
    AnimatedVisibility(
        visible = true,
        enter = scaleIn(animationSpec = spring(dampingRatio = 0.5f)) + fadeIn(),
        exit = scaleOut() + fadeOut()
    ) {
        Box(modifier = Modifier.size(88.dp)) {
            androidx.compose.material3.Card(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(18.dp),
                elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(model)
                        .crossfade(true)
                        .build(),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            IconButton(
                onClick = onRemove,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(22.dp)
                    .offset(x = 4.dp, y = (-4).dp)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                MaterialTheme.colorScheme.error,
                                MaterialTheme.colorScheme.error.copy(alpha = 0.82f)
                            )
                        )
                    ),
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            ) {
                Icon(Icons.Default.Close, contentDescription = "移除图片", modifier = Modifier.size(12.dp))
            }
        }
    }
}
