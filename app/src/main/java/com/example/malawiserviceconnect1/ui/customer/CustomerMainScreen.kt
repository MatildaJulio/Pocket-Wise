package com.example.malawiserviceconnect1.ui.customer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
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
import com.example.malawiserviceconnect1.ui.theme.*

@Composable
fun CustomerMainScreen(
    onNavigateToCategory: (String) -> Unit,
    onNavigateToProviderProfile: (String) -> Unit,
    onNavigateToBooking: (String, String) -> Unit,
    onOpenChat: (String, String) -> Unit,
    onLogout: () -> Unit,
    isDarkMode: Boolean,
    onToggleTheme: (Boolean) -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }
    var showNotificationsDialog by remember { mutableStateOf(false) }

    val initialProfile = FirebaseRepository.currentUserProfile
    var userName by remember { mutableStateOf(initialProfile?.name.orEmpty()) }
    var userEmail by remember { mutableStateOf(initialProfile?.email.orEmpty()) }
    var userDistrict by remember { mutableStateOf(initialProfile?.district.orEmpty().ifEmpty { "Blantyre" }) }
    var language by remember { mutableStateOf("English") }

    val demoBookings = remember { mutableStateListOf<BookingItem>() }

    DisposableEffect(Unit) {
        val registration = FirebaseRepository.listenToBookings { updatedList ->
            demoBookings.clear()
            demoBookings.addAll(updatedList)
        }
        onDispose {
            registration.remove()
        }
    }

    val bg = if (isDarkMode) NavyDeep else SoftIceBlue
    val surface = if (isDarkMode) NavyDark else White
    val textColor = if (isDarkMode) White else DarkText

    val labels = remember(language) {
        when (language) {
            "Chichewa" -> mapOf(
                "home" to "Pakhomo", "bookings" to "Ena ya Ine", "profile" to "Mbiri",
                "welcome" to "Takulandilani,", "find" to "Pezani amisiri ovomerezeka m'Malawi"
            )
            "Tumbuka" -> mapOf(
                "home" to "Kaya", "bookings" to "Sungiro", "profile" to "Munthu",
                "welcome" to "Tawongera,", "find" to "Sanga wamisiri mu Malawi"
            )
            else -> mapOf(
                "home" to "Dashboard", "bookings" to "My Bookings", "profile" to "Profile",
                "welcome" to "Welcome back,", "find" to "Find verified local trade experts in Malawi"
            )
        }
    }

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
                        text = "Malawi Service Connect",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = PumpkinOrange
                    )
                    IconButton(onClick = { showNotificationsDialog = true }) {
                        Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = PumpkinOrange)
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(containerColor = surface) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text(labels["home"] ?: "Dashboard", color = textColor) },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = PumpkinOrange, unselectedIconColor = textColor, indicatorColor = NavyDark)
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.CalendarToday, contentDescription = "Bookings") },
                    label = { Text(labels["bookings"] ?: "My Bookings", color = textColor) },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = PumpkinOrange, unselectedIconColor = textColor, indicatorColor = NavyDark)
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                    label = { Text(labels["profile"] ?: "Profile", color = textColor) },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = PumpkinOrange, unselectedIconColor = textColor, indicatorColor = NavyDark)
                )
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).background(bg).fillMaxSize()) {
            when (selectedTab) {
                0 -> CustomerDashboardPage(
                    userName = userName,
                    userDistrict = userDistrict,
                    welcomeText = labels["welcome"] ?: "Welcome back,",
                    findText = labels["find"] ?: "Find verified local trade experts",
                    onNavigateToCategory = onNavigateToCategory,
                    onNavigateToProviderProfile = onNavigateToProviderProfile,
                    onNavigateToBooking = onNavigateToBooking,
                    onGoToSearch = { selectedTab = 0 },
                    isDarkMode = isDarkMode
                )
                1 -> CustomerBookingsPage(
                    bookings = demoBookings,
                    onOpenChat = onOpenChat,
                    isDarkMode = isDarkMode
                )
                2 -> CustomerProfilePage(
                    userName = userName,
                    userEmail = userEmail,
                    userDistrict = userDistrict,
                    isDarkMode = isDarkMode,
                    language = language,
                    onUpdateProfile = { n, e, d -> userName = n; userEmail = e; userDistrict = d },
                    onToggleTheme = onToggleTheme,
                    onChangeLanguage = { language = it },
                    onLogout = onLogout
                )
            }
        }

        if (showNotificationsDialog) {
            AlertDialog(
                onDismissRequest = { showNotificationsDialog = false },
                title = { Text("Profile Notifications", color = DarkText, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("No new notifications.", fontSize = 13.sp, color = DarkText)
                    }
                },
                confirmButton = {
                    Button(onClick = { showNotificationsDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = PumpkinOrange)) {
                        Text("Close", color = White, fontWeight = FontWeight.Bold)
                    }
                },
                containerColor = White
            )
        }
    }
}
