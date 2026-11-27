package com.example.malawiserviceconnect1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.malawiserviceconnect1.data.AppRole
import com.example.malawiserviceconnect1.data.FirebaseRepository
import com.example.malawiserviceconnect1.ui.admin.AdminMainScreen
import com.example.malawiserviceconnect1.ui.auth.LoginScreen
import com.example.malawiserviceconnect1.ui.auth.RegisterScreen
import com.example.malawiserviceconnect1.ui.auth.SplashScreen
import com.example.malawiserviceconnect1.ui.chat.ChatScreen
import com.example.malawiserviceconnect1.ui.chat.ConversationListPage
import com.example.malawiserviceconnect1.ui.customer.BookingFlowPage
import com.example.malawiserviceconnect1.ui.customer.CategoryProvidersPage
import com.example.malawiserviceconnect1.ui.customer.CustomerMainScreen
import com.example.malawiserviceconnect1.ui.customer.ProviderProfilePage
import com.example.malawiserviceconnect1.ui.provider.ProviderMainScreen
import com.example.malawiserviceconnect1.ui.theme.MalawiServiceConnect1Theme
import com.google.firebase.auth.FirebaseAuth

sealed class Screen {
    object Splash : Screen()
    object Login : Screen()
    object Register : Screen()
    object ClientMain : Screen()
    data class CategoryProviders(val categoryTitle: String) : Screen()
    data class ProviderProfile(val providerUid: String) : Screen()
    data class Booking(val providerUid: String, val serviceId: String) : Screen()
    object ProviderMain : Screen()
    object AdminMain : Screen()
    data class Chat(val conversationId: String, val otherParticipantName: String) : Screen()
    object Conversations : Screen()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var isDarkMode by remember { mutableStateOf(false) }

            MalawiServiceConnect1Theme(darkTheme = isDarkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var currentScreen by remember { mutableStateOf<Screen>(Screen.Splash) }

                    when (val screen = currentScreen) {
                        is Screen.Splash -> {
                            SplashScreen(
                                onTimeout = {
                                    // Cold start: always sign out & go to Login
                                    try {
                                        FirebaseAuth.getInstance().signOut()
                                        FirebaseRepository.currentUserProfile = null
                                    } catch (e: Exception) {}
                                    currentScreen = Screen.Login
                                },
                                isDarkMode = isDarkMode
                            )
                        }
                        is Screen.Login -> {
                            LoginScreen(
                                onLoginSuccess = { role ->
                                    currentScreen = when (role) {
                                        AppRole.CLIENT -> Screen.ClientMain
                                        AppRole.SERVICE_PROVIDER -> Screen.ProviderMain
                                        AppRole.ADMIN -> Screen.AdminMain
                                    }
                                },
                                onNavigateRegister = { currentScreen = Screen.Register },
                                isDarkMode = isDarkMode
                            )
                        }
                        is Screen.Register -> {
                            RegisterScreen(
                                onRegisterSuccess = { _ ->
                                    currentScreen = Screen.Login
                                },
                                onBackToLogin = { currentScreen = Screen.Login },
                                isDarkMode = isDarkMode
                            )
                        }
                        is Screen.ClientMain -> {
                            val profile = FirebaseRepository.currentUserProfile
                            if (profile == null || profile.id.isEmpty()) {
                                LaunchedEffect(Unit) { currentScreen = Screen.Login }
                            } else {
                                CustomerMainScreen(
                                    onNavigateToCategory = { cat -> currentScreen = Screen.CategoryProviders(cat) },
                                    onNavigateToProviderProfile = { uid -> currentScreen = Screen.ProviderProfile(uid) },
                                    onNavigateToBooking = { uid, sId -> currentScreen = Screen.Booking(uid, sId) },
                                    onOpenChat = { convId, name -> currentScreen = Screen.Chat(convId, name) },
                                    onLogout = {
                                        try { FirebaseAuth.getInstance().signOut() } catch (e: Exception) {}
                                        FirebaseRepository.currentUserProfile = null
                                        currentScreen = Screen.Login
                                    },
                                    isDarkMode = isDarkMode,
                                    onToggleTheme = { isDarkMode = it }
                                )
                            }
                        }
                        is Screen.CategoryProviders -> {
                            CategoryProvidersPage(
                                categoryTitle = screen.categoryTitle,
                                onBack = { currentScreen = Screen.ClientMain },
                                onNavigateToProviderProfile = { uid -> currentScreen = Screen.ProviderProfile(uid) },
                                onNavigateToBooking = { uid, sId -> currentScreen = Screen.Booking(uid, sId) },
                                isDarkMode = isDarkMode
                            )
                        }
                        is Screen.ProviderProfile -> {
                            ProviderProfilePage(
                                providerUid = screen.providerUid,
                                onBack = { currentScreen = Screen.ClientMain },
                                onBookService = { uid, sId -> currentScreen = Screen.Booking(uid, sId) },
                                onOpenChat = { pUid, pName ->
                                    val currentUid = FirebaseRepository.currentUserProfile?.id.orEmpty()
                                    val currentName = FirebaseRepository.currentUserProfile?.name.orEmpty().ifEmpty { "User" }
                                    FirebaseRepository.startOrGetConversation(currentUid, pUid, currentName, pName) { convId ->
                                        currentScreen = Screen.Chat(convId, pName)
                                    }
                                },
                                isDarkMode = isDarkMode
                            )
                        }
                        is Screen.Booking -> {
                            BookingFlowPage(
                                providerUid = screen.providerUid,
                                serviceId = screen.serviceId,
                                onBack = { currentScreen = Screen.ClientMain },
                                onBookingConfirmed = { currentScreen = Screen.ClientMain },
                                isDarkMode = isDarkMode
                            )
                        }
                        is Screen.ProviderMain -> {
                            val profile = FirebaseRepository.currentUserProfile
                            if (profile == null || profile.id.isEmpty()) {
                                LaunchedEffect(Unit) { currentScreen = Screen.Login }
                            } else {
                                ProviderMainScreen(
                                    onOpenChat = { convId, name -> currentScreen = Screen.Chat(convId, name) },
                                    onLogout = {
                                        try { FirebaseAuth.getInstance().signOut() } catch (e: Exception) {}
                                        FirebaseRepository.currentUserProfile = null
                                        currentScreen = Screen.Login
                                    },
                                    isDarkMode = isDarkMode,
                                    onToggleTheme = { isDarkMode = it }
                                )
                            }
                        }
                        is Screen.AdminMain -> {
                            val profile = FirebaseRepository.currentUserProfile
                            if (profile == null || profile.id.isEmpty()) {
                                LaunchedEffect(Unit) { currentScreen = Screen.Login }
                            } else {
                                AdminMainScreen(
                                    onLogout = {
                                        try { FirebaseAuth.getInstance().signOut() } catch (e: Exception) {}
                                        FirebaseRepository.currentUserProfile = null
                                        currentScreen = Screen.Login
                                    },
                                    isDarkMode = isDarkMode,
                                    onToggleTheme = { isDarkMode = it }
                                )
                            }
                        }
                        is Screen.Chat -> {
                            val backScreen = if (FirebaseRepository.currentUserProfile?.role == AppRole.SERVICE_PROVIDER) Screen.ProviderMain else Screen.ClientMain
                            ChatScreen(
                                conversationId = screen.conversationId,
                                otherParticipantName = screen.otherParticipantName,
                                onBack = { currentScreen = backScreen },
                                isDarkMode = isDarkMode
                            )
                        }
                        is Screen.Conversations -> {
                            val backScreen = if (FirebaseRepository.currentUserProfile?.role == AppRole.SERVICE_PROVIDER) Screen.ProviderMain else Screen.ClientMain
                            ConversationListPage(
                                onOpenConversation = { convId, name -> currentScreen = Screen.Chat(convId, name) },
                                isDarkMode = isDarkMode
                            )
                        }
                    }
                }
            }
        }
    }
}
//Demo accounts
//John Magalasi, Plumber,Service@gmail.com,password:Provider1
//Thokozani Lwanda, Client,tk@gmail.com,password:Customer1
//admin@gmail.com,Admin,password:Admin1.1
