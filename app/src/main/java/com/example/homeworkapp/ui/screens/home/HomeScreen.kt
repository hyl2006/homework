package com.example.homeworkapp.ui.screens.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.homeworkapp.data.HomeworkEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ── 设计常量 ──
private val CARD_RADIUS = 20.dp
private val CHIP_RADIUS = 24.dp
private val ICON_CIRCLE_SIZE = 42.dp
private val FAB_RADIUS = 18.dp
private val HEADER_RADIUS = 20.dp
private val SIDE_STRIPE_WIDTH = 4.dp
private val PROGRESS_HEIGHT = 3.dp
private val LUXURY_SHADOW = Color(0xFF3E2723)
private val LUXURY_SHADOW_AMBIENT = 0.06f
private val LUXURY_SHADOW_SPOT = 0.08f
private val CHECKBOX_SIZE = 42.dp

// ── 主页 ──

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

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.AutoMirrored.Filled.Assignment,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            "我的作业",
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 2.sp
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAdd,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(FAB_RADIUS),
                elevation = FloatingActionButtonDefaults.elevation(
                    defaultElevation = 8.dp,
                    pressedElevation = 12.dp
                )
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "添加作业",
                    modifier = Modifier.size(24.dp)
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // 筛选标签
            FilterBar(
                filterMode = uiState.filterMode,
                onFilterChange = viewModel::setFilter
            )

            // 空状态 或 分组列表
            val groups = uiState.subjectGroups
            if (groups.isEmpty() && !uiState.isLoading) {
                AnimatedEmptyState(modifier = Modifier.fillMaxWidth().weight(1f))
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clipToBounds(),
                    contentPadding = PaddingValues(
                        start = 20.dp, end = 20.dp,
                        top = 4.dp, bottom = 88.dp
                    )
                ) {
                    groups.forEach { group ->
                        stickyHeader(key = "header-${group.name}") {
                            SubjectHeader(group = group)
                        }

                        item(key = "spacer-before-${group.name}") {
                            Spacer(modifier = Modifier.height(10.dp))
                        }

                        items(
                            items = group.items,
                            key = { "hw-${it.id}" }
                        ) { homework ->
                            AnimatedHomeworkItem(
                                visible = true,
                                index = 0,
                                homework = homework,
                                onToggleComplete = { viewModel.toggleComplete(homework) },
                                onClick = { onNavigateToDetail(homework.id) },
                                onLongClick = { contextMenuTarget = homework }
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                        }

                        item(key = "spacer-after-${group.name}") {
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }
        }
    }

    // 长按菜单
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
            text = { Text("请选择操作") },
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

// ── 筛选栏 ──

@Composable
private fun FilterBar(filterMode: FilterMode, onFilterChange: (FilterMode) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        val colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
            containerColor = MaterialTheme.colorScheme.surface,
            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
        for (mode in listOf(FilterMode.ALL, FilterMode.PENDING, FilterMode.COMPLETED)) {
            FilterChip(
                selected = filterMode == mode,
                onClick = { onFilterChange(mode) },
                label = {
                    Text(
                        when (mode) {
                            FilterMode.ALL -> "全部"
                            FilterMode.PENDING -> "待完成"
                            FilterMode.COMPLETED -> "已完成"
                        }
                    )
                },
                shape = RoundedCornerShape(CHIP_RADIUS),
                border = null,
                colors = colors
            )
        }
    }
}

// ── 分组标题 ──

@Composable
private fun SubjectHeader(group: SubjectGroup) {
    val isAllDone = remember(group) {
        group.completedCount == group.totalCount && group.totalCount > 0
    }
    val progress = remember(group) {
        if (group.totalCount > 0) group.completedCount.toFloat() / group.totalCount else 0f
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(HEADER_RADIUS),
        colors = CardDefaults.cardColors(
            containerColor = if (isAllDone)
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
            else
                MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isAllDone) 0.dp else 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 学科圆形标识 — 48dp 触摸目标
                Box(
                    modifier = Modifier
                        .size(ICON_CIRCLE_SIZE)
                        .clip(CircleShape)
                        .background(
                            if (isAllDone)
                                Brush.radialGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.06f)
                                    )
                                )
                            else
                                Brush.radialGradient(
                                    colors = listOf(
                                        group.color.copy(alpha = 0.18f),
                                        group.color.copy(alpha = 0.06f)
                                    )
                                )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isAllDone) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = "已完成",
                            modifier = Modifier.size(20.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        Text(
                            text = group.name.take(1),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = group.color,
                            letterSpacing = 1.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                // 学科名 + 数量
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = group.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.5.sp,
                        color = if (isAllDone)
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
                        else MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = when {
                            group.totalCount == 0 -> "空"
                            isAllDone -> "全部完成 · ${group.totalCount} 项"
                            else -> "${group.totalCount} 项作业"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        letterSpacing = 1.sp,
                        fontSize = 11.sp,
                        color = if (isAllDone)
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                        else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }

                // 进度信息
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${group.completedCount}/${group.totalCount}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 1.sp,
                        color = if (isAllDone)
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                        else group.color
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isAllDone) "✓" else "已完成",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        letterSpacing = 1.sp,
                        color = if (isAllDone)
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                        else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                    )
                }
            }

            // 进度条
            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { if (progress == 0f) 0f else progress.coerceIn(0.02f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(PROGRESS_HEIGHT)
                    .clip(RoundedCornerShape(2.dp)),
                color = if (isAllDone)
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                else group.color,
                trackColor = if (isAllDone)
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                else group.color.copy(alpha = 0.08f)
            )
        }
    }
}

// ── 作业卡片动画包装 ──

@Composable
private fun AnimatedHomeworkItem(
    visible: Boolean,
    index: Int,
    homework: HomeworkEntity,
    onToggleComplete: () -> Unit,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(
            initialOffsetY = { it / 3 },
            animationSpec = tween(durationMillis = 450, delayMillis = index * 40)
        ) + fadeIn(animationSpec = tween(durationMillis = 450, delayMillis = index * 40)),
        exit = slideOutVertically() + fadeOut()
    ) {
        HomeworkCard(
            homework = homework,
            onToggleComplete = onToggleComplete,
            onClick = onClick,
            onLongClick = onLongClick
        )
    }
}

// ── 作业卡片 ──

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HomeworkCard(
    homework: HomeworkEntity,
    onToggleComplete: () -> Unit,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val deadline = homework.deadline
    val hasDeadline = deadline != null
    val colorScheme = MaterialTheme.colorScheme

    // 实时计算过期状态 — 每 30s 更新一次
    var currentTime by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(30_000)
            currentTime = System.currentTimeMillis()
        }
    }

    val isOverdue = remember(homework.isCompleted, hasDeadline, deadline, currentTime) {
        hasDeadline && deadline!! < currentTime && !homework.isCompleted
    }

    // 截止日期格式化
    val dateText = remember(deadline) {
        if (deadline != null) {
            val cal = java.util.Calendar.getInstance().apply { timeInMillis = deadline }
            val hasTime = cal.get(java.util.Calendar.HOUR_OF_DAY) != 23
                    || cal.get(java.util.Calendar.MINUTE) != 59
            val fmt = if (hasTime) SimpleDateFormat("MM月dd日 HH:mm", Locale.CHINA)
            else SimpleDateFormat("MM月dd日", Locale.CHINA)
            fmt.format(Date(deadline))
        } else ""
    }

    // 剩余时间描述
    val remainingText = remember(deadline, currentTime) {
        if (deadline == null) ""
        else {
            val remain = deadline - currentTime
            if (remain <= 0) "已过期"
            else {
                val totalSec = remain / 1000
                val days = (totalSec / 86400).toInt()
                val hours = ((totalSec % 86400) / 3600).toInt()
                when {
                    days > 0 -> "剩余 ${days} 天"
                    hours > 0 -> "剩余 ${hours} 小时"
                    else -> "即将截止"
                }
            }
        }
    }

    // 强调色
    val accentColor = remember(homework.isCompleted, isOverdue, hasDeadline, deadline, currentTime) {
        when {
            homework.isCompleted -> colorScheme.outlineVariant
            isOverdue -> colorScheme.error
            !hasDeadline -> colorScheme.tertiary
            else -> {
                val remain = deadline!! - currentTime
                when {
                    remain < 3600_000 -> Color(0xFFC9443A)
                    remain < 86400_000 -> Color(0xFFC9A96E)
                    remain < 259200_000 -> Color(0xFFD4B98A)
                    else -> colorScheme.primary
                }
            }
        }
    }

    var checkboxClicked by remember { mutableStateOf(false) }
    val checkboxScale by animateFloatAsState(
        targetValue = if (checkboxClicked) 1.4f else 1f,
        animationSpec = spring(dampingRatio = 0.35f, stiffness = 400f),
        finishedListener = { checkboxClicked = false },
        label = "checkbox"
    )

    val containerColor = remember(homework.isCompleted, isOverdue) {
        when {
            homework.isCompleted -> colorScheme.surfaceVariant.copy(alpha = 0.5f)
            isOverdue -> colorScheme.errorContainer.copy(alpha = 0.2f)
            else -> colorScheme.surface
        }
    }

    val hasImages = remember(homework.imagePaths) {
        homework.imagePaths.isNotBlank()
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 6.dp,
                shape = RoundedCornerShape(CARD_RADIUS),
                ambientColor = LUXURY_SHADOW.copy(alpha = LUXURY_SHADOW_AMBIENT),
                spotColor = LUXURY_SHADOW.copy(alpha = LUXURY_SHADOW_SPOT)
            )
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
        shape = RoundedCornerShape(CARD_RADIUS),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 左侧强调色条
            Box(
                modifier = Modifier
                    .width(SIDE_STRIPE_WIDTH)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(topStart = CARD_RADIUS, bottomStart = CARD_RADIUS))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(accentColor, accentColor.copy(alpha = 0.5f))
                        )
                    )
            )

            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Checkbox — 48dp 触摸目标
                Box(
                    modifier = Modifier.scale(checkboxScale).size(CHECKBOX_SIZE),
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
                            uncheckedColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                            checkmarkColor = Color.White
                        )
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(modifier = Modifier.weight(1f)) {
                    // 标题行
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = homework.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                            color = if (homework.isCompleted)
                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                            else MaterialTheme.colorScheme.onSurface
                        )
                        if (hasImages) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                Icons.Default.Image,
                                contentDescription = "含图片附件",
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                            )
                        }
                    }

                    // 学科
                    if (homework.subject.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = homework.subject,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.sp,
                            letterSpacing = 1.sp
                        )
                    }

                    // 截止时间行
                    Spacer(modifier = Modifier.height(6.dp))
                    if (hasDeadline) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "⏰ $dateText",
                                style = MaterialTheme.typography.bodyMedium,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                letterSpacing = 0.5.sp,
                                color = when {
                                    homework.isCompleted -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
                                    isOverdue -> MaterialTheme.colorScheme.error
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            // 剩余天数标签
                            Text(
                                text = remainingText,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 1.sp,
                                color = if (isOverdue) Color.White else accentColor,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        if (isOverdue) MaterialTheme.colorScheme.error
                                        else accentColor.copy(alpha = 0.12f)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }

                        // 提醒标识
                        val remindMins = homework.reminderBeforeMinutes
                        if (!homework.isCompleted && remindMins != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            val remindLabel = remember(remindMins) {
                                when {
                                    remindMins >= 1440 -> "🔔 提前${remindMins / 1440}天提醒"
                                    remindMins >= 60 -> "🔔 提前${remindMins / 60}小时提醒"
                                    else -> "🔔 提前${remindMins}分钟提醒"
                                }
                            }
                            Text(
                                text = remindLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 11.sp,
                                letterSpacing = 0.5.sp,
                                color = accentColor.copy(alpha = 0.7f)
                            )
                        }
                    } else {
                        Text(
                            text = "无截止日期",
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 13.sp,
                            letterSpacing = 0.5.sp,
                            color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.7f),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

// ── 空状态 ──

@Composable
private fun AnimatedEmptyState(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition()
    val floatAnim by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 12f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000),
            repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
        ),
        label = "float"
    )

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(modifier = Modifier.offset(y = (-floatAnim).dp)) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primaryContainer,
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Assignment,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "暂无作业",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Medium,
                letterSpacing = 2.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "点击右下角 + 添加新作业",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                letterSpacing = 1.sp
            )
        }
    }
}
