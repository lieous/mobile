package com.example.firstapp.ui.screens.stats.blocks

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.firstapp.ui.viewmodel.HabitProgressUiModel
import com.example.firstapp.ui.viewmodel.StickerDayUiModel
import com.example.firstapp.ui.viewmodel.StickerType
import com.example.firstapp.ui.viewmodel.WeeklyStatsUiState
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.example.firstapp.R

private object DisciplineColors {
    val Primary = Color(0xFFEF3994)
    val PrimaryContainer = Color(0xFFFFD1E8)
    val SecondaryContainer = Color(0xFFFE88B7)
    val Background = Color(0xFFFFF5F9)
    val Surface = Color(0xFFFFFFFF)
    val TextDark = Color(0xFF4A343F)
    val TextMuted = Color(0xFF896175)
    val SurfaceContainerHigh = Color(0xFFFFD1E8)
    val ShadowColor = Color(0xFFEF3994).copy(alpha = 0.15f)
}

@Composable
fun DisciplineBlock(
    uiState: WeeklyStatsUiState,
    aiInsightText: String? = null,

    modifier: Modifier = Modifier
) {
    if (!aiInsightText.isNullOrEmpty()) {
        SoftAiInsightCard(text = aiInsightText)
        Spacer(modifier = Modifier.height(16.dp)) 
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(DisciplineColors.Background)
            .padding(horizontal = 16.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        HeaderSection(progressPercent = uiState.albumProgressPercent)
        StickerSheetCard(stickerDays = uiState.stickerDays)
        HabitCollectionCard(topHabits = uiState.topHabits)
        GoalProgressCard(
            completed = uiState.totalGoalsCompleted,
            total = uiState.totalGoalsExpected
        )
    }
}




@Composable
private fun HeaderSection(progressPercent: Int) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Дисциплина за неделю",
            color = DisciplineColors.TextDark,
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(RoundedCornerShape(100.dp))
                    .background(DisciplineColors.SurfaceContainerHigh.copy(alpha = 0.5f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressPercent / 100f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(100.dp))
                        .background(DisciplineColors.Primary)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "АЛЬБОМ: $progressPercent%",
                color = DisciplineColors.Primary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}




@Composable
private fun StickerSheetCard(stickerDays: List<StickerDayUiModel>) {
    DisciplineCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CardTitle(icon = Icons.Filled.AutoAwesome, title = "Стикеры")
            Box(
                modifier = Modifier
                    .border(1.dp, DisciplineColors.Primary.copy(alpha = 0.3f), RoundedCornerShape(100.dp))
                    .background(DisciplineColors.PrimaryContainer.copy(alpha = 0.5f), RoundedCornerShape(100.dp))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "ТЕКУЩАЯ НЕДЕЛЯ",
                    color = DisciplineColors.Primary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (stickerDays.size == 7) {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    for (i in 0..3) {
                        StickerItem(
                            day = stickerDays[i].dayName,
                            type = stickerDays[i].type,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth(0.75f)
                ) {
                    for (i in 4..6) {
                        StickerItem(
                            day = if (stickerDays[i].type == StickerType.TODAY) "Сегодня" else stickerDays[i].dayName,
                            type = stickerDays[i].type,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        } else {
            Text(
                text = "Загрузка данных...",
                color = DisciplineColors.TextMuted,
                fontSize = 12.sp,
                modifier = Modifier.padding(vertical = 16.dp)
            )
        }
    }
}




@Composable
private fun HabitCollectionCard(topHabits: List<HabitProgressUiModel>) {
    DisciplineCard {
        CardTitle(icon = Icons.Filled.AutoAwesome, title = "Мои привычки")
        Spacer(modifier = Modifier.height(16.dp))

        if (topHabits.isEmpty()) {
            Text(
                text = "На этой неделе вы еще не выполняли привычки.",
                color = DisciplineColors.TextMuted,
                fontSize = 12.sp
            )
        } else {
            topHabits.forEachIndexed { index, habit ->
                val progress = if (habit.totalCount > 0) habit.completedCount.toFloat() / habit.totalCount else 0f
                
                val barColor = if (index % 2 == 0) DisciplineColors.Primary else DisciplineColors.SecondaryContainer

                ProgressBarRow(
                    title = habit.name.uppercase(),
                    value = "${habit.completedCount}/${habit.totalCount} ВЫПОЛНЕНО", 
                    progress = progress,
                    color = barColor
                )
                if (index < topHabits.lastIndex) {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}




@Composable
private fun GoalProgressCard(completed: Int, total: Int) {
    val progress = if (total > 0) completed.toFloat() / total else 0f

    DisciplineCard {
        CardTitle(icon = Icons.Outlined.EmojiEvents, title = "Прогресс целей")
        Spacer(modifier = Modifier.height(16.dp))
        ProgressBarRow(
            title = "ОБЩИЙ ПРОГРЕСС",
            value = "$completed/$total ВЫПОЛНЕНО",
            progress = progress,
            color = DisciplineColors.Primary
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Вы отлично справляетесь на этой неделе, так держать!",
            color = DisciplineColors.TextMuted.copy(alpha = 0.7f),
            fontSize = 11.sp,
            fontStyle = FontStyle.Italic
        )
    }
}





@Composable
private fun DisciplineCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 20.dp,
                shape = RoundedCornerShape(32.dp),
                spotColor = DisciplineColors.ShadowColor,
                ambientColor = DisciplineColors.ShadowColor
            )
            .background(DisciplineColors.Surface, RoundedCornerShape(32.dp))
            .border(1.dp, DisciplineColors.Primary.copy(alpha = 0.05f), RoundedCornerShape(32.dp))
            .padding(24.dp),
        content = content
    )
}

@Composable
private fun CardTitle(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = DisciplineColors.Primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            color = DisciplineColors.TextDark,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun ProgressBarRow(title: String, value: String, progress: Float, color: Color) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = title, color = DisciplineColors.TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text(text = value, color = DisciplineColors.Primary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(100.dp))
                .background(DisciplineColors.PrimaryContainer.copy(alpha = 0.4f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(100.dp))
                    .background(color)
            )
        }
    }
}

@Composable
private fun StickerItem(day: String, type: StickerType, modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier.size(56.dp),
            contentAlignment = Alignment.Center
        ) {
            when (type) {
                StickerType.COMPLETED -> {
                    
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .shadow(16.dp, CircleShape, spotColor = DisciplineColors.Primary, ambientColor = DisciplineColors.Primary)
                            .background(DisciplineColors.Surface, CircleShape)
                            .border(1.dp, DisciplineColors.Primary.copy(alpha = 0.1f), CircleShape)
                    )

                    
                    
                    Image(
                        painter = painterResource(id = R.drawable.sticker), 
                        contentDescription = "Стикер за день",
                        modifier = Modifier
                            .size(120.dp) 
                            .clip(CircleShape) 
                    )
                }
                StickerType.EMPTY -> {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = DisciplineColors.Primary.copy(alpha = 0.2f),
                            style = Stroke(width = 2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f))
                        )
                    }
                    Text(
                        text = if (day == "Сегодня") "" else day,
                        color = DisciplineColors.Primary.copy(alpha = 0.3f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                StickerType.TODAY -> {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = DisciplineColors.Primary,
                            style = Stroke(width = 2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f))
                        )
                    }
                    
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        tint = DisciplineColors.Primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = day,
            color = if (type == StickerType.TODAY) DisciplineColors.Primary else DisciplineColors.TextMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFF5F9)
@Composable
fun DisciplineBlockPreview() {
    MaterialTheme {
        DisciplineBlock(uiState = WeeklyStatsUiState())
    }
}