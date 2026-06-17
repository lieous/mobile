package com.example.firstapp.ui.screens.dashboard

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties


private val VelvetPrimary = Color(0xFFEF3994)
private val VelvetSurface = Color(0xFFFCEEF5)
private val VelvetSurfaceHigh = Color(0xFFFFD1E8)
private val VelvetTextDark = Color(0xFF4A343F)
private val VelvetTextMuted = Color(0xFF896175)

@Composable
fun SleepLogDialog(
    onDismiss: () -> Unit,
    onSave: (sleepMinutes: Int) -> Unit
) {
    
    var sleepHour by remember { mutableIntStateOf(10) }
    var sleepMinute by remember { mutableIntStateOf(30) }
    var sleepAmPm by remember { mutableStateOf("PM") }

    
    var wakeHour by remember { mutableIntStateOf(7) }
    var wakeMinute by remember { mutableIntStateOf(0) }
    var wakeAmPm by remember { mutableStateOf("AM") }

    
    val totalSleepMinutes = remember(sleepHour, sleepMinute, sleepAmPm, wakeHour, wakeMinute, wakeAmPm) {
        calculateTotalSleep(sleepHour, sleepMinute, sleepAmPm, wakeHour, wakeMinute, wakeAmPm)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .background(Color.White, RoundedCornerShape(32.dp))
                .padding(24.dp)
        ) {
            
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 24.dp)) {
                Box(modifier = Modifier.size(48.dp).background(VelvetSurfaceHigh, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Bedtime, contentDescription = null, tint = VelvetPrimary)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text("Приятных снов", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = VelvetTextDark)
                    Text("Когда вы ложились и просыпались?", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = VelvetTextMuted)
                }
            }

            
            TimePickerSection(
                title = "Время сна",
                icon = Icons.Rounded.Bedtime,
                hour = sleepHour, onHourChange = { sleepHour = it },
                minute = sleepMinute, onMinuteChange = { sleepMinute = it },
                amPm = sleepAmPm, onAmPmChange = { sleepAmPm = it }
            )

            Spacer(modifier = Modifier.height(24.dp))

            
            TimePickerSection(
                title = "Подъем",
                icon = Icons.Rounded.LightMode,
                hour = wakeHour, onHourChange = { wakeHour = it },
                minute = wakeMinute, onMinuteChange = { wakeMinute = it },
                amPm = wakeAmPm, onAmPmChange = { wakeAmPm = it }
            )

            Spacer(modifier = Modifier.height(24.dp))

            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(VelvetSurfaceHigh.copy(alpha = 0.5f), RoundedCornerShape(50))
                    .border(1.dp, VelvetPrimary.copy(alpha = 0.1f), RoundedCornerShape(50))
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                val h = totalSleepMinutes / 60
                val m = totalSleepMinutes % 60
                Text(
                    text = "Всего сна: ${h}ч ${m}мин",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = VelvetPrimary
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            
            Button(
                onClick = { onSave(totalSleepMinutes) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp) 
                    .shadow(12.dp, RoundedCornerShape(50), spotColor = VelvetPrimary.copy(alpha = 0.5f)),
                colors = ButtonDefaults.buttonColors(containerColor = VelvetPrimary),
                shape = RoundedCornerShape(50)
            ) {
                Icon(Icons.Rounded.Favorite, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Сохранить запись", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@Composable
fun TimePickerSection(
    title: String, icon: androidx.compose.ui.graphics.vector.ImageVector,
    hour: Int, onHourChange: (Int) -> Unit,
    minute: Int, onMinuteChange: (Int) -> Unit,
    amPm: String, onAmPmChange: (String) -> Unit
) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 8.dp, start = 8.dp)) {
            Icon(icon, contentDescription = null, tint = VelvetPrimary, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(title.uppercase(), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = VelvetTextMuted, letterSpacing = 1.sp)
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp)) 
                .background(VelvetSurface)
                .height(140.dp)
        ) {
            
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                
                ScrollableWheel(
                    value = hour, onValueChange = onHourChange,
                    items = (1..12).toList(),
                    itemLabel = { it.toString().padStart(2, '0') }
                )

                Text(":", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = VelvetPrimary.copy(alpha = 0.4f), modifier = Modifier.padding(bottom = 4.dp))

                
                ScrollableWheel(
                    value = minute, onValueChange = onMinuteChange,
                    items = (0..59 step 5).toList(),
                    itemLabel = { it.toString().padStart(2, '0') }
                )

                
                ScrollableWheel(
                    value = amPm, onValueChange = onAmPmChange,
                    items = listOf("AM", "PM"),
                    itemLabel = { it }
                )
            }

            
            Box(modifier = Modifier.fillMaxWidth().height(40.dp).align(Alignment.TopCenter).background(Brush.verticalGradient(listOf(VelvetSurface, Color.Transparent))))
            Box(modifier = Modifier.fillMaxWidth().height(40.dp).align(Alignment.BottomCenter).background(Brush.verticalGradient(listOf(Color.Transparent, VelvetSurface))))
        }
    }
}


@OptIn(ExperimentalFoundationApi::class)
@Composable
fun <T> ScrollableWheel(
    items: List<T>,
    value: T,
    onValueChange: (T) -> Unit,
    itemLabel: (T) -> String
) {
    val listState = rememberLazyListState()
    val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)

    
    LaunchedEffect(value) {
        val index = items.indexOf(value)
        if (index >= 0 && listState.firstVisibleItemIndex != index) {
            listState.scrollToItem(index)
        }
    }

    
    val centerIndex by remember {
        derivedStateOf {
            val index = listState.firstVisibleItemIndex
            val offset = listState.firstVisibleItemScrollOffset
            
            if (offset > 20) index + 1 else index
        }
    }

    
    LaunchedEffect(centerIndex) {
        if (centerIndex in items.indices) {
            onValueChange(items[centerIndex])
        }
    }

    LazyColumn(
        state = listState,
        flingBehavior = flingBehavior, 
        modifier = Modifier.height(120.dp).width(60.dp),
        
        contentPadding = PaddingValues(vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        items(items.size) { index ->
            val isSelected = centerIndex == index

            Box(
                modifier = Modifier.height(40.dp).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = itemLabel(items[index]),
                    
                    fontSize = if (isSelected) 28.sp else 18.sp,
                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                    color = if (isSelected) VelvetPrimary else VelvetTextDark.copy(alpha = 0.3f)
                )
            }
        }
    }
}


fun calculateTotalSleep(sH: Int, sM: Int, sAmPm: String, wH: Int, wM: Int, wAmPm: String): Int {
    var startMins = (sH % 12) * 60 + sM
    if (sAmPm == "PM") startMins += 12 * 60

    var endMins = (wH % 12) * 60 + wM
    if (wAmPm == "PM") endMins += 12 * 60

    var diff = endMins - startMins
    if (diff < 0) diff += 24 * 60 

    return diff
}