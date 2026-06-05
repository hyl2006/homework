package com.example.homeworkapp.ui.screens.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.homeworkapp.data.HomeworkEntity
import com.example.homeworkapp.ui.components.AppSectionHeader
import com.example.homeworkapp.ui.components.AppSurfaceCard
import com.example.homeworkapp.ui.components.StatusPill
import com.example.homeworkapp.ui.components.StatusTone
import com.example.homeworkapp.ui.theme.AppHeroCornerRadius
import com.example.homeworkapp.ui.theme.AppScreenHorizontalPadding
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.ceil

private const val HOME_TICK_INTERVAL_MS = 30_000L

private data class HomeworkStatusUi(
    val headline: String,
    val tone: StatusTone,
    val deadlineLine: String?,
    val reminderLine: String?
) {
    val highlight: Color?
        get() = when (tone) {
            StatusTone.Danger -> Color(0x14C9443A)
            StatusTone.Warning -> Color(0x14C9A96E)
            StatusTone.Success -> Color(0x14B8955A)
            StatusTone.Gold -> Color(0x10C9A96E)
            StatusTone.Neutral -> null
        }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onNavigateToAdd: () -> Unit,
    onNavigateToDetail: (Long) -> Unit,
    onNavigateToEdit: (Long) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var contextMenuTarget by remember { mutableStateOf<HomeworkEntity?>(null) }
    var currentTime by remember { mutableStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(HOME_TICK_INTERVAL_MS)
            currentTime = System.currentTimeMillis()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.AutoMirrored.Filled.Assignment,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "我的作业",
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 1.2.sp
                            )
                        }
                        Text(
                            text = "把截止时间变成可掌控的节奏",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAdd,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(20.dp),
                elevation = FloatingActionButtonDefaults.elevation(
                    defaultElevation = 8.dp,
                    pressedElevation = 12.dp
                )
            ) {
                Icon(Icons.Default.Add, contentDescription = "添加作业")
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(
                start = AppScreenHorizontalPadding,
                end = AppScreenHorizontalPadding,
                top = 8.dp,
                bottom = 104.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SummaryHeroCard(
                    uiState = uiState,
                    onNavigateToAdd = onNavigateToAdd
                )
            }

            if (uiState.totalCount == 0 && !uiState.isLoading) {
                item {
                    EmptyStateCard()
                }
            } else {
                if (uiState.urgentItems.isNotEmpty()) {
                    item {
                        AppSectionHeader(
                            overline = "TODAY'S FOCUS",
                            title = "优先处理"
                        )
                    }
                    itemsIndexed(
                        items = uiState.urgentItems,
                        key = { _, homework -> "urgent-${homework.id}" }
                    ) { index, homework ->
                        AnimatedHomeworkItem(
                            visible = true,
                            index = index,
                            homework = homework,
                            currentTime = currentTime,
                            onToggleComplete = { viewModel.toggleComplete(homework) },
                            onClick = { onNavigateToDetail(homework.id) },
                            onLongClick = { contextMenuTarget = homework }
                        )
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        AppSectionHeader(
                            overline = "ORGANIZE",
                            title = "按学科整理"
                        )
                        FilterBar(
                            filterMode = uiState.filterMode,
                            onFilterChange = viewModel::setFilter
                        )
                    }
                }

                if (uiState.subjectGroups.isEmpty()) {
                    item {
                        FilteredEmptyState()
                    }
                } else {
                    uiState.subjectGroups.forEach { group ->
                        item(key = "header-${group.name}") {
                            Box(
                                modifier = Modifier
                                    .background(MaterialTheme.colorScheme.background)
                                    .padding(top = 8.dp, bottom = 2.dp)
                            ) {
                                SubjectHeader(group = group)
                            }
                        }

                        itemsIndexed(
                            items = group.items,
                            key = { _, item -> "hw-${item.id}" }
                        ) { index, homework ->
                            AnimatedHomeworkItem(
                                visible = true,
                                index = index,
                                homework = homework,
                                currentTime = currentTime,
                                onToggleComplete = { viewModel.toggleComplete(homework) },
                                onClick = { onNavigateToDetail(homework.id) },
                                onLongClick = { contextMenuTarget = homework }
                            )
                        }
                    }
                }
            }
        }
    }

    contextMenuTarget?.let { homework ->
        AlertDialog(
            onDismissRequest = { contextMenuTarget = null },
            title = {
                Text(
                    homework.title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = FontWeight.SemiBold
                )
            },
            text = { Text("请选择要进行的操作") },
            confirmButton = {
                TextButton(onClick = {
                    contextMenuTarget = null
                    viewModel.deleteHomework(homework)
                }) {
                    Text("删除", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { contextMenuTarget = null }) {
                        Text("取消")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    TextButton(onClick = {
                        val id = homework.id
                        contextMenuTarget = null
                        onNavigateToEdit(id)
                    }) {
                        Text("编辑")
                    }
                }
            }
        )
    }
}

@Composable
private fun SummaryHeroCard(
    uiState: HomeUiState,
    onNavigateToAdd: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(AppHeroCornerRadius),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                            MaterialTheme.colorScheme.surface
                        )
                    )
                )
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "主页总览",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 1.1.sp
                    )
                    Text(
                        text = if (uiState.totalCount == 0) "从第一条作业开始建立节奏" else "今天的任务节奏一眼看清",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = when {
                            uiState.totalCount == 0 -> "添加一条作业后，这里会显示完成率、今日到期和优先处理事项。"
                            uiState.overdueCount > 0 -> "目前有 ${uiState.overdueCount} 项逾期任务，建议先从紧急区开始处理。"
                            uiState.dueTodayCount > 0 -> "今天有 ${uiState.dueTodayCount} 项即将截止，优先区已经替你排好顺序。"
                            else -> "当前共 ${uiState.totalCount} 项作业，整体完成率 ${(uiState.completionRate * 100).toInt()}%。"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.82f)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MetricCard(
                            label = "总任务",
                            value = uiState.totalCount.toString(),
                            modifier = Modifier.weight(1f)
                        )
                        MetricCard(
                            label = "待完成",
                            value = uiState.pendingCount.toString(),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MetricCard(
                            label = "今日到期",
                            value = uiState.dueTodayCount.toString(),
                            modifier = Modifier.weight(1f)
                        )
                        MetricCard(
                            label = "已完成",
                            value = "${(uiState.completionRate * 100).toInt()}%",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val statusText = if (uiState.overdueCount > 0) {
                        "逾期 ${uiState.overdueCount} 项"
                    } else {
                        "进行中 ${uiState.pendingCount} 项"
                    }
                    StatusPill(
                        text = statusText,
                        tone = if (uiState.overdueCount > 0) StatusTone.Danger else StatusTone.Gold
                    )
                    TextButton(onClick = onNavigateToAdd) {
                        Text("新建作业")
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                letterSpacing = 0.8.sp
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun FilterBar(filterMode: FilterMode, onFilterChange: (FilterMode) -> Unit) {
    AppSurfaceCard(highlight = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            listOf(FilterMode.ALL, FilterMode.PENDING, FilterMode.COMPLETED).forEach { mode ->
                val selected = filterMode == mode
                TextButton(
                    onClick = { onFilterChange(mode) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp),
                    colors = androidx.compose.material3.ButtonDefaults.textButtonColors(
                        containerColor = if (selected) {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f)
                        },
                        contentColor = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                ) {
                    Text(
                        text = when (mode) {
                            FilterMode.ALL -> "全部"
                            FilterMode.PENDING -> "待完成"
                            FilterMode.COMPLETED -> "已完成"
                        },
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun SubjectHeader(group: SubjectGroup) {
    val progress = if (group.totalCount == 0) 0f else group.completedCount.toFloat() / group.totalCount
    val isAllDone = group.totalCount > 0 && group.completedCount == group.totalCount

    AppSurfaceCard(
        highlight = if (isAllDone) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
        } else {
            group.color.copy(alpha = 0.07f)
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = group.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isAllDone) "本组已全部完成" else "${group.totalCount} 项作业",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.74f)
                    )
                }
                StatusPill(
                    text = "${group.completedCount}/${group.totalCount}",
                    tone = if (isAllDone) StatusTone.Success else StatusTone.Neutral
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .background(
                        color = group.color.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(999.dp)
                    )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.coerceIn(0f, 1f))
                        .height(6.dp)
                        .background(
                            color = if (isAllDone) MaterialTheme.colorScheme.primary else group.color,
                            shape = RoundedCornerShape(999.dp)
                        )
                )
            }
        }
    }
}

@Composable
private fun AnimatedHomeworkItem(
    visible: Boolean,
    index: Int,
    homework: HomeworkEntity,
    currentTime: Long,
    onToggleComplete: () -> Unit,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(
            initialOffsetY = { it / 4 },
            animationSpec = tween(durationMillis = 360, delayMillis = index * 35)
        ) + fadeIn(animationSpec = tween(durationMillis = 360, delayMillis = index * 35)),
        exit = slideOutVertically() + fadeOut()
    ) {
        HomeworkCard(
            homework = homework,
            currentTime = currentTime,
            onToggleComplete = onToggleComplete,
            onClick = onClick,
            onLongClick = onLongClick
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HomeworkCard(
    homework: HomeworkEntity,
    currentTime: Long,
    onToggleComplete: () -> Unit,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val status = remember(homework, currentTime) {
        homeworkStatus(homework, currentTime)
    }
    val hasImages = remember(homework.imagePaths) { homework.imagePaths.isNotBlank() }
    var checkboxClicked by remember { mutableStateOf(false) }
    val checkboxScale by animateFloatAsState(
        targetValue = if (checkboxClicked) 1.15f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 420f),
        finishedListener = { checkboxClicked = false },
        label = "home-checkbox"
    )

    AppSurfaceCard(
        highlight = status.highlight ?: MaterialTheme.colorScheme.primary.copy(alpha = 0.04f),
        modifier = Modifier.combinedClickable(onClick = onClick, onLongClick = onLongClick)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = homework.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                            color = if (homework.isCompleted) {
                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                        if (hasImages) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                Icons.Default.Image,
                                contentDescription = "含图片附件",
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                            )
                        }
                    }
                    StatusPill(text = status.headline, tone = status.tone)
                }

                Spacer(modifier = Modifier.width(10.dp))

                Box(
                    modifier = Modifier.scale(checkboxScale),
                    contentAlignment = Alignment.Center
                ) {
                    Checkbox(
                        checked = homework.isCompleted,
                        onCheckedChange = {
                            checkboxClicked = true
                            onToggleComplete()
                        },
                        colors = CheckboxDefaults.colors(
                            checkedColor = MaterialTheme.colorScheme.primary,
                            uncheckedColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
                            checkmarkColor = Color.White
                        )
                    )
                }
            }

            status.deadlineLine?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.86f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (homework.subject.isNotBlank()) {
                    StatusPill(
                        text = homework.subject,
                        tone = StatusTone.Neutral
                    )
                }
                status.reminderLine?.let {
                    StatusPill(
                        text = it,
                        tone = StatusTone.Gold
                    )
                }
            }
        }
    }
}

private fun homeworkStatus(homework: HomeworkEntity, currentTime: Long): HomeworkStatusUi {
    val deadline = homework.deadline
    val reminderLine = homework.reminderBeforeMinutes?.let { reminderLabel(it) }

    if (homework.isCompleted) {
        return HomeworkStatusUi(
            headline = "已完成",
            tone = StatusTone.Success,
            deadlineLine = deadline?.let { "截止于 ${formatDeadline(it)}" },
            reminderLine = null
        )
    }

    if (deadline == null) {
        return HomeworkStatusUi(
            headline = "无截止日期",
            tone = StatusTone.Neutral,
            deadlineLine = "这项作业没有设置截止时间",
            reminderLine = reminderLine
        )
    }

    val todayBoundary = startOfTomorrow(currentTime)
    return when {
        deadline < currentTime -> HomeworkStatusUi(
            headline = "已逾期",
            tone = StatusTone.Danger,
            deadlineLine = "原定截止 ${formatDeadline(deadline)}",
            reminderLine = reminderLine
        )

        deadline < currentTime + 60 * 60 * 1000 -> HomeworkStatusUi(
            headline = "1 小时内截止",
            tone = StatusTone.Danger,
            deadlineLine = "${formatDeadline(deadline)} · ${remainingText(deadline, currentTime)}",
            reminderLine = reminderLine
        )

        deadline < todayBoundary -> HomeworkStatusUi(
            headline = "今日截止",
            tone = StatusTone.Warning,
            deadlineLine = "${formatDeadline(deadline)} · ${remainingText(deadline, currentTime)}",
            reminderLine = reminderLine
        )

        deadline < currentTime + 3L * 24 * 60 * 60 * 1000 -> HomeworkStatusUi(
            headline = "即将截止",
            tone = StatusTone.Gold,
            deadlineLine = "${formatDeadline(deadline)} · ${remainingText(deadline, currentTime)}",
            reminderLine = reminderLine
        )

        else -> HomeworkStatusUi(
            headline = "进行中",
            tone = StatusTone.Gold,
            deadlineLine = "截止于 ${formatDeadline(deadline)}",
            reminderLine = reminderLine
        )
    }
}

private fun reminderLabel(reminderMinutes: Int): String {
    return when {
        reminderMinutes >= 1440 -> "提前 ${reminderMinutes / 1440} 天提醒"
        reminderMinutes >= 60 -> "提前 ${reminderMinutes / 60} 小时提醒"
        else -> "提前 $reminderMinutes 分钟提醒"
    }
}

private fun remainingText(deadline: Long, currentTime: Long): String {
    val remaining = deadline - currentTime
    if (remaining <= 0) return "已逾期"

    val totalHours = remaining / (60 * 60 * 1000)
    val totalDays = remaining / (24 * 60 * 60 * 1000)
    return when {
        totalDays >= 1 -> "剩余 ${ceil(remaining / (24f * 60f * 60f * 1000f)).toInt()} 天"
        totalHours >= 1 -> "剩余 ${ceil(remaining / (60f * 60f * 1000f)).toInt()} 小时"
        else -> "不足 1 小时"
    }
}

private fun formatDeadline(deadline: Long): String {
    val calendar = Calendar.getInstance().apply { timeInMillis = deadline }
    val hasTime = calendar.get(Calendar.HOUR_OF_DAY) != 23 || calendar.get(Calendar.MINUTE) != 59
    val format = if (hasTime) {
        SimpleDateFormat("MM月dd日 HH:mm", Locale.CHINA)
    } else {
        SimpleDateFormat("MM月dd日", Locale.CHINA)
    }
    return format.format(Date(deadline))
}

private fun startOfTomorrow(currentTime: Long): Long {
    val calendar = Calendar.getInstance().apply {
        timeInMillis = currentTime
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        add(Calendar.DAY_OF_YEAR, 1)
    }
    return calendar.timeInMillis
}

@Composable
private fun EmptyStateCard() {
    AppSurfaceCard(
        highlight = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "还没有作业",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "先创建第一条任务，主页会自动开始整理截止时间、完成率和优先事项。",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.82f)
            )
        }
    }
}

@Composable
private fun FilteredEmptyState() {
    AppSurfaceCard(
        highlight = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.12f)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "当前筛选下没有内容",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "试试切换到其他筛选条件，或者先去添加一条新的作业。",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.82f)
            )
        }
    }
}
