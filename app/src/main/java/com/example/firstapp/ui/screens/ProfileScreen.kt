package com.example.firstapp.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.health.connect.client.PermissionController
import coil.compose.AsyncImage
import org.koin.androidx.compose.koinViewModel
import com.example.firstapp.ui.viewmodel.ProfileViewModel
import com.example.firstapp.data.health.HealthConnectManager
import com.example.firstapp.data.health.HealthDataDto
import kotlinx.coroutines.launch


private val ProfilePrimary = Color(0xFFEF3994)
private val ProfileBgLight = Color(0xFFFFF5F9)
private val ProfileSoftPink = Color(0xFFFCEEF5)
private val ProfileTextDark = Color(0xFF4A343F)
private val ProfileTextMuted = Color(0xFF896175)

fun Modifier.kawaiiShadow(
    color: Color = ProfilePrimary,
    alpha: Float = 0.3f,
    shape: Shape = RoundedCornerShape(24.dp),
    elevation: Dp = 12.dp
) = this.shadow(
    elevation = elevation,
    shape = shape,
    spotColor = color.copy(alpha = alpha),
    ambientColor = color.copy(alpha = alpha / 2)
)

@Composable
fun ProfileRoute(
    onNavigateBack: () -> Unit,
    onLogoutSuccess: () -> Unit,
    viewModel: ProfileViewModel = koinViewModel()
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val settings by viewModel.settings.collectAsState(initial = com.example.firstapp.domain.model.UserSettings(false, false, false))
    val profile by viewModel.profile.collectAsState(initial = com.example.firstapp.domain.model.UserProfile("", "", "", "", "", null))

    var showEditDialog by remember { mutableStateOf(false) }
    var showHealthManageDialog by remember { mutableStateOf(false) }

    val healthConnectManager = remember { HealthConnectManager(context) }
    var isHealthConnectAvailable by remember { mutableStateOf(healthConnectManager.isAvailable()) }
    var healthData by remember { mutableStateOf(HealthDataDto()) }

    val isLinked = settings.isHealthConnectLinked

    LaunchedEffect(isLinked) {
        if (isHealthConnectAvailable && isLinked && healthConnectManager.hasAnyPermission()) {
            healthData = healthConnectManager.getTodayHealthData()
        }
    }

    val permissionsLauncher = rememberLauncherForActivityResult(
        contract = PermissionController.createRequestPermissionResultContract()
    ) { grantedPermissions ->
        if (grantedPermissions.isNotEmpty()) {
            viewModel.setHealthConnectLinked(true)
            coroutineScope.launch {
                healthData = healthConnectManager.getTodayHealthData()
            }
        } else {
            Toast.makeText(context, "Разрешения не предоставлены", Toast.LENGTH_SHORT).show()
            viewModel.setHealthConnectLinked(false)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        ProfileScreen(
            settings = settings,
            profile = profile,
            isHealthConnectAvailable = isHealthConnectAvailable,
            isHealthConnectLinked = isLinked,
            onHealthConnectClick = {
                if (isHealthConnectAvailable) {
                    if (isLinked) {
                        showHealthManageDialog = true
                    } else {
                        permissionsLauncher.launch(healthConnectManager.permissions)
                    }
                } else {
                    Toast.makeText(context, "Health Connect не поддерживается", Toast.LENGTH_SHORT).show()
                }
            },
            onToggleBp = { viewModel.toggleBloodPressure(it) },
            onToggleGlucose = { viewModel.toggleGlucose(it) },
            onToggleNutrition = { viewModel.toggleNutrition(it) },
            onAvatarSelected = { uri -> viewModel.saveAvatar(uri) },
            onEditClick = { showEditDialog = true },
            onBackClick = onNavigateBack,
            onLogoutClick = { viewModel.logout(onLogoutComplete = onLogoutSuccess) }
        )

        if (showEditDialog) {
            EditProfileDialog(
                initialName = profile.name, initialAge = profile.age, initialGender = profile.gender, initialWeight = profile.weight, initialHeight = profile.height,
                onDismiss = { showEditDialog = false },
                onSave = { n, a, g, w, h -> viewModel.saveProfile(n, a, g, w, h); showEditDialog = false }
            )
        }

        
        if (showHealthManageDialog) {
            HealthConnectManageDialog(
                onDismiss = { showHealthManageDialog = false },
                onManagePermissions = {
                    showHealthManageDialog = false
                    try {
                        context.startActivity(healthConnectManager.getHealthConnectSettingsIntent())
                    } catch (e: Exception) {
                        Toast.makeText(context, "Не удалось открыть настройки", Toast.LENGTH_SHORT).show()
                    }
                },
                onDisconnect = {
                    showHealthManageDialog = false
                    viewModel.setHealthConnectLinked(false)
                    healthData = HealthDataDto()
                    Toast.makeText(context, "Health Connect отключен", Toast.LENGTH_SHORT).show()
                }
            )
        }
    }
}

@Composable
fun ProfileScreen(
    settings: com.example.firstapp.domain.model.UserSettings,
    profile: com.example.firstapp.domain.model.UserProfile,
    isHealthConnectAvailable: Boolean,
    isHealthConnectLinked: Boolean,
    onHealthConnectClick: () -> Unit,
    onToggleBp: (Boolean) -> Unit,
    onToggleGlucose: (Boolean) -> Unit,
    onToggleNutrition: (Boolean) -> Unit,
    onAvatarSelected: (String) -> Unit,
    onEditClick: () -> Unit,
    onBackClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().background(ProfileBgLight)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 100.dp)
        ) {
            ProfileHeader(onBackClick = onBackClick)
            ProfileHero(
                name = profile.name,
                avatarUri = profile.avatarUri,
                onAvatarSelected = onAvatarSelected,
                onEditClick = onEditClick
            )

            Spacer(modifier = Modifier.height(16.dp))

            PersonalInfoBar(
                age = profile.age,
                gender = profile.gender,
                weight = profile.weight,
                height = profile.height
            )

            Spacer(modifier = Modifier.height(24.dp))

            Column(
                modifier = Modifier.padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SettingsGroup(title = "Модули здоровья") {
                    SwitchSettingRow("Давление", Icons.Rounded.FavoriteBorder, settings.showBloodPressure, onToggleBp)
                    SwitchSettingRow("Глюкоза", Icons.Rounded.WaterDrop, settings.showGlucose, onToggleGlucose)
                    SwitchSettingRow("Питание", Icons.Rounded.Restaurant, settings.showNutrition, onToggleNutrition)
                }

                IntegrationsSection(
                    isAvailable = isHealthConnectAvailable,
                    isLinked = isHealthConnectLinked,
                    onClick = onHealthConnectClick
                )

                SettingsGroup(title = "Настройки аккаунта") {
                    NavigationSettingRow("Личная информация", Icons.Rounded.PersonOutline)
                    NavigationSettingRow("Уведомления", Icons.Rounded.NotificationsNone)
                    LogoutRow(onClick = onLogoutClick)
                }
            }
        }
    }
}

@Composable
private fun ProfileHeader(onBackClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        ProfileIconButton(icon = Icons.Rounded.ArrowBack, onClick = onBackClick)
        Text("Профиль", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = ProfileTextDark)
        ProfileIconButton(icon = Icons.Rounded.Settings, onClick = {})
    }
}

@Composable
private fun ProfileHero(
    name: String, avatarUri: String?, onAvatarSelected: (String) -> Unit, onEditClick: () -> Unit
) {
    val context = LocalContext.current
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            uri?.let {
                try { context.contentResolver.takePersistableUriPermission(it, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (e: Exception) { }
                onAvatarSelected(it.toString())
            }
        }
    )

    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.size(128.dp).clickable { photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
            Box(modifier = Modifier.fillMaxSize().kawaiiShadow(shape = CircleShape, elevation = 16.dp).background(Color.White, CircleShape).padding(4.dp).clip(CircleShape).background(ProfileSoftPink)) {
                if (avatarUri != null) { AsyncImage(model = avatarUri, contentDescription = "User Avatar", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()) }
            }
            Surface(modifier = Modifier.align(Alignment.BottomEnd).offset(x = (-6).dp, y = (-8).dp), shape = CircleShape, color = Color.White, shadowElevation = 6.dp) {
                Box(modifier = Modifier.size(36.dp), contentAlignment = Alignment.Center) {
                    Icon(imageVector = if (avatarUri == null) Icons.Rounded.Add else Icons.Rounded.Favorite, contentDescription = null, tint = ProfilePrimary, modifier = Modifier.size(20.dp))
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(name.ifEmpty { "Пользователь" }, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = ProfileTextDark)
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onEditClick, modifier = Modifier.fillMaxWidth().height(48.dp).kawaiiShadow(shape = RoundedCornerShape(50), elevation = 8.dp),
            shape = RoundedCornerShape(50), colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = ProfilePrimary), border = BorderStroke(2.dp, ProfilePrimary.copy(alpha = 0.1f))
        ) { Text("Редактировать профиль", fontWeight = FontWeight.Bold) }
    }
}

@Composable
private fun PersonalInfoBar(age: String, gender: String, weight: String, height: String) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).kawaiiShadow(shape = RoundedCornerShape(24.dp), elevation = 12.dp),
        shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
            InfoColumn(label = "ВОЗРАСТ", value = age, unit = "")
            DividerLine()
            val shortGender = if (gender.isNotEmpty()) gender.take(1).uppercase() else "-"
            InfoColumn(label = "ПОЛ", value = shortGender, unit = "")
            DividerLine()
            InfoColumn(label = "ВЕС", value = weight, unit = "kg")
            DividerLine()
            InfoColumn(label = "РОСТ", value = height, unit = "cm")
        }
    }
}

@Composable
private fun InfoColumn(label: String, value: String, unit: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = ProfileTextMuted, letterSpacing = 1.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            val displayValue = if (value.isBlank()) "-" else value
            Text(text = displayValue, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = ProfileTextDark)
            if (unit.isNotEmpty() && displayValue != "-") { Text(text = unit, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = ProfileTextDark, modifier = Modifier.padding(start = 2.dp, bottom = 2.dp)) }
        }
    }
}

@Composable
private fun DividerLine() { Box(modifier = Modifier.width(1.dp).height(32.dp).background(ProfilePrimary.copy(alpha = 0.15f))) }

@Composable
private fun IntegrationsSection(
    isAvailable: Boolean,
    isLinked: Boolean,
    onClick: () -> Unit
) {
    Column {
        Text("Интеграции", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ProfileTextDark, modifier = Modifier.padding(bottom = 12.dp, start = 8.dp))
        Card(
            modifier = Modifier.kawaiiShadow(shape = RoundedCornerShape(24.dp), elevation = 10.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(0.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                IntegrationRow(
                    label = "Health Connect",
                    icon = Icons.Rounded.Favorite,
                    status = if (!isAvailable) "Не поддерживается" else if (isLinked) "Настройки" else "Подключить",
                    isConnected = isLinked,
                    onClick = onClick
                )
                
            }
        }
    }
}

@Composable
private fun IntegrationRow(label: String, icon: ImageVector, status: String, isConnected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(36.dp).background(if(isConnected) ProfileSoftPink else Color.Gray.copy(0.1f), CircleShape), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = if(isConnected) ProfilePrimary else ProfileTextMuted, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(label, fontWeight = FontWeight.Medium, color = ProfileTextDark)
        }
        Surface(
            shape = RoundedCornerShape(50),
            color = if (isConnected) ProfilePrimary.copy(alpha = 0.1f) else Color.Gray.copy(alpha = 0.1f)
        ) {
            Text(status, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (isConnected) ProfilePrimary else ProfileTextMuted)
        }
    }
}

@Composable
private fun SettingsGroup(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column {
        Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ProfileTextDark, modifier = Modifier.padding(bottom = 12.dp, start = 8.dp))
        Card(modifier = Modifier.kawaiiShadow(shape = RoundedCornerShape(24.dp), elevation = 10.dp), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(0.dp)) {
            Column(modifier = Modifier.padding(16.dp)) { content() }
        }
    }
}

@Composable
private fun SwitchSettingRow(label: String, icon: ImageVector, isChecked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = ProfilePrimary)
            Spacer(modifier = Modifier.width(16.dp))
            Text(label, fontWeight = FontWeight.Medium, color = ProfileTextDark)
        }
        Switch(checked = isChecked, onCheckedChange = onCheckedChange, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = ProfilePrimary, uncheckedThumbColor = Color.White, uncheckedTrackColor = Color.Gray.copy(alpha = 0.2f), uncheckedBorderColor = Color.Transparent))
    }
}

@Composable
private fun NavigationSettingRow(label: String, icon: ImageVector) {
    Row(modifier = Modifier.fillMaxWidth().clickable { }.padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = ProfileTextMuted)
            Spacer(modifier = Modifier.width(16.dp))
            Text(label, fontWeight = FontWeight.Medium, color = ProfileTextDark)
        }
        Icon(Icons.Rounded.ChevronRight, null, tint = ProfileTextMuted)
    }
}

@Composable
private fun LogoutRow(onClick: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Rounded.Logout, null, tint = Color.Red.copy(alpha = 0.7f))
        Spacer(modifier = Modifier.width(16.dp))
        Text("Выйти", fontWeight = FontWeight.Medium, color = Color.Red.copy(alpha = 0.7f))
    }
}

@Composable
private fun ProfileIconButton(icon: ImageVector, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.size(44.dp).kawaiiShadow(shape = CircleShape, elevation = 8.dp).background(Color.White, CircleShape)) {
        Icon(icon, null, tint = ProfilePrimary)
    }
}

@Composable
fun EditProfileDialog(
    initialName: String, initialAge: String, initialGender: String, initialWeight: String, initialHeight: String,
    onDismiss: () -> Unit, onSave: (name: String, age: String, gender: String, weight: String, height: String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var age by remember { mutableStateOf(initialAge) }
    var gender by remember { mutableStateOf(initialGender) }
    var weight by remember { mutableStateOf(initialWeight) }
    var height by remember { mutableStateOf(initialHeight) }

    AlertDialog(
        onDismissRequest = onDismiss, containerColor = Color.White, shape = RoundedCornerShape(24.dp),
        title = { Text("Редактировать профиль", fontWeight = FontWeight.Bold, color = ProfileTextDark) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Имя") }, singleLine = true, shape = RoundedCornerShape(16.dp))
                OutlinedTextField(value = age, onValueChange = { age = it }, label = { Text("ВОЗРАСТ") }, singleLine = true, shape = RoundedCornerShape(16.dp))
                OutlinedTextField(value = gender, onValueChange = { gender = it }, label = { Text("ПОЛ") }, singleLine = true, shape = RoundedCornerShape(16.dp))
                OutlinedTextField(value = weight, onValueChange = { weight = it }, label = { Text("Вес (кг)") }, singleLine = true, shape = RoundedCornerShape(16.dp))
                OutlinedTextField(value = height, onValueChange = { height = it }, label = { Text("Рост (см)") }, singleLine = true, shape = RoundedCornerShape(16.dp))
            }
        },
        confirmButton = { Button(onClick = { onSave(name, age, gender, weight, height) }, colors = ButtonDefaults.buttonColors(containerColor = ProfilePrimary)) { Text("Save", fontWeight = FontWeight.Bold) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = Color.Gray) } }
    )
}