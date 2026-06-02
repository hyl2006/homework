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
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f),
        cursorColor = MaterialTheme.colorScheme.primary,
        focusedLabelColor = MaterialTheme.colorScheme.primary,
        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (uiState.isEditing) "编辑作业" else "添加作业",
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 2.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "返回"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // 标题
            OutlinedTextField(
                value = uiState.title,
                onValueChange = viewModel::updateTitle,
                label = { Text("作业标题 *") },
                isError = uiState.titleError,
                supportingText = if (uiState.titleError) {
                    { Text("请输入作业标题") }
                } else null,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = textFieldColors
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 科目
            OutlinedTextField(
                value = uiState.subject,
                onValueChange = viewModel::updateSubject,
                label = { Text("科目") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("如：数学、语文") },
                shape = RoundedCornerShape(16.dp),
                colors = textFieldColors
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 描述
            OutlinedTextField(
                value = uiState.description,
                onValueChange = viewModel::updateDescription,
                label = { Text("作业描述") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 5,
                placeholder = { Text("输入作业内容") },
                shape = RoundedCornerShape(16.dp),
                colors = textFieldColors
            )

            Spacer(modifier = Modifier.height(20.dp))

            // 图片区域
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.AddAPhoto,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "图片",
                    style = MaterialTheme.typography.labelLarge,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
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

                val totalImages = uiState.savedImagePaths.size + uiState.newImageUris.size
                if (totalImages < 9) {
                    item {
                        OutlinedButton(
                            onClick = { imagePickerLauncher.launch("image/*") },
                            modifier = Modifier.size(84.dp),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(
                                1.5.dp,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                            ),
                            colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                            )
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    Icons.Default.AddAPhoto,
                                    contentDescription = "添加图片",
                                    modifier = Modifier.size(22.dp),
                                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "${totalImages}/9",
                                    style = MaterialTheme.typography.labelSmall,
                                    letterSpacing = 1.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 截止日期选择
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(
                        onClick = {
                            val calendar = Calendar.getInstance()
                            if (uiState.deadline != null) {
                                calendar.timeInMillis = uiState.deadline!!
                            }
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
                        shape = RoundedCornerShape(16.dp),
                        border = null
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (uiState.deadline != null) {
                                val cal = Calendar.getInstance().apply { timeInMillis = uiState.deadline!! }
                                val hasTime = cal.get(Calendar.HOUR_OF_DAY) != 23 || cal.get(Calendar.MINUTE) != 59
                                val sdf = if (hasTime) {
                                    SimpleDateFormat("yyyy年MM月dd日 HH:mm", Locale.CHINA)
                                } else {
                                    SimpleDateFormat("yyyy年MM月dd日", Locale.CHINA)
                                }
                                "截止: ${sdf.format(java.util.Date(uiState.deadline!!))}"
                            } else {
                                "选择截止日期（可选）"
                            },
                            color = if (uiState.deadline != null)
                                MaterialTheme.colorScheme.onSurface
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                    }
                    if (uiState.deadline != null) {
                        IconButton(onClick = { viewModel.clearDeadline() }) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "清除截止日期",
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }

            // ── 提醒设置 ──
            if (uiState.deadline != null) {
                Spacer(modifier = Modifier.height(20.dp))
                ReminderSelector(
                    selectedMinutes = uiState.reminderBeforeMinutes,
                    onSelect = viewModel::updateReminder
                )
            }

            // 时间选择对话框
            if (showTimeChoice) {
                AlertDialog(
                    onDismissRequest = {
                        showTimeChoice = false
                        val cal = Calendar.getInstance()
                        cal.set(pendingYear, pendingMonth, pendingDay, 23, 59, 59)
                        cal.set(Calendar.MILLISECOND, 0)
                        viewModel.updateDeadline(cal.timeInMillis)
                    },
                    title = { Text("设置截止时间") },
                    text = { Text("是否需要设置具体时间？") },
                    confirmButton = {
                        TextButton(onClick = {
                            showTimeChoice = false
                            val cal = Calendar.getInstance()
                            cal.set(pendingYear, pendingMonth, pendingDay)
                            TimePickerDialog(
                                context,
                                { _, hour, minute ->
                                    cal.set(Calendar.HOUR_OF_DAY, hour)
                                    cal.set(Calendar.MINUTE, minute)
                                    cal.set(Calendar.SECOND, 0)
                                    cal.set(Calendar.MILLISECOND, 0)
                                    viewModel.updateDeadline(cal.timeInMillis)
                                },
                                cal.get(Calendar.HOUR_OF_DAY),
                                cal.get(Calendar.MINUTE),
                                true
                            ).show()
                        }) {
                            Text("设置具体时间")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = {
                            showTimeChoice = false
                            val cal = Calendar.getInstance()
                            cal.set(pendingYear, pendingMonth, pendingDay, 23, 59, 59)
                            cal.set(Calendar.MILLISECOND, 0)
                            viewModel.updateDeadline(cal.timeInMillis)
                        }) {
                            Text("仅日期")
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // 保存按钮
            Button(
                onClick = viewModel::save,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                enabled = !uiState.isSaving,
                shape = RoundedCornerShape(16.dp),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 6.dp,
                    pressedElevation = 10.dp
                ),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                )
            ) {
                if (uiState.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("保存中...", letterSpacing = 1.sp)
                } else {
                    Icon(
                        Icons.Default.TaskAlt,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        "保存",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 2.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

// ── 提醒预设 ──

private data class ReminderPreset(val minutes: Int?, val label: String)

private val reminderPresets = listOf(
    ReminderPreset(null, "不提醒"),
    ReminderPreset(360, "6小时前"),
    ReminderPreset(1440, "1天前"),
    ReminderPreset(4320, "3天前"),
    ReminderPreset(-1, "自定义") // -1 作为自定义的标记
)

private fun reminderLabel(minutes: Int?): String {
    if (minutes == null) return "不提醒"
    val preset = reminderPresets.find { it.minutes == minutes }
    if (preset != null) return preset.label
    // 自定义值
    return when {
        minutes >= 1440 -> "提前${minutes / 1440}天"
        minutes >= 60 -> "提前${minutes / 60}小时"
        else -> "提前${minutes}分钟"
    }
}

@Composable
private fun ReminderSelector(
    selectedMinutes: Int?,
    onSelect: (Int?) -> Unit
) {
    var showCustomDialog by remember { mutableStateOf(false) }

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("🔔", fontSize = 16.sp)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "截止提醒",
                style = MaterialTheme.typography.labelLarge,
                letterSpacing = 1.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val chipColors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                selectedLabelColor = MaterialTheme.colorScheme.primary,
                containerColor = MaterialTheme.colorScheme.surface,
                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
            )

            reminderPresets.forEach { preset ->
                val isSelected = if (preset.minutes == -1) {
                    // 自定义选中条件：值非空且不匹配任何预设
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
                            && reminderPresets.none { it.minutes != null && it.minutes != -1 && it.minutes == selectedMinutes }
                        ) {
                            reminderLabel(selectedMinutes)
                        } else {
                            preset.label
                        }
                        Text(displayLabel, fontSize = 12.sp)
                    },
                    shape = RoundedCornerShape(20.dp),
                    border = null,
                    colors = chipColors
                )
            }
        }
    }

    // 自定义时间对话框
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
        val h = if (currentMinutes != null && currentMinutes > 0) {
            (currentMinutes / 60).toString()
        } else "2"
        mutableStateOf(h)
    }
    var error by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("自定义提醒时间", fontWeight = FontWeight.SemiBold) },
        text = {
            Column {
                Text(
                    "设置在截止时间前多久提醒",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = hoursInput,
                        onValueChange = {
                            hoursInput = it.filter { c -> c.isDigit() }
                            error = false
                        },
                        label = { Text("小时数") },
                        isError = error,
                        supportingText = if (error) {{ Text("请输入有效数字") }} else null,
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        "小时前",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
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
            TextButton(onClick = onDismiss) { Text("取消") }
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
        Box(modifier = Modifier.size(84.dp)) {
            Card(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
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
                                MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                            )
                        )
                    ),
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            ) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "移除图片",
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }
}
