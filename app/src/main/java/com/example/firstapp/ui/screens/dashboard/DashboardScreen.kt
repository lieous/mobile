package com.example.firstapp.ui.screens.dashboard

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import org.koin.androidx.compose.koinViewModel
import com.example.firstapp.utils.DateUtils
import com.example.firstapp.domain.model.DayMetrics
import com.example.firstapp.domain.model.DailyHabit
import com.example.firstapp.domain.model.UserProfile
import com.example.firstapp.ui.viewmodel.DashboardViewModel
import com.example.firstapp.data.health.HealthConnectManager
import coil.compose.AsyncImage
import java.time.LocalDate

val KawaiiPrimary = Color(0xFFEF3994)
val KawaiiBgLight = Color(0xFFFDF7F9)
val KawaiiSoftPurple = Color(0xFFE0D7F7)
val KawaiiSoftMint = Color(0xFFD7F7ED)
val KawaiiSoftYellow = Color(0xFFFEF4D1)
val TextDark = Color(0xFF2D1B24)
val TextMuted = Color(0xFF896175)
val PastelBlue = Color(0xFFE7F5FF)
val BlueAccent = Color(0xFF3B82F6)


fun Modifier.kawaiiShadow(
    color: Color = KawaiiPrimary,
    alpha: Float = 0.5f,
    borderRadius: Dp = 36.dp,
    elevation: Dp = 25.dp
) = this.shadow(
    elevation = elevation,
    shape = RoundedCornerShape(borderRadius),
    spotColor = color.copy(alpha = alpha),
    ambientColor = color.copy(alpha = alpha / 2)
)

@Composable
fun DashboardRoute(
    viewModel: DashboardViewModel = koinViewModel(),
    onLogSleepClick: () -> Unit,
    onAddHabitClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsState()
    val habits by viewModel.habits.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val profile by viewModel.userProfile.collectAsState(initial = UserProfile("", "", "", "", "", null))

    var showNutritionDialog by remember { mutableStateOf(false) }
    var showSleepDialog by remember { mutableStateOf(false) }
    var habitToEdit by remember { mutableStateOf<DailyHabit?>(null) }

    val showBp by viewModel.showBloodPressure.collectAsState()
    val showGlucose by viewModel.showGlucose.collectAsState()
    val showNutrition by viewModel.showNutrition.collectAsState()

    
    val isHcLinked by viewModel.isHealthConnectLinked.collectAsState()
    val healthConnectManager = remember { HealthConnectManager(context) }

    LaunchedEffect(isHcLinked, selectedDate) {
        val today = LocalDate.now().toString()
        
        if (isHcLinked && selectedDate == today && healthConnectManager.hasAllPermissions()) {
            val hcData = healthConnectManager.getTodayHealthData()
            viewModel.updateFromHealthConnect(hcData)
        }
    }

    if (showNutritionDialog) {
        DailyLogDialog(
            initialState = state,
            onDismiss = { showNutritionDialog = false },
            onSave = { eaten, burned, pro, fat, carbs ->
                viewModel.updateNutrition(eaten, burned, pro, fat, carbs)
                showNutritionDialog = false
            }
        )
    }

    if (showSleepDialog) {
        SleepLogDialog(
            onDismiss = { showSleepDialog = false },
            onSave = { totalMinutes ->
                val hoursFloat = totalMinutes / 60f
                viewModel.setSleep(hoursFloat)
                showSleepDialog = false
            }
        )
    }

    habitToEdit?.let { habit ->
        EditHabitDialog(
            habit = habit,
            onDismiss = { habitToEdit = null },
            onSave = { newName ->
                viewModel.updateHabitName(habit.id, newName)
                habitToEdit = null
            }
        )
    }

    KawaiiHealthTrackerScreen(
        state = state,
        habits = habits,
        selectedDate = selectedDate,
        profile = profile,
        showBp = showBp,
        showGlucose = showGlucose,
        showNutrition = showNutrition,
        isHcLinked = isHcLinked, 
        onFabClick = {  },
        onLogSleepClick = {
            
            if (!isHcLinked) showSleepDialog = true
        },
        onAddHabitClick = onAddHabitClick,
        onSleepQualitySelected = { quality -> viewModel.setSleepQuality(quality) },
        onHabitClick = { id, status -> viewModel.toggleHabit(id, status) },
        onDateSelected = { date -> viewModel.selectDate(date) },
        onCaloriesClick = {
            
            if (!isHcLinked) showNutritionDialog = true
        },
        onProfileClick = onProfileClick,
        onEditHabit = { habit -> habitToEdit = habit },
        onDeleteHabit = { id -> viewModel.deleteHabit(id) }
    )
}

@Composable
fun KawaiiHealthTrackerScreen(
    state: DayMetrics, habits: List<DailyHabit>, selectedDate: String, profile: UserProfile,
    showBp: Boolean, showGlucose: Boolean, showNutrition: Boolean,
    isHcLinked: Boolean,
    onFabClick: () -> Unit, onLogSleepClick: () -> Unit, onAddHabitClick: () -> Unit,
    onSleepQualitySelected: (String) -> Unit, onHabitClick: (String, Boolean) -> Unit,
    onDateSelected: (String) -> Unit, onCaloriesClick: () -> Unit, onProfileClick: () -> Unit,
    onEditHabit: (DailyHabit) -> Unit, onDeleteHabit: (String) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().background(KawaiiBgLight)) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp).verticalScroll(rememberScrollState()).padding(top = 32.dp, bottom = 40.dp)
        ) {
            HeaderSection(userName = profile.name.ifBlank { "друг" }, avatarUri = profile.avatarUri, onProfileClick = onProfileClick)
            Spacer(modifier = Modifier.height(24.dp))
            CalendarScroller(selectedDate = selectedDate, onDateSelected = onDateSelected)
            Spacer(modifier = Modifier.height(32.dp))
            ProgressSection(state = state, habits = habits)
            Spacer(modifier = Modifier.height(32.dp))

            val hasGlucoseData = state.glucose != null
            val hasBpData = state.systolicBP != null && state.diastolicBP != null
            if (showBp || showGlucose || hasGlucoseData || hasBpData) {
                HealthStatusSection(state = state, showBp = showBp, showGlucose = showGlucose)
                Spacer(modifier = Modifier.height(32.dp))
            }

            val hasCaloriesData = state.energyKcalConsumed > 0 || state.energyKcalBurned > 0
            if (showNutrition || hasCaloriesData) {
                CaloriesSection(state = state, isHcLinked = isHcLinked, onClick = onCaloriesClick)
                Spacer(modifier = Modifier.height(32.dp))
            }

            SleepLogSection(state = state, isHcLinked = isHcLinked, onLogSleepClick = onLogSleepClick, onSleepQualitySelected = onSleepQualitySelected)
            Spacer(modifier = Modifier.height(32.dp))

            HabitsSection(
                habits = habits,
                onAddHabitClick = onAddHabitClick,
                onHabitClick = onHabitClick,
                onEditHabit = onEditHabit,
                onDeleteHabit = onDeleteHabit
            )
        }
    }
}

@Composable
fun CaloriesSection(state: DayMetrics, isHcLinked: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .kawaiiShadow()
            .clip(RoundedCornerShape(36.dp))
            .clickable(enabled = !isHcLinked) { onClick() }, 
        shape = RoundedCornerShape(36.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(40.dp).background(KawaiiPrimary.copy(alpha = 0.1f), CircleShape), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Restaurant, contentDescription = null, tint = KawaiiPrimary, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Калории", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextDark)
                        if (isHcLinked) {
                            Text("Синхронизировано с Health Connect", fontSize = 10.sp, color = KawaiiPrimary, fontWeight = FontWeight.Medium)
                        }
                    }
                }
                Surface(color = KawaiiPrimary, shape = RoundedCornerShape(50)) {
                    val goalPercent = if (state.energyKcalConsumed > 0) ((state.energyKcalConsumed / 2000f) * 100).toInt().coerceIn(0, 100) else 0
                    Text("$goalPercent% от цели", modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Column {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Съедено", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextDark)
                    Text("${state.energyKcalConsumed} ккал", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = KawaiiPrimary)
                }
                Spacer(modifier = Modifier.height(8.dp))
                val eatenProgress = (state.energyKcalConsumed / 2000f).coerceIn(0f, 1f)
                Box(modifier = Modifier.fillMaxWidth().height(16.dp).background(KawaiiPrimary.copy(alpha = 0.1f), RoundedCornerShape(50))) {
                    Box(modifier = Modifier.fillMaxWidth(fraction = eatenProgress).fillMaxHeight().background(KawaiiPrimary, RoundedCornerShape(50)))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Column {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Потрачено", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextDark)
                    Text("${state.energyKcalBurned} ккал", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = BlueAccent)
                }
                Spacer(modifier = Modifier.height(8.dp))
                val burnedProgress = (state.energyKcalBurned / 500f).coerceIn(0f, 1f)
                Box(modifier = Modifier.fillMaxWidth().height(16.dp).background(PastelBlue, RoundedCornerShape(50))) {
                    Box(modifier = Modifier.fillMaxWidth(fraction = burnedProgress).fillMaxHeight().background(BlueAccent, RoundedCornerShape(50)))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            DashedDivider(color = KawaiiPrimary.copy(alpha = 0.2f))

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MacroItem(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.SetMeal,
                    iconTint = KawaiiPrimary,
                    label = "БЕЛКИ ${state.proteinGrams}г",
                    progress = (state.proteinGrams / 100f).coerceIn(0f, 1f),
                    trackColor = KawaiiPrimary.copy(alpha = 0.1f),
                    indicatorColor = KawaiiPrimary
                )
                MacroItem(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.BakeryDining,
                    iconTint = Color(0xFFEAB308),
                    label = "УГЛЕВ ${state.carbGrams}г",
                    progress = (state.carbGrams / 250f).coerceIn(0f, 1f),
                    trackColor = KawaiiSoftYellow,
                    indicatorColor = Color(0xFFFACC15)
                )
                MacroItem(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.WaterDrop,
                    iconTint = BlueAccent,
                    label = "ЖИРЫ ${state.fatGrams}г",
                    progress = (state.fatGrams / 70f).coerceIn(0f, 1f),
                    trackColor = PastelBlue,
                    indicatorColor = BlueAccent
                )
            }
        }
    }
}

@Composable
fun SleepLogSection(
    state: DayMetrics,
    isHcLinked: Boolean,
    onLogSleepClick: () -> Unit,
    onSleepQualitySelected: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().kawaiiShadow(color = BlueAccent, alpha = 0.4f),
        shape = RoundedCornerShape(36.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(40.dp).background(PastelBlue, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Bedtime, contentDescription = null, tint = BlueAccent, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text("Качество сна", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextDark)
            }
            Spacer(modifier = Modifier.height(24.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    val h = state.sleepMinutes / 60
                    val m = state.sleepMinutes % 60
                    Text("${h}ч ${m}мин", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = BlueAccent)
                    Text("ВСЕГО", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextMuted.copy(alpha = 0.5f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MoodButton(Icons.Rounded.SentimentDissatisfied, state.sleepQuality == "Bad") { onSleepQualitySelected("Bad") }
                    MoodButton(Icons.Rounded.SentimentNeutral, state.sleepQuality == "Neutral") { onSleepQualitySelected("Neutral") }
                    MoodButton(Icons.Rounded.SentimentVerySatisfied, state.sleepQuality == "Good") { onSleepQualitySelected("Good") }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))

            
            if (isHcLinked) {
                Row(
                    modifier = Modifier.fillMaxWidth().background(PastelBlue.copy(alpha = 0.5f), RoundedCornerShape(16.dp)).padding(12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Favorite, contentDescription = null, tint = BlueAccent, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Автосинхронизация с Health Connect", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BlueAccent)
                }
            } else {
                Button(
                    onClick = onLogSleepClick,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PastelBlue, contentColor = BlueAccent),
                    shape = RoundedCornerShape(50),
                    elevation = ButtonDefaults.buttonElevation(0.dp)
                ) {
                    Icon(Icons.Rounded.AddCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Записать ночной сон", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}





@Composable
fun HabitsSection(
    habits: List<DailyHabit>,
    onAddHabitClick: () -> Unit,
    onHabitClick: (String, Boolean) -> Unit,
    onEditHabit: (DailyHabit) -> Unit,
    onDeleteHabit: (String) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Привычки", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            IconButton(onClick = onAddHabitClick) {
                Icon(Icons.Default.AddCircle, contentDescription = "Добавить привычку", tint = KawaiiPrimary)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        if (habits.isEmpty()) {
            Text(text = "Привычек пока нет. Нажмите «+», чтобы добавить первую!", color = TextMuted, modifier = Modifier.padding(16.dp).align(Alignment.CenterHorizontally))
        } else {
            habits.forEach { habit ->
                HabitItem(
                    habit = habit,
                    onClick = { onHabitClick(habit.id, habit.isCompleted) },
                    onEdit = { onEditHabit(habit) },
                    onDelete = { onDeleteHabit(habit.id) }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun HabitItem(
    habit: DailyHabit,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .kawaiiShadow(alpha = 0.2f, borderRadius = 20.dp, elevation = 12.dp)
            .background(Color.White, RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(modifier = Modifier.size(40.dp).background(KawaiiSoftYellow, CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.MedicalServices, contentDescription = null, tint = Color(0xFFCA8A04))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(habit.name, fontWeight = FontWeight.SemiBold, color = TextDark)
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box {
                IconButton(onClick = { menuExpanded = true }, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Rounded.MoreVert, contentDescription = "Опции", tint = TextMuted.copy(alpha = 0.5f))
                }
                DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                    DropdownMenuItem(text = { Text("Редактировать") }, onClick = { menuExpanded = false; onEdit() })
                    DropdownMenuItem(text = { Text("Удалить", color = Color.Red) }, onClick = { menuExpanded = false; onDelete() })
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Box(modifier = Modifier.size(28.dp).background(if (habit.isCompleted) KawaiiPrimary else Color.Transparent, CircleShape).border(2.dp, KawaiiPrimary, CircleShape), contentAlignment = Alignment.Center) {
                if (habit.isCompleted) Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
fun EditHabitDialog(
    habit: DailyHabit,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var name by remember { mutableStateOf(habit.name) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(24.dp),
        title = { Text("Редактировать привычку", fontWeight = FontWeight.Bold) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Название привычки") },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = KawaiiPrimary, focusedLabelColor = KawaiiPrimary)
            )
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotBlank()) onSave(name) },
                colors = ButtonDefaults.buttonColors(containerColor = KawaiiPrimary)
            ) { Text("Сохранить", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена", color = Color.Gray) }
        }
    )
}

@Composable
fun HeaderSection(
    userName: String,
    avatarUri: String?,
    onProfileClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(KawaiiPrimary.copy(alpha = 0.1f))
                    .border(4.dp, Color.White, CircleShape)
                    .clickable { onProfileClick() },
                contentAlignment = Alignment.Center
            ) {
                if (!avatarUri.isNullOrEmpty()) {
                    AsyncImage(
                        model = avatarUri,
                        contentDescription = "User Avatar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(Icons.Filled.Face, contentDescription = null, tint = TextDark)
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Привет, $userName! ✨",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextDark
                )
                Text(
                    text = "Давай запишем твой день",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextMuted
                )
            }
        }

        Box(
            modifier = Modifier
                .size(48.dp)
                .kawaiiShadow(borderRadius = 24.dp, elevation = 15.dp)
                .background(Color.White, CircleShape)
                .clip(CircleShape)
                .clickable { onProfileClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Settings, contentDescription = "Настройки", tint = KawaiiPrimary)
        }
    }
}

@Composable
fun CalendarScroller(
    selectedDate: String,
    onDateSelected: (String) -> Unit
) {
    val weekDays = remember { DateUtils.getCurrentWeekDays() }

    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(bottom = 15.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        weekDays.forEach { dayModel ->
            CalendarDay(
                dayName = dayModel.dayName,
                dayNumber = dayModel.dayNumber,
                isSelected = dayModel.fullDate == selectedDate,
                onClick = { onDateSelected(dayModel.fullDate) }
            )
        }
    }
}

@Composable
fun CalendarDay(
    dayName: String,
    dayNumber: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(64.dp).height(88.dp)
            .kawaiiShadow(
                color = if (isSelected) KawaiiPrimary else Color.Gray,
                alpha = if (isSelected) 0.5f else 0.1f,
                borderRadius = 32.dp,
                elevation = if (isSelected) 15.dp else 5.dp
            )
            .background(Color.White, RoundedCornerShape(32.dp))
            .border(width = 2.dp, color = if (isSelected) KawaiiPrimary else Color.Transparent, shape = RoundedCornerShape(32.dp))
            .clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(dayName.uppercase(), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (isSelected) KawaiiPrimary else TextMuted.copy(alpha = 0.5f))
        Text(dayNumber, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = if (isSelected) KawaiiPrimary else TextDark)
    }
}

@Composable
fun ProgressSection(state: DayMetrics, habits: List<DailyHabit>) {
    Card(
        modifier = Modifier.fillMaxWidth().kawaiiShadow(),
        shape = RoundedCornerShape(36.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            val habitsPercent = if (habits.isNotEmpty()) {
                habits.count { it.isCompleted }.toFloat() / habits.size
            } else 0f

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Твой прогресс", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Surface(color = KawaiiPrimary.copy(alpha = 0.1f), shape = CircleShape) {
                    val stepsP = (state.steps / 10000f).coerceIn(0f, 1f)
                    val waterP = (state.waterLiters / 2.0f).coerceIn(0f, 1f)
                    val totalProgress = ((stepsP + waterP + habitsPercent) / 3f * 100).toInt()

                    Text("$totalProgress% СЕГОДНЯ", modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), color = KawaiiPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                ActivityRing(KawaiiPrimary, KawaiiSoftPurple, (state.steps / 10000f), Icons.Default.DirectionsRun, "ШАГИ", "${state.steps}")
                ActivityRing(Color(0xFF4ADE80), KawaiiSoftMint, (state.waterLiters / 2.0f), Icons.Default.WaterDrop, "ВОДА", "${state.waterLiters}л")
                ActivityRing(Color(0xFFFBBF24), KawaiiSoftYellow, habitsPercent, Icons.Default.Star, "ПРИВЫЧКИ", "${(habitsPercent * 100).toInt()}%")
            }
        }
    }
}

@Composable
fun ActivityRing(color: Color, bgColor: Color, percentage: Float, icon: ImageVector, label: String, value: String) {
    val animatedPercent = percentage.coerceIn(0f, 1f)
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(80.dp)) {
            Canvas(modifier = Modifier.size(64.dp)) {
                drawCircle(color = bgColor.copy(alpha = 0.5f), style = Stroke(width = 8.dp.toPx()))
                drawArc(color = color, startAngle = -90f, sweepAngle = 360 * animatedPercent, useCenter = false, style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round))
            }
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextMuted)
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = TextDark)
    }
}

@Composable
fun HealthStatusSection(
    state: DayMetrics,
    showBp: Boolean,
    showGlucose: Boolean
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        val displayGlucose = showGlucose || state.glucose != null
        if (displayGlucose) {
            HealthCard(
                Modifier.weight(1f),
                KawaiiSoftYellow.copy(alpha = 0.8f), Color(0xFFCA8A04), Icons.Rounded.WaterDrop,
                "Глюкоза", state.glucose?.let { "$it мг/дл" } ?: "Нет данных"
            )
        }

        val displayBp = showBp || (state.systolicBP != null && state.diastolicBP != null)
        if (displayBp) {
            HealthCard(
                Modifier.weight(1f),
                KawaiiSoftMint.copy(alpha = 0.8f), Color(0xFF14B8A6), Icons.Rounded.Favorite,
                "Давление",
                if (state.systolicBP != null && state.diastolicBP != null) "${state.systolicBP}/${state.diastolicBP}" else "Нет данных"
            )
        }
    }
}

@Composable
fun HealthCard(modifier: Modifier, bgColor: Color, iconColor: Color, icon: ImageVector, label: String, value: String) {
    Row(
        modifier = modifier
            .kawaiiShadow(color = iconColor, alpha = 0.3f, borderRadius = 24.dp, elevation = 12.dp)
            .background(bgColor, RoundedCornerShape(24.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(40.dp).background(Color.White, CircleShape), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(label.uppercase(), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = iconColor.copy(alpha = 0.8f))
            Text(value, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = TextDark)
        }
    }
}

@Composable
fun MacroItem(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    iconTint: Color,
    label: String,
    progress: Float,
    trackColor: Color,
    indicatorColor: Color
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(14.dp))
            Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextMuted)
        }
        Box(modifier = Modifier.fillMaxWidth().height(6.dp).background(trackColor, RoundedCornerShape(50))) {
            Box(modifier = Modifier.fillMaxWidth(fraction = progress).fillMaxHeight().background(indicatorColor, RoundedCornerShape(50)))
        }
    }
}

@Composable
fun DashedDivider(
    modifier: Modifier = Modifier,
    color: Color,
    thickness: androidx.compose.ui.unit.Dp = 1.dp,
    dashLength: Float = 10f,
    gapLength: Float = 10f
) {
    androidx.compose.foundation.Canvas(modifier = modifier.fillMaxWidth().height(thickness)) {
        val pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(dashLength, gapLength), 0f)
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(0f, 0f),
            end = androidx.compose.ui.geometry.Offset(size.width, 0f),
            strokeWidth = thickness.toPx(),
            pathEffect = pathEffect
        )
    }
}

@Composable
fun MoodButton(icon: ImageVector, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .background(if (isSelected) BlueAccent else PastelBlue, CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = if (isSelected) Color.White else BlueAccent)
    }
}