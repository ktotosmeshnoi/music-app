package com.example.myprojectiguess.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.myprojectiguess.AuthViewModel

@Composable
fun AuthScreen(
    viewModel: AuthViewModel,
    onLoginSuccess: (String?) -> Unit
) {
    val context = LocalContext.current
    var isLogin by remember { mutableStateOf(true) }
    var emailError by remember { mutableStateOf(false) }
    var passwordError by remember { mutableStateOf(false) }
    var nameError by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface), contentAlignment = Alignment.Center) {
        Card(
            modifier = Modifier.fillMaxWidth(0.85f).padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (isLogin) "С возвращением! 👋" else "Регистрация ✨",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                if (viewModel.authError != null) {
                    Text(
                        text = viewModel.authError!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
                
                if (!isLogin) {
                    OutlinedTextField(
                        value = viewModel.name,
                        onValueChange = { 
                            viewModel.name = it
                            if (nameError) nameError = false
                            viewModel.clearErrors()
                        },
                        label = { Text("Имя") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = CircleShape,
                        leadingIcon = { Text("👤") },
                        trailingIcon = {
                            if (viewModel.name.isNotEmpty()) {
                                IconButton(onClick = { viewModel.name = "" }) {
                                    Text("✕")
                                }
                            }
                        },
                        isError = nameError,
                        supportingText = {
                            if (nameError) Text("Введите имя", color = MaterialTheme.colorScheme.error)
                        }
                    )
                }

                OutlinedTextField(
                    value = viewModel.email,
                    onValueChange = { 
                        viewModel.email = it
                        if (emailError) emailError = false
                        viewModel.clearErrors()
                    },
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = CircleShape,
                    leadingIcon = { Text("📧") },
                    trailingIcon = {
                        if (viewModel.email.isNotEmpty()) {
                            IconButton(onClick = { viewModel.email = "" }) {
                                Text("✕")
                            }
                        }
                    },
                    isError = emailError,
                    supportingText = {
                        if (emailError) Text("Введите email", color = MaterialTheme.colorScheme.error)
                    }
                )

                OutlinedTextField(
                    value = viewModel.password,
                    onValueChange = { 
                        viewModel.password = it
                        if (passwordError) passwordError = false
                        viewModel.clearErrors()
                    },
                    label = { Text("Пароль") },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = CircleShape,
                    leadingIcon = { Text("🔒") },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Text(if (passwordVisible) "👁️" else "🙈")
                        }
                    },
                    isError = passwordError,
                    supportingText = {
                        if (passwordError) {
                            Text("Минимум 6 символов", color = MaterialTheme.colorScheme.error)
                        }
                    }
                )

                Spacer(Modifier.height(8.dp))

                Button(
                    onClick = { 
                        emailError = viewModel.email.isBlank()
                        passwordError = viewModel.password.length < 6
                        if (!isLogin) nameError = viewModel.name.isBlank()

                        if (!emailError && !passwordError && (isLogin || !nameError)) {
                            if (isLogin) {
                                viewModel.signIn(context, onLoginSuccess)
                            } else {
                                viewModel.signUp(context, onLoginSuccess)
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = CircleShape,
                    enabled = !viewModel.isLoading
                ) {
                    if (viewModel.isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                    } else {
                        Text(if (isLogin) "Войти" else "Создать аккаунт")
                    }
                }

                TextButton(
                    onClick = { 
                        isLogin = !isLogin
                        emailError = false
                        passwordError = false
                        nameError = false
                        viewModel.clearErrors()
                    },
                    enabled = !viewModel.isLoading
                ) {
                    Text(if (isLogin) "Нет аккаунта? Зарегистрироваться" else "Уже есть аккаунт? Войти")
                }
            }
        }
    }
}
