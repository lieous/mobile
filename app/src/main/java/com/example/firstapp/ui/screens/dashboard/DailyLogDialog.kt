package com.example.firstapp.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.firstapp.domain.model.DayMetrics


private val VelvetPrimary = Color(0xFFEF3994)
private val VelvetSurface = Color(0xFFFCEEF5)
private val VelvetSurfaceHigh = Color(0xFFFFD1E8)
private val VelvetTextDark = Color(0xFF4A343F)
private val VelvetTextMuted = Color(0xFF896175)
private val VelvetFatColor = Color(0xFFFE88B7)
private val VelvetCarbColor = Color(0xFF88D3FE)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlushSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier
) {
    Slider(
        value = value,
        onValueChange = onValueChange,
        valueRange = valueRange,
        modifier = modifier,
        thumb = {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .shadow(6.dp, CircleShape, spotColor = VelvetPrimary.copy(alpha = 0.6f))
                    .background(Color.White, CircleShape)
                    .padding(4.dp)
                    .background(VelvetPrimary, CircleShape)
            )
        },
        track = { sliderState ->
            SliderDefaults.Track(
                sliderState = sliderState,
                modifier = Modifier.height(10.dp),
                colors = SliderDefaults.colors(
                    activeTrackColor = VelvetPrimary,
                    inactiveTrackColor = Color.White
                ),
                thumbTrackGapSize = 0.dp,
                
                drawStopIndicator = null
            )
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyLogDialog(
    initialState: DayMetrics,
    onDismiss: () -> Unit,
    onSave: (eaten: Int, burned: Int, pro: Int, fat: Int, carbs: Int) -> Unit
) {
    var eatenCalories by remember(initialState) { mutableStateOf(if (initialState.energyKcalConsumed > 0) initialState.energyKcalConsumed.toString() else "") }
    var burnedCalories by remember(initialState) { mutableStateOf(if (initialState.energyKcalBurned > 0) initialState.energyKcalBurned.toString() else "") }
    var protein by remember(initialState) { mutableStateOf(if (initialState.proteinGrams > 0) initialState.proteinGrams.toString() else "") }
    var fat by remember(initialState) { mutableStateOf(if (initialState.fatGrams > 0) initialState.fatGrams.toString() else "") }
    var carbs by remember(initialState) { mutableStateOf(if (initialState.carbGrams > 0) initialState.carbGrams.toString() else "") }

    
    val motivations = listOf("Зажги свое сияние", "Будь ярче всех!", "У тебя всё получится!", "Любовь к телу", "Продолжай цвести")
    val randomMotivation = remember { motivations.random() }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .shadow(24.dp, RoundedCornerShape(32.dp))
                .background(Color.White, RoundedCornerShape(32.dp))
                .padding(24.dp)
        ) {
            
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 24.dp)) {
                Box(modifier = Modifier.size(48.dp).background(VelvetSurfaceHigh, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Restaurant, contentDescription = null, tint = VelvetPrimary)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text("Добавить запись", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = VelvetTextDark)
                    Text("Следите за энергией и самочувствием", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = VelvetTextMuted)
                }
            }

            
            SectionHeader(title = "ПИТАНИЕ", badgeText = randomMotivation)
            Spacer(modifier = Modifier.height(16.dp))

            Column(modifier = Modifier.fillMaxWidth().background(VelvetSurface, RoundedCornerShape(24.dp)).padding(20.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                    Text("Съедено", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = VelvetTextDark)
                    EditableNumberDisplay(
                        value = eatenCalories,
                        onValueChange = { eatenCalories = it },
                        unit = "ккал",
                        fontSize = 36.sp,
                        textColor = VelvetPrimary,
                        maxLimit = 10000
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))

                BlushSlider(
                    value = eatenCalories.toFloatOrNull()?.coerceIn(0f, 15000f) ?: 0f,
                    onValueChange = { eatenCalories = it.toInt().toString() },
                    valueRange = 0f..15000f,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MacroBentoCard(modifier = Modifier.weight(1f), label = "БЕЛКИ", value = protein, onValueChange = { protein = it }, color = VelvetPrimary)
                MacroBentoCard(modifier = Modifier.weight(1f), label = "ЖИРЫ", value = fat, onValueChange = { fat = it }, color = VelvetFatColor)
                MacroBentoCard(modifier = Modifier.weight(1f), label = "УГЛЕВ", value = carbs, onValueChange = { carbs = it }, color = VelvetCarbColor)
            }

            Spacer(modifier = Modifier.height(32.dp))

            
            SectionHeader(title = "АКТИВНОСТЬ", badgeText = "Так держать!")
            Spacer(modifier = Modifier.height(16.dp))

            Column(modifier = Modifier.fillMaxWidth().background(VelvetSurface, RoundedCornerShape(24.dp)).padding(20.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                    Text("Сожжено", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = VelvetTextDark)
                    EditableNumberDisplay(
                        value = burnedCalories,
                        onValueChange = { burnedCalories = it },
                        unit = "kcal",
                        fontSize = 36.sp,
                        textColor = VelvetPrimary,
                        maxLimit = 10000
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))

                BlushSlider(
                    value = burnedCalories.toFloatOrNull()?.coerceIn(0f, 15000f) ?: 0f,
                    onValueChange = { burnedCalories = it.toInt().toString() },
                    valueRange = 0f..15000f,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            
            Button(
                onClick = { onSave(eatenCalories.toIntOrNull() ?: 0, burnedCalories.toIntOrNull() ?: 0, protein.toIntOrNull() ?: 0, fat.toIntOrNull() ?: 0, carbs.toIntOrNull() ?: 0) },
                modifier = Modifier.fillMaxWidth().height(64.dp).shadow(12.dp, RoundedCornerShape(50), spotColor = VelvetPrimary.copy(alpha = 0.5f)),
                colors = ButtonDefaults.buttonColors(containerColor = VelvetPrimary),
                shape = RoundedCornerShape(50)
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Сохранить в журнал", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@Composable
fun EditableNumberDisplay(
    value: String,
    onValueChange: (String) -> Unit,
    unit: String,
    fontSize: TextUnit,
    textColor: Color,
    maxLimit: Int
) {
    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.End) {
        BasicTextField(
            value = value,
            onValueChange = { newText ->
                val digits = newText.filter { it.isDigit() }.trimStart('0')
                if (digits.isEmpty()) onValueChange("")
                else if ((digits.toLongOrNull() ?: 0L) <= maxLimit) onValueChange(digits)
            },
            textStyle = TextStyle(fontSize = fontSize, fontWeight = FontWeight.ExtraBold, color = textColor, textAlign = TextAlign.End),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            cursorBrush = SolidColor(textColor),
            modifier = Modifier.weight(1f, fill = false).alignByBaseline(),
            decorationBox = { innerTextField ->
                Box(contentAlignment = Alignment.BottomEnd) {
                    if (value.isEmpty()) {
                        Text("0", style = TextStyle(fontSize = fontSize, fontWeight = FontWeight.ExtraBold, color = textColor.copy(alpha = 0.3f), textAlign = TextAlign.End))
                    }
                    innerTextField()
                }
            }
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = unit, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = VelvetTextMuted, modifier = Modifier.alignByBaseline())
    }
}

@Composable
fun MacroBentoCard(modifier: Modifier, label: String, value: String, onValueChange: (String) -> Unit, color: Color) {
    Column(
        modifier = modifier.background(VelvetSurface, RoundedCornerShape(20.dp)).padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = VelvetTextMuted)
        EditableNumberDisplay(value = value, onValueChange = onValueChange, unit = "г", fontSize = 24.sp, textColor = VelvetTextDark, maxLimit = 999)
        Spacer(modifier = Modifier.height(8.dp))
        Box(modifier = Modifier.fillMaxWidth().height(4.dp).background(Color.White, RoundedCornerShape(50))) {
            val progress = (value.toFloatOrNull() ?: 0f) / 100f
            Box(modifier = Modifier.fillMaxWidth(fraction = progress.coerceIn(0f, 1f)).fillMaxHeight().background(color, RoundedCornerShape(50)))
        }
    }
}

@Composable
fun SectionHeader(title: String, badgeText: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = VelvetPrimary, letterSpacing = 1.sp)
        Box(modifier = Modifier.background(VelvetSurfaceHigh.copy(alpha = 0.5f), RoundedCornerShape(50)).padding(horizontal = 12.dp, vertical = 6.dp)) {
            Text(badgeText, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = VelvetTextDark)
        }
    }
}