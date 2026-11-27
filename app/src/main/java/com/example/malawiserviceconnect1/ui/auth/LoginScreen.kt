package com.example.malawiserviceconnect1.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.malawiserviceconnect1.R
import com.example.malawiserviceconnect1.data.AppRole
import com.example.malawiserviceconnect1.data.FirebaseRepository
import com.example.malawiserviceconnect1.ui.theme.*
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onLoginSuccess: (AppRole) -> Unit,
    onNavigateRegister: () -> Unit,
    isDarkMode: Boolean = false
) {
    var emailOrUser by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var showForgotPasswordDialog by remember { mutableStateOf(false) }
    var resetEmailInput by remember { mutableStateOf("") }
    var resetMessage by remember { mutableStateOf("") }
    var isResetting by remember { mutableStateOf(false) }

    val bg = if (isDarkMode) NavyDeep else SoftIceBlue
    val topBarBg = if (isDarkMode) NavyDark else White
    val titleColor = if (isDarkMode) White else DarkText
    val subColor = if (isDarkMode) SoftIceBlue else NavyDark

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Malawi Service Connect", fontWeight = FontWeight.Bold, color = if (isDarkMode) AccentBlue else NavyDark) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = topBarBg)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(bg)
                .imePadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Image(
                painter = painterResource(id = R.drawable.msc_logo),
                contentDescription = "Malawi Service Connect Logo",
                modifier = Modifier.size(90.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Welcome",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = titleColor
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Login to continue or create a new account",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = subColor
            )

            Spacer(modifier = Modifier.height(28.dp))

            OutlinedTextField(
                value = emailOrUser,
                onValueChange = { 
                    emailOrUser = it
                    if (errorMessage.isNotEmpty()) errorMessage = ""
                },
                label = { Text("Username / Email", color = Color.DarkGray) },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = NavyDark) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                textStyle = TextStyle(color = Color.Black, fontSize = 16.sp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = White,
                    unfocusedContainerColor = White,
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedLabelColor = NavyDark,
                    unfocusedLabelColor = Color.DarkGray
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { 
                    password = it
                    if (errorMessage.isNotEmpty()) errorMessage = ""
                },
                label = { Text("Password", color = Color.DarkGray) },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = NavyDark) },
                trailingIcon = {
                    val image = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff
                    val description = if (passwordVisible) "Hide password" else "Show password"
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(imageVector = image, contentDescription = description, tint = NavyDark)
                    }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                textStyle = TextStyle(color = Color.Black, fontSize = 16.sp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = White,
                    unfocusedContainerColor = White,
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedLabelColor = NavyDark,
                    unfocusedLabelColor = Color.DarkGray
                )
            )

            if (errorMessage.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = errorMessage, color = Color.Red, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = { showForgotPasswordDialog = true }) {
                    Text(
                        text = "Forgot Password?",
                        color = PumpkinOrange,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val u = emailOrUser.trim()
                    val p = password.trim()
                    if (u.isEmpty() || p.isEmpty()) {
                        errorMessage = "Username and password cannot be empty!"
                    } else {
                        isLoading = true
                        FirebaseRepository.loginUser(u, p) { success, role, err ->
                            isLoading = false
                            if (success && role != null) {
                                onLoginSuccess(role)
                            } else {
                                errorMessage = err ?: "Invalid credentials. Please check your login details."
                            }
                        }
                    }
                },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NavyDark)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = White,
                        strokeWidth = 2.5.dp
                    )
                } else {
                    Text(
                        text = "Login",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = White
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(onClick = onNavigateRegister) {
                Text(
                    text = "Don't have an account? Sign Up",
                    color = NavyDark,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (showForgotPasswordDialog) {
            AlertDialog(
                onDismissRequest = { showForgotPasswordDialog = false },
                title = { Text("Reset Password", color = DarkText, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Enter your email address or username to receive a password reset link.", fontSize = 13.sp, color = DarkText)
                        OutlinedTextField(
                            value = resetEmailInput,
                            onValueChange = { resetEmailInput = it },
                            label = { Text("Email / Username", color = Color.DarkGray) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            textStyle = TextStyle(color = Color.Black, fontSize = 14.sp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = White, unfocusedContainerColor = White,
                                focusedTextColor = Color.Black, unfocusedTextColor = Color.Black
                            )
                        )
                        if (resetMessage.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(resetMessage, fontSize = 12.sp, color = AccentBlue, fontWeight = FontWeight.Bold)
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val cleanReset = resetEmailInput.trim()
                            if (cleanReset.isEmpty()) {
                                resetMessage = "Please enter your email or username."
                                return@Button
                            }
                            val formattedResetEmail = (if (cleanReset.contains("@")) cleanReset else "$cleanReset@msc.mw").lowercase()
                            isResetting = true
                            FirebaseAuth.getInstance().sendPasswordResetEmail(formattedResetEmail)
                                .addOnSuccessListener {
                                    isResetting = false
                                    resetMessage = "Password reset email sent successfully! Please check your inbox."
                                }
                                .addOnFailureListener { e ->
                                    isResetting = false
                                    resetMessage = "Failed to send reset email: ${e.localizedMessage}"
                                }
                        },
                        enabled = !isResetting,
                        colors = ButtonDefaults.buttonColors(containerColor = AccentBlue)
                    ) {
                        if (isResetting) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = NavyDeep)
                        } else {
                            Text("Send Reset Link", color = NavyDeep, fontWeight = FontWeight.Bold)
                        }
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showForgotPasswordDialog = false }) {
                        Text("Cancel", color = Color.Red)
                    }
                },
                containerColor = White
            )
        }
    }
}
