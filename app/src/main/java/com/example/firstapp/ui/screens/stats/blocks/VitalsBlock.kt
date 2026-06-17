package com.example.firstapp.ui.screens.stats.blocks

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.firstapp.ui.viewmodel.VitalsUiModel
import java.util.Locale

private object VitalsColors {
    val PrimaryPink = Color(0xFFEF3994)
    val SecondaryPink = Color(0xFFFE88B7)
    val DarkPink = Color(0xFF9D3B67)
    val Background = Color(0xFFFFFFFF)
    val DarkText = Color(0xFF4A343F)
    val LightText = Color(0xFF896175)
    val GreenBar = Color(0x666BDF4D)
    val ShadowColor = Color(0xFFEF3994).copy(alpha = 0.15f)
    val GridLine = Color(0xFF896175).copy(alpha = 0.15f)
}

@Composable
fun VitalsBlock(
    vitalsData: VitalsUiModel,
    aiInsightText: String? = null 
) {
    if (vitalsData.days.isEmpty()) return

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        BloodPressureChart(vitalsData)
        MetabolicTrendsChart(vitalsData)

        
        if (!aiInsightText.isNullOrEmpty()) {
            SoftAiInsightCard(text = aiInsightText)
        }
    }
}




@Composable
fun BloodPressureChart(vitals: VitalsUiModel) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(20.dp, RoundedCornerShape(32.dp), spotColor = VitalsColors.ShadowColor, ambientColor = VitalsColors.ShadowColor)
            .background(VitalsColors.Background, RoundedCornerShape(32.dp))
            .padding(24.dp)
    ) {
        Column {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text("Давление", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = VitalsColors.DarkText)
                    Text("Коридор артериального давления", fontSize = 14.sp, color = VitalsColors.LightText, modifier = Modifier.padding(top = 4.dp), lineHeight = 18.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("${vitals.avgSystolic}/${vitals.avgDiastolic}", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = VitalsColors.PrimaryPink, maxLines = 1)
                    Text("СРЕДНЕЕ (ММ РТ. СТ.)", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = VitalsColors.LightText)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(modifier = Modifier.height(200.dp)) {
                Column(modifier = Modifier.fillMaxHeight().padding(bottom = 60.dp).width(28.dp), verticalArrangement = Arrangement.SpaceBetween) {
                    listOf("160", "140", "120", "100", "80", "60").forEach {
                        Text(text = it, fontSize = 10.sp, color = VitalsColors.LightText, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(modifier = Modifier.fillMaxSize()) {
                    Canvas(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        val width = size.width
                        val height = size.height

                        val stepY = height / 5
                        for (i in 0..5) {
                            val y = i * stepY
                            drawLine(color = VitalsColors.GridLine, start = Offset(0f, y), end = Offset(width, y), strokeWidth = 1.dp.toPx())
                        }

                        val minBp = 60f
                        val maxBp = 160f
                        val rangeBp = maxBp - minBp
                        val stepX = width / (vitals.days.size - 1).coerceAtLeast(1)

                        val topPoints = mutableListOf<Offset>()
                        val bottomPoints = mutableListOf<Offset>()

                        vitals.days.forEachIndexed { index, day ->
                            val x = index * stepX
                            val sys = (day.systolic ?: vitals.avgSystolic).toFloat().coerceIn(minBp, maxBp)
                            val dia = (day.diastolic ?: vitals.avgDiastolic).toFloat().coerceIn(minBp, maxBp)

                            val sysY = height * (1f - (sys - minBp) / rangeBp)
                            val diaY = height * (1f - (dia - minBp) / rangeBp)

                            topPoints.add(Offset(x, sysY))
                            bottomPoints.add(Offset(x, diaY))
                        }

                        if (topPoints.size > 1) {
                            val topPath = Path().apply { smoothCurve(topPoints) }
                            val bottomPath = Path().apply { smoothCurve(bottomPoints) }

                            val corridorPath = Path().apply {
                                addPath(topPath)
                                val reversedBottom = bottomPoints.reversed()
                                lineTo(reversedBottom.first().x, reversedBottom.first().y)
                                for (i in 0..<reversedBottom.size - 1) {
                                    val p1 = reversedBottom[i]
                                    val p2 = reversedBottom[i + 1]
                                    cubicTo((p1.x + p2.x) / 2f, p1.y, (p1.x + p2.x) / 2f, p2.y, p2.x, p2.y)
                                }
                                close()
                            }
                            drawPath(path = corridorPath, brush = Brush.verticalGradient(listOf(VitalsColors.PrimaryPink.copy(alpha = 0.25f), VitalsColors.SecondaryPink.copy(alpha = 0.05f))))
                            drawPath(path = topPath, color = VitalsColors.PrimaryPink, style = Stroke(2.dp.toPx()))
                            drawPath(path = bottomPath, color = VitalsColors.DarkPink, style = Stroke(2.dp.toPx()))
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(50.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        vitals.days.forEach { day ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(36.dp)) {
                                Text(text = day.dayName, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = VitalsColors.LightText)
                            }
                        }
                    }
                }
            }
        }
    }
}




@Composable
fun MetabolicTrendsChart(vitals: VitalsUiModel) {
    val textMeasurer = rememberTextMeasurer()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(20.dp, RoundedCornerShape(32.dp), spotColor = VitalsColors.ShadowColor, ambientColor = VitalsColors.ShadowColor)
            .background(VitalsColors.Background, RoundedCornerShape(32.dp))
            .padding(24.dp)
    ) {
        Column {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Column {
                    Text("Анализ углеводного обмена", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = VitalsColors.DarkText, lineHeight = 24.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(8.dp).background(VitalsColors.PrimaryPink, CircleShape))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("ГЛЮКОЗА (ММОЛЬ/Л)", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = VitalsColors.LightText)
                        Spacer(modifier = Modifier.width(12.dp))
                        Box(modifier = Modifier.size(8.dp).background(VitalsColors.GreenBar.copy(alpha = 1f), CircleShape))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("УГЛЕВОДЫ (Г)", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = VitalsColors.LightText)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(modifier = Modifier.height(180.dp)) {
                Column(modifier = Modifier.fillMaxHeight().padding(bottom = 28.dp).width(24.dp), verticalArrangement = Arrangement.SpaceBetween) {
                    listOf("8", "6", "4", "2").forEach {
                        Text(text = it, fontSize = 9.sp, color = VitalsColors.LightText, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {

                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val stepY = size.height / 3
                            for (i in 0..3) {
                                val y = i * stepY
                                drawLine(color = VitalsColors.GridLine, start = Offset(0f, y), end = Offset(size.width, y), strokeWidth = 1.dp.toPx())
                            }
                        }

                        Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                            vitals.days.forEach { day ->
                                val heightPercent = (day.carbs.toFloat() / vitals.maxCarbs).coerceIn(0f, 1f)

                                Box(modifier = Modifier.width(36.dp).fillMaxHeight(), contentAlignment = Alignment.BottomCenter) {
                                    Box(
                                        modifier = Modifier
                                            .width(20.dp)
                                            .fillMaxHeight(heightPercent)
                                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                            .background(VitalsColors.GreenBar)
                                    )
                                }
                            }
                        }

                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val width = size.width
                            val height = size.height
                            val columnWidthPx = 36.dp.toPx()
                            val sectionWidth = if (vitals.days.size > 1) (width - columnWidthPx) / (vitals.days.size - 1) else 0f

                            val minGlu = 2f
                            val maxGlu = 8f
                            val rangeGlu = maxGlu - minGlu

                            val validGlucose = vitals.days.mapNotNull { it.glucose }.filter { it > 0f }
                            val avgGlu = if (validGlucose.isNotEmpty()) validGlucose.average().toFloat() else 5.0f

                            val points = vitals.days.mapIndexed { index, day ->
                                val gluVal = (day.glucose?.takeIf { it > 0f } ?: avgGlu).coerceIn(1f, 10f)
                                val x = (columnWidthPx / 2) + (index * sectionWidth)
                                val y = height * (1f - (gluVal - minGlu) / rangeGlu)
                                Offset(x, y)
                            }

                            if (points.size > 1) {
                                val linePath = Path().apply { smoothCurve(points) }

                                drawPath(path = linePath, color = VitalsColors.PrimaryPink.copy(alpha = 0.3f), style = Stroke(width = 8.dp.toPx()))
                                drawPath(path = linePath, color = VitalsColors.PrimaryPink, style = Stroke(width = 3.dp.toPx()))

                                vitals.days.forEachIndexed { index, day ->
                                    if (day.glucose != null && day.glucose > 0f) {
                                        val point = points[index]
                                        drawCircle(color = Color.White, radius = 6.dp.toPx(), center = point)
                                        drawCircle(color = VitalsColors.PrimaryPink, radius = 4.dp.toPx(), center = point)

                                        val textStr = if (day.glucose % 1f == 0f) {
                                            day.glucose.toInt().toString()
                                        } else {
                                            String.format(Locale.US, "%.1f", day.glucose)
                                        }

                                        val textLayout = textMeasurer.measure(
                                            text = textStr,
                                            style = TextStyle(color = VitalsColors.PrimaryPink, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        )
                                        drawText(
                                            textLayoutResult = textLayout,
                                            topLeft = Offset(point.x - textLayout.size.width / 2, point.y - textLayout.size.height - 8.dp.toPx())
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        vitals.days.forEach { day ->
                            Text(text = day.dayName, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = VitalsColors.LightText, modifier = Modifier.width(36.dp), textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }
    }
}

fun Path.smoothCurve(points: List<Offset>) {
    if (points.isEmpty()) return
    moveTo(points.first().x, points.first().y)
    for (i in 0..<points.size - 1) {
        val p1 = points[i]
        val p2 = points[i + 1]
        cubicTo((p1.x + p2.x) / 2f, p1.y, (p1.x + p2.x) / 2f, p2.y, p2.x, p2.y)
    }
}