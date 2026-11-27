package com.example.malawiserviceconnect1.ui.auth

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.malawiserviceconnect1.data.AppRole
import com.example.malawiserviceconnect1.data.FirebaseRepository
import com.example.malawiserviceconnect1.data.malawiDistricts
import com.example.malawiserviceconnect1.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    onRegisterSuccess: (AppRole) -> Unit,
    onBackToLogin: () -> Unit,
    isDarkMode: Boolean = false
) {
    var isProvider by remember { mutableStateOf(false) }
    var fullName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var selectedDistrict by remember { mutableStateOf(malawiDistricts[0]) }
    var districtExpanded by remember { mutableStateOf(false) }
    var trade by remember { mutableStateOf("Plumbing & Pipe Repair") }
    var certFile by remember { mutableStateOf("") }
    var servicePrice by remember { mutableStateOf("MWK 5,000") }
    var serviceDesc by remember { mutableStateOf("Pipe Leak Repairs") }
    var serviceEstTime by remember { mutableStateOf("~1-2 hrs") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }

    val isPasswordValid = password.trim().length >= 6 && password.isNotBlank()
    val isFormValid = fullName.isNotBlank() && username.isNotBlank() && email.isNotBlank() && isPasswordValid

    val bg = if (isDarkMode) NavyDeep else SoftIceBlue
    val topBarBg = if (isDarkMode) NavyDark else White
    val titleColor = if (isDarkMode) White else DarkText
    val subColor = if (isDarkMode) SoftIceBlue else NavyDark

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sign Up", fontWeight = FontWeight.Bold, color = PumpkinOrange) },
                navigationIcon = {
                    IconButton(onClick = onBackToLogin) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = PumpkinOrange)
                    }
                },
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
            Text(
                text = "Create MSC Account",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = titleColor
            )
            Text(
                text = "Sign up as Customer or Service Provider",
                fontSize = 13.sp,
                color = subColor
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (isDarkMode) NavyDark else White, RoundedCornerShape(12.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                RoleTabButton(
                    title = "Customer",
                    isSelected = !isProvider,
                    onClick = { isProvider = false },
                    isDarkMode = isDarkMode
                )
                RoleTabButton(
                    title = "Service Provider",
                    isSelected = isProvider,
                    onClick = { isProvider = true },
                    isDarkMode = isDarkMode
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = { Text("Full Name", color = Color.DarkGray) },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = PumpkinOrange) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                textStyle = TextStyle(color = Color.Black, fontSize = 16.sp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = White, unfocusedContainerColor = White,
                    focusedTextColor = Color.Black, unfocusedTextColor = Color.Black,
                    focusedLabelColor = PumpkinOrange, unfocusedLabelColor = Color.DarkGray
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = username,
                onValueChange = { username = it.lowercase().trim() },
                label = { Text("Username (Unique login handle)", color = Color.DarkGray) },
                leadingIcon = { Icon(Icons.Default.AccountCircle, contentDescription = null, tint = PumpkinOrange) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                textStyle = TextStyle(color = Color.Black, fontSize = 16.sp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = White, unfocusedContainerColor = White,
                    focusedTextColor = Color.Black, unfocusedTextColor = Color.Black,
                    focusedLabelColor = PumpkinOrange, unfocusedLabelColor = Color.DarkGray
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email Address", color = Color.DarkGray) },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = PumpkinOrange) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                textStyle = TextStyle(color = Color.Black, fontSize = 16.sp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = White, unfocusedContainerColor = White,
                    focusedTextColor = Color.Black, unfocusedTextColor = Color.Black,
                    focusedLabelColor = PumpkinOrange, unfocusedLabelColor = Color.DarkGray
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = phone,
                onValueChange = { input ->
                    val clean = input.trim()
                    if (clean.startsWith("+265")) {
                        if (clean.length <= 13) phone = clean
                    } else if (clean.startsWith("0")) {
                        if (clean.length <= 10) phone = clean
                    } else if (clean.startsWith("+")) {
                        if (clean.length <= 13) phone = clean
                    } else {
                        if (clean.length <= 10) phone = clean
                    }
                    if (errorMessage.isNotEmpty()) errorMessage = ""
                },
                label = { Text("Mobile Number (e.g. +265991234567 or 0991234567)", color = Color.DarkGray) },
                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = PumpkinOrange) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                textStyle = TextStyle(color = Color.Black, fontSize = 16.sp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = White, unfocusedContainerColor = White,
                    focusedTextColor = Color.Black, unfocusedTextColor = Color.Black,
                    focusedLabelColor = PumpkinOrange, unfocusedLabelColor = Color.DarkGray
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = selectedDistrict,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Select District", color = Color.DarkGray) },
                    leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null, tint = PumpkinOrange) },
                    trailingIcon = {
                        IconButton(onClick = { districtExpanded = true }) {
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = NavyDeep)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    textStyle = TextStyle(color = Color.Black, fontSize = 16.sp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = White, unfocusedContainerColor = White,
                        focusedTextColor = Color.Black, unfocusedTextColor = Color.Black,
                        focusedLabelColor = PumpkinOrange, unfocusedLabelColor = Color.DarkGray
                    )
                )
                DropdownMenu(
                    expanded = districtExpanded,
                    onDismissRequest = { districtExpanded = false },
                    modifier = Modifier.background(White)
                ) {
                    malawiDistricts.forEach { dist ->
                        DropdownMenuItem(
                            text = { Text(dist, color = Color.Black, fontWeight = FontWeight.SemiBold) },
                            onClick = {
                                selectedDistrict = dist
                                districtExpanded = false
                            }
                        )
                    }
                }
            }

            if (isProvider) {
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = trade,
                    onValueChange = { trade = it },
                    label = { Text("Primary Trade", color = Color.DarkGray) },
                    leadingIcon = { Icon(Icons.Default.Build, contentDescription = null, tint = PumpkinOrange) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    textStyle = TextStyle(color = Color.Black, fontSize = 16.sp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = White, unfocusedContainerColor = White,
                        focusedTextColor = Color.Black, unfocusedTextColor = Color.Black,
                        focusedLabelColor = PumpkinOrange, unfocusedLabelColor = Color.DarkGray
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))
                val launcher = rememberLauncherForActivityResult(
                    ActivityResultContracts.GetContent()
                ) { uri ->
                    uri?.let { certFile = it.lastPathSegment ?: "TEVETA_Certificate.pdf" }
                }
                Button(
                    onClick = { launcher.launch("*/*") },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PumpkinOrange),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.AttachFile, contentDescription = null, tint = White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (certFile.isEmpty()) "Upload TEVETA / Police Cert (*Required)" else "Attached: $certFile", color = White, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = serviceDesc,
                        onValueChange = { serviceDesc = it },
                        label = { Text("First Service", color = Color.DarkGray) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        textStyle = TextStyle(color = Color.Black, fontSize = 14.sp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = White, unfocusedContainerColor = White,
                            focusedTextColor = Color.Black, unfocusedTextColor = Color.Black,
                            focusedLabelColor = PumpkinOrange, unfocusedLabelColor = Color.DarkGray
                        )
                    )
                    OutlinedTextField(
                        value = servicePrice,
                        onValueChange = { servicePrice = it },
                        label = { Text("Price (MWK)", color = Color.DarkGray) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        textStyle = TextStyle(color = Color.Black, fontSize = 14.sp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = White, unfocusedContainerColor = White,
                            focusedTextColor = Color.Black, unfocusedTextColor = Color.Black,
                            focusedLabelColor = PumpkinOrange, unfocusedLabelColor = Color.DarkGray
                        )
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = serviceEstTime,
                    onValueChange = { serviceEstTime = it },
                    label = { Text("Estimated Time (e.g. ~1-2 hrs)", color = Color.DarkGray) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    textStyle = TextStyle(color = Color.Black, fontSize = 14.sp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = White, unfocusedContainerColor = White,
                        focusedTextColor = Color.Black, unfocusedTextColor = Color.Black,
                        focusedLabelColor = PumpkinOrange, unfocusedLabelColor = Color.DarkGray
                    )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { 
                    password = it
                    if (errorMessage.isNotEmpty()) errorMessage = ""
                },
                label = { Text("Password", color = Color.DarkGray) },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = PumpkinOrange) },
                trailingIcon = {
                    val image = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff
                    val description = if (passwordVisible) "Hide password" else "Show password"
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(imageVector = image, contentDescription = description, tint = PumpkinOrange)
                    }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                textStyle = TextStyle(color = Color.Black, fontSize = 16.sp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = White, unfocusedContainerColor = White,
                    focusedTextColor = Color.Black, unfocusedTextColor = Color.Black,
                    focusedLabelColor = PumpkinOrange, unfocusedLabelColor = Color.DarkGray
                )
            )

            // Password helper text
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Password must be at least 6 characters",
                color = if (password.isNotEmpty() && !isPasswordValid) Color.Red else Color.Gray,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.align(Alignment.Start)
            )

            if (errorMessage.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = errorMessage, color = Color.Red, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    val cleanPhone = phone.trim()
                    if (cleanPhone.isEmpty()) {
                        errorMessage = "Mobile number cannot be empty."
                        return@Button
                    }
                    if (cleanPhone.startsWith("+265") && cleanPhone.length != 13) {
                        errorMessage = "Phone number starting with +265 must be exactly 13 characters."
                        return@Button
                    }
                    if (cleanPhone.startsWith("0") && cleanPhone.length != 10) {
                        errorMessage = "Phone number starting with 0 must be exactly 10 digits."
                        return@Button
                    }
                    val cleanEmail = email.trim()
                    val isEmailValid = cleanEmail.contains("@") && cleanEmail.substringAfter("@").contains(".") && cleanEmail.substringAfterLast(".").length >= 2
                    if (!isEmailValid) {
                        errorMessage = "Please enter a valid email address (e.g. user@gmail.com)."
                        return@Button
                    }
                    if (username.trim().isEmpty()) {
                        errorMessage = "Username cannot be empty."
                        return@Button
                    }
                    if (!isPasswordValid) {
                        errorMessage = "Password must be at least 6 characters."
                        return@Button
                    }
                    if (isProvider && certFile.trim().isEmpty()) {
                        errorMessage = "TEVETA / Police Certification document upload is required for Service Providers."
                        return@Button
                    }
                    if (fullName.trim().isEmpty()) {
                        errorMessage = "Full name cannot be empty."
                        return@Button
                    }

                    isLoading = true
                    val role = if (isProvider) AppRole.SERVICE_PROVIDER else AppRole.CLIENT
                    val extraData = if (isProvider) {
                        mapOf(
                            "trade" to trade,
                            "certFile" to certFile,
                            "phone" to cleanPhone,
                            "servicePrice" to servicePrice,
                            "serviceDesc" to serviceDesc,
                            "serviceEstTime" to serviceEstTime,
                            "username" to username.lowercase().trim()
                        )
                    } else mapOf(
                        "phone" to cleanPhone,
                        "username" to username.lowercase().trim()
                    )

                    FirebaseRepository.registerUser(
                        name = fullName,
                        email = email,
                        password = password,
                        role = role,
                        district = selectedDistrict,
                        extraMap = extraData
                    ) { success, error ->
                        isLoading = false
                        if (success) {
                            showSuccessDialog = true
                        } else {
                            errorMessage = error ?: "Registration failed. Please try again."
                        }
                    }
                },
                enabled = !isLoading && isFormValid,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PumpkinOrange)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = White,
                        strokeWidth = 2.5.dp
                    )
                } else {
                    Text(
                        text = "Sign Up",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = White
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(onClick = onBackToLogin) {
                Text(
                    text = "Already have an account? Login",
                    color = PumpkinOrange,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (showSuccessDialog) {
            AlertDialog(
                onDismissRequest = {
                    showSuccessDialog = false
                    onRegisterSuccess(if (isProvider) AppRole.SERVICE_PROVIDER else AppRole.CLIENT)
                },
                title = { Text("Registration Complete!", fontWeight = FontWeight.Bold, color = DarkText) },
                text = { Text("Your account has been created successfully. Please log in with your credentials.", fontSize = 14.sp, color = DarkText) },
                confirmButton = {
                    Button(
                        onClick = {
                            showSuccessDialog = false
                            onRegisterSuccess(if (isProvider) AppRole.SERVICE_PROVIDER else AppRole.CLIENT)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PumpkinOrange)
                    ) {
                        Text("Go to Login", color = White, fontWeight = FontWeight.Bold)
                    }
                },
                containerColor = White
            )
        }
    }
}

@Composable
fun RowScope.RoleTabButton(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    isDarkMode: Boolean = false
) {
    val backgroundColor = if (isSelected) PumpkinOrange else Color.Transparent
    val contentColor = if (isSelected) White else if (isDarkMode) White else DarkText

    Surface(
        modifier = Modifier
            .weight(1f)
            .height(40.dp),
        shape = RoundedCornerShape(10.dp),
        color = backgroundColor,
        onClick = onClick
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = contentColor
            )
        }
    }
}
