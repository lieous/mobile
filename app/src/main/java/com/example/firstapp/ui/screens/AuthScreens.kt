package com.example.firstapp.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.example.firstapp.R
import com.example.firstapp.ui.viewmodel.AuthState
import com.example.firstapp.ui.viewmodel.AuthViewModel
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel


private val ScreenBackground = Color(0xFFFCEEF5)
private val GoalsPrimary = Color(0xFFEF3994)
private val GoalsTextDark = Color(0xFF2D1622)
private val GoalsTextMuted = Color(0xFF896175)
private val InputBackground = Color(0xFFFCEEF5)


@Composable
fun LoginRoute(
    onLoginSuccess: () -> Unit,
    onNavigateToSignUp: () -> Unit,
    onForgotPassword: () -> Unit = {},
    viewModel: AuthViewModel = koinViewModel()
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val authState by viewModel.authState.collectAsState()

    
    LaunchedEffect(authState) {
        when (authState) {
            is AuthState.Success -> {
                onLoginSuccess() 
                viewModel.resetState()
            }
            is AuthState.Error -> {
                Toast.makeText(context, (authState as AuthState.Error).message, Toast.LENGTH_SHORT).show()
                viewModel.resetState()
            }
            else -> {}
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBackground)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .shadow(25.dp, RoundedCornerShape(32.dp), spotColor = GoalsPrimary.copy(alpha = 0.1f)),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 32.dp, vertical = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                
                Image(
                    painter = painterResource(id = R.drawable.user_avatar),
                    contentDescription = "Logo",
                    modifier = Modifier.size(100.dp)
                )
                Spacer(modifier = Modifier.height(24.dp))

                Text("С возвращением", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = GoalsTextDark, letterSpacing = (-0.5).sp)
                Spacer(modifier = Modifier.height(32.dp))

                AuthTextField(
                    label = "ЭЛЕКТРОННАЯ ПОЧТА", value = email, onValueChange = { email = it },
                    placeholder = "hello@blushvelvet.com", keyboardType = KeyboardType.Email
                )
                Spacer(modifier = Modifier.height(20.dp))

                AuthTextField(
                    label = "ПАРОЛЬ", value = password, onValueChange = { password = it },
                    placeholder = "••••••••", isPassword = true
                )

                Box(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), contentAlignment = Alignment.CenterEnd) {
                    Text(
                        text = "Забыли пароль?", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GoalsPrimary,
                        modifier = Modifier.clip(RoundedCornerShape(4.dp)).clickable { onForgotPassword() }.padding(4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))

                
                Button(
                    onClick = { viewModel.login(email.trim(), password) },
                    enabled = authState != AuthState.Loading,
                    modifier = Modifier.fillMaxWidth().height(56.dp).shadow(12.dp, CircleShape, spotColor = GoalsPrimary.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.buttonColors(containerColor = GoalsPrimary),
                    shape = CircleShape
                ) {
                    if (authState == AuthState.Loading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text("Войти", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, modifier = Modifier.size(20.dp))
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))

                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.weight(1f).height(1.dp).background(InputBackground))
                    Text("ИЛИ ПРОДОЛЖИТЬ С", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GoalsTextMuted.copy(alpha = 0.6f), letterSpacing = 1.sp, modifier = Modifier.padding(horizontal = 16.dp))
                    Box(modifier = Modifier.weight(1f).height(1.dp).background(InputBackground))
                }
                Spacer(modifier = Modifier.height(32.dp))

                
                Surface(
                    modifier = Modifier.fillMaxWidth().height(56.dp).shadow(8.dp, CircleShape, spotColor = GoalsPrimary.copy(alpha = 0.15f)),
                    shape = CircleShape, color = ScreenBackground, border = BorderStroke(1.dp, InputBackground),
                    onClick = {
                        launchGoogleSignIn(
                            context = context,
                            coroutineScope = coroutineScope,
                            onTokenReceived = { idToken ->
                                viewModel.loginWithGoogle(idToken)
                            },
                            onError = { errorMsg ->
                                Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                ) {
                    Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        Text("G", color = Color(0xFF4285F4), fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Google", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = GoalsTextDark)
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Нет аккаунта? ", fontSize = 14.sp, color = GoalsTextMuted)
                    Text("Зарегистрироваться", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = GoalsPrimary, textDecoration = TextDecoration.Underline, modifier = Modifier.clip(RoundedCornerShape(4.dp)).clickable { onNavigateToSignUp() }.padding(4.dp))
                }
            }
        }
    }
}




@Composable
fun SignUpRoute(
    onSignUpSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit,
    viewModel: AuthViewModel = koinViewModel()
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val authState by viewModel.authState.collectAsState()

    LaunchedEffect(authState) {
        when (authState) {
            is AuthState.Success -> {
                onSignUpSuccess()
                viewModel.resetState()
            }
            is AuthState.Error -> {
                Toast.makeText(context, (authState as AuthState.Error).message, Toast.LENGTH_SHORT).show()
                viewModel.resetState()
            }
            else -> {}
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBackground)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .shadow(25.dp, RoundedCornerShape(32.dp), spotColor = GoalsPrimary.copy(alpha = 0.1f)),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 32.dp, vertical = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                
                Image(
                    painter = painterResource(id = R.drawable.user_avatar),
                    contentDescription = "Logo",
                    modifier = Modifier.size(100.dp)
                )
                Spacer(modifier = Modifier.height(24.dp))

                Text("Создать аккаунт", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = GoalsTextDark, letterSpacing = (-0.5).sp)
                Spacer(modifier = Modifier.height(32.dp))

                AuthTextField(
                    label = "ЭЛЕКТРОННАЯ ПОЧТА", value = email, onValueChange = { email = it },
                    placeholder = "hello@blushvelvet.com", keyboardType = KeyboardType.Email
                )
                Spacer(modifier = Modifier.height(20.dp))

                AuthTextField(
                    label = "ПРИДУМАЙТЕ ПАРОЛЬ", value = password, onValueChange = { password = it },
                    placeholder = "••••••••", isPassword = true
                )
                Spacer(modifier = Modifier.height(32.dp))

                
                Button(
                    onClick = { viewModel.register(email.trim(), password) },
                    enabled = authState != AuthState.Loading,
                    modifier = Modifier.fillMaxWidth().height(56.dp).shadow(12.dp, CircleShape, spotColor = GoalsPrimary.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.buttonColors(containerColor = GoalsPrimary),
                    shape = CircleShape
                ) {
                    if (authState == AuthState.Loading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text("Зарегистрироваться", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, modifier = Modifier.size(20.dp))
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))

                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.weight(1f).height(1.dp).background(InputBackground))
                    Text("ИЛИ ПРОДОЛЖИТЬ С", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GoalsTextMuted.copy(alpha = 0.6f), letterSpacing = 1.sp, modifier = Modifier.padding(horizontal = 16.dp))
                    Box(modifier = Modifier.weight(1f).height(1.dp).background(InputBackground))
                }
                Spacer(modifier = Modifier.height(32.dp))

                
                Surface(
                    modifier = Modifier.fillMaxWidth().height(56.dp).shadow(8.dp, CircleShape, spotColor = GoalsPrimary.copy(alpha = 0.15f)),
                    shape = CircleShape, color = ScreenBackground, border = BorderStroke(1.dp, InputBackground),
                    onClick = {
                        launchGoogleSignIn(
                            context = context,
                            coroutineScope = coroutineScope,
                            onTokenReceived = { idToken ->
                                viewModel.loginWithGoogle(idToken)
                            },
                            onError = { errorMsg ->
                                Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                ) {
                    Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        Text("G", color = Color(0xFF4285F4), fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Google", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = GoalsTextDark)
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Уже есть аккаунт? ", fontSize = 14.sp, color = GoalsTextMuted)
                    Text("Войти", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = GoalsPrimary, textDecoration = TextDecoration.Underline, modifier = Modifier.clip(RoundedCornerShape(4.dp)).clickable { onNavigateToLogin() }.padding(4.dp))
                }
            }
        }
    }
}




@Composable
private fun AuthTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    var passwordVisible by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label, fontSize = 10.sp, fontWeight = FontWeight.Bold,
            color = GoalsTextMuted.copy(alpha = 0.8f), letterSpacing = 1.5.sp,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
        )

        TextField(
            value = value, onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = GoalsTextMuted.copy(alpha = 0.4f)) },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = InputBackground, unfocusedContainerColor = InputBackground,
                focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
                cursorColor = GoalsPrimary, focusedTextColor = GoalsTextDark, unfocusedTextColor = GoalsTextDark
            ),
            shape = RoundedCornerShape(16.dp), singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
            trailingIcon = {
                if (isPassword) {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(imageVector = if (passwordVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff, contentDescription = null, tint = GoalsTextMuted.copy(alpha = 0.5f))
                    }
                }
            }
        )
    }
}




fun launchGoogleSignIn(
    context: Context,
    coroutineScope: CoroutineScope,
    onTokenReceived: (String) -> Unit,
    onError: (String) -> Unit
) {
    val credentialManager = CredentialManager.create(context)
    val webClientId = context.getString(R.string.default_web_client_id)

    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(false)
        .setServerClientId(webClientId)
        .setAutoSelectEnabled(true)
        .build()

    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    coroutineScope.launch {
        try {
            val result = credentialManager.getCredential(context, request)
            val credential = result.credential

            
            if (credential is androidx.credentials.CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {

                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                onTokenReceived(googleIdTokenCredential.idToken)

            } else {
                onError("Неизвестный тип авторизации")
            }
        } catch (e: Exception) {
            val errorMessage = when {
                e.message?.contains("No credentials") == true || e.message?.contains("NoCredentialException") == true ->
                    "На устройстве нет Google-аккаунта. Войдите в аккаунт в настройках."
                e.message?.contains("7") == true -> "Нет подключения к интернету"
                e.message?.contains("TYPE_USER_CANCELED") == true || e.message?.contains("16") == true ->
                    "Вход отменен"
                else -> "Ошибка авторизации: ${e.localizedMessage}"
            }

            
            if (!errorMessage.contains("отменен")) {
                onError(errorMessage)
            }
        }
    }
}