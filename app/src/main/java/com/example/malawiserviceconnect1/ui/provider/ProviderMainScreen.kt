package com.example.malawiserviceconnect1.ui.provider

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CardMembership
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.malawiserviceconnect1.data.BookingItem
import com.example.malawiserviceconnect1.data.FirebaseRepository
import com.example.malawiserviceconnect1.data.ProviderCatalogService
import com.example.malawiserviceconnect1.data.malawiLanguages
import com.example.malawiserviceconnect1.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProviderMainScreen(
    onOpenChat: (String, String) -> Unit,
    onLogout: () -> Unit,
    isDarkMode: Boolean,
    onToggleTheme: (Boolean) -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }
    var showMenuDialog by remember { mutableStateOf(false) }
    var showNotifDialog by remember { mutableStateOf(false) }
    var language by remember { mutableStateOf("English") }

    val bookings = remember { mutableStateListOf<BookingItem>() }
    val catalog = remember { mutableStateListOf<ProviderCatalogService>() }

    DisposableEffect(Unit) {
        val bookingsRegistration = FirebaseRepository.listenToBookings { updatedBookings ->
            bookings.clear()
            bookings.addAll(updatedBookings)
        }
        val providerUid = FirebaseRepository.currentUserProfile?.id.orEmpty()
        val catalogRegistration = FirebaseRepository.listenToCatalog(providerUid) { updatedCatalog ->
            catalog.clear()
            catalog.addAll(updatedCatalog)
        }
        onDispose {
            bookingsRegistration.remove()
            catalogRegistration.remove()
        }
    }

    val surface = if (isDarkMode) NavyDark else White
    val textColor = if (isDarkMode) White else DarkText

    Scaffold(
        topBar = {
            Surface(
                color = surface,
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Malawi Service Connect - Provider Portal",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = PumpkinOrange
                    )
                    Row {
                        IconButton(onClick = { showNotifDialog = true }) {
                            Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = PumpkinOrange)
                        }
                        IconButton(onClick = { showMenuDialog = true }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu", tint = PumpkinOrange)
                        }
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(containerColor = surface) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") },
                    label = { Text("Dashboard", fontSize = 10.sp, color = textColor) },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = PumpkinOrange, unselectedIconColor = textColor, indicatorColor = NavyDark)
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.CalendarToday, contentDescription = "Bookings") },
                    label = { Text("Bookings", fontSize = 10.sp, color = textColor) },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = PumpkinOrange, unselectedIconColor = textColor, indicatorColor = NavyDark)
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Schedule, contentDescription = "Availability") },
                    label = { Text("Availability", fontSize = 10.sp, color = textColor) },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = PumpkinOrange, unselectedIconColor = textColor, indicatorColor = NavyDark)
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.Build, contentDescription = "Services") },
                    label = { Text("Services", fontSize = 10.sp, color = textColor) },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = PumpkinOrange, unselectedIconColor = textColor, indicatorColor = NavyDark)
                )
                NavigationBarItem(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4 },
                    icon = { Icon(Icons.Default.CardMembership, contentDescription = "Subscription") },
                    label = { Text("Sub", fontSize = 10.sp, color = textColor) },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = PumpkinOrange, unselectedIconColor = textColor, indicatorColor = NavyDark)
                )
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize().background(if (isDarkMode) NavyDeep else SoftIceBlue)) {
            when (selectedTab) {
                0 -> ProviderDashboardPage(
                    bookings = bookings,
                    onGoToBookings = { selectedTab = 1 },
                    isDarkMode = isDarkMode
                )
                1 -> ProviderBookingsPage(
                    bookings = bookings,
                    onOpenChat = onOpenChat,
                    isDarkMode = isDarkMode
                )
                2 -> ProviderAvailabilityPage(isDarkMode = isDarkMode)
                3 -> ProviderServicesPage(catalog = catalog, isDarkMode = isDarkMode)
                4 -> ProviderSubscriptionPage(isDarkMode = isDarkMode)
            }
        }

        if (showMenuDialog) {
            var langExpanded by remember { mutableStateOf(false) }
            AlertDialog(
                onDismissRequest = { showMenuDialog = false },
                title = { Text("Provider Settings", color = DarkText, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Certified Trade Specialist • Blantyre", fontSize = 13.sp, color = MutedText)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Dark Mode Theme", color = DarkText)
                            Switch(checked = isDarkMode, onCheckedChange = onToggleTheme, colors = SwitchDefaults.colors(checkedThumbColor = PumpkinOrange))
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Language", color = DarkText)
                            Box {
                                Button(onClick = { langExpanded = true }, colors = ButtonDefaults.buttonColors(containerColor = PumpkinOrange)) {
                                    Text(language, color = White, fontWeight = FontWeight.Bold)
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = White)
                                }
                                DropdownMenu(expanded = langExpanded, onDismissRequest = { langExpanded = false }, modifier = Modifier.background(White)) {
                                    malawiLanguages.forEach { lang ->
                                        DropdownMenuItem(
                                            text = { Text(lang, color = Color.Black, fontWeight = FontWeight.SemiBold) },
                                            onClick = {
                                                language = lang
                                                langExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        Button(
                            onClick = { showMenuDialog = false; onLogout() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Logout Provider", color = White, fontWeight = FontWeight.Bold)
                        }
                    }
                },
                confirmButton = {
                    Button(onClick = { showMenuDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = PumpkinOrange)) {
                        Text("Close", color = White, fontWeight = FontWeight.Bold)
                    }
                },
                containerColor = White
            )
        }

        if (showNotifDialog) {
            AlertDialog(
                onDismissRequest = { showNotifDialog = false },
                title = { Text("Provider Notifications", color = DarkText, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("No new notifications.", fontSize = 13.sp, color = DarkText)
                    }
                },
                confirmButton = {
                    Button(onClick = { showNotifDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = PumpkinOrange)) {
                        Text("Close", color = White, fontWeight = FontWeight.Bold)
                    }
                },
                containerColor = White
            )
        }
    }
}
