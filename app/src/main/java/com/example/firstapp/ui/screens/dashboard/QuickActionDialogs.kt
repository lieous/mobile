package com.example.firstapp.ui.screens.dashboard 

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

private val VelvetPrimary = Color(0xFFEF3994)
private val VelvetSurfaceHigh = Color(0xFFFFD1E8)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlushSingleValueDialog(
    title: String, subtitle: String, icon: ImageVector, unit: String,
    placeholder: String, maxLimit: Int, isFloat: Boolean = false,
    onDismiss: () -> Unit, onSave: (String) -> Unit
) {
    var textValue by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(modifier = Modifier.fillMaxWidth().padding(24.dp).shadow(24.dp, RoundedCornerShape(32.dp)).background(Color.White, RoundedCornerShape(32.dp)).padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 24.dp)) {
                Box(modifier = Modifier.size(48.dp).background(VelvetSurfaceHigh, CircleShape), contentAlignment = Alignment.Center) { Icon(icon, contentDescription = null, tint = VelvetPrimary) }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4A343F))
                    Text(subtitle, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color(0xFF896175))
                }
            }
            OutlinedTextField(
                value = textValue,
                onValueChange = { input ->
                    val filtered = if (isFloat) input.filter { it.isDigit() || it == '.' } else input.filter { it.isDigit() }
                    if (filtered.count { it == '.' } <= 1) {
                        val num = if (isFloat) filtered.toFloatOrNull() ?: 0f else filtered.toIntOrNull() ?: 0
                        isError = num.toFloat() > maxLimit.toFloat()
                        textValue = filtered
                    }
                },
                label = { Text(placeholder) },
                trailingIcon = { Text(unit, color = Color.Gray, modifier = Modifier.padding(end = 16.dp)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = isError,
                supportingText = { if (isError) Text("Слишком много! Максимум: $maxLimit", color = Color.Red) },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = VelvetPrimary, focusedLabelColor = VelvetPrimary),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = { if (textValue.isNotBlank() && !isError) onSave(textValue) },
                modifier = Modifier.fillMaxWidth().height(56.dp).shadow(12.dp, RoundedCornerShape(50), spotColor = VelvetPrimary.copy(alpha = 0.5f)),
                colors = ButtonDefaults.buttonColors(containerColor = VelvetPrimary),
                shape = RoundedCornerShape(50)
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Сохранить", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlushBloodPressureDialog(
    onDismiss: () -> Unit, onSave: (sys: Int, dia: Int) -> Unit
) {
    var sysValue by remember { mutableStateOf("") }
    var diaValue by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(modifier = Modifier.fillMaxWidth().padding(24.dp).shadow(24.dp, RoundedCornerShape(32.dp)).background(Color.White, RoundedCornerShape(32.dp)).padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 24.dp)) {
                Box(modifier = Modifier.size(48.dp).background(VelvetSurfaceHigh, CircleShape), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Favorite, contentDescription = null, tint = VelvetPrimary) }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text("Давление", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4A343F))
                    Text("Следите за здоровьем сердца", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color(0xFF896175))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = sysValue, onValueChange = { input ->
                        val filtered = input.filter { it.isDigit() }; val num = filtered.toIntOrNull() ?: 0
                        isError = num > 250; sysValue = filtered
                    },
                    label = { Text("СИС") }, placeholder = { Text("120") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = isError, shape = RoundedCornerShape(16.dp), modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = VelvetPrimary, focusedLabelColor = VelvetPrimary)
                )
                OutlinedTextField(
                    value = diaValue, onValueChange = { input ->
                        val filtered = input.filter { it.isDigit() }; val num = filtered.toIntOrNull() ?: 0
                        isError = num > 150; diaValue = filtered
                    },
                    label = { Text("ДИА") }, placeholder = { Text("80") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = isError, shape = RoundedCornerShape(16.dp), modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = VelvetPrimary, focusedLabelColor = VelvetPrimary)
                )
            }
            if (isError) Text("Некорректные или слишком высокие значения.", color = Color.Red, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = {
                    val sys = sysValue.toIntOrNull() ?: 0; val dia = diaValue.toIntOrNull() ?: 0
                    if (sys in 50..250 && dia in 30..150 && sys > dia) { onSave(sys, dia); isError = false } else { isError = true }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp).shadow(12.dp, RoundedCornerShape(50), spotColor = VelvetPrimary.copy(alpha = 0.5f)),
                colors = ButtonDefaults.buttonColors(containerColor = VelvetPrimary), shape = RoundedCornerShape(50)
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Сохранить", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}