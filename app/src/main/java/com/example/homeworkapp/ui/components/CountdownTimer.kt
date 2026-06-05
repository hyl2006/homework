package com.example.homeworkapp.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CountdownTimer(
    deadlineMillis: Long,
    modifier: Modifier = Modifier
) {
    var now by remember { mutableStateOf(System.currentTimeMillis()) }

    LaunchedEffect(deadlineMillis) {
        while (true) {
            now = System.currentTimeMillis()
            delay(1000)
        }
    }

    val remaining = deadlineMillis - now
    val totalSeconds = remaining / 1000
    val tone = when {
        remaining <= 0L -> StatusTone.Danger
        totalSeconds < 3600 -> StatusTone.Danger
        totalSeconds < 86400 -> StatusTone.Warning
        else -> StatusTone.Gold
    }
    val highlight = when (tone) {
        StatusTone.Danger -> MaterialTheme.colorScheme.error.copy(alpha = 0.08f)
        StatusTone.Warning -> MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
        StatusTone.Gold -> MaterialTheme.colorScheme.primary.copy(alpha = 0.06f)
        else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.04f)
    }

    AppSurfaceCard(modifier = modifier, highlight = highlight) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            AppSectionHeader(overline = "COUNTDOWN", title = "距离截止")
            StatusPill(
                text = when {
                    remaining <= 0L -> "已逾期"
                    totalSeconds < 3600 -> "1 小时内截止"
                    totalSeconds < 86400 -> "今日截止"
                    else -> "进行中"
                },
                tone = tone
            )

            if (remaining <= 0L) {
                Text(
                    text = "原定截止 ${formatCountdownDeadline(deadlineMillis)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )
            } else {
                val days = (totalSeconds / 86400).toInt()
                val hours = ((totalSeconds % 86400) / 3600).toInt()
                val minutes = ((totalSeconds % 3600) / 60).toInt()
                val seconds = (totalSeconds % 60).toInt()

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (days > 0) {
                        TimeBlock(value = days, unit = "天", modifier = Modifier.weight(1f))
                    }
                    TimeBlock(value = hours, unit = "时", modifier = Modifier.weight(1f))
                    TimeBlock(value = minutes, unit = "分", modifier = Modifier.weight(1f))
                    TimeBlock(value = seconds, unit = "秒", modifier = Modifier.weight(1f))
                }

                Text(
                    text = "截止于 ${formatCountdownDeadline(deadlineMillis)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
private fun TimeBlock(
    value: Int,
    unit: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f),
                shape = RoundedCornerShape(18.dp)
            )
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            AnimatedContent(
                targetState = value,
                transitionSpec = {
                    (slideInVertically { it } + fadeIn()) togetherWith
                        (slideOutVertically { -it } + fadeOut())
                },
                label = "countdown-value"
            ) { targetValue ->
                Text(
                    text = targetValue.toString().padStart(2, '0'),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = unit,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                letterSpacing = 0.6.sp
            )
        }
    }
}

private fun formatCountdownDeadline(deadlineMillis: Long): String {
    return SimpleDateFormat("MM月dd日 HH:mm", Locale.CHINA).format(Date(deadlineMillis))
}
