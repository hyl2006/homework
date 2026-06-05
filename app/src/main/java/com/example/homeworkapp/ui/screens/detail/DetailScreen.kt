package com.example.homeworkapp.ui.screens.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.homeworkapp.data.HomeworkEntity
import com.example.homeworkapp.ui.components.AppInfoRow
import com.example.homeworkapp.ui.components.AppInnerPanel
import com.example.homeworkapp.ui.components.AppSectionHeader
import com.example.homeworkapp.ui.components.AppSurfaceCard
import com.example.homeworkapp.ui.components.CountdownTimer
import com.example.homeworkapp.ui.components.StatusPill
import com.example.homeworkapp.ui.components.StatusTone
import com.example.homeworkapp.ui.theme.AppPrimaryButtonHeight
import com.example.homeworkapp.ui.theme.AppScreenHorizontalPadding
import org.json.JSONArray
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    viewModel: DetailViewModel,
    homeworkId: Long,
    onNavigateBack: () -> Unit,
    onNavigateToEdit: (Long) -> Unit,
    onDeleted: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }
    var fullScreenImage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(homeworkId) {
        viewModel.loadHomework(homeworkId)
    }

    LaunchedEffect(uiState.isDeleted) {
        if (uiState.isDeleted) {
            onDeleted()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "作业详情",
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        uiState.homework?.let { onNavigateToEdit(it.id) }
                    }) {
                        Icon(Icons.Default.Edit, contentDescription = "编辑", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "删除", tint = MaterialTheme.colorScheme.error)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
            return@Scaffold
        }

        val homework = uiState.homework ?: return@Scaffold
        val imagePaths = remember(homework.imagePaths) {
            try {
                if (homework.imagePaths.isBlank()) emptyList()
                else {
                    val arr = JSONArray(homework.imagePaths)
                    (0 until arr.length()).map { arr.getString(it) }
                }
            } catch (_: Exception) {
                emptyList()
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = AppScreenHorizontalPadding)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            HomeworkOverviewCard(
                homework = homework,
                formattedDeadline = uiState.formattedDeadline
            )

            DetailInfoSection(
                homework = homework,
                formattedDeadline = uiState.formattedDeadline
            )

            if (homework.description.isNotBlank()) {
                AppSurfaceCard(highlight = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        AppSectionHeader(overline = "DESCRIPTION", title = "作业描述")
                        AppInnerPanel {
                            Text(
                                text = homework.description,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            if (imagePaths.isNotEmpty()) {
                AppSurfaceCard(highlight = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        AppSectionHeader(
                            overline = "ATTACHMENTS",
                            title = "图片附件",
                            trailing = {
                                StatusPill(text = "${imagePaths.size} 张", tone = StatusTone.Neutral)
                            }
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(vertical = 2.dp)
                        ) {
                            itemsIndexed(imagePaths) { _, path ->
                                AttachmentCard(path = path, onClick = { fullScreenImage = path })
                            }
                        }
                    }
                }
            }

            Button(
                onClick = { viewModel.toggleComplete() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(AppPrimaryButtonHeight),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (homework.isCompleted) {
                        MaterialTheme.colorScheme.secondary
                    } else {
                        MaterialTheme.colorScheme.primary
                    }
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp, pressedElevation = 8.dp)
            ) {
                Icon(
                    Icons.Default.TaskAlt,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = if (homework.isCompleted) "重新标记为未完成" else "标记为已完成",
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("确认删除", fontWeight = FontWeight.SemiBold) },
            text = { Text("确认删除这条作业吗？") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    viewModel.deleteHomework()
                }) {
                    Text("删除", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("取消")
                }
            }
        )
    }

    fullScreenImage?.let { path ->
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { fullScreenImage = null },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { fullScreenImage = null },
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(File(path))
                        .crossfade(true)
                        .build(),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    contentScale = ContentScale.Fit
                )
                IconButton(
                    onClick = { fullScreenImage = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                                    MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
                                )
                            )
                        )
                ) {
                    Icon(Icons.Default.Close, contentDescription = "关闭", tint = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}

@Composable
private fun HomeworkOverviewCard(
    homework: HomeworkEntity,
    formattedDeadline: String
) {
    AppSurfaceCard(highlight = MaterialTheme.colorScheme.primary.copy(alpha = 0.07f)) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            AppSectionHeader(
                overline = "OVERVIEW",
                title = homework.title
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusPill(
                    text = detailStatusLabel(homework),
                    tone = detailStatusTone(homework)
                )
                if (homework.subject.isNotBlank()) {
                    StatusPill(text = homework.subject, tone = StatusTone.Neutral)
                }
            }

            when {
                homework.isCompleted -> {
                    Text(
                        text = if (homework.deadline != null) {
                            "这项作业已完成，原截止时间为 $formattedDeadline。"
                        } else {
                            "这项作业已完成，目前没有需要继续处理的截止压力。"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.82f)
                    )
                }

                homework.deadline != null -> {
                    CountdownTimer(
                        deadlineMillis = homework.deadline,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                else -> {
                    Text(
                        text = "这项作业没有设置截止日期，可以按自己的节奏安排。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.82f)
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailInfoSection(
    homework: HomeworkEntity,
    formattedDeadline: String
) {
    AppSurfaceCard(highlight = MaterialTheme.colorScheme.primary.copy(alpha = 0.04f)) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            AppSectionHeader(overline = "INFORMATION", title = "作业信息")
            AppInnerPanel {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    AppInfoRow(label = "科目", value = homework.subject.ifBlank { "未分类" })
                    AppInfoRow(label = "截止日期", value = formattedDeadline.ifBlank { "未设置" })
                    AppInfoRow(
                        label = "提醒方式",
                        value = homework.reminderBeforeMinutes?.let { detailReminderText(it) } ?: "不提醒"
                    )
                }
            }
        }
    }
}

@Composable
private fun AttachmentCard(
    path: String,
    onClick: () -> Unit
) {
    androidx.compose.material3.Card(
        modifier = Modifier
            .size(132.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(File(path))
                .crossfade(true)
                .build(),
            contentDescription = "查看图片",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
    }
}

private fun detailStatusLabel(homework: HomeworkEntity): String {
    if (homework.isCompleted) return "已完成"
    val deadline = homework.deadline ?: return "无截止日期"
    val now = System.currentTimeMillis()
    val tomorrow = java.util.Calendar.getInstance().apply {
        timeInMillis = now
        set(java.util.Calendar.HOUR_OF_DAY, 0)
        set(java.util.Calendar.MINUTE, 0)
        set(java.util.Calendar.SECOND, 0)
        set(java.util.Calendar.MILLISECOND, 0)
        add(java.util.Calendar.DAY_OF_YEAR, 1)
    }.timeInMillis
    return when {
        deadline < now -> "已逾期"
        deadline < tomorrow -> "今日截止"
        else -> "进行中"
    }
}

private fun detailStatusTone(homework: HomeworkEntity): StatusTone {
    if (homework.isCompleted) return StatusTone.Success
    val deadline = homework.deadline ?: return StatusTone.Neutral
    val now = System.currentTimeMillis()
    val tomorrow = java.util.Calendar.getInstance().apply {
        timeInMillis = now
        set(java.util.Calendar.HOUR_OF_DAY, 0)
        set(java.util.Calendar.MINUTE, 0)
        set(java.util.Calendar.SECOND, 0)
        set(java.util.Calendar.MILLISECOND, 0)
        add(java.util.Calendar.DAY_OF_YEAR, 1)
    }.timeInMillis
    return when {
        deadline < now -> StatusTone.Danger
        deadline < tomorrow -> StatusTone.Warning
        else -> StatusTone.Gold
    }
}

private fun detailReminderText(minutes: Int): String {
    return when {
        minutes >= 1440 -> "提前 ${minutes / 1440} 天提醒"
        minutes >= 60 -> "提前 ${minutes / 60} 小时提醒"
        else -> "提前 $minutes 分钟提醒"
    }
}
