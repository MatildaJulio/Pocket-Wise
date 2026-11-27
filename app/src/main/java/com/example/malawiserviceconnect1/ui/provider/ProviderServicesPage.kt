package com.example.malawiserviceconnect1.ui.provider

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.malawiserviceconnect1.data.FirebaseRepository
import com.example.malawiserviceconnect1.data.ProviderCatalogService
import com.example.malawiserviceconnect1.ui.theme.*

@Composable
fun ProviderServicesPage(
    catalog: MutableList<ProviderCatalogService>,
    isDarkMode: Boolean
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var editServiceTarget by remember { mutableStateOf<ProviderCatalogService?>(null) }

    var newTitle by remember { mutableStateOf("") }
    var newPrice by remember { mutableStateOf("") }
    var newDesc by remember { mutableStateOf("") }
    var newEst by remember { mutableStateOf("~1-2 hrs") }

    val surface = if (isDarkMode) NavyDark else White
    val textColor = if (isDarkMode) White else DarkText

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Services Catalog", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = textColor)
                Button(
                    onClick = { showAddDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = NavyDeep, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Service", color = NavyDeep)
                }
            }
        }

        if (catalog.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(24.dp)) {
                        Text("No services in catalog yet. Tap 'Add Service' to create one.", color = MutedText, fontSize = 14.sp)
                    }
                }
            }
        }

        items(catalog) { s ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(s.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = textColor)
                    Text(s.desc, fontSize = 12.sp, color = MutedText)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Est. Time: ${s.estTime}", fontSize = 12.sp, color = AccentBlue)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(s.price, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = AccentBlue)

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { editServiceTarget = s }, shape = RoundedCornerShape(8.dp)) {
                            Text("Edit", color = textColor)
                        }
                        OutlinedButton(onClick = { catalog.remove(s) }, shape = RoundedCornerShape(8.dp)) {
                            Text("Remove", color = Color.Red)
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add New Service", color = DarkText, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newTitle, onValueChange = { newTitle = it },
                        label = { Text("Service Title", color = Color.DarkGray) },
                        textStyle = TextStyle(color = Color.Black),
                        colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = White, unfocusedContainerColor = White, focusedTextColor = Color.Black, unfocusedTextColor = Color.Black)
                    )
                    OutlinedTextField(
                        value = newPrice, onValueChange = { newPrice = it },
                        label = { Text("Price (e.g. MWK 10,000)", color = Color.DarkGray) },
                        textStyle = TextStyle(color = Color.Black),
                        colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = White, unfocusedContainerColor = White, focusedTextColor = Color.Black, unfocusedTextColor = Color.Black)
                    )
                    OutlinedTextField(
                        value = newDesc, onValueChange = { newDesc = it },
                        label = { Text("Description", color = Color.DarkGray) },
                        textStyle = TextStyle(color = Color.Black),
                        colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = White, unfocusedContainerColor = White, focusedTextColor = Color.Black, unfocusedTextColor = Color.Black)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newTitle.isNotEmpty()) {
                            val newService = ProviderCatalogService("S_${System.currentTimeMillis()}", newTitle, newDesc, newPrice, newEst)
                            catalog.add(newService)
                            FirebaseRepository.addServiceToCatalog(newService) {}
                        }
                        showAddDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentBlue)
                ) {
                    Text("Add", color = NavyDeep, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = White
        )
    }

    editServiceTarget?.let { sTarget ->
        var editName by remember { mutableStateOf(sTarget.name) }
        var editPrice by remember { mutableStateOf(sTarget.price) }
        var editDesc by remember { mutableStateOf(sTarget.desc) }

        AlertDialog(
            onDismissRequest = { editServiceTarget = null },
            title = { Text("Edit Service", color = DarkText, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = editName, onValueChange = { editName = it },
                        label = { Text("Title", color = Color.DarkGray) },
                        textStyle = TextStyle(color = Color.Black),
                        colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = White, unfocusedContainerColor = White, focusedTextColor = Color.Black, unfocusedTextColor = Color.Black)
                    )
                    OutlinedTextField(
                        value = editPrice, onValueChange = { editPrice = it },
                        label = { Text("Price", color = Color.DarkGray) },
                        textStyle = TextStyle(color = Color.Black),
                        colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = White, unfocusedContainerColor = White, focusedTextColor = Color.Black, unfocusedTextColor = Color.Black)
                    )
                    OutlinedTextField(
                        value = editDesc, onValueChange = { editDesc = it },
                        label = { Text("Description", color = Color.DarkGray) },
                        textStyle = TextStyle(color = Color.Black),
                        colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = White, unfocusedContainerColor = White, focusedTextColor = Color.Black, unfocusedTextColor = Color.Black)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        sTarget.name = editName
                        sTarget.price = editPrice
                        sTarget.desc = editDesc
                        editServiceTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentBlue)
                ) {
                    Text("Save", color = NavyDeep, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = White
        )
    }
}
