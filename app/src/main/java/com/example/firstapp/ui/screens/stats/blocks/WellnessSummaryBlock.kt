package com.example.firstapp.ui.screens.stats.blocks

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.firstapp.ui.screens.stats.AiInsightBadge
import com.example.firstapp.ui.screens.stats.StatsColors
import com.example.firstapp.ui.viewmodel.MoodChartItem


private fun getMoodColor(name: String): Color {
    return when (name.lowercase()) {
        "счастье", "восторг" -> Color(0xFFFFF59D) 
        "спокойствие", "нормально" -> Color(0xFFA5D6A7) 
        "грусть", "апатия" -> Color(0xFF90CAF9) 
        "тревога", "стресс" -> Color(0xFFFFCC80) 
        "злость" -> Color(0xFFEF9A9A) 
        "усталость" -> Color(0xFFCE93D8) 
        else -> Color(0xFFE0E0E0) 
    }
}


private fun getMoodIcon(name: String): ImageVector {
    return when (name.lowercase()) {
        "счастье", "восторг" -> Icons.Rounded.SentimentVerySatisfied
        "спокойствие", "нормально" -> Icons.Rounded.SentimentSatisfied
        "грусть", "апатия" -> Icons.Rounded.SentimentDissatisfied
        "тревога", "стресс", "злость" -> Icons.Rounded.SentimentVeryDissatisfied
        "усталость" -> Icons.Rounded.Bedtime
        else -> Icons.Rounded.SentimentNeutral
    }
}


private fun getSymptomIcon(name: String): ImageVector {
    return when (name.lowercase()) {
        "головная боль", "головокружение" -> Icons.Rounded.FlashOn
        "усталость", "бессонница", "слабость" -> Icons.Rounded.Bedtime
        "учащенное сердцебиение" -> Icons.Rounded.MonitorHeart
        "тошнота", "боль в животе" -> Icons.Rounded.Sick
        "кашель", "насморк" -> Icons.Rounded.Masks
        "боль в спине" -> Icons.Rounded.AccessibilityNew
        else -> Icons.Rounded.Info
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WellnessSummaryBlock(
    moodItems: List<MoodChartItem>,
    aiInsightText: String = "Нейросеть анализирует вашу неделю. Совсем скоро здесь появится вывод!",
    topSymptoms: List<Pair<String, Int>>
) {
    
    val dominantMood = moodItems.firstOrNull()?.moodName ?: ""

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        
        Box(
            modifier = Modifier.size(160.dp),
            contentAlignment = Alignment.Center
        ) {
            MoodDonutChart(moodItems = moodItems)

            
            Icon(
                imageVector = getMoodIcon(dominantMood),
                contentDescription = "Доминирующее настроение: $dominantMood",
                tint = Color(0xFFF6A723), 
                modifier = Modifier.size(64.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        
        if (moodItems.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                moodItems.forEach { item ->
                    LegendItem(
                        color = getMoodColor(item.moodName),
                        text = "${item.moodName.uppercase()} (${(item.percentage * 100).toInt()}%)"
                    )
                }
            }
        } else {
            Text("Нет данных о настроении за прошлую неделю", fontSize = 12.sp, color = Color.Gray)
        }

        Spacer(modifier = Modifier.height(32.dp))

        
        Column(modifier = Modifier.fillMaxWidth()) {
            AiInsightBadge(aiInsightText)

            Spacer(modifier = Modifier.height(16.dp))

            
            if (topSymptoms.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    topSymptoms.forEach { (name, days) ->
                        SymptomBadge(
                            icon = getSymptomIcon(name),
                            iconTint = Color(0xFF4A343F).copy(alpha = 0.7f),
                            text = "$name: $days дн.",
                            bgColor = Color(0xFFFCEEF5) 
                        )
                    }
                }
            } else {
                Text(
                    text = "Нет частых симптомов на этой неделе",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Gray,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun MoodDonutChart(moodItems: List<MoodChartItem>) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val strokeWidth = 16.dp.toPx()
        val radius = (size.minDimension - strokeWidth) / 2
        val center = Offset(size.width / 2, size.height / 2)

        if (moodItems.isEmpty()) {
            
            drawArc(
                color = Color.LightGray.copy(alpha = 0.3f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth),
                size = Size(radius * 2, radius * 2),
                topLeft = Offset(center.x - radius, center.y - radius)
            )
            return@Canvas
        }

        var currentStartAngle = -90f

        moodItems.forEach { item ->
            
            val sweepAngle = item.percentage * 360f
            drawArc(
                color = getMoodColor(item.moodName),
                startAngle = currentStartAngle,
                sweepAngle = sweepAngle,
                useCenter = false,
                style = Stroke(width = strokeWidth),
                size = Size(radius * 2, radius * 2),
                topLeft = Offset(center.x - radius, center.y - radius)
            )
            currentStartAngle += sweepAngle
        }
    }
}

@Composable
private fun LegendItem(color: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(8.dp).background(color, CircleShape))
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = text, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = StatsColors.TextMuted, letterSpacing = 0.5.sp)
    }
}

@Composable
private fun SymptomBadge(icon: ImageVector, iconTint: Color, text: String, bgColor: Color) {
    Box(
        modifier = Modifier
            .background(bgColor, RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = text, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4A343F))
        }
    }
}