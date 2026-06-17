package com.example.firstapp.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.firstapp.domain.model.DailyHabit
import com.example.firstapp.domain.model.Goal
import com.example.firstapp.domain.repository.GoalRepository
import com.example.firstapp.domain.repository.HabitRepository
import com.example.firstapp.domain.repository.MetricsRepository
import com.example.firstapp.domain.repository.SymptomRepository
import com.example.firstapp.utils.DateUtils
import com.example.firstapp.ui.screens.stats.blocks.ActivityDayData
import com.example.firstapp.ui.screens.stats.blocks.ActivityColors
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.Locale


data class NutritionDayData(
    val dayName: String,
    val eatenKcal: Int,
    val burnedKcal: Int,
    val waterLiters: Float,
    val moodId: String?
)

data class NutritionUiModel(
    val days: List<NutritionDayData> = emptyList(),
    val avgCalories: Int = 0,
    val progressPercent: String = "0%",
    val isProgressPositive: Boolean = true,
    val maxEatenKcal: Int = 1,
    val maxBurnedKcal: Int = 1
)


enum class StickerType { COMPLETED, EMPTY, TODAY }

data class StickerDayUiModel(val dayName: String, val type: StickerType)

data class HabitProgressUiModel(
    val name: String,
    val completedCount: Int,
    val totalCount: Int
)


data class MoodChartItem(val moodName: String, val percentage: Float, val percentInt: Int)
data class SymptomItem(val id: Long, val name: String)
data class DaySymptomUiModel(val dayName: String, val isToday: Boolean, val symptoms: List<SymptomItem>)
data class MindMapWord(val word: String, val weight: Int)
data class DailySleepStat(val dayName: String, val fullDate: String, val sleepMinutes: Int, val sleepQuality: String?, val moodEmotion: String?)


data class VitalsDayData(
    val dayName: String,
    val systolic: Int?,
    val diastolic: Int?,
    val glucose: Float?,
    val carbs: Int
)

data class VitalsUiModel(
    val days: List<VitalsDayData> = emptyList(),
    val avgSystolic: Int = 120,
    val avgDiastolic: Int = 80,
    val maxCarbs: Int = 100
)

data class WeeklyStatsUiState(
    val nutritionData: NutritionUiModel = NutritionUiModel(),
    val vitalsData: VitalsUiModel = VitalsUiModel(),
    val isLoading: Boolean = true,
    val weekRangeText: String = "",

    
    val wellnessInsight: String = "Нейросеть анализирует вашу неделю. Совсем скоро здесь появится вывод!",
    val activityInsight: String? = null,
    val recoveryMindInsight: String? = null,
    val nutritionInsight: String? = null,
    val disciplineInsight: String? = null,
    val vitalsInsight: String? = null,
    

    val albumProgressPercent: Int = 0,
    val stickerDays: List<StickerDayUiModel> = emptyList(),
    val topHabits: List<HabitProgressUiModel> = emptyList(),
    val totalGoalsCompleted: Int = 0,
    val totalGoalsExpected: Int = 0,

    val moodChartItems: List<MoodChartItem> = emptyList(),
    val topSymptoms: List<Pair<String, Int>> = emptyList(),
    val sleepStats: List<DailySleepStat> = emptyList(),
    val symptomJourney: List<DaySymptomUiModel> = emptyList(),
    val mindMapWords: List<MindMapWord> = emptyList(),
    val activityChartData: List<ActivityDayData> = emptyList(),
    val stepsPoints: List<Float> = emptyList(),
    val sleepPoints: List<Float> = emptyList(),
    val waterPoints: List<Float> = emptyList(),
    val totalStepsText: String = "0",
    val avgSleepText: String = "0 ч",
    val totalWaterText: String = "0 л",
    val stepsDelta: String = "0%",
    val isStepsPositive: Boolean = true,
    val sleepDelta: String = "0%",
    val isSleepPositive: Boolean = true,
    val waterDelta: String = "0%",
    val isWaterPositive: Boolean = true
)

class StatsViewModel(
    private val metricsRepository: MetricsRepository,
    private val symptomRepository: SymptomRepository,
    private val habitRepository: HabitRepository,
    private val goalRepository: GoalRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WeeklyStatsUiState())
    val uiState: StateFlow<WeeklyStatsUiState> = _uiState.asStateFlow()

    
    private var loadJob: Job? = null

    init {
        
        loadWeeklyStats(LocalDate.now().minusWeeks(1))
    }

    
    fun onDateSelected(dateMillis: Long) {
        val selectedDate = Instant.ofEpochMilli(dateMillis)
            .atZone(ZoneOffset.UTC)
            .toLocalDate()
        loadWeeklyStats(selectedDate)
    }

    private fun loadWeeklyStats(targetDate: LocalDate) {
        
        loadJob?.cancel()

        
        _uiState.update { it.copy(
            isLoading = true,
            wellnessInsight = "Нейросеть анализирует вашу неделю. Совсем скоро здесь появится вывод!",
            activityInsight = null,
            recoveryMindInsight = null,
            nutritionInsight = null,
            disciplineInsight = null,
            vitalsInsight = null
        ) }

        loadJob = viewModelScope.launch {
            val targetWeekDays = DateUtils.getWeekDaysForDate(targetDate)
                .distinctBy { it.fullDate }
                .takeLast(7)

            val prevDate = targetDate.minusWeeks(1)
            val prevWeekDays = DateUtils.getWeekDaysForDate(prevDate)
                .distinctBy { it.fullDate }
                .takeLast(7)

            if (targetWeekDays.isEmpty() || prevWeekDays.isEmpty()) {
                _uiState.update { it.copy(isLoading = false) }
                return@launch
            }

            val startDate = prevWeekDays.first().fullDate
            val endDate = targetWeekDays.last().fullDate
            val targetStartDate = targetWeekDays.first().fullDate
            val titleText = "${targetWeekDays.first().dayNumber} - ${targetWeekDays.last().dayNumber}"

            fetchAiInsight(endDate)

            val habitsWeekFlow: Flow<List<List<DailyHabit>>> = combine(
                targetWeekDays.map { day -> habitRepository.getHabitsForDate(day.fullDate) }
            ) { arrays: Array<List<DailyHabit>> ->
                arrays.toList()
            }

            val goalsWeekFlow: Flow<List<List<Goal>>> = combine(
                targetWeekDays.map { day -> goalRepository.getGoalsForDate(day.fullDate) }
            ) { arrays: Array<List<Goal>> ->
                arrays.toList()
            }

            combine(
                metricsRepository.getMetricsForPeriod(startDate, endDate),
                symptomRepository.getSymptomLogsForPeriod(targetStartDate, endDate),
                symptomRepository.getAllSymptomsDict(),
                habitsWeekFlow,
                goalsWeekFlow
            ) { metricsList, symptomLogs, symptomsDict, habitsList, goalsList ->

                val metricsMap = metricsList.associateBy { it.date }
                val symptomNamesMap = symptomsDict.associate { it.id to it.name }
                val todayStr = LocalDate.now().toString()

                
                var totalStickersEarned = 0

                val stickerDays = targetWeekDays.mapIndexed { index, day ->
                    val dayHabits = habitsList.getOrNull(index) ?: emptyList()
                    val dayGoals = goalsList.getOrNull(index) ?: emptyList()

                    val totalTasks = dayHabits.size + dayGoals.size
                    val completedTasks = dayHabits.count { it.isCompleted } + dayGoals.count { it.isCompleted }

                    val type = if (totalTasks > 0 && totalTasks == completedTasks) {
                        totalStickersEarned++
                        StickerType.COMPLETED
                    } else {
                        if (day.fullDate == todayStr) StickerType.TODAY else StickerType.EMPTY
                    }

                    StickerDayUiModel(getRussianDayName(day.dayName), type)
                }

                val albumProgressPercent = if (targetWeekDays.isNotEmpty()) {
                    ((totalStickersEarned.toFloat() / targetWeekDays.size) * 100).toInt()
                } else 0

                val allWeeklyHabits = habitsList.flatten()
                val topHabits = allWeeklyHabits
                    .groupBy { it.name }
                    .map { (name, occurrences) ->
                        HabitProgressUiModel(
                            name = name,
                            completedCount = occurrences.count { it.isCompleted },
                            totalCount = occurrences.size
                        )
                    }
                    .sortedByDescending { it.completedCount }
                    .take(2)

                val allWeeklyGoals = goalsList.flatten()
                val expectedGoalsCount = allWeeklyGoals.size
                val completedGoalsCount = allWeeklyGoals.count { it.isCompleted }

                
                var sumEaten = 0
                var prevSumEaten = 0
                var maxEatenKcal = 1
                var maxBurnedKcal = 1

                val nutritionDays = targetWeekDays.map { day ->
                    val metric = metricsMap[day.fullDate]
                    val eaten = metric?.energyKcalConsumed ?: 0
                    val burned = metric?.energyKcalBurned ?: 0
                    val water = metric?.waterLiters ?: 0f

                    if (eaten > maxEatenKcal) maxEatenKcal = eaten
                    if (burned > maxBurnedKcal) maxBurnedKcal = burned
                    sumEaten += eaten

                    val moodId = metric?.moodEmotion?.trim()?.removeSurrounding("\"")?.lowercase()

                    NutritionDayData(
                        dayName = getRussianDayName(day.dayName),
                        eatenKcal = eaten,
                        burnedKcal = burned,
                        waterLiters = water,
                        moodId = moodId
                    )
                }

                for (day in prevWeekDays) {
                    prevSumEaten += metricsMap[day.fullDate]?.energyKcalConsumed ?: 0
                }

                val avgKcal = if (targetWeekDays.isNotEmpty()) sumEaten / targetWeekDays.size else 0
                val (kcalProgressStr, isKcalPos) = calculateDelta(sumEaten.toFloat(), prevSumEaten.toFloat())

                val nutritionUiModel = NutritionUiModel(
                    days = nutritionDays,
                    avgCalories = avgKcal,
                    progressPercent = kcalProgressStr,
                    isProgressPositive = isKcalPos,
                    maxEatenKcal = maxEatenKcal.coerceAtLeast(1000),
                    maxBurnedKcal = maxBurnedKcal.coerceAtLeast(500)
                )

                
                var sumSys = 0
                var sumDia = 0
                var bpCount = 0
                var maxCarbsFound = 1

                val vitalsDays = targetWeekDays.map { day ->
                    val metric = metricsMap[day.fullDate]

                    val sys = metric?.systolicBP
                    val dia = metric?.diastolicBP
                    val glucose = metric?.glucose
                    val carbs = metric?.carbGrams ?: 0

                    if (sys != null && dia != null && sys > 0) {
                        sumSys += sys
                        sumDia += dia
                        bpCount++
                    }

                    if (carbs > maxCarbsFound) maxCarbsFound = carbs

                    VitalsDayData(
                        dayName = getRussianDayName(day.dayName),
                        systolic = sys,
                        diastolic = dia,
                        glucose = glucose,
                        carbs = carbs
                    )
                }

                val avgSys = if (bpCount > 0) sumSys / bpCount else 120
                val avgDia = if (bpCount > 0) sumDia / bpCount else 80

                val vitalsUiModel = VitalsUiModel(
                    days = vitalsDays,
                    avgSystolic = avgSys,
                    avgDiastolic = avgDia,
                    maxCarbs = maxCarbsFound.coerceAtLeast(100)
                )

                
                val sleepStats = mutableListOf<DailySleepStat>()
                val stepsPoints = mutableListOf<Float>()
                val sleepPoints = mutableListOf<Float>()
                val waterPoints = mutableListOf<Float>()
                val activityChartData = mutableListOf<ActivityDayData>()

                var targetSteps = 0
                var targetSleepMins = 0
                var targetWater = 0f
                var daysWithSleep = 0

                var prevSteps = 0
                var prevSleepMins = 0
                var prevWater = 0f

                val moodCounts = mutableMapOf<String, Int>()
                var totalMoodsCount = 0

                for (day in targetWeekDays) {
                    val metric = metricsMap[day.fullDate]
                    val steps = metric?.steps ?: 0
                    val sleepMins = metric?.sleepMinutes ?: 0
                    val water = metric?.waterLiters ?: 0f
                    val moodId = metric?.moodEmotion?.trim()?.removeSurrounding("\"")

                    stepsPoints.add(steps.toFloat())
                    sleepPoints.add(sleepMins / 60f)
                    waterPoints.add(water)

                    targetSteps += steps
                    targetWater += water
                    if (sleepMins > 0) {
                        targetSleepMins += sleepMins
                        daysWithSleep++
                    }

                    if (!moodId.isNullOrBlank() && moodId != "null") {
                        val ruName = getRussianMoodName(moodId)
                        moodCounts[ruName] = moodCounts.getOrDefault(ruName, 0) + 1
                        totalMoodsCount++
                    }

                    sleepStats.add(
                        DailySleepStat(
                            dayName = getRussianDayName(day.dayName),
                            fullDate = day.fullDate,
                            sleepMinutes = sleepMins,
                            sleepQuality = metric?.sleepQuality?.trim()?.removeSurrounding("\""),
                            moodEmotion = moodId
                        )
                    )

                    val rawQuality = metric?.sleepQuality?.trim()?.removeSurrounding("\"")?.uppercase() ?: ""
                    val sleepColor = when {
                        sleepMins == 0 -> ActivityColors.NoData
                        rawQuality == "HIGH QUALITY" -> ActivityColors.Lavender
                        rawQuality == "LOW QUALITY" -> ActivityColors.Coral
                        rawQuality == "NORMAL" -> ActivityColors.Blue
                        sleepMins >= 7 * 60 -> ActivityColors.Lavender
                        sleepMins in 1..(5 * 60 - 1) -> ActivityColors.Coral
                        else -> ActivityColors.Blue
                    }

                    activityChartData.add(
                        ActivityDayData(
                            day = getRussianDayName(day.dayName),
                            steps = steps,
                            sleepMinutes = sleepMins,
                            sleepColor = sleepColor,
                            isHighlight = day.fullDate == todayStr
                        )
                    )
                }

                for (day in prevWeekDays) {
                    val metric = metricsMap[day.fullDate]
                    prevSteps += metric?.steps ?: 0
                    prevSleepMins += metric?.sleepMinutes ?: 0
                    prevWater += metric?.waterLiters ?: 0f
                }

                val (stepsDeltaStr, isStepsPos) = calculateDelta(targetSteps.toFloat(), prevSteps.toFloat())
                val (sleepDeltaStr, isSleepPos) = calculateDelta(targetSleepMins.toFloat(), prevSleepMins.toFloat())
                val (waterDeltaStr, isWaterPos) = calculateDelta(targetWater, prevWater)

                val activeSymptomLogs = symptomLogs.filter { it.isActive }
                val symptomsByDate = activeSymptomLogs.groupBy { it.date }

                val symptomJourney = targetWeekDays.map { day ->
                    val dayLogs = symptomsByDate[day.fullDate] ?: emptyList()
                    val mappedSymptoms = dayLogs.mapNotNull { log ->
                        symptomNamesMap[log.symptomId]?.let { name -> SymptomItem(id = log.symptomId, name = name) }
                    }.distinctBy { it.id }

                    DaySymptomUiModel(
                        dayName = getRussianDayName(day.dayName),
                        isToday = day.fullDate == todayStr,
                        symptoms = mappedSymptoms
                    )
                }

                val moodChartItems = if (totalMoodsCount > 0) {
                    val rawItems = moodCounts.map { (name, count) -> name to (count * 100f / totalMoodsCount) }
                    val intPercents = rawItems.associate { it.first to it.second.toInt() }.toMutableMap()
                    var sumInts = intPercents.values.sum()
                    val remainders = rawItems.map { it.first to (it.second - it.second.toInt()) }.sortedByDescending { it.second }

                    var i = 0
                    while (sumInts < 100 && i < remainders.size) {
                        val name = remainders[i].first
                        intPercents[name] = intPercents[name]!! + 1
                        sumInts++
                        i++
                    }

                    rawItems.map { (name, exactFloat) ->
                        MoodChartItem(moodName = name, percentage = exactFloat / 100f, percentInt = intPercents[name] ?: 0)
                    }.sortedByDescending { it.percentInt }
                } else emptyList()

                val topSymptomsData = activeSymptomLogs
                    .distinctBy { it.date to it.symptomId }
                    .mapNotNull { log -> symptomNamesMap[log.symptomId] }
                    .groupingBy { it }
                    .eachCount()
                    .toList()
                    .sortedByDescending { it.second }
                    .take(2)

                val avgSleepHrs = if (daysWithSleep > 0) (targetSleepMins / daysWithSleep) / 60f else 0f

                val mindMapWords = listOf(
                    MindMapWord("Тревога", 5), MindMapWord("Усталость", 4),
                    MindMapWord("Работа", 4), MindMapWord("Кофе", 3)
                )

                
                WeeklyStatsUiState(
                    nutritionData = nutritionUiModel,
                    vitalsData = vitalsUiModel,
                    isLoading = false,
                    weekRangeText = titleText,
                    albumProgressPercent = albumProgressPercent,
                    stickerDays = stickerDays,
                    topHabits = topHabits,
                    totalGoalsExpected = expectedGoalsCount,
                    totalGoalsCompleted = completedGoalsCount,
                    moodChartItems = moodChartItems,
                    topSymptoms = topSymptomsData,
                    sleepStats = sleepStats,
                    symptomJourney = symptomJourney,
                    mindMapWords = mindMapWords,
                    activityChartData = activityChartData,
                    stepsPoints = stepsPoints,
                    sleepPoints = sleepPoints,
                    waterPoints = waterPoints,
                    totalStepsText = "%,d".format(Locale.getDefault(), targetSteps).replace(",", " "),
                    avgSleepText = String.format(Locale.getDefault(), "%.1f ч", avgSleepHrs),
                    totalWaterText = String.format(Locale.getDefault(), "%.1f л", targetWater),
                    stepsDelta = stepsDeltaStr,
                    isStepsPositive = isStepsPos,
                    sleepDelta = sleepDeltaStr,
                    isSleepPositive = isSleepPos,
                    waterDelta = waterDeltaStr,
                    isWaterPositive = isWaterPos
                )
            }.onEach { newState ->
                
                val currentAiState = _uiState.value
                _uiState.value = newState.copy(
                    wellnessInsight = currentAiState.wellnessInsight,
                    activityInsight = currentAiState.activityInsight,
                    recoveryMindInsight = currentAiState.recoveryMindInsight,
                    nutritionInsight = currentAiState.nutritionInsight,
                    disciplineInsight = currentAiState.disciplineInsight,
                    vitalsInsight = currentAiState.vitalsInsight
                )
            }.catch { exception ->
                Log.e("StatsViewModel", "Ошибка", exception)
                _uiState.update { it.copy(isLoading = false, weekRangeText = "Ошибка") }
            }.launchIn(this) 
        }
    }

    private fun calculateDelta(current: Float, previous: Float): Pair<String, Boolean> {
        if (previous == 0f && current == 0f) return "0%" to true
        if (previous == 0f) return "+100%" to true
        val delta = ((current - previous) / previous * 100).toInt()
        return if (delta >= 0) "+$delta%" to true else "$delta%" to false
    }

    private fun getRussianMoodName(id: String): String {
        return when (id.lowercase()) {
            "happy" -> "Счастье"
            "radiant" -> "Восторг"
            "peaceful" -> "Спокойствие"
            "neutral" -> "Нормально"
            "sad" -> "Грусть"
            "anxious" -> "Тревога"
            "stressed" -> "Стресс"
            "angry" -> "Злость"
            "apathetic" -> "Апатия"
            "sleepy" -> "Усталость"
            else -> id
        }
    }

    private fun getRussianDayName(englishShortName: String): String {
        return when (englishShortName.uppercase(Locale.ROOT)) {
            "MON" -> "ПН"
            "TUE" -> "ВТ"
            "WED" -> "СР"
            "THU" -> "ЧТ"
            "FRI" -> "ПТ"
            "SAT" -> "СБ"
            "SUN" -> "ВС"
            else -> englishShortName
        }
    }

    private fun fetchAiInsight(endDateStr: String) {
        viewModelScope.launch {
            val result = metricsRepository.getWeeklyAiInsight(endDateStr)

            result.onSuccess { responseDto ->
                _uiState.update { it.copy(
                    wellnessInsight = responseDto.wellnessSummary ?: "Нет данных",
                    activityInsight = responseDto.activityInsight,
                    recoveryMindInsight = responseDto.recoveryMindInsight,
                    nutritionInsight = responseDto.nutritionInsight,
                    disciplineInsight = responseDto.disciplineInsight,
                    vitalsInsight = responseDto.vitalsInsight
                )}
            }
                .onFailure {
                    _uiState.update { it.copy(
                        wellnessInsight = "Не удалось получить анализ от ИИ. Проверьте подключение к интернету."
                    )}
                }
        }
    }
}