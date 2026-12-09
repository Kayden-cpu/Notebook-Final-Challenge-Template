package edu.fhnw.notebookandroid

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Brand = Color(0xFF3B4BD8)
private val Danger = Color(0xFFB42318)

@Composable
private fun Header(subtitle: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(88.dp).background(Brand, RoundedCornerShape(24.dp)), contentAlignment = Alignment.Center) {
            Text("N", color = Color.White, fontSize = 44.sp, fontWeight = FontWeight.Bold)
        }
        Text("Pocket Notebook", fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun AuthField(value: String, onChange: (String) -> Unit, label: String, isError: Boolean,
                      keyboard: KeyboardType, password: Boolean = false) {
    var show by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = value, onValueChange = onChange, label = { Text(label) }, singleLine = true, isError = isError,
        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        visualTransformation = if (password && !show) PasswordVisualTransformation() else VisualTransformation.None,
        trailingIcon = if (password) {
            { TextButton(onClick = { show = !show }) { Text(if (show) "Hide" else "Show") } }
        } else null,
    )
}

@Composable
private fun AuthButton(text: String, loading: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick, enabled = !loading,
        modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Brand, contentColor = Color.White),
    ) {
        if (loading) CircularProgressIndicator(Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
        else Text(text, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun Screen(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize().systemBarsPadding().imePadding().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp),
    ) { Spacer(Modifier.height(32.dp)); content() }
}

@Composable
fun LoginScreen(state: AuthUiState, onLogin: (String, String) -> Unit, onCreateAccount: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    Screen {
        Header("Log in to see your notes.")
        Spacer(Modifier.height(8.dp))
        AuthField(email, { email = it }, "Email", state.error != null, KeyboardType.Email)
        AuthField(password, { password = it }, "Password", state.error != null, KeyboardType.Password, password = true)
        state.error?.let { Text(it, color = Danger, modifier = Modifier.fillMaxWidth()) }
        AuthButton("Log in", state.isLoading) { onLogin(email, password) }
        TextButton(onClick = onCreateAccount) { Text("Create account", color = Brand, fontSize = 17.sp) }
    }
}

@Composable
fun RegisterScreen(state: AuthUiState, onRegister: (String, String, String) -> Unit, onBack: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    Screen {
        Header("Create your account.")
        Spacer(Modifier.height(8.dp))
        AuthField(email, { email = it }, "Email", false, KeyboardType.Email)
        AuthField(password, { password = it }, "Password", false, KeyboardType.Password, password = true)
        AuthField(confirm, { confirm = it }, "Confirm password", false, KeyboardType.Password, password = true)
        state.error?.let { Text(it, color = Danger, modifier = Modifier.fillMaxWidth()) }
        AuthButton("Create account", state.isLoading) { onRegister(email, password, confirm) }
        TextButton(onClick = onBack) { Text("Back to login", color = Brand, fontSize = 17.sp) }
    }
}

@Composable
fun HomeScreen(state: AuthUiState, onCall: (TokenMode) -> Unit, onLogout: () -> Unit) {
    Screen {
        Header("Signed in as")
        Text(state.user?.email.orEmpty(), fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
        AuthButton("Call /authed (valid token)", false) { onCall(TokenMode.VALID) }
        TextButton(onClick = { onCall(TokenMode.NONE) }) { Text("Test with no token") }
        TextButton(onClick = { onCall(TokenMode.INVALID) }) { Text("Test with invalid token") }
        if (state.apiResult.isNotEmpty()) Text(state.apiResult, textAlign = TextAlign.Center)
        TextButton(onClick = onLogout) { Text("Log out", color = Danger) }
    }
}
