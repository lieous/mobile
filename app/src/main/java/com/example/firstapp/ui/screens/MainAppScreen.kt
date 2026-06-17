package com.example.firstapp.ui.screens
import com.example.firstapp.ui.screens.stats.WeeklyStatsScreen
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import org.koin.androidx.compose.koinViewModel
import java.time.LocalDate


import com.example.firstapp.ui.screens.dashboard.DashboardRoute
import com.example.firstapp.ui.screens.dashboard.KawaiiPrimary
import com.example.firstapp.ui.screens.dashboard.KawaiiBgLight
import com.example.firstapp.ui.screens.dashboard.TextMuted
import com.example.firstapp.ui.viewmodel.DashboardViewModel
import com.example.firstapp.ui.screens.diary.DiaryCalendarScreen
import com.example.firstapp.ui.screens.diary.DiaryRoute
import com.example.firstapp.ui.screens.dashboard.DailyLogDialog
import com.example.firstapp.ui.screens.dashboard.SleepLogDialog
import com.example.firstapp.ui.screens.dashboard.BlushBloodPressureDialog
import com.example.firstapp.ui.screens.dashboard.BlushSingleValueDialog

@Composable
fun MainAppScreen(
    onLogout: () -> Unit,
    viewModel: DashboardViewModel = koinViewModel()
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsState()

    
    val showBp by viewModel.showBloodPressure.collectAsState()
    val showGlucose by viewModel.showGlucose.collectAsState()

    var showQuickActions by remember { mutableStateOf(false) }
    var showStepsDialog by remember { mutableStateOf(false) }
    var showWaterDialog by remember { mutableStateOf(false) }
    var showCaloriesDialog by remember { mutableStateOf(false) }
    var showSleepDialog by remember { mutableStateOf(false) }
    var showGlucoseDialog by remember { mutableStateOf(false) }
    var showBpDialog by remember { mutableStateOf(false) }
    var showAddHabitDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            bottomBar = { KawaiiBottomNav(navController = navController, onFabClick = { showQuickActions = true }) },
            containerColor = KawaiiBgLight
        ) { innerPadding ->
            NavHost(
                navController = navController, startDestination = "today", modifier = Modifier.padding(innerPadding)
            ) {
                composable("today") {
                    DashboardRoute(
                        onLogSleepClick = { showSleepDialog = true },
                        onAddHabitClick = { showAddHabitDialog = true },
                        onProfileClick = { navController.navigate("profile") { launchSingleTop = true } }
                    )
                }
                composable("goals") { GoalsRoute() }
                composable("diary") { DiaryCalendarScreen(onNewEntryClick = { date -> navController.navigate("diary_editor/$date") }) }
                composable(
                    "diary_editor/{date}", arguments = listOf(navArgument("date") { type = NavType.StringType })
                ) { backStackEntry ->
                    val date = backStackEntry.arguments?.getString("date") ?: LocalDate.now().toString()
                    DiaryRoute(date = date, onBackClick = { navController.popBackStack() })
                }
                composable("stats") { WeeklyStatsScreen() }
                composable("profile") {
                    
                    ProfileRoute(
                        onNavigateBack = { navController.popBackStack() }, 
                        onLogoutSuccess = onLogout 
                    )
                }
            }
        }

        if (showQuickActions) {
            QuickActionsScreen(
                
                showBp = showBp,
                showGlucose = showGlucose,
                onClose = { showQuickActions = false },
                onAddSteps = { showQuickActions = false; showStepsDialog = true },
                onAddWater = { showQuickActions = false; showWaterDialog = true },
                onAddCalories = { showQuickActions = false; showCaloriesDialog = true },
                onLogSleep = { showQuickActions = false; showSleepDialog = true },
                onAddGlucose = { showQuickActions = false; showGlucoseDialog = true },
                onAddPressure = { showQuickActions = false; showBpDialog = true }
            )
        }

        if (showStepsDialog) {
            BlushSingleValueDialog(
                title = "Записать шаги", subtitle = "Только вперед!", icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
                unit = "шагов", placeholder = "например, 5000", maxLimit = 150000,
                onDismiss = { showStepsDialog = false },
                onSave = { value -> viewModel.addSteps(value.toIntOrNull() ?: 0); showStepsDialog = false }
            )
        }
        if (showWaterDialog) {
            BlushSingleValueDialog(
                title = "Добавить воду", subtitle = "Пейте воду", icon = Icons.Rounded.WaterDrop,
                unit = "мл", placeholder = "например, 250", maxLimit = 5000,
                onDismiss = { showWaterDialog = false },
                onSave = { value -> viewModel.addWater((value.toFloatOrNull() ?: 0f) / 1000f); showWaterDialog = false }
            )
        }
        if (showGlucoseDialog) {
            BlushSingleValueDialog(
                title = "Уровень глюкозы", subtitle = "Следите за уровнем сахара", icon = Icons.Rounded.MonitorHeart,
                unit = "мг/дл", placeholder = "например, 90.5", maxLimit = 600, isFloat = true,
                onDismiss = { showGlucoseDialog = false },
                onSave = { value -> viewModel.setGlucose(value.toFloatOrNull() ?: 0f); showGlucoseDialog = false }
            )
        }
        if (showBpDialog) {
            BlushBloodPressureDialog(
                onDismiss = { showBpDialog = false },
                onSave = { sys, dia -> viewModel.setBloodPressure(sys, dia); showBpDialog = false }
            )
        }
        if (showCaloriesDialog) {
            DailyLogDialog(
                initialState = uiState, onDismiss = { showCaloriesDialog = false },
                onSave = { eaten, burned, pro, fat, carbs ->
                    viewModel.updateNutrition(eaten, burned, pro, fat, carbs)
                    showCaloriesDialog = false
                }
            )
        }
        if (showSleepDialog) {
            SleepLogDialog(
                onDismiss = { showSleepDialog = false },
                onSave = { totalMinutes -> viewModel.setSleep(totalMinutes / 60f); showSleepDialog = false }
            )
        }
        if (showAddHabitDialog) {
            ValueInputDialog(
                title = "Новая привычка на день", placeholder = "например, 20 мин чтения", unit = "",
                onDismiss = { showAddHabitDialog = false },
                onConfirm = { habitName -> viewModel.addNewHabit(habitName) }
            )
        }
    }
}

@Composable
fun ValueInputDialog(
    title: String, placeholder: String, unit: String,
    onDismiss: () -> Unit, onConfirm: (String) -> Unit
) {
    var textValue by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss, containerColor = Color.White, shape = RoundedCornerShape(24.dp),
        title = { Text(text = title, fontWeight = FontWeight.Bold, color = Color(0xFF2D1B24)) },
        text = {
            OutlinedTextField(
                value = textValue, onValueChange = { textValue = it }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                label = { Text(placeholder) },
                trailingIcon = { if (unit.isNotEmpty()) Text(unit, color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(end = 12.dp)) },
                singleLine = true, shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = KawaiiPrimary, focusedLabelColor = KawaiiPrimary, cursorColor = KawaiiPrimary)
            )
        },
        confirmButton = {
            Button(onClick = { if (textValue.isNotBlank()) { onConfirm(textValue); onDismiss() } },
                colors = ButtonDefaults.buttonColors(containerColor = KawaiiPrimary)
            ) { Text("Сохранить", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена", color = Color.Gray) } }
    )
}

@Composable
fun KawaiiBottomNav(navController: NavController, onFabClick: () -> Unit) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    Box(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp, start = 24.dp, end = 24.dp).height(80.dp), contentAlignment = Alignment.BottomCenter) {
        Box(modifier = Modifier.fillMaxWidth().height(64.dp).shadow(10.dp, RoundedCornerShape(50), spotColor = Color.Black.copy(alpha = 0.1f)).background(Color.White.copy(alpha = 0.95f), RoundedCornerShape(50)).border(1.dp, Color.White, RoundedCornerShape(50))) {
            Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                ProfileNavItem(Icons.Default.DateRange, "ГЛАВНАЯ", currentRoute == "today") { navController.navigate("today") { launchSingleTop = true } }
                ProfileNavItem(Icons.Default.Adjust, "ЦЕЛИ", currentRoute == "goals") { navController.navigate("goals") { launchSingleTop = true } }
                Spacer(modifier = Modifier.width(56.dp))
                ProfileNavItem(Icons.Default.Book, "ДНЕВНИК", currentRoute == "diary" || currentRoute == "diary_editor") { navController.navigate("diary") { launchSingleTop = true } }
                ProfileNavItem(Icons.Default.Analytics, "СТАТ", currentRoute == "stats") { navController.navigate("stats") { launchSingleTop = true } }
            }
        }
        Box(modifier = Modifier.align(Alignment.TopCenter).size(64.dp).shadow(8.dp, CircleShape, spotColor = KawaiiPrimary.copy(alpha = 0.4f)).background(KawaiiPrimary, CircleShape).border(4.dp, KawaiiBgLight, CircleShape).clickable { onFabClick() }, contentAlignment = Alignment.Center) {
            Icon(Icons.Default.Add, contentDescription = "Запись", tint = Color.White, modifier = Modifier.size(32.dp))
        }
    }
}

@Composable
private fun ProfileNavItem(icon: ImageVector, label: String, isSelected: Boolean, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 4.dp).clickable { onClick() }) {
        Icon(imageVector = icon, contentDescription = label, tint = if (isSelected) KawaiiPrimary else TextMuted)
        Text(text = label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (isSelected) KawaiiPrimary else TextMuted)
    }
}

@Composable
fun PlaceholderScreen(title: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = title, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextMuted)
    }
}