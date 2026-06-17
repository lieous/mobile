package com.example.firstapp.ui.screens.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.androidx.compose.koinViewModel
import com.example.firstapp.ui.screens.stats.blocks.*
import com.example.firstapp.ui.viewmodel.StatsViewModel

data class CloudConfig(
    val alignment: Alignment,
    val offsetX: Dp,
    val offsetY: Dp,
    val size: Dp,
    val color: Color,
    val alpha: Float
)

private val BackgroundClouds = listOf(
    CloudConfig(Alignment.TopEnd, (-16).dp, 24.dp, 72.dp, Color(0xFFFF4B91), 0.15f),
    CloudConfig(Alignment.TopStart, (-30).dp, 120.dp, 100.dp, Color(0xFFA885B4), 0.10f),
    CloudConfig(Alignment.TopEnd, 20.dp, 550.dp, 80.dp, Color(0xFFA885B4), 0.08f),
    CloudConfig(Alignment.TopStart, (-10).dp, 900.dp, 64.dp, Color(0xFFFF4B91), 0.12f),
    CloudConfig(Alignment.TopEnd, (-24).dp, 1350.dp, 90.dp, Color(0xFFA885B4), 0.15f)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeeklyStatsScreen(
    viewModel: StatsViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    var isRecoveryExpanded by remember { mutableStateOf(true) }
    var isNutritionExpanded by remember { mutableStateOf(false) }
    var isActivityExpanded by remember { mutableStateOf(false) }
    var isDisciplineExpanded by remember { mutableStateOf(false) }
    var isVitalsExpanded by remember { mutableStateOf(false) }

    // Состояние для отображения календаря
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        viewModel.onDateSelected(millis)
                    }
                    showDatePicker = false
                }) {
                    Text("Выбрать", color = StatsColors.PrimaryPink)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Отмена", color = StatsColors.TextMuted)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (state.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = StatsColors.PrimaryPink)
        }
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StatsColors.Background)
            .verticalScroll(rememberScrollState())
    ) {
        BackgroundClouds.forEach { cloud ->
            Icon(
                imageVector = Icons.Filled.Cloud,
                contentDescription = null,
                tint = cloud.color.copy(alpha = cloud.alpha),
                modifier = Modifier
                    .align(cloud.alignment)
                    .offset(x = cloud.offsetX, y = cloud.offsetY)
                    .size(cloud.size)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Итоги недели",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = StatsColors.TextDark,
                    letterSpacing = (-0.5).sp
                )

                // Кликабельный блок выбора даты
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { showDatePicker = true }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = state.weekRangeText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = StatsColors.PrimaryPink
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = "Выбрать неделю",
                        tint = StatsColors.PrimaryPink,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(32.dp))

            WellnessSummaryBlock(
                moodItems = state.moodChartItems,
                topSymptoms = state.topSymptoms,
                aiInsightText = state.wellnessInsight
            )
            Spacer(modifier = Modifier.height(40.dp))

            Text("Динамика", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = StatsColors.TextDark, modifier = Modifier.padding(start = 4.dp, bottom = 16.dp))

            DynamicsBlock(
                stepsText = state.totalStepsText,
                sleepText = state.avgSleepText,
                waterText = state.totalWaterText,
                stepsPoints = state.stepsPoints,
                sleepPoints = state.sleepPoints,
                waterPoints = state.waterPoints,
                stepsDelta = state.stepsDelta,
                isStepsPositive = state.isStepsPositive,
                sleepDelta = state.sleepDelta,
                isSleepPositive = state.isSleepPositive,
                waterDelta = state.waterDelta,
                isWaterPositive = state.isWaterPositive
            )
            Spacer(modifier = Modifier.height(32.dp))

            CollapsibleSection("Восстановление и Разум", isExpanded = isRecoveryExpanded, onToggle = { isRecoveryExpanded = !isRecoveryExpanded }) {
                RecoveryAndMindBlock(
                    sleepStats = state.sleepStats,
                    symptomJourney = state.symptomJourney,
                    mindMapWords = state.mindMapWords,
                    aiInsightText = state.recoveryMindInsight
                )
            }
            Spacer(modifier = Modifier.height(24.dp))

            CollapsibleSection("Питание и Баланс", isExpanded = isNutritionExpanded, onToggle = { isNutritionExpanded = !isNutritionExpanded }) {
                NutritionBlock(
                    data = state.nutritionData,
                    aiInsightText = state.nutritionInsight
                )
            }
            Spacer(modifier = Modifier.height(24.dp))

            CollapsibleSection("Энергия и Активность", isExpanded = isActivityExpanded, onToggle = { isActivityExpanded = !isActivityExpanded }) {
                ActivityBlock(
                    chartData = state.activityChartData,
                    aiInsightText = state.activityInsight
                )
            }
            Spacer(modifier = Modifier.height(24.dp))

            CollapsibleSection("Дисциплина", isExpanded = isDisciplineExpanded, onToggle = { isDisciplineExpanded = !isDisciplineExpanded }) {
                DisciplineBlock(
                    uiState = state,
                    aiInsightText = state.disciplineInsight
                )
            }
            Spacer(modifier = Modifier.height(24.dp))

            CollapsibleSection("Витальные показатели", isExpanded = isVitalsExpanded, onToggle = { isVitalsExpanded = !isVitalsExpanded }) {
                VitalsBlock(
                    vitalsData = state.vitalsData,
                    aiInsightText = state.vitalsInsight
                )
            }
            Spacer(modifier = Modifier.height(60.dp))
        }
    }
}