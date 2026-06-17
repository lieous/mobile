package com.example.firstapp.ui.screens.diary

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.androidx.compose.koinViewModel
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import com.example.firstapp.ui.viewmodel.DiaryViewModel
import com.example.firstapp.domain.model.DayMetrics
import com.example.firstapp.utils.DateUtils

private val CalPrimary = Color(0xFFEF3994)
private val CalBgLight = Color(0xFFFDF7F9)
private val CalTextDark = Color(0xFF2D1B24)

private fun Modifier.diaryShadow(
    color: Color = CalPrimary,
    alpha: Float = 0.2f,
    borderRadius: Dp = 32.dp,
    elevation: Dp = 15.dp
) = this.shadow(
    elevation = elevation,
    shape = RoundedCornerShape(borderRadius),
    spotColor = color.copy(alpha = alpha),
    ambientColor = color.copy(alpha = alpha / 2)
)

@Composable
fun DiaryCalendarScreen(
    viewModel: DiaryViewModel = koinViewModel(),
    onNewEntryClick: (String) -> Unit
) {
    var currentMonth by remember { mutableStateOf(YearMonth.now()) }

    LaunchedEffect(currentMonth) {
        viewModel.loadMonth(currentMonth.toString())
    }

    val monthMetrics by viewModel.monthMetrics.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CalBgLight)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 120.dp)
        ) {
            CalendarHeader()

            MonthSelector(
                currentMonth = currentMonth,
                onPrevClick = { currentMonth = currentMonth.minusMonths(1) },
                onNextClick = { currentMonth = currentMonth.plusMonths(1) }
            )

            CalendarGridSection(
                currentMonth = currentMonth,
                metrics = monthMetrics,
                onDayClick = { date -> onNewEntryClick(date) }
            )

            // Вызов MoodsSummarySection и лишние Spacer удалены отсюда
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .background(Brush.verticalGradient(colors = listOf(Color.Transparent, CalBgLight, CalBgLight), startY = 0f, endY = 100f))
        ) {
            NewEntryButton(onClick = { onNewEntryClick(LocalDate.now().toString()) })
        }
    }
}

@Composable
private fun CalendarHeader() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 32.dp, bottom = 16.dp, start = 24.dp, end = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(44.dp).background(CalPrimary.copy(alpha = 0.1f), CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = CalPrimary, modifier = Modifier.size(24.dp))
        }
        Text("Календарь дневника", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = CalTextDark)
        Box(modifier = Modifier.size(44.dp).background(CalPrimary.copy(alpha = 0.05f), CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.Favorite, contentDescription = null, tint = CalPrimary, modifier = Modifier.size(24.dp))
        }
    }
}

@Composable
private fun MonthSelector(
    currentMonth: YearMonth,
    onPrevClick: () -> Unit,
    onNextClick: () -> Unit
) {
    val formatter = DateTimeFormatter.ofPattern("MMMM yyyy", java.util.Locale("ru"))
    Box(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp)
            .background(Color.White, RoundedCornerShape(50)).border(1.dp, CalPrimary.copy(alpha = 0.1f), RoundedCornerShape(50)).padding(vertical = 4.dp, horizontal = 8.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onPrevClick, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Rounded.ChevronLeft, contentDescription = "Назад", tint = CalPrimary)
            }
            Text(currentMonth.format(formatter), fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = CalTextDark)
            IconButton(onClick = onNextClick, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Rounded.ChevronRight, contentDescription = "Вперед", tint = CalPrimary)
            }
        }
    }
}

@Composable
private fun CalendarGridSection(
    currentMonth: YearMonth,
    metrics: List<DayMetrics>,
    onDayClick: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(24.dp).diaryShadow(),
        shape = RoundedCornerShape(32.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                listOf("ВС", "ПН", "ВТ", "СР", "ЧТ", "ПТ", "СБ").forEach { day ->
                    Text(text = day, modifier = Modifier.width(36.dp), textAlign = TextAlign.Center, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = CalPrimary.copy(alpha = 0.6f))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            val days = DateUtils.getMonthDays(currentMonth)
            val weeks = days.chunked(7)
            val todayStr = LocalDate.now().toString()

            weeks.forEach { week ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    week.forEach { dayModel ->
                        val dayMetric = metrics.find { it.date == dayModel.fullDate }

                        DayCell(
                            number = dayModel.dayNumber,
                            emoji = dayMetric?.moodEmotion,
                            isSelected = dayModel.fullDate == todayStr,
                            isEmpty = dayModel.dayNumber.isEmpty(),
                            onClick = { if (!dayModel.dayNumber.isEmpty()) onDayClick(dayModel.fullDate) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(number: String, emoji: String?, isSelected: Boolean, isEmpty: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier.size(36.dp, 48.dp).clip(RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.TopCenter
    ) {
        if (!isEmpty) {
            Box(
                modifier = Modifier.fillMaxSize().clickable { onClick() },
                contentAlignment = Alignment.BottomEnd
            ) {
                Box(
                    modifier = Modifier.size(36.dp).then(
                        if (isSelected) Modifier.shadow(8.dp, CircleShape, spotColor = CalPrimary.copy(alpha = 0.5f)).background(CalPrimary, CircleShape)
                        else Modifier
                    ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = number, fontSize = 15.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium, color = if (isSelected) Color.White else CalTextDark)
                }

                if (emoji != null) {
                    Box(
                        modifier = Modifier
                            .offset(x = 4.dp, y = 4.dp)
                            .size(16.dp)
                            .background(Color(0xFFFCEEF5), CircleShape)
                            .border(1.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = Color(0xFFFFC107),
                            modifier = Modifier.size(10.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NewEntryButton(onClick: () -> Unit) {
    Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 24.dp)) {
        Button(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth().height(64.dp).diaryShadow(borderRadius = 50.dp, elevation = 20.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CalPrimary),
            shape = RoundedCornerShape(50)
        ) {
            Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Новая запись на сегодня", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}