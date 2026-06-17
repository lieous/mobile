package com.example.firstapp.ui.screens.diary

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.androidx.compose.koinViewModel

import com.example.firstapp.domain.model.Symptom
import com.example.firstapp.domain.model.Mood 
import com.example.firstapp.ui.viewmodel.DiaryViewModel


private val DiaryPrimary = Color(0xFFEF3994)
private val DiaryBgLight = Color(0xFFF8F6F7)
private val DiaryTextDark = Color(0xFF2D1622)
private val DiaryTextMuted = Color(0xFF896175)

@Composable
fun DiaryRoute(
    date: String,
    viewModel: DiaryViewModel = koinViewModel(),
    onBackClick: () -> Unit
) {
    LaunchedEffect(date) {
        viewModel.loadDate(date)
    }

    val state by viewModel.uiState.collectAsState()
    val allSymptoms by viewModel.allSymptoms.collectAsState()
    val activeSymptomIds by viewModel.activeSymptomIds.collectAsState()

    
    val availableMoods by viewModel.availableMoods.collectAsState()

    var currentText by remember(state.diaryText) { mutableStateOf(state.diaryText ?: "") }

    DiaryScreen(
        date = date,
        mood = state.moodEmotion,
        availableMoods = availableMoods, 
        allSymptoms = allSymptoms,
        activeSymptomIds = activeSymptomIds,
        diaryText = currentText,
        onTextChange = { currentText = it },
        onMoodSelect = { viewModel.setMood(it) },
        onSymptomToggle = { id -> viewModel.toggleSymptom(id) },
        onSaveClick = {
            viewModel.saveDiaryText(currentText)
            onBackClick()
        },
        onBackClick = onBackClick
    )
}

@Composable
fun DiaryScreen(
    date: String,
    mood: String?,
    allSymptoms: List<Symptom>,
    availableMoods: List<Mood>, 
    activeSymptomIds: List<Long>,
    diaryText: String,
    onTextChange: (String) -> Unit,
    onMoodSelect: (String) -> Unit,
    onSymptomToggle: (Long) -> Unit,
    onSaveClick: () -> Unit,
    onBackClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DiaryBgLight)
    ) {
        DiaryBackgroundDecorations()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 100.dp)
        ) {
            DiaryHeader(onBackClick)
            DiaryDateBanner(date)
            Spacer(modifier = Modifier.height(24.dp))

            MoodSection(
                availableMoods = availableMoods,
                selectedMood = mood,
                onMoodSelect = onMoodSelect
            )
            Spacer(modifier = Modifier.height(24.dp))

            SymptomsSection(allSymptoms = allSymptoms, activeSymptomIds = activeSymptomIds, onSymptomToggle = onSymptomToggle)
            Spacer(modifier = Modifier.height(24.dp))

            DiaryEntryArea(text = diaryText, onTextChange = onTextChange)
            Spacer(modifier = Modifier.height(40.dp))
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(24.dp)
        ) {
            Button(
                onClick = onSaveClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .shadow(16.dp, RoundedCornerShape(50), spotColor = DiaryPrimary.copy(alpha = 0.4f)),
                colors = ButtonDefaults.buttonColors(containerColor = DiaryPrimary),
                shape = RoundedCornerShape(50)
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Сохранить воспоминание", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}



@Composable
private fun DiaryBackgroundDecorations() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawCircle(color = DiaryPrimary.copy(alpha = 0.05f), radius = 300f, center = Offset(100f, 100f))
        drawCircle(color = DiaryPrimary.copy(alpha = 0.05f), radius = 400f, center = Offset(size.width, size.height - 200f))
    }
}

@Composable
private fun DiaryHeader(onBackClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBackClick,
            modifier = Modifier.size(40.dp).background(Color.White, CircleShape)
        ) {
            Icon(Icons.Rounded.ArrowBackIosNew, contentDescription = "Назад", tint = DiaryPrimary, modifier = Modifier.size(18.dp))
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(modifier = Modifier.background(DiaryPrimary.copy(alpha = 0.1f), RoundedCornerShape(50)).padding(horizontal = 12.dp, vertical = 4.dp)) {
                Text("НОВАЯ ЗАПИСЬ", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = DiaryPrimary, letterSpacing = 1.sp)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text("Воспоминание дня", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = DiaryTextDark)
        }

        Box(modifier = Modifier.size(40.dp))
    }
}

@Composable
private fun DiaryDateBanner(date: String) {
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Row(
            modifier = Modifier
                .shadow(elevation = 10.dp, shape = RoundedCornerShape(50), spotColor = DiaryPrimary.copy(alpha = 0.2f))
                .background(Color.White, RoundedCornerShape(50))
                .border(1.dp, DiaryPrimary.copy(alpha = 0.2f), RoundedCornerShape(50))
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.CalendarToday, contentDescription = null, tint = DiaryPrimary, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(date, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DiaryTextDark)
        }
    }
}

private fun getMoodIcon(moodId: String): ImageVector {
    return when (moodId) {
        "happy" -> Icons.Rounded.SentimentVerySatisfied
        "radiant" -> Icons.Rounded.Celebration
        "neutral" -> Icons.Rounded.SentimentSatisfied
        "sad" -> Icons.Rounded.Cloud
        "sleepy" -> Icons.Rounded.Bedtime
        "anxious" -> Icons.Rounded.Waves 
        else -> Icons.Rounded.SentimentNeutral
    }
}

@Composable
private fun MoodSection(
    availableMoods: List<Mood>,
    selectedMood: String?,
    onMoodSelect: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        PaddingHeader("Как вы себя чувствуете?", Icons.Rounded.AutoAwesome)
        Spacer(modifier = Modifier.height(16.dp))

        LazyRow(contentPadding = PaddingValues(horizontal = 24.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            items(availableMoods) { mood ->
                MoodItem(
                    name = mood.label,
                    icon = getMoodIcon(mood.id),
                    isSelected = mood.id == selectedMood,
                    onClick = { onMoodSelect(mood.id) }
                )
            }
        }
    }
}

@Composable
private fun MoodItem(name: String, icon: ImageVector, isSelected: Boolean, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onClick() }) {
        Box(
            modifier = Modifier.size(64.dp).shadow(if (isSelected) 8.dp else 0.dp, CircleShape, spotColor = DiaryPrimary.copy(alpha = 0.3f))
                .background(if (isSelected) DiaryPrimary else DiaryPrimary.copy(alpha = 0.1f), CircleShape)
                .border(if (isSelected) 4.dp else 0.dp, if (isSelected) DiaryPrimary.copy(alpha = 0.2f) else Color.Transparent, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (isSelected) {
                Box(modifier = Modifier.matchParentSize().padding(2.dp).border(2.dp, Color.White, CircleShape))
            }
            Icon(icon, contentDescription = null, tint = if (isSelected) Color.White else DiaryPrimary, modifier = Modifier.size(32.dp))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(name, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium, color = if (isSelected) DiaryPrimary else DiaryTextMuted)
    }
}
fun getSymptomIcon(iconName: String): ImageVector {
    return when(iconName) {
        "ic_headache" -> Icons.Outlined.HeadsetOff
        "ic_fatigue" -> Icons.Outlined.DarkMode
        "ic_nausea" -> Icons.Outlined.Sick
        "ic_cramps" -> Icons.Outlined.HeartBroken
        else -> Icons.Outlined.MedicalServices
    }
}

@Composable
private fun SymptomsSection(
    allSymptoms: List<Symptom>,
    activeSymptomIds: List<Long>,
    onSymptomToggle: (Long) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        PaddingHeader("Есть симптомы?", Icons.Rounded.MedicalServices)
        Spacer(modifier = Modifier.height(16.dp))

        LazyRow(contentPadding = PaddingValues(horizontal = 24.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(allSymptoms) { dict ->
                val isSelected = activeSymptomIds.contains(dict.id)
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isSelected) DiaryPrimary else Color.White,
                    border = BorderStroke(2.dp, DiaryPrimary.copy(alpha = if (isSelected) 1f else 0.1f)),
                    modifier = Modifier.height(40.dp).clickable { onSymptomToggle(dict.id) }
                ) {
                    Row(modifier = Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(getSymptomIcon(dict.iconName), contentDescription = null, tint = if (isSelected) Color.White else DiaryTextMuted, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(dict.name, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (isSelected) Color.White else DiaryTextMuted)
                    }
                }
            }
        }
    }
}

@Composable
private fun DiaryEntryArea(text: String, onTextChange: (String) -> Unit) {
    val maxChars = 500
    val scrollState = rememberScrollState()

    Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).height(300.dp)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp)
                .background(DiaryBgLight, RoundedCornerShape(20.dp))
                .drawDashedBorder(color = DiaryPrimary.copy(alpha = 0.3f), strokeWidth = 2.dp, cornerRadius = 20.dp, dashLength = 10.dp, gapLength = 10.dp)
                .padding(20.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Дорогой дневник...", color = DiaryPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.height(1.dp).weight(1f).background(DiaryPrimary.copy(alpha = 0.2f)))
                }

                Spacer(modifier = Modifier.height(16.dp))

                BasicTextField(
                    value = text,
                    onValueChange = { newText ->
                        if (newText.length <= maxChars) {
                            onTextChange(newText)
                        }
                    },
                    textStyle = TextStyle(fontSize = 18.sp, color = DiaryTextDark, lineHeight = 26.sp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(scrollState)
                        .kawaiiScrollbar(scrollState),
                    decorationBox = { innerTextField ->
                        if (text.isEmpty()) {
                            Text("Что заставило тебя улыбнуться сегодня?", color = DiaryTextMuted.copy(alpha = 0.5f), fontSize = 18.sp, lineHeight = 26.sp)
                        }
                        innerTextField()
                    }
                )

                Divider(color = DiaryPrimary.copy(alpha = 0.1f), thickness = 1.dp, modifier = Modifier.padding(vertical = 12.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DiaryIconButton(Icons.Outlined.Image)
                        DiaryIconButton(Icons.Outlined.StickyNote2)
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        val wordsCount = if (text.isBlank()) 0 else text.trim().split("\\s+".toRegex()).size
                        Text("$wordsCount СЛОВ", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = DiaryTextMuted)
                        Text("${text.length}/$maxChars СИМВ.", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (text.length == maxChars) Color.Red else DiaryTextMuted)
                    }
                }
            }
        }

        Box(
            modifier = Modifier.align(Alignment.TopEnd).size(40.dp)
                .shadow(8.dp, CircleShape, spotColor = DiaryPrimary.copy(alpha = 0.2f))
                .background(Color.White, CircleShape)
                .border(1.dp, DiaryPrimary.copy(alpha = 0.2f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Favorite, contentDescription = null, tint = DiaryPrimary, modifier = Modifier.size(20.dp))
        }
    }
}

fun Modifier.kawaiiScrollbar(
    state: ScrollState,
    width: Dp = 4.dp,
    thumbHeight: Dp = 40.dp,
    thumbColor: Color = Color(0xFFEF3994).copy(alpha = 0.4f)
): Modifier = drawWithContent {
    drawContent()
    if (state.maxValue > 0) {
        val thumbHeightPx = thumbHeight.toPx()
        val scrollFraction = state.value.toFloat() / state.maxValue
        val thumbY = scrollFraction * (size.height - thumbHeightPx)
        drawRoundRect(
            color = thumbColor,
            topLeft = Offset(x = size.width - width.toPx() - 4.dp.toPx(), y = thumbY),
            size = Size(width.toPx(), thumbHeightPx),
            cornerRadius = CornerRadius(width.toPx() / 2, width.toPx() / 2)
        )
    }
}

@Composable
private fun PaddingHeader(title: String, icon: ImageVector) {
    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DiaryTextDark)
        Icon(icon, contentDescription = null, tint = DiaryPrimary)
    }
}

@Composable
private fun DiaryIconButton(icon: ImageVector) {
    Box(modifier = Modifier.size(36.dp).border(1.dp, DiaryPrimary.copy(alpha = 0.1f), CircleShape).background(Color.White, CircleShape), contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = null, tint = DiaryPrimary, modifier = Modifier.size(18.dp))
    }
}

fun Modifier.drawDashedBorder(color: Color, strokeWidth: Dp, cornerRadius: Dp, dashLength: Dp, gapLength: Dp) = this.drawBehind {
    drawRoundRect(color = color, cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx()), style = Stroke(width = strokeWidth.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(dashLength.toPx(), gapLength.toPx()), 0f)))
}