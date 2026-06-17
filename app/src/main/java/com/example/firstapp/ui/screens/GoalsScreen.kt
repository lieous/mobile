package com.example.firstapp.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.androidx.compose.koinViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import com.example.firstapp.domain.model.Goal
import com.example.firstapp.ui.viewmodel.GoalsViewModel
import com.example.firstapp.utils.DateUtils


private val GoalsPrimary = Color(0xFFEF3994)
private val GoalsBgLight = Color(0xFFFCF8FA)
private val GoalsTextDark = Color(0xFF2D1622)
private val GoalsTextMuted = Color(0xFF896175)

@Composable
fun GoalsRoute(
    viewModel: GoalsViewModel = koinViewModel()
) {
    val dailyGoals by viewModel.dailyGoals.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()

    var showTimedDialog by remember { mutableStateOf(false) }
    var showFlexibleDialog by remember { mutableStateOf(false) }
    var goalToEdit by remember { mutableStateOf<Goal?>(null) }

    val timelineGoals = dailyGoals.filter { it.time != null }.sortedBy { it.time }
    val flexibleGoals = dailyGoals.filter { it.time == null }

    Box(modifier = Modifier.fillMaxSize()) {
        GoalsScreen(
            selectedDate = selectedDate,
            timelineGoals = timelineGoals,
            flexibleGoals = flexibleGoals,
            onDateSelected = { viewModel.selectDate(it) },
            onAddTimedGoalClick = { showTimedDialog = true },
            onAddFlexibleGoalClick = { showFlexibleDialog = true },
            onToggleGoal = { goal -> viewModel.toggleDailyGoal(goal) },
            onEditGoal = { goal -> goalToEdit = goal },
            onDeleteGoal = { id -> viewModel.deleteGoal(id) }
        )

        if (showTimedDialog) {
            AddTimedGoalDialog(
                onDismiss = { showTimedDialog = false },
                onSave = { title, time ->
                    viewModel.addDailyGoal(title, time)
                    showTimedDialog = false
                }
            )
        }

        if (showFlexibleDialog) {
            AddFlexibleGoalDialog(
                onDismiss = { showFlexibleDialog = false },
                onSave = { title ->
                    viewModel.addDailyGoal(title, null)
                    showFlexibleDialog = false
                }
            )
        }

        goalToEdit?.let { goal ->
            EditGoalDialog(
                goal = goal,
                onDismiss = { goalToEdit = null },
                onSave = { updatedGoal ->
                    viewModel.updateGoal(updatedGoal)
                    goalToEdit = null
                }
            )
        }
    }
}

@Composable
fun GoalsScreen(
    selectedDate: String,
    timelineGoals: List<Goal>,
    flexibleGoals: List<Goal>,
    onDateSelected: (String) -> Unit,
    onAddTimedGoalClick: () -> Unit,
    onAddFlexibleGoalClick: () -> Unit,
    onToggleGoal: (Goal) -> Unit,
    onEditGoal: (Goal) -> Unit,
    onDeleteGoal: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GoalsBgLight)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 120.dp)
    ) {
        GoalsHeader()
        Spacer(modifier = Modifier.height(16.dp))

        GoalsCalendarScroller(selectedDate = selectedDate, onDateSelected = onDateSelected)
        Spacer(modifier = Modifier.height(16.dp))

        DailyTimelineView(
            selectedDate = selectedDate,
            timelineGoals = timelineGoals,
            flexibleGoals = flexibleGoals,
            onAddTimedGoalClick = onAddTimedGoalClick,
            onAddFlexibleGoalClick = onAddFlexibleGoalClick,
            onToggleGoal = onToggleGoal,
            onEditGoal = onEditGoal,
            onDeleteGoal = onDeleteGoal
        )
    }
}

@Composable
private fun GoalsHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 32.dp, start = 24.dp, end = 24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier.size(40.dp).background(GoalsPrimary.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = GoalsPrimary)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text("Мои цели", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = GoalsTextDark)
        }
    }
}

@Composable
fun GoalsCalendarScroller(
    selectedDate: String,
    onDateSelected: (String) -> Unit
) {
    val weekDays = remember { DateUtils.getCurrentWeekDays() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            
            .padding(start = 24.dp, end = 24.dp, bottom = 15.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        weekDays.forEach { dayModel ->
            val isSelected = dayModel.fullDate == selectedDate
            Column(
                modifier = Modifier
                    .width(64.dp).height(88.dp)
                    .shadow(if (isSelected) 15.dp else 5.dp, RoundedCornerShape(32.dp), spotColor = if (isSelected) GoalsPrimary.copy(alpha = 0.5f) else Color.Gray.copy(alpha = 0.1f))
                    .background(Color.White, RoundedCornerShape(32.dp))
                    .border(2.dp, if (isSelected) GoalsPrimary else Color.Transparent, RoundedCornerShape(32.dp))
                    .clickable { onDateSelected(dayModel.fullDate) },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(dayModel.dayName.uppercase(), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (isSelected) GoalsPrimary else GoalsTextMuted.copy(alpha = 0.5f))
                Text(dayModel.dayNumber, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = if (isSelected) GoalsPrimary else GoalsTextDark)
            }
        }
    }
}

enum class TimelineStatus { Done, Active, Future }

@Composable
private fun DailyTimelineView(
    selectedDate: String,
    timelineGoals: List<Goal>,
    flexibleGoals: List<Goal>,
    onAddTimedGoalClick: () -> Unit,
    onAddFlexibleGoalClick: () -> Unit,
    onToggleGoal: (Goal) -> Unit,
    onEditGoal: (Goal) -> Unit,
    onDeleteGoal: (String) -> Unit
) {
    val parsedDate = try { LocalDate.parse(selectedDate) } catch (e: Exception) { LocalDate.now() }
    val dayName = parsedDate.dayOfWeek.getDisplayName(TextStyle.FULL, java.util.Locale("ru"))
    val formattedDate = parsedDate.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))

    val titleGreeting = "Чудесная $dayName"

    val total = timelineGoals.size + flexibleGoals.size
    val completed = (timelineGoals.count { it.isCompleted } + flexibleGoals.count { it.isCompleted })
    val progressPercent = if (total > 0) ((completed.toFloat() / total) * 100).toInt() else 0

    Column(modifier = Modifier.padding(horizontal = 24.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column {
                Text(titleGreeting, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = GoalsTextDark)
                Spacer(modifier = Modifier.height(2.dp))
                Text(formattedDate, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = GoalsTextMuted)
            }
            Surface(color = GoalsPrimary.copy(alpha = 0.15f), shape = RoundedCornerShape(50)) {
                Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = GoalsPrimary, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("$progressPercent% СДЕЛАНО", color = GoalsPrimary, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Column(
            modifier = Modifier.fillMaxWidth().drawBehind {
                val lineX = 12.dp.toPx()
                drawLine(color = GoalsPrimary.copy(alpha = 0.3f), start = Offset(lineX, 12.dp.toPx()), end = Offset(lineX, size.height - 48.dp.toPx()), strokeWidth = 2.dp.toPx())
            }
        ) {
            if (timelineGoals.isEmpty()) {
                Text("Нет запланированных задач.", color = GoalsTextMuted.copy(alpha = 0.7f), fontStyle = FontStyle.Italic, modifier = Modifier.padding(start = 40.dp))
                Spacer(modifier = Modifier.height(24.dp))
            } else {
                timelineGoals.forEach { goal ->
                    val status = if (goal.isCompleted) TimelineStatus.Done else TimelineStatus.Active
                    TimelineItem(
                        time = goal.time ?: "", title = goal.title, status = status,
                        onToggle = { onToggleGoal(goal) },
                        onEdit = { onEditGoal(goal) },
                        onDelete = { onDeleteGoal(goal.id) }
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
            TimelineAddButton(onClick = onAddTimedGoalClick)
        }

        Spacer(modifier = Modifier.height(40.dp))

        FlexibleGoalsSection(
            flexibleGoals = flexibleGoals,
            onToggleGoal = onToggleGoal,
            onAddGoalClick = onAddFlexibleGoalClick,
            onEditGoal = onEditGoal,
            onDeleteGoal = onDeleteGoal
        )
    }
}

@Composable
private fun TimelineItem(
    time: String, title: String, status: TimelineStatus,
    onToggle: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Box(modifier = Modifier.width(24.dp).padding(top = 16.dp), contentAlignment = Alignment.TopCenter) {
            when (status) {
                TimelineStatus.Done -> Box(modifier = Modifier.size(24.dp).background(Color.White, CircleShape).border(2.dp, GoalsPrimary, CircleShape), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Check, contentDescription = null, tint = GoalsPrimary, modifier = Modifier.size(14.dp)) }
                TimelineStatus.Active -> Box(modifier = Modifier.size(24.dp).shadow(12.dp, CircleShape, spotColor = GoalsPrimary.copy(alpha = 0.5f)).background(GoalsPrimary, CircleShape).border(2.dp, Color.White, CircleShape), contentAlignment = Alignment.Center) { Box(modifier = Modifier.size(6.dp).background(Color.White, CircleShape)) }
                TimelineStatus.Future -> Box(modifier = Modifier.size(24.dp).background(Color(0xFFFCEEF5), CircleShape).border(2.dp, Color.White, CircleShape), contentAlignment = Alignment.Center) { Box(modifier = Modifier.size(6.dp).background(Color(0xFFFFB0CC), CircleShape)) }
            }
        }
        Spacer(modifier = Modifier.width(16.dp))
        Card(
            modifier = Modifier.weight(1f).clickable(onClick = onToggle).shadow(8.dp, RoundedCornerShape(20.dp), spotColor = GoalsPrimary.copy(alpha = 0.1f)),
            shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = if (status == TimelineStatus.Done) Color(0xFFFCEEF5) else Color.White)
        ) {
            Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                if (status == TimelineStatus.Done) Box(modifier = Modifier.width(4.dp).fillMaxHeight().background(GoalsPrimary))
                Column(modifier = Modifier.padding(16.dp).weight(1f)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(time, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GoalsPrimary, letterSpacing = 1.sp)

                        Box {
                            IconButton(onClick = { menuExpanded = true }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Rounded.MoreHoriz, contentDescription = "Options", tint = GoalsTextMuted.copy(alpha = 0.5f))
                            }
                            DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                                DropdownMenuItem(text = { Text("Редактировать") }, onClick = { menuExpanded = false; onEdit() })
                                DropdownMenuItem(text = { Text("Удалить", color = Color.Red) }, onClick = { menuExpanded = false; onDelete() })
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = GoalsTextDark, textDecoration = if (status == TimelineStatus.Done) TextDecoration.LineThrough else TextDecoration.None)
                }
            }
        }
    }
}

@Composable
private fun FlexibleGoalsSection(
    flexibleGoals: List<Goal>,
    onToggleGoal: (Goal) -> Unit,
    onAddGoalClick: () -> Unit,
    onEditGoal: (Goal) -> Unit,
    onDeleteGoal: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = GoalsPrimary, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("ГИБКИЕ ЦЕЛИ", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF9D3B67), letterSpacing = 1.sp)
        }
        Spacer(modifier = Modifier.height(20.dp))

        flexibleGoals.forEachIndexed { index, goal ->
            val isEven = index % 2 == 0
            StickyNoteCard(
                text = goal.title, isCompleted = goal.isCompleted,
                rotation = if (isEven) 1f else -2f,
                bgColor = if (isEven) Color(0xFFFEFCE8) else Color(0xFFFDF2F8),
                borderColor = if (isEven) Color(0xFFFEF08A) else Color(0xFFFBCFE8),
                pinColor = if (isEven) Color(0xFFFACC15) else Color(0xFFF472B6),
                onClick = { onToggleGoal(goal) },
                onEdit = { onEditGoal(goal) },
                onDelete = { onDeleteGoal(goal.id) }
            )
            Spacer(modifier = Modifier.height(20.dp))
        }
        AddGoalDashedButton(onClick = onAddGoalClick)
    }
}

@Composable
private fun StickyNoteCard(
    text: String, isCompleted: Boolean, rotation: Float, bgColor: Color, borderColor: Color, pinColor: Color,
    onClick: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp).rotate(rotation).shadow(4.dp, RoundedCornerShape(4.dp), spotColor = Color.Black.copy(alpha = 0.1f)).clickable { onClick() },
        shape = RoundedCornerShape(4.dp), colors = CardDefaults.cardColors(containerColor = bgColor)
    ) {
        Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            Box(modifier = Modifier.fillMaxHeight().width(8.dp).background(borderColor))
            Column(modifier = Modifier.padding(16.dp).weight(1f)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                    Icon(Icons.Rounded.PushPin, contentDescription = "Закрепить", tint = pinColor, modifier = Modifier.size(24.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isCompleted) {
                            Box(modifier = Modifier.size(24.dp).background(GoalsPrimary, CircleShape), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp)) }
                        } else {
                            Box(modifier = Modifier.size(24.dp).border(1.5.dp, Color.Gray.copy(alpha = 0.5f), CircleShape))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Box {
                            IconButton(onClick = { menuExpanded = true }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Rounded.MoreVert, contentDescription = "Options", tint = GoalsTextMuted.copy(alpha = 0.7f))
                            }
                            DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                                DropdownMenuItem(text = { Text("Редактировать") }, onClick = { menuExpanded = false; onEdit() })
                                DropdownMenuItem(text = { Text("Удалить", color = Color.Red) }, onClick = { menuExpanded = false; onDelete() })
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = text, fontSize = 16.sp, fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic, color = if (isCompleted) GoalsTextMuted.copy(alpha = 0.6f) else GoalsTextDark, textDecoration = if (isCompleted) TextDecoration.LineThrough else TextDecoration.None)
            }
        }
    }
}

@Composable
private fun TimelineAddButton(onClick: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 8.dp).alpha(0.8f), verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.width(24.dp).height(40.dp).drawBehind { drawLine(color = GoalsPrimary.copy(alpha = 0.4f), start = Offset(size.width / 2, 0f), end = Offset(size.width / 2, size.height), strokeWidth = 2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)) }, contentAlignment = Alignment.Center) {
            Box(modifier = Modifier.size(24.dp).background(GoalsBgLight, CircleShape).border(1.5.dp, GoalsPrimary.copy(alpha = 0.5f), CircleShape), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Add, contentDescription = "Добавить задачу по времени", tint = GoalsPrimary, modifier = Modifier.size(16.dp)) }
        }
        Spacer(modifier = Modifier.width(16.dp))
        Text(text = "Добавить задачу...", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = GoalsPrimary.copy(alpha = 0.7f), fontStyle = FontStyle.Italic)
    }
}

@Composable
private fun AddGoalDashedButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 4.dp).clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick).drawBehind { drawRoundRect(color = GoalsPrimary.copy(alpha = 0.3f), style = Stroke(width = 4.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 20f), 0f)), cornerRadius = CornerRadius(16.dp.toPx())) }.background(GoalsPrimary.copy(alpha = 0.03f)),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Add, contentDescription = "Add Goal", tint = GoalsPrimary.copy(alpha = 0.8f), modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Добавить стикер...", color = GoalsPrimary.copy(alpha = 0.8f), fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }
}

@Composable
fun AddTimedGoalDialog(onDismiss: () -> Unit, onSave: (title: String, time: String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    var isTimeError by remember { mutableStateOf(false) }

    val timeRegex = "^([01]?[0-9]|2[0-3]):[0-5][0-9]$".toRegex()

    AlertDialog(
        onDismissRequest = onDismiss, containerColor = Color.White, shape = RoundedCornerShape(24.dp),
        title = { Text("Новая задача в расписании", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Описание задачи") }, shape = RoundedCornerShape(16.dp))
                OutlinedTextField(
                    value = time, onValueChange = { time = it; isTimeError = !it.matches(timeRegex) },
                    label = { Text("Время") }, placeholder = { Text("09:00") },
                    isError = time.isNotEmpty() && isTimeError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    supportingText = { if (time.isNotEmpty() && isTimeError) Text("Используйте формат ЧЧ:ММ (например, 14:30)", color = Color.Red) },
                    shape = RoundedCornerShape(16.dp)
                )
            }
        },
        confirmButton = { Button(onClick = { if (title.isNotBlank() && time.matches(timeRegex)) onSave(title, time) }, colors = ButtonDefaults.buttonColors(GoalsPrimary)) { Text("Добавить") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена", color = Color.Gray) } }
    )
}

@Composable
fun AddFlexibleGoalDialog(onDismiss: () -> Unit, onSave: (title: String) -> Unit) {
    var title by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss, containerColor = Color.White, shape = RoundedCornerShape(24.dp),
        title = { Text("Новый стикер", fontWeight = FontWeight.Bold) },
        text = {
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Описание цели") }, shape = RoundedCornerShape(16.dp))
        },
        confirmButton = { Button(onClick = { if (title.isNotBlank()) onSave(title) }, colors = ButtonDefaults.buttonColors(GoalsPrimary)) { Text("Добавить") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена", color = Color.Gray) } }
    )
}

@Composable
fun EditGoalDialog(goal: Goal, onDismiss: () -> Unit, onSave: (Goal) -> Unit) {
    var title by remember { mutableStateOf(goal.title) }
    var time by remember { mutableStateOf(goal.time ?: "") }
    var isTimeError by remember { mutableStateOf(false) }

    val isTimed = goal.time != null
    val timeRegex = "^([01]?[0-9]|2[0-3]):[0-5][0-9]$".toRegex()

    AlertDialog(
        onDismissRequest = onDismiss, containerColor = Color.White, shape = RoundedCornerShape(24.dp),
        title = { Text("Редактировать задачу", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Описание задачи") }, shape = RoundedCornerShape(16.dp))
                if (isTimed) {
                    OutlinedTextField(
                        value = time, onValueChange = { time = it; isTimeError = !it.matches(timeRegex) },
                        label = { Text("Время") }, isError = time.isNotEmpty() && isTimeError,
                        supportingText = { if (time.isNotEmpty() && isTimeError) Text("Используйте формат ЧЧ:ММ", color = Color.Red) }, shape = RoundedCornerShape(16.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank() && (!isTimed || time.matches(timeRegex))) {
                        onSave(goal.copy(title = title, time = if (isTimed) time else null))
                    }
                },
                colors = ButtonDefaults.buttonColors(GoalsPrimary)
            ) { Text("Сохранить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена", color = Color.Gray) } }
    )
}