package com.example.firstapp.ui.screens.stats.blocks

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.firstapp.ui.viewmodel.NutritionUiModel
import java.util.Locale


private val BgColor = Color(0xFFFFF5F9)
private val CardBg = Color(0xFFFFFFFF)
private val TextDark = Color(0xFF4A343F)
private val TextLight = Color(0xFF896175)
private val PrimaryPink = Color(0xFFEF3994)
private val SurfaceVariant = Color(0xFFFCEEF5)

private val ChartApricot = Color(0xFFFFD1B3)
private val ChartSage = Color(0xFFC5D8C1)
private val ChartCoral = Color(0xFFF8B195)
private val ChartYellow = Color(0xFFF9F1C0)
private val ChartLavender = Color(0xFFD1C4E9)


private val ChartSky = Color(0xFF80CAFF)
private val ChartSkyLight = Color(0xFFE6F4FF)


@Composable
fun NutritionBlock(
    data: NutritionUiModel,
    aiInsightText: String? = null,
    modifier: Modifier = Modifier
) {
    if (data.days.isEmpty()) return
    if (!aiInsightText.isNullOrEmpty()) {
        SoftAiInsightCard(text = aiInsightText)
        Spacer(modifier = Modifier.height(16.dp)) 
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(BgColor),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        BalanceChartCard(data)
        WaterChartCard(data)
        EmotionChartCard(data)
        InsightsBentoRow(data)

        Spacer(modifier = Modifier.height(40.dp))
    }
}


@Composable
private fun BalanceChartCard(data: NutritionUiModel) {
    CardTemplate {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Баланс", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextDark)
                Text("ККАЛ: СЪЕДЕНО / СОЖЖЕНО", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextLight, letterSpacing = 1.sp)
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.wrapContentWidth()
            ) {
                LegendItem("СЪЕДЕНО", ChartApricot)
                LegendItem("СОЖЖЕНО", ChartSage)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(color = PrimaryPink.copy(alpha = 0.1f), thickness = 1.dp)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                data.days.forEach { dayData ->
                    val eatenFraction = if (data.maxEatenKcal > 0) (dayData.eatenKcal.toFloat() / data.maxEatenKcal).coerceIn(0f, 1f) else 0f
                    val burnedFraction = if (data.maxBurnedKcal > 0) (dayData.burnedKcal.toFloat() / data.maxBurnedKcal).coerceIn(0f, 1f) else 0f

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        
                        Box(modifier = Modifier.height(60.dp), contentAlignment = Alignment.BottomCenter) {
                            if (eatenFraction > 0.02f) {
                                Box(
                                    modifier = Modifier
                                        .width(10.dp)
                                        .fillMaxHeight(eatenFraction)
                                        .background(
                                            color = ChartApricot,
                                            shape = RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp, bottomStart = 0.dp, bottomEnd = 0.dp)
                                        )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        
                        Box(modifier = Modifier.height(60.dp), contentAlignment = Alignment.TopCenter) {
                            if (burnedFraction > 0.02f) {
                                Box(
                                    modifier = Modifier
                                        .width(10.dp)
                                        .fillMaxHeight(burnedFraction)
                                        .background(
                                            color = ChartSage,
                                            shape = RoundedCornerShape(topStart = 0.dp, topEnd = 0.dp, bottomStart = 5.dp, bottomEnd = 5.dp)
                                        )
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(dayData.dayName, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextLight)
                    }
                }
            }
        }
    }
}


@Composable
private fun WaterChartCard(data: NutritionUiModel) {
    val targetWaterLiters = 2.5f

    CardTemplate {
        Column {
            Text("Вода", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextDark)
            Text("ВЫПИТО ЗА ДЕНЬ (ЦЕЛЬ 2.5L)", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextLight, letterSpacing = 1.sp)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Column(modifier = Modifier.fillMaxWidth().height(160.dp)) {
            Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                
                Column(
                    modifier = Modifier.fillMaxHeight().width(32.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    listOf("2.5L", "1.6L", "0.8L", "0").forEach { text ->
                        Text(
                            text = text,
                            fontSize = 10.sp,
                            color = TextLight,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.offset(y = (-6).dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Box(modifier = Modifier.fillMaxSize()) {
                    
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stepY = size.height / 3
                        for (i in 0..3) {
                            val y = i * stepY
                            drawLine(color = TextLight.copy(alpha = 0.15f), start = Offset(0f, y), end = Offset(size.width, y), strokeWidth = 1.dp.toPx())
                        }
                    }

                    
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        data.days.forEach { dayData ->
                            val fillLevel = (dayData.waterLiters / targetWaterLiters).coerceIn(0f, 1f)

                            Box(
                                modifier = Modifier
                                    .width(26.dp)
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(ChartSkyLight),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .fillMaxHeight(fillLevel)
                                        .background(ChartSky.copy(alpha = if (fillLevel > 0.8f) 1f else 0.8f))
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            
            Row(modifier = Modifier.fillMaxWidth()) {
                Spacer(modifier = Modifier.width(40.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    data.days.forEach { day ->
                        Text(
                            text = day.dayName,
                            fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextLight,
                            modifier = Modifier.width(26.dp), textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}


@Composable
private fun EmotionChartCard(data: NutritionUiModel) {
    val sunsetGradient = Brush.verticalGradient(colors = listOf(ChartApricot, ChartYellow, ChartLavender))

    CardTemplate {
        Column {
            Text("Эмоцио-питание", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextDark)
            Text("СВЯЗЬ НАСТРОЕНИЯ И АППЕТИТА", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextLight, letterSpacing = 1.sp)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Column(modifier = Modifier.fillMaxWidth().height(180.dp)) {
            Row(modifier = Modifier.weight(1f).fillMaxWidth()) {

                
                Column(
                    modifier = Modifier.fillMaxHeight().width(32.dp).padding(top = 26.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    val maxValue = if (data.maxEatenKcal >= 1000) "${data.maxEatenKcal / 1000}k" else data.maxEatenKcal.toString()
                    val midValue = if (data.maxEatenKcal / 2 >= 1000) "${(data.maxEatenKcal / 2) / 1000}k" else (data.maxEatenKcal / 2).toString()

                    listOf(maxValue, midValue, "0").forEach { text ->
                        Text(text = text, fontSize = 10.sp, color = TextLight, fontWeight = FontWeight.Bold, modifier = Modifier.offset(y = (-6).dp))
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Box(modifier = Modifier.fillMaxSize()) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(top = 26.dp)) {
                        val stepY = size.height / 2
                        for (i in 0..2) {
                            val y = i * stepY
                            drawLine(color = TextLight.copy(alpha = 0.15f), start = Offset(0f, y), end = Offset(size.width, y), strokeWidth = 1.dp.toPx())
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        data.days.forEach { dayData ->
                            BoxWithConstraints(modifier = Modifier.width(26.dp).fillMaxHeight(), contentAlignment = Alignment.BottomCenter) {
                                val pillMaxHeight = maxHeight - 26.dp
                                val fraction = if (data.maxEatenKcal > 0) (dayData.eatenKcal.toFloat() / data.maxEatenKcal) else 0f
                                val pillHeight = pillMaxHeight * fraction.coerceIn(0.1f, 1f)

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Bottom,
                                    modifier = Modifier.fillMaxHeight()
                                ) {
                                    Icon(
                                        imageVector = getMoodIcon(dayData.moodId),
                                        contentDescription = null,
                                        tint = PrimaryPink,
                                        modifier = Modifier.size(20.dp)
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Box(
                                        modifier = Modifier.width(26.dp).height(pillHeight).clip(CircleShape).background(SurfaceVariant),
                                        contentAlignment = Alignment.BottomCenter
                                    ) {
                                        
                                        Box(modifier = Modifier.fillMaxSize().background(sunsetGradient))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                Spacer(modifier = Modifier.width(40.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    data.days.forEach { day ->
                        Text(
                            text = day.dayName,
                            fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextLight,
                            modifier = Modifier.width(26.dp), textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun getMoodIcon(moodId: String?): androidx.compose.ui.graphics.vector.ImageVector {
    return when (moodId) {
        "happy", "radiant" -> Icons.Outlined.SentimentVerySatisfied
        "peaceful", "neutral" -> Icons.Outlined.SentimentNeutral
        "sad", "apathetic", "sleepy" -> Icons.Outlined.SentimentDissatisfied
        "anxious", "stressed", "angry" -> Icons.Outlined.MoodBad
        else -> Icons.Outlined.Circle
    }
}


@Composable
private fun InsightsBentoRow(data: NutritionUiModel) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(
            modifier = Modifier
                .weight(1f)
                .shadow(
                    elevation = 20.dp, shape = RoundedCornerShape(24.dp),
                    ambientColor = PrimaryPink.copy(alpha = 0.05f), spotColor = PrimaryPink.copy(alpha = 0.15f)
                )
                .background(Color(0xFFFFF0F5), RoundedCornerShape(24.dp))
                .padding(16.dp)
        ) {
            Icon(Icons.Rounded.Eco, contentDescription = null, tint = TextLight, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text("СРЕДНИЙ КАЛ.", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextDark, letterSpacing = 1.sp)
            Text(
                text = "%,d".format(Locale.getDefault(), data.avgCalories).replace(",", " "),
                fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = TextDark
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .shadow(
                    elevation = 20.dp, shape = RoundedCornerShape(24.dp),
                    ambientColor = PrimaryPink.copy(alpha = 0.05f), spotColor = PrimaryPink.copy(alpha = 0.15f)
                )
                .background(Color(0xFFFFF0F5), RoundedCornerShape(24.dp))
                .padding(16.dp)
        ) {
            Icon(Icons.Rounded.Star, contentDescription = null, tint = PrimaryPink, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text("ПРОГРЕСС", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextDark, letterSpacing = 1.sp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(data.progressPercent, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = TextDark)
                Icon(
                    imageVector = if (data.isProgressPositive) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                    contentDescription = null,
                    tint = if (data.isProgressPositive) ChartSage else ChartCoral,
                    modifier = Modifier.size(20.dp).padding(start = 4.dp)
                )
            }
        }
    }
}


@Composable
private fun CardTemplate(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 24.dp, shape = RoundedCornerShape(32.dp),
                ambientColor = PrimaryPink.copy(alpha = 0.1f), spotColor = PrimaryPink.copy(alpha = 0.25f)
            ),
        shape = RoundedCornerShape(32.dp),
        color = CardBg, shadowElevation = 0.dp, tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            content()
        }
    }
}

@Composable
private fun LegendItem(text: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.wrapContentSize()
    ) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(
            text = text,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark,
            letterSpacing = 0.5.sp,
            maxLines = 1,
            softWrap = false
        )
    }
}