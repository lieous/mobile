package com.example.firstapp.ui.screens.stats.blocks

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.firstapp.ui.screens.stats.StatsColors

@Composable
fun DynamicsBlock(
    stepsText: String,
    sleepText: String,
    waterText: String,
    stepsPoints: List<Float>,
    sleepPoints: List<Float>,
    waterPoints: List<Float>,

    stepsDelta: String,
    isStepsPositive: Boolean,
    sleepDelta: String,
    isSleepPositive: Boolean,
    waterDelta: String,
    isWaterPositive: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        MetricCard(
            icon = Icons.Rounded.DirectionsWalk,
            iconBgColor = StatsColors.PrimaryPink.copy(alpha = 0.1f),
            iconColor = StatsColors.PrimaryPink,
            title = "ШАГИ",
            value = stepsText,
            subtitle = "всего за неделю", 
            delta = stepsDelta,
            isPositive = isStepsPositive,
            chartPoints = stepsPoints,
            chartColor = StatsColors.PrimaryPink
        )

        MetricCard(
            icon = Icons.Rounded.Bedtime,
            iconBgColor = Color(0xFF781C49).copy(alpha = 0.1f),
            iconColor = Color(0xFF781C49),
            title = "СОН",
            value = sleepText,
            subtitle = "среднее за день", 
            delta = sleepDelta,
            isPositive = isSleepPositive,
            chartPoints = sleepPoints,
            chartColor = Color(0xFF781C49)
        )

        MetricCard(
            icon = Icons.Rounded.WaterDrop,
            iconBgColor = StatsColors.PrimaryPink.copy(alpha = 0.1f),
            iconColor = StatsColors.PrimaryPink,
            title = "ВОДА",
            value = waterText,
            subtitle = "всего за неделю", 
            delta = waterDelta,
            isPositive = isWaterPositive,
            chartPoints = waterPoints,
            chartColor = StatsColors.PrimaryPink
        )
    }
}

@Composable
private fun MetricCard(
    icon: ImageVector,
    iconBgColor: Color,
    iconColor: Color,
    title: String,
    value: String,
    subtitle: String, 
    delta: String,
    isPositive: Boolean,
    chartPoints: List<Float>,
    chartColor: Color
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(20.dp),
                spotColor = StatsColors.PrimaryPink.copy(alpha = 0.08f)
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp), 
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(iconBgColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(24.dp))
            }

            Spacer(modifier = Modifier.width(16.dp))

            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = StatsColors.TextMuted,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = value,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = StatsColors.TextDark
                )
                Text(
                    text = subtitle,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = StatsColors.TextMuted.copy(alpha = 0.7f) 
                )
            }

            Box(
                modifier = Modifier
                    .background(if (isPositive) Color(0xFFE8F5E9) else Color(0xFFFFEBEE), RoundedCornerShape(50))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = delta,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isPositive) Color(0xFF388E3C) else Color(0xFFD32F2F)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            SparklineCanvas(
                points = chartPoints,
                color = chartColor,
                modifier = Modifier.size(width = 70.dp, height = 30.dp)
            )
        }
    }
}

@Composable
private fun SparklineCanvas(points: List<Float>, color: Color, modifier: Modifier) {
    if (points.isEmpty()) return

    Canvas(modifier = modifier) {
        val maxPoint = points.maxOrNull() ?: 1f
        val minPoint = points.minOrNull() ?: 0f
        val range = if (maxPoint == minPoint) 1f else maxPoint - minPoint

        val stepX = size.width / (points.size - 1)
        val path = Path()

        points.forEachIndexed { index, value ->
            val normalizedY = if (maxPoint == minPoint) {
                size.height / 2
            } else {
                size.height - ((value - minPoint) / range * (size.height * 0.8f)) - (size.height * 0.1f)
            }

            val x = index * stepX

            if (index == 0) {
                path.moveTo(x, normalizedY)
            } else {
                val prevX = (index - 1) * stepX
                val prevY = if (maxPoint == minPoint) {
                    size.height / 2
                } else {
                    size.height - ((points[index - 1] - minPoint) / range * (size.height * 0.8f)) - (size.height * 0.1f)
                }

                val controlX = (prevX + x) / 2
                path.quadraticBezierTo(controlX, prevY, controlX, (prevY + normalizedY) / 2)
                path.quadraticBezierTo(controlX, normalizedY, x, normalizedY)
            }
        }

        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 3.dp.toPx())
        )
    }
}