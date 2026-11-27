package com.example.malawiserviceconnect1.ui.customer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.malawiserviceconnect1.data.malawiDistricts
import com.example.malawiserviceconnect1.data.malawiLanguages
import com.example.malawiserviceconnect1.ui.theme.*

@Composable
fun CustomerProfilePage(
    userName: String,
    userEmail: String,
    userDistrict: String,
    isDarkMode: Boolean,
    language: String,
    onUpdateProfile: (String, String, String) -> Unit,
    onToggleTheme: (Boolean) -> Unit,
    onChangeLanguage: (String) -> Unit,
    onLogout: () -> Unit
) {
    var nameEdit by remember { mutableStateOf(userName) }
    var emailEdit by remember { mutableStateOf(userEmail) }
    var districtEdit by remember { mutableStateOf(userDistrict) }
    var districtExpanded by remember { mutableStateOf(false) }
    var langExpanded by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }

    val surface = if (isDarkMode) NavyDark else White
    val textColor = if (isDarkMode) White else DarkText

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Client Profile & Settings", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = textColor)
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Edit Profile Details", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = textColor)
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = nameEdit,
                        onValueChange = { nameEdit = it },
                        label = { Text("Full Name", color = Color.DarkGray) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        textStyle = TextStyle(color = Color.Black, fontSize = 14.sp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = White, unfocusedContainerColor = White,
                            focusedTextColor = Color.Black, unfocusedTextColor = Color.Black,
                            focusedLabelColor = White, unfocusedLabelColor = Color.DarkGray
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = emailEdit,
                        onValueChange = { emailEdit = it },
                        label = { Text("Email", color = Color.DarkGray) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        textStyle = TextStyle(color = Color.Black, fontSize = 14.sp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = White, unfocusedContainerColor = White,
                            focusedTextColor = Color.Black, unfocusedTextColor = Color.Black,
                            focusedLabelColor = White, unfocusedLabelColor = Color.DarkGray
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = districtEdit,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("District", color = Color.DarkGray) },
                            trailingIcon = {
                                IconButton(onClick = { districtExpanded = true }) {
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = NavyDeep)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            textStyle = TextStyle(color = Color.Black, fontSize = 14.sp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = White, unfocusedContainerColor = White,
                                focusedTextColor = Color.Black, unfocusedTextColor = Color.Black,
                                focusedLabelColor = White, unfocusedLabelColor = Color.DarkGray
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
                                        districtEdit = dist
                                        districtExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            onUpdateProfile(nameEdit, emailEdit, districtEdit)
                            showSuccessDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Save Changes", color = NavyDeep, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Preferences & Customization", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = textColor)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Dark Mode Theme", fontSize = 14.sp, color = textColor)
                        Switch(
                            checked = isDarkMode,
                            onCheckedChange = onToggleTheme,
                            colors = SwitchDefaults.colors(checkedThumbColor = AccentBlue)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Language", fontSize = 14.sp, color = textColor)
                        Box {
                            Button(
                                onClick = { langExpanded = true },
                                colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(language, color = NavyDeep, fontWeight = FontWeight.Bold)
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = NavyDeep)
                            }
                            DropdownMenu(
                                expanded = langExpanded,
                                onDismissRequest = { langExpanded = false },
                                modifier = Modifier.background(White)
                            ) {
                                malawiLanguages.forEach { lang ->
                                    DropdownMenuItem(
                                        text = { Text(lang, color = Color.Black, fontWeight = FontWeight.SemiBold) },
                                        onClick = {
                                            onChangeLanguage(lang)
                                            langExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Button(
                onClick = onLogout,
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Logout, contentDescription = null, tint = White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Logout", fontWeight = FontWeight.Bold, color = White)
            }
        }
    }

    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { showSuccessDialog = false },
            title = { Text("Profile Update", color = DarkText, fontWeight = FontWeight.Bold) },
            text = { Text("Updated Successfully!", fontSize = 14.sp, color = DarkText, fontWeight = FontWeight.SemiBold) },
            confirmButton = {
                Button(onClick = { showSuccessDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = AccentBlue)) {
                    Text("OK", color = NavyDeep, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = White
        )
    }
}
