package com.example.homeworkapp.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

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

    if (remaining <= 0) {
        Card(
            modifier = modifier,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.errorContainer
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = "已过期",
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
                fontWeight = FontWeight.Bold
            )
        }
        return
    }

    val totalSeconds = remaining / 1000
    val days = (totalSeconds / (60 * 60 * 24)).toInt()
    val hours = ((totalSeconds % (60 * 60 * 24)) / (60 * 60)).toInt()
    val minutes = ((totalSeconds % (60 * 60)) / 60).toInt()
    val seconds = (totalSeconds % 60).toInt()

    // Dynamic urgency colors
    val urgencyColor = when {
        totalSeconds < 3600 -> Color(0xFFE53935)       // < 1h: Red
        totalSeconds < 86400 -> Color(0xFFFF9800)      // < 1d: Orange
        totalSeconds < 259200 -> Color(0xFFFFB74D)     // < 3d: Light orange
        else -> MaterialTheme.colorScheme.primary       // Normal: Blue
    }

    // Pulse animation for urgent (< 1 hour)
    val infiniteTransition = rememberInfiniteTransition()
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "距离截止",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = urgencyColor.copy(alpha = 0.1f)
            ),
            modifier = if (totalSeconds < 3600) Modifier.alpha(pulseAlpha) else Modifier
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (days > 0) {
                    AnimatedTimeBlock(value = days, unit = "天", color = urgencyColor)
                    AnimatedSeparator(color = urgencyColor)
                }
                if (days > 0 || hours > 0) {
                    AnimatedTimeBlock(value = hours, unit = "时", color = urgencyColor)
                    AnimatedSeparator(color = urgencyColor)
                }
                AnimatedTimeBlock(value = minutes, unit = "分", color = urgencyColor)
                AnimatedSeparator(color = urgencyColor)
                AnimatedTimeBlock(value = seconds, unit = "秒", color = urgencyColor)
            }
        }
    }
}

@Composable
private fun AnimatedTimeBlock(value: Int, unit: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        AnimatedContent(
            targetState = value,
            transitionSpec = {
                (slideInVertically { it } + fadeIn()) togetherWith
                        (slideOutVertically { -it } + fadeOut())
            },
            label = "time"
        ) { targetValue ->
            Text(
                text = targetValue.toString().padStart(2, '0'),
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = color,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(color.copy(alpha = 0.08f))
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = unit,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun AnimatedSeparator(color: Color) {
    Box(
        modifier = Modifier
            .width(8.dp)
            .height(30.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(4.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.5f))
        )
        Spacer(modifier = Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .size(4.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.5f))
        )
    }
}
