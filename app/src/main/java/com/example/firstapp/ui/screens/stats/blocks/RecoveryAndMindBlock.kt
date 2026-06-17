package com.example.firstapp.ui.screens.stats.blocks

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.firstapp.R
import com.example.firstapp.ui.screens.stats.StatsColors
import com.example.firstapp.ui.viewmodel.DailySleepStat
import com.example.firstapp.ui.viewmodel.DaySymptomUiModel
import com.example.firstapp.ui.viewmodel.MindMapWord


private fun getPastelColor(): Color {
    val colors = listOf(
        Color(0xFFFFCCD1), Color(0xFFFEF08A), Color(0xFFBBF7D0),
        Color(0xFFE0F2F1), Color(0xFFE3F2FD), Color(0xFFF3E5F5), Color(0xFFFFE1F0)
    )
    return colors.random()
}


private fun getMoodIcon(mood: String?): ImageVector {
    return when (mood) {
        "happy", "radiant" -> Icons.Rounded.SentimentVerySatisfied
        "peaceful", "neutral" -> Icons.Rounded.SentimentSatisfied
        "sad", "anxious", "stressed" -> Icons.Rounded.SentimentDissatisfied
        "sleepy", "apathetic" -> Icons.Rounded.Bedtime
        else -> Icons.Rounded.Mood
    }
}


private fun getSymptomVisuals(id: Long): Triple<ImageVector, Color, Color> = when (id) {
    1L -> Triple(Icons.Rounded.SentimentVeryDissatisfied, Color(0xFFEF3994), Color(0xFFFFE1F0))
    2L -> Triple(Icons.Rounded.BatteryAlert, Color(0xFFFFA726), Color(0xFFFFF3E0))
    3L -> Triple(Icons.Rounded.Sick, Color(0xFF66BB6A), Color(0xFFE8F5E9))
    4L -> Triple(Icons.Rounded.MonitorWeight, Color(0xFFAB47BC), Color(0xFFF3E5F5))
    5L -> Triple(Icons.Rounded.FavoriteBorder, Color(0xFFEF5350), Color(0xFFFFEBEE))
    6L -> Triple(Icons.Rounded.Accessibility, Color(0xFF8D6E63), Color(0xFFEFEBE9))
    7L -> Triple(Icons.Rounded.Tornado, Color(0xFF29B6F6), Color(0xFFE1F5FE))
    8L -> Triple(Icons.Rounded.Masks, Color(0xFF26A69A), Color(0xFFE0F2F1))
    9L -> Triple(Icons.Rounded.WaterDrop, Color(0xFF42A5F5), Color(0xFFE3F2FD))
    10L -> Triple(Icons.Rounded.Bedtime, Color(0xFF5C6BC0), Color(0xFFE8EAF6))
    else -> Triple(Icons.Rounded.Healing, Color(0xFF9E9E9E), Color(0xFFF5F5F5))
}

data class SymptomSticker(
    val icon: ImageVector,
    val iconColor: Color,
    val bgColor: Color
)

data class DaySymptomJourney(
    val day: String,
    val stickers: List<SymptomSticker>,
    val rowGradient: List<Color>,
    val isHighlighted: Boolean = false
)

data class DailySleepData(
    val day: String,
    val heightDp: Dp,
    val icon: ImageVector,
    val iconTint: Color,
    val barColor: Color,
    val isPrimary: Boolean = false
)

@Composable
fun RecoveryAndMindBlock(
    sleepStats: List<DailySleepStat>,
    symptomJourney: List<DaySymptomUiModel>,
    aiInsightText: String? = null,

    mindMapWords: List<MindMapWord>
) {
    
    val mappedSleepData = sleepStats.map { stat ->
        val calculatedHeight = ((stat.sleepMinutes / 480f) * 100f).coerceIn(10f, 100f).dp
        val qualityColor = when (stat.sleepQuality) {
            "HIGH QUALITY" -> Color(0xFFBBF7D0)
            "LOW QUALITY" -> Color(0xFFFFCCD1)
            else -> Color(0xFFFEF08A)
        }
        DailySleepData(
            day = stat.dayName,
            heightDp = calculatedHeight,
            icon = getMoodIcon(stat.moodEmotion),
            iconTint = Color(0xFF4A343F).copy(alpha = 0.7f),
            barColor = qualityColor,
            isPrimary = stat.dayName == "SUN" || stat.dayName == "ВС"
        )
    }

    
    val mappedJourneyData = symptomJourney.mapIndexed { index, uiModel ->
        val rowGradient = when(index % 7) {
            0 -> listOf(Color(0xFFFFF0F5), Color.White) 
            1 -> listOf(Color(0xFFFFF5E6), Color.White) 
            2 -> listOf(Color(0xFFFFEBF5), Color(0xFFF3E5F5)) 
            3 -> listOf(Color(0xFFFFFDE7), Color.White) 
            4 -> listOf(Color(0xFFE8EAF6), Color.White) 
            5 -> listOf(Color(0xFFE0F2F1), Color.White) 
            else -> listOf(Color.White, Color.White) 
        }

        val stickers = uiModel.symptoms.map { symptom ->
            val (icon, color, bgColor) = getSymptomVisuals(symptom.id)
            SymptomSticker(icon, color, bgColor)
        }

        DaySymptomJourney(
            day = uiModel.dayName,
            stickers = stickers,
            rowGradient = rowGradient,
            isHighlighted = uiModel.isToday
        )
    }
    if (!aiInsightText.isNullOrEmpty()) {
        SoftAiInsightCard(text = aiInsightText)
        Spacer(modifier = Modifier.height(16.dp)) 
    }
    Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
        SleepAndSymptomsCard(mappedSleepData)
        SymptomStickerJourneyCard(mappedJourneyData)

        
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "ОБЛАКО РАЗУМА",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF4A343F),
                modifier = Modifier.padding(horizontal = 8.dp) 
            )
            MindMapNebula(mindMapWords)
        }
    }
}



@Composable
private fun SleepAndSymptomsCard(sleepData: List<DailySleepData>) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(12.dp, RoundedCornerShape(24.dp), spotColor = Color(0xFFEF3994).copy(alpha = 0.1f)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Rounded.Bedtime,
                    contentDescription = null,
                    tint = Color(0xFFEF3994),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "СОН И НАСТРОЕНИЕ",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4A343F)
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            SleepAndSymptomsChart(data = sleepData)
            Spacer(modifier = Modifier.height(24.dp))
            ChartLegendRow()
        }
    }
}

@Composable
private fun SleepAndSymptomsChart(data: List<DailySleepData>) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(top = 50.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ЦЕЛЬ 7 Ч",
                color = Color(0xFFEF3994),
                fontSize = 8.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.width(6.dp))
            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .height(1.dp)
            ) {
                drawLine(
                    color = Color(0xFFEF3994).copy(alpha = 0.3f),
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            data.forEach { dayData ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(36.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .shadow(4.dp, CircleShape, spotColor = Color(0xFFEF3994).copy(alpha = 0.1f))
                            .background(getPastelColor(), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = dayData.icon,
                            contentDescription = null,
                            tint = dayData.iconTint,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))

                    val barModifier = if (dayData.isPrimary) {
                        Modifier
                            .width(36.dp)
                            .height(dayData.heightDp)
                            .shadow(
                                elevation = 10.dp,
                                shape = RoundedCornerShape(topStart = 50.dp, topEnd = 50.dp),
                                spotColor = Color(0xFFEF3994).copy(alpha = 0.5f)
                            )
                            .clip(RoundedCornerShape(topStart = 50.dp, topEnd = 50.dp))
                            .background(dayData.barColor)
                    } else {
                        Modifier
                            .width(36.dp)
                            .height(dayData.heightDp)
                            .clip(RoundedCornerShape(topStart = 50.dp, topEnd = 50.dp))
                            .background(dayData.barColor)
                    }

                    Box(modifier = barModifier)

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = dayData.day,
                        fontSize = 8.sp,
                        color = Color(0xFF4A343F).copy(alpha = 0.4f),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun ChartLegendRow() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                drawLine(
                    color = Color(0xFFFCEEF5),
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = 1.dp.toPx()
                )
            }
            .padding(top = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        LegendItem(Color(0xFFBBF7D0), "ОТЛИЧНО")
        Spacer(Modifier.width(16.dp))
        LegendItem(Color(0xFFFEF08A), "НОРМАЛЬНО")
        Spacer(Modifier.width(16.dp))
        LegendItem(Color(0xFFFFCCD1), "ПЛОХО")
    }
}

@Composable
private fun LegendItem(color: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .background(color, CircleShape)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = text,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF4A343F).copy(alpha = 0.6f)
        )
    }
}



@Composable
fun SymptomStickerJourneyCard(journeyData: List<DaySymptomJourney>) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(12.dp, RoundedCornerShape(24.dp), spotColor = Color(0xFFEF3994).copy(alpha = 0.1f)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ИСТОРИЯ СИМПТОМОВ",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4A343F)
                )
            }
            Spacer(modifier = Modifier.height(20.dp))

            journeyData.forEach { dayData ->
                SymptomStickerRow(dayData)
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun SymptomStickerRow(data: DaySymptomJourney) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = data.day,
            modifier = Modifier.width(36.dp),
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (data.isHighlighted) Color(0xFF4A343F) else Color(0xFF4A343F).copy(alpha = 0.3f)
        )
        Spacer(modifier = Modifier.width(8.dp))

        if (data.stickers.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp, topEnd = 24.dp, bottomEnd = 24.dp))
                    .background(Brush.horizontalGradient(data.rowGradient))
                    .border(
                        1.dp,
                        data.rowGradient[0].copy(alpha = 0.3f),
                        RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp, topEnd = 24.dp, bottomEnd = 24.dp)
                    )
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                data.stickers.forEach { sticker ->
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .shadow(4.dp, CircleShape)
                            .background(sticker.bgColor, CircleShape)
                            .border(3.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = sticker.icon,
                            contentDescription = null,
                            tint = sticker.iconColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .border(1.dp, Color(0xFF4A343F).copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.Add,
                    contentDescription = null,
                    tint = Color(0xFF4A343F).copy(alpha = 0.2f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}



@Composable
fun MindMapNebula(words: List<MindMapWord>) {
    val infiniteTransition = rememberInfiniteTransition()
    val float1 by infiniteTransition.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(animation = tween(3000), repeatMode = RepeatMode.Reverse)
    )
    val float2 by infiniteTransition.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(animation = tween(2800, 500), repeatMode = RepeatMode.Reverse)
    )
    val float3 by infiniteTransition.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(animation = tween(3200, 1000), repeatMode = RepeatMode.Reverse)
    )
    val float4 by infiniteTransition.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(animation = tween(2900, 1500), repeatMode = RepeatMode.Reverse)
    )

    val pos1 = Offset(-110f, -120f)
    val pos2 = Offset(110f, -90f)
    val pos3 = Offset(-90f, 100f)
    val pos4 = Offset(100f, 80f)

    
    val w1 = words.getOrNull(0) ?: MindMapWord("РАБОТА", 42)
    val w2 = words.getOrNull(1) ?: MindMapWord("СПОРТ", 5)
    val w3 = words.getOrNull(2) ?: MindMapWord("КОФЕ", 3)
    val w4 = words.getOrNull(3) ?: MindMapWord("НАСТРОЕНИЕ", 92)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(350.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2, size.height / 2)
            fun drawNebulaLine(targetOffsetDp: Offset, floatDelta: Float) {
                val targetPx = Offset(
                    center.x + targetOffsetDp.x.dp.toPx(),
                    center.y + targetOffsetDp.y.dp.toPx() + floatDelta.dp.toPx()
                )
                val path = Path().apply {
                    moveTo(center.x, center.y)
                    cubicTo(
                        center.x + (targetPx.x - center.x) * 0.5f, center.y,
                        center.x + (targetPx.x - center.x) * 0.5f, targetPx.y,
                        targetPx.x, targetPx.y
                    )
                }
                drawPath(
                    path = path,
                    color = StatsColors.PrimaryPink.copy(alpha = 0.3f),
                    style = Stroke(
                        width = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f)
                    )
                )
            }
            drawNebulaLine(pos1, float1)
            drawNebulaLine(pos2, float2)
            drawNebulaLine(pos3, float3)
            drawNebulaLine(pos4, float4)
        }

        
        Image(
            painter = painterResource(id = R.drawable.user_avatar),
            contentDescription = "Аватар",
            modifier = Modifier.size(120.dp), 
            contentScale = ContentScale.Fit 
        )

        NebulaNodeCard(w1.word.uppercase(), "Частота: ${w1.weight}", pos1.x.dp, pos1.y.dp, float1)
        NebulaNodeCard(w2.word.uppercase(), "Частота: ${w2.weight}", pos2.x.dp, pos2.y.dp, float2)
        NebulaNodeCard(w3.word.uppercase(), "Частота: ${w3.weight}", pos3.x.dp, pos3.y.dp, float3)
        NebulaNodeCard(w4.word.uppercase(), "Частота: ${w4.weight}", pos4.x.dp, pos4.y.dp, float4)
    }
}

@Composable
private fun NebulaNodeCard(title: String, subtitle: String, offsetX: Dp, offsetY: Dp, floatY: Float) {
    Card(
        modifier = Modifier
            .offset(x = offsetX, y = offsetY + floatY.dp)
            .shadow(10.dp, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = StatsColors.PrimaryPink)
            Text(subtitle, fontSize = 10.sp, color = StatsColors.TextMuted)
        }
    }
}