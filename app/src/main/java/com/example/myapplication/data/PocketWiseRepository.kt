package com.example.myapplication.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

class PocketWiseRepository(context: Context) {
    private val db = AppDatabase.getDatabase(context)
    private val transactionDao = db.transactionDao()
    private val userDao = db.userDao()
    val userPreferences = UserPreferences(context)

    suspend fun getUserByEmail(email: String): UserEntity? {
        return userDao.getUserByEmail(email)
    }

    suspend fun getUserById(userId: String): UserEntity? {
        return userDao.getUserById(userId)
    }

    suspend fun insertUser(user: UserEntity) {
        userDao.insertUser(user)
    }

    suspend fun updateUser(user: UserEntity) {
        userDao.updateUser(user)
    }

    fun getTransactionsForUser(userId: String): Flow<List<TransactionEntity>> {
        if (userId.isEmpty()) return emptyFlow()
        return transactionDao.getTransactionsForUser(userId)
    }

    fun getTransactionsByMonthForUser(userId: String, monthYear: String): Flow<List<TransactionEntity>> {
        if (userId.isEmpty()) return emptyFlow()
        return transactionDao.getTransactionsByMonthForUser(userId, monthYear)
    }

    suspend fun insertTransaction(transaction: TransactionEntity) {
        transactionDao.insertTransaction(transaction)
    }

    suspend fun updateTransaction(transaction: TransactionEntity) {
        transactionDao.updateTransaction(transaction)
    }

    suspend fun deleteTransaction(transaction: TransactionEntity) {
        transactionDao.deleteTransaction(transaction)
    }

    suspend fun clearUserData(userId: String) {
        userPreferences.clearSession()
        if (userId.isNotEmpty()) {
            transactionDao.deleteTransactionsForUser(userId)
        }
    }
}
