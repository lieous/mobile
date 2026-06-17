package com.example.firstapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val QA_Primary = Color(0xFFEF3994)
private val QA_TextDark = Color(0xFF4A152C)

@Composable
fun QuickActionsScreen(
    showBp: Boolean,
    showGlucose: Boolean,
    onClose: () -> Unit, onAddSteps: () -> Unit, onAddWater: () -> Unit,
    onAddCalories: () -> Unit, onLogSleep: () -> Unit, onAddGlucose: () -> Unit, onAddPressure: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.4f)).clickable { onClose() },
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp))
                .background(Color.White).clickable(enabled = false) {}.padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.padding(top = 16.dp, bottom = 8.dp).width(48.dp).height(6.dp)
                    .background(QA_Primary.copy(alpha = 0.2f), RoundedCornerShape(50))
            )
            Text("Быстрые действия", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = QA_TextDark, modifier = Modifier.padding(top = 16.dp))
            Text("Что вы хотите записать?", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = QA_Primary.copy(alpha = 0.7f), modifier = Modifier.padding(top = 4.dp, bottom = 24.dp))
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    ActionCard(modifier = Modifier.weight(1f), title = "Шаги", subtitle = "АКТИВНОСТЬ", icon = Icons.AutoMirrored.Rounded.DirectionsWalk, mainColor = QA_Primary, bgColor = Color(0xFFFFF0F6), borderColor = Color(0xFFFFDEEB), textColor = QA_TextDark, onClick = onAddSteps)
                    ActionCard(modifier = Modifier.weight(1f), title = "Вода", subtitle = "ГИДРАТАЦИЯ", icon = Icons.Rounded.WaterDrop, mainColor = Color(0xFF60A5FA), bgColor = Color(0xFFF0F7FF), borderColor = Color(0xFFDEEAFF), textColor = Color(0xFF1A2C4A), onClick = onAddWater)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    ActionCard(modifier = Modifier.weight(1f), title = "Питание", subtitle = "КАЛОРИИ", icon = Icons.Rounded.Restaurant, mainColor = Color(0xFFF59E0B), bgColor = Color(0xFFFFF9F0), borderColor = Color(0xFFFFEED4), textColor = Color(0xFF4A3415), onClick = onAddCalories)
                    ActionCard(modifier = Modifier.weight(1f), title = "Сон", subtitle = "ВРЕМЯ ОТДЫХА", icon = Icons.Rounded.Bedtime, mainColor = Color(0xFF34D399), bgColor = Color(0xFFF0FFF4), borderColor = Color(0xFFDEFDEC), textColor = Color(0xFF154A24), onClick = onLogSleep)
                }
                if (showGlucose || showBp) {
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        if (showGlucose) {
                            ActionCard(modifier = Modifier.weight(1f), title = "Глюкоза", subtitle = "УРОВЕНЬ САХАРА", icon = Icons.Rounded.MonitorHeart, mainColor = Color(0xFFA78BFA), bgColor = Color(0xFFF5F0FF), borderColor = Color(0xFFEBDEFF), textColor = Color(0xFF32154A), onClick = onAddGlucose)
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                        if (showBp) {
                            ActionCard(modifier = Modifier.weight(1f), title = "Давление", subtitle = "ДАВЛЕНИЕ", icon = Icons.Rounded.Favorite, mainColor = Color(0xFFEF4444), bgColor = Color(0xFFFEF2F2), borderColor = Color(0xFFFEE2E2), textColor = Color(0xFF4A1515), onClick = onAddPressure)
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(40.dp))
            Box(
                modifier = Modifier.size(64.dp).shadow(16.dp, CircleShape, spotColor = QA_Primary.copy(alpha = 0.6f)).background(QA_Primary, CircleShape).clickable { onClose() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Закрыть", tint = Color.White, modifier = Modifier.size(32.dp))
            }
        }
    }
}

@Composable
fun ActionCard(modifier: Modifier = Modifier, title: String, subtitle: String, icon: ImageVector, mainColor: Color, bgColor: Color, borderColor: Color, textColor: Color, onClick: () -> Unit) {
    Column(
        modifier = modifier.clip(RoundedCornerShape(32.dp)).background(bgColor).border(2.dp, borderColor, RoundedCornerShape(32.dp)).clickable { onClick() }.padding(vertical = 24.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
    ) {
        Box(modifier = Modifier.size(64.dp).shadow(2.dp, CircleShape, spotColor = mainColor.copy(alpha = 0.2f)).background(Color.White, CircleShape), contentAlignment = Alignment.Center) {
            Icon(imageVector = icon, contentDescription = null, tint = mainColor, modifier = Modifier.size(32.dp))
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textColor, textAlign = TextAlign.Center)
        Text(text = subtitle, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = mainColor.copy(alpha = 0.6f), letterSpacing = 1.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 2.dp))
    }
}