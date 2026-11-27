package com.example.myapplication.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.PocketWiseRepository
import com.example.myapplication.data.TransactionEntity
import com.example.myapplication.data.UserEntity
import com.example.myapplication.util.SecurityUtils
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class PocketWiseViewModel(application: Application) : AndroidViewModel(application) {
    val repository = PocketWiseRepository(application)

    val currentUserIdState = MutableStateFlow(repository.userPreferences.currentUserId)

    val transactions: StateFlow<List<TransactionEntity>> = currentUserIdState
        .flatMapLatest { userId ->
            if (userId.isEmpty()) flowOf(emptyList())
            else repository.getTransactionsForUser(userId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    var isLoggedIn by mutableStateOf(repository.userPreferences.isLoggedIn)
        private set

    var userName by mutableStateOf("")
        private set

    var userEmail by mutableStateOf("")
        private set

    var monthlyBudget by mutableStateOf(100000.0)
        private set

    var currency by mutableStateOf("MWK")
        private set

    var pinCode by mutableStateOf("")
        private set

    var isPinLocked by mutableStateOf(false)
        private set

    var isUnlocked by mutableStateOf(true)
    var unlockedState = mutableStateOf(true)

    var isPremium by mutableStateOf(false)
        private set

    var isAuthLoading by mutableStateOf(false)
        private set

    var authError by mutableStateOf("")
        private set

    var isDataLoading by mutableStateOf(false)
        private set

    val currentMonthYear: String = SimpleDateFormat("MMMM d, yyyy", Locale.getDefault()).format(Date())
    var selectedFilterMonth by mutableStateOf("All")
    var selectedFilterCategory by mutableStateOf("All Categories")

    init {
        if (isLoggedIn && currentUserIdState.value.isNotEmpty()) {
            loadUserData(currentUserIdState.value)
        }
    }

    private fun loadUserData(userId: String) {
        viewModelScope.launch {
            isDataLoading = true
            val user = repository.getUserById(userId)
            if (user != null) {
                userName = user.fullName
                userEmail = user.email
                monthlyBudget = user.monthlyBudget
                currency = user.currency
                pinCode = user.pinCode
                isPinLocked = user.isPinLocked
                isUnlocked = !user.isPinLocked
                unlockedState.value = !user.isPinLocked
                isPremium = user.isPremium
            } else {
                // Invalid user session
                logout()
            }
            isDataLoading = false
        }
    }

    fun clearAuthError() {
        authError = ""
    }

    fun signUp(
        fullName: String,
        email: String,
        password: String,
        confirmPassword: String,
        onSuccess: () -> Unit
    ) {
        authError = ""
        if (fullName.isBlank()) {
            authError = "Please enter your full name."
            return
        }
        if (!SecurityUtils.isValidEmail(email)) {
            authError = "Please enter a valid email address."
            return
        }
        if (password.length < 8) {
            authError = "Password must be at least 8 characters long."
            return
        }
        if (password != confirmPassword) {
            authError = "Passwords do not match."
            return
        }

        viewModelScope.launch {
            isAuthLoading = true
            try {
                val auth = FirebaseAuth.getInstance()
                val authResult = auth.createUserWithEmailAndPassword(email.trim(), password).await()
                val firebaseUser = authResult.user
                val newUserId = firebaseUser?.uid ?: UUID.randomUUID().toString()

                val salt = SecurityUtils.generateSalt()
                val passwordHash = SecurityUtils.hashPassword(password, salt)

                val newUser = UserEntity(
                    userId = newUserId,
                    fullName = fullName.trim(),
                    email = email.trim().lowercase(Locale.getDefault()),
                    passwordHash = passwordHash,
                    salt = salt
                )

                repository.insertUser(newUser)

                // Activate session
                repository.userPreferences.currentUserId = newUserId
                repository.userPreferences.isLoggedIn = true

                currentUserIdState.value = newUserId
                isLoggedIn = true
                userName = newUser.fullName
                userEmail = newUser.email
                monthlyBudget = newUser.monthlyBudget
                currency = newUser.currency
                pinCode = ""
                isPinLocked = false
                isUnlocked = true
                unlockedState.value = true
                isPremium = false

                isAuthLoading = false
                onSuccess()
            } catch (e: Exception) {
                isAuthLoading = false
                authError = e.localizedMessage ?: "Sign up failed. Please try again."
            }
        }
    }

    fun signIn(
        email: String,
        password: String,
        onSuccess: () -> Unit
    ) {
        authError = ""
        if (!SecurityUtils.isValidEmail(email)) {
            authError = "Please enter a valid email address."
            return
        }
        if (password.isBlank()) {
            authError = "Please enter your password."
            return
        }

        viewModelScope.launch {
            isAuthLoading = true
            try {
                val auth = FirebaseAuth.getInstance()
                val authResult = auth.signInWithEmailAndPassword(email.trim(), password).await()
                val firebaseUser = authResult.user
                val userId = firebaseUser?.uid ?: ""

                var user = if (userId.isNotEmpty()) repository.getUserById(userId) else null
                if (user == null) {
                    user = repository.getUserByEmail(email.trim())
                }

                if (user != null) {
                    repository.userPreferences.currentUserId = user.userId
                    repository.userPreferences.isLoggedIn = true

                    currentUserIdState.value = user.userId
                    isLoggedIn = true

                    userName = user.fullName
                    userEmail = user.email
                    monthlyBudget = user.monthlyBudget
                    currency = user.currency
                    pinCode = user.pinCode
                    isPinLocked = user.isPinLocked
                    isUnlocked = !user.isPinLocked
                    unlockedState.value = !user.isPinLocked
                    isPremium = user.isPremium
                } else {
                    val newUserId = userId.ifEmpty { UUID.randomUUID().toString() }
                    val salt = SecurityUtils.generateSalt()
                    val passwordHash = SecurityUtils.hashPassword(password, salt)
                    val newUser = UserEntity(
                        userId = newUserId,
                        fullName = email.substringBefore("@"),
                        email = email.trim().lowercase(Locale.getDefault()),
                        passwordHash = passwordHash,
                        salt = salt
                    )
                    repository.insertUser(newUser)
                    repository.userPreferences.currentUserId = newUserId
                    repository.userPreferences.isLoggedIn = true

                    currentUserIdState.value = newUserId
                    isLoggedIn = true
                    userName = newUser.fullName
                    userEmail = newUser.email
                }

                isAuthLoading = false
                onSuccess()
            } catch (e: Exception) {
                isAuthLoading = false
                authError = e.localizedMessage ?: "Sign in failed. Wrong password or email."
            }
        }
    }

    fun resetPassword(
        email: String,
        newPassword: String,
        onResult: (Boolean, String) -> Unit
    ) {
        if (!SecurityUtils.isValidEmail(email)) {
            onResult(false, "Please enter a valid email address.")
            return
        }
        if (newPassword.length < 8) {
            onResult(false, "New password must be at least 8 characters.")
            return
        }

        viewModelScope.launch {
            try {
                val auth = FirebaseAuth.getInstance()
                auth.sendPasswordResetEmail(email.trim()).await()

                val user = repository.getUserByEmail(email.trim())
                if (user != null) {
                    val newSalt = SecurityUtils.generateSalt()
                    val newHash = SecurityUtils.hashPassword(newPassword, newSalt)
                    repository.updateUser(user.copy(passwordHash = newHash, salt = newSalt))
                }

                onResult(true, "Password reset email sent successfully! Check your inbox.")
            } catch (e: Exception) {
                onResult(false, e.localizedMessage ?: "Password reset failed.")
            }
        }
    }

    fun logout(onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            try {
                FirebaseAuth.getInstance().signOut()
            } catch (_: Exception) {}

            repository.userPreferences.clearSession()
            currentUserIdState.value = ""
            isLoggedIn = false

            userName = ""
            userEmail = ""
            monthlyBudget = 100000.0
            currency = "MWK"
            pinCode = ""
            isPinLocked = false
            isUnlocked = true
            unlockedState.value = true
            isPremium = false

            onComplete()
        }
    }

    fun updateBudget(newBudget: Double) {
        viewModelScope.launch {
            monthlyBudget = newBudget
            val userId = currentUserIdState.value
            if (userId.isNotEmpty()) {
                val user = repository.getUserById(userId)
                if (user != null) {
                    repository.updateUser(user.copy(monthlyBudget = newBudget))
                }
            }
        }
    }

    fun setPin(pin: String) {
        viewModelScope.launch {
            val isLocked = pin.isNotEmpty()
            pinCode = pin
            isPinLocked = isLocked
            val userId = currentUserIdState.value
            if (userId.isNotEmpty()) {
                val user = repository.getUserById(userId)
                if (user != null) {
                    repository.updateUser(user.copy(pinCode = pin, isPinLocked = isLocked))
                }
            }
        }
    }

    fun setPinLockState(locked: Boolean) {
        viewModelScope.launch {
            isPinLocked = locked
            val userId = currentUserIdState.value
            if (userId.isNotEmpty()) {
                val user = repository.getUserById(userId)
                if (user != null) {
                    repository.updateUser(user.copy(isPinLocked = locked))
                }
            }
        }
    }

    fun unlockApp(enteredPin: String): Boolean {
        if (enteredPin == pinCode) {
            unlockedState.value = true
            return true
        }
        return false
    }

    fun upgradeToPremium() {
        viewModelScope.launch {
            isPremium = true
            val userId = currentUserIdState.value
            if (userId.isNotEmpty()) {
                val user = repository.getUserById(userId)
                if (user != null) {
                    repository.updateUser(user.copy(isPremium = true))
                }
            }
        }
    }

    fun addTransaction(amount: Double, type: String, category: String, note: String, date: String) {
        viewModelScope.launch {
            val userId = currentUserIdState.value
            if (userId.isEmpty()) return@launch

            val monthYear = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Date())
            val tx = TransactionEntity(
                userId = userId,
                amount = amount,
                type = type,
                category = category,
                note = note,
                date = date,
                monthYear = monthYear
            )
            repository.insertTransaction(tx)
        }
    }

    fun updateTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            val userId = currentUserIdState.value
            if (userId.isEmpty()) return@launch
            repository.updateTransaction(transaction.copy(userId = userId))
        }
    }

    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
        }
    }

    // Calculations
    fun calculateTotalIncome(txList: List<TransactionEntity>): Double {
        return txList.filter { it.type == "INCOME" }.sumOf { it.amount }
    }

    fun calculateTotalExpenses(txList: List<TransactionEntity>): Double {
        return txList.filter { it.type == "EXPENSE" }.sumOf { it.amount }
    }

    fun calculateRemainingBalance(txList: List<TransactionEntity>): Double {
        return calculateTotalIncome(txList) - calculateTotalExpenses(txList)
    }

    fun calculateBudgetUsedPercentage(txList: List<TransactionEntity>): Int {
        if (monthlyBudget <= 0.0) return 0
        val expenses = calculateTotalExpenses(txList)
        val percentage = (expenses / monthlyBudget) * 100
        return percentage.toInt()
    }

    fun isBudgetWarningReached(txList: List<TransactionEntity>): Boolean {
        return calculateBudgetUsedPercentage(txList) >= 80
    }
}
