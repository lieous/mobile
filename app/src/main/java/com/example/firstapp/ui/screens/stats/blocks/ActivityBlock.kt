package com.example.firstapp.ui.screens.stats.blocks

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Nightlight
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.ceil


object ActivityColors {
    val PrimaryPink = Color(0xFFEF3994)
    val Background = Color(0xFFFFFFFF)
    val LightText = Color(0xFF896175)
    val GridLine = Color(0xFF896175).copy(alpha = 0.1f)
    val ShadowColor = Color(0xFFEF3994).copy(alpha = 0.10f)

    
    val Lavender = Color(0xFFBBF7D0) 
    val Blue = Color(0xFFFEF08A)     
    val Coral = Color(0xFFFFCCD1)    
    val NoData = Color(0xFFE5E7EB)   
}

data class ActivityDayData(
    val day: String,
    val steps: Int,
    val sleepMinutes: Int,
    val sleepColor: Color,
    val isHighlight: Boolean = false
)

@Composable
fun ActivityBlock(
    chartData: List<ActivityDayData>,
    aiInsightText: String? = null,
    modifier: Modifier = Modifier
) {
    
    val safeChartData = chartData.takeLast(7)

    val maxStepsInWeek = safeChartData.maxOfOrNull { it.steps }?.takeIf { it > 0 } ?: 3000

    val yAxisMax = (ceil(maxStepsInWeek / 3000.0) * 3000).toInt()
    val yStep = yAxisMax / 3

    val yLabels = remember(yAxisMax) {
        listOf(
            "${yAxisMax / 1000}k",
            "${yStep * 2 / 1000}k",
            "${yStep / 1000}k",
            "0"
        )
    }
    if (!aiInsightText.isNullOrEmpty()) {
        SoftAiInsightCard(text = aiInsightText)
        Spacer(modifier = Modifier.height(16.dp)) 
    }
    
    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(12.dp, RoundedCornerShape(24.dp), spotColor = Color(0xFFEF3994).copy(alpha = 0.1f)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            HeaderSection()
            Spacer(modifier = Modifier.height(24.dp))

            if (safeChartData.isNotEmpty()) {
                ChartSection(safeChartData, yAxisMax, yLabels)
            } else {
                Text(
                    text = "Нет данных за эту неделю",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    textAlign = TextAlign.Center,
                    color = ActivityColors.LightText
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            FooterLegendSection()
        }
    }
}

@Composable
private fun HeaderSection() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Rounded.DirectionsRun,
            contentDescription = null,
            tint = Color(0xFFEF3994),
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "ШАГИ И КАЧЕСТВО СНА",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF4A343F)
        )
    }
}

@Composable
private fun ChartSection(chartData: List<ActivityDayData>, yAxisMax: Int, yLabels: List<String>) {
    Row(modifier = Modifier.height(200.dp)) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(bottom = 24.dp)
                .width(28.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            yLabels.forEach { text ->
                Text(
                    text = text,
                    fontSize = 9.sp,
                    color = Color(0xFF4A343F).copy(alpha = 0.4f),
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Column(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stepY = size.height / 3
                    for (i in 0..3) {
                        val y = i * stepY
                        drawLine(
                            color = ActivityColors.GridLine,
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    chartData.forEach { data ->
                        val fraction = (data.steps.toFloat() / yAxisMax).coerceIn(0f, 1f)
                        DailyColumn(data = data, fraction = fraction)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                chartData.forEach { data ->
                    Text(
                        text = data.day,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (data.isHighlight) ActivityColors.PrimaryPink else Color(0xFF4A343F).copy(alpha = 0.4f),
                        modifier = Modifier.width(36.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyColumn(data: ActivityDayData, fraction: Float) {
    val sleepHours = data.sleepMinutes / 60f
    val sleepSegments = when {
        sleepHours >= 8.0f -> 4
        sleepHours >= 6.0f -> 3
        sleepHours >= 4.0f -> 2
        sleepHours > 0f -> 1
        else -> 0
    }

    BoxWithConstraints(
        modifier = Modifier
            .width(36.dp)
            .fillMaxHeight(),
        contentAlignment = Alignment.BottomCenter
    ) {
        val pillHeight = (maxHeight * fraction).coerceAtLeast(if (fraction > 0) 24.dp else 0.dp)

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Bottom
        ) {
            Icon(
                imageVector = Icons.Outlined.Nightlight,
                contentDescription = null,
                tint = data.sleepColor,
                modifier = Modifier
                    .size(12.dp)
                    .offset(y = 2.dp)
            )

            Box(
                modifier = Modifier
                    .width(30.dp)
                    .height(pillHeight)
                    .clip(RoundedCornerShape(100.dp))
                    .background(data.sleepColor.copy(alpha = 0.15f))
                    .border(
                        width = 1.dp,
                        color = data.sleepColor.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(100.dp)
                    )
                    .padding(3.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                if (sleepSegments > 0) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.Bottom),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        repeat(sleepSegments) {
                            Box(
                                modifier = Modifier
                                    .weight(1f, fill = false)
                                    .aspectRatio(1f)
                                    .clip(CircleShape)
                                    .background(data.sleepColor)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FooterLegendSection() {
    Column(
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
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            LegendItem(ActivityColors.Lavender, "ОТЛИЧНЫЙ СОН")
            LegendItem(ActivityColors.Blue, "НОРМАЛЬНЫЙ")
        }
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            LegendItem(ActivityColors.Coral, "БЕСПОКОЙНЫЙ")
            LegendItem(ActivityColors.NoData, "НЕТ ДАННЫХ")
        }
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