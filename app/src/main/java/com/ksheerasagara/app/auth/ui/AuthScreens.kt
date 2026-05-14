package com.ksheerasagara.app.auth.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

private val Green = Color(0xFF1F7A4D)
private val DarkGreen = Color(0xFF0B4B2B)
private val SoftGreen = Color(0xFFEAF6EE)
private val Gray = Color(0xFF667268)

@Composable
fun SplashScreen() {
    val transition = rememberInfiniteTransition(label = "splash")
    val alpha by transition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(900), repeatMode = RepeatMode.Reverse),
        label = "alpha"
    )
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier
                    .alpha(alpha)
                    .background(SoftGreen, CircleShape)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.material3.Icon(Icons.Default.AccountCircle, null, tint = DarkGreen)
            }
            Spacer(Modifier.height(16.dp))
            Text("Ksheera-Sagara", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black, color = DarkGreen)
            Text("Preparing your dairy workspace", color = Gray)
        }
    }
}

@Composable
fun LoginScreen(
    isLoading: Boolean,
    onLogin: (String, String) -> Unit,
    onGoogle: () -> Unit,
    onForgot: () -> Unit,
    onSignup: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    AuthCardScreen(title = "Login", subtitle = "Sign in to manage your dairy farm.") {
        OutlinedTextField(email, { email = it }, label = { Text("Email") }, leadingIcon = { androidx.compose.material3.Icon(Icons.Default.Email, null) }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(password, { password = it }, label = { Text("Password") }, visualTransformation = PasswordVisualTransformation(), leadingIcon = { androidx.compose.material3.Icon(Icons.Default.Lock, null) }, modifier = Modifier.fillMaxWidth())
        Button(enabled = !isLoading, onClick = { onLogin(email, password) }, modifier = Modifier.fillMaxWidth()) {
            if (isLoading) CircularProgressIndicator(strokeWidth = 2.dp) else Text("Login")
        }
        OutlinedButton(enabled = !isLoading, onClick = onGoogle, modifier = Modifier.fillMaxWidth()) { Text("Continue with Google") }
        TextButton(onClick = onForgot, modifier = Modifier.fillMaxWidth()) { Text("Forgot Password") }
        TextButton(onClick = onSignup, modifier = Modifier.fillMaxWidth()) { Text("Create an account") }
    }
}

@Composable
fun SignupScreen(
    isLoading: Boolean,
    onSignup: (String, String, String, String) -> Unit,
    onGoogle: () -> Unit,
    onLogin: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    val strength = when {
        password.length >= 10 -> "Strong"
        password.length >= 6 -> "Good"
        password.isNotBlank() -> "Weak"
        else -> ""
    }
    AuthCardScreen(title = "Sign Up", subtitle = "Create your dairy account.") {
        OutlinedTextField(name, { name = it }, label = { Text("Full Name") }, leadingIcon = { androidx.compose.material3.Icon(Icons.Default.AccountCircle, null) }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(email, { email = it }, label = { Text("Email") }, leadingIcon = { androidx.compose.material3.Icon(Icons.Default.Email, null) }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(password, { password = it }, label = { Text("Password") }, visualTransformation = PasswordVisualTransformation(), leadingIcon = { androidx.compose.material3.Icon(Icons.Default.Lock, null) }, modifier = Modifier.fillMaxWidth())
        if (strength.isNotBlank()) Text("Password strength: $strength", color = Gray)
        OutlinedTextField(confirm, { confirm = it }, label = { Text("Confirm Password") }, visualTransformation = PasswordVisualTransformation(), leadingIcon = { androidx.compose.material3.Icon(Icons.Default.Lock, null) }, modifier = Modifier.fillMaxWidth())
        Button(enabled = !isLoading, onClick = { onSignup(name, email, password, confirm) }, modifier = Modifier.fillMaxWidth()) {
            if (isLoading) CircularProgressIndicator(strokeWidth = 2.dp) else Text("Signup")
        }
        OutlinedButton(enabled = !isLoading, onClick = onGoogle, modifier = Modifier.fillMaxWidth()) { Text("Continue with Google") }
        TextButton(onClick = onLogin, modifier = Modifier.fillMaxWidth()) { Text("Already have an account? Login") }
    }
}

@Composable
fun ForgotPasswordScreen(
    isLoading: Boolean,
    onSend: (String) -> Unit,
    onBackToLogin: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    AuthCardScreen(title = "Forgot Password", subtitle = "We will send a reset link to your email.") {
        OutlinedTextField(email, { email = it }, label = { Text("Email") }, leadingIcon = { androidx.compose.material3.Icon(Icons.Default.Email, null) }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
        Button(enabled = !isLoading, onClick = { onSend(email) }, modifier = Modifier.fillMaxWidth()) {
            if (isLoading) CircularProgressIndicator(strokeWidth = 2.dp) else Text("Send Reset Email")
        }
        TextButton(onClick = onBackToLogin, modifier = Modifier.fillMaxWidth()) { Text("Back to Login") }
    }
}

@Composable
private fun AuthCardScreen(title: String, subtitle: String, content: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background), contentAlignment = Alignment.Center) {
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, Green.copy(alpha = 0.15f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black, color = DarkGreen)
                Text(subtitle, color = Gray)
                content()
            }
        }
    }
}
