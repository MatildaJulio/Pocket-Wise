package com.example.myapplication

import com.example.myapplication.data.TransactionEntity
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Automated Unit Tests for PocketWise System Data Models and Core Functions.
 */
class PocketWiseUnitTest {

    @Test
    fun testTransactionEntityCreation() {
        val transaction = TransactionEntity(
            id = 101L,
            amount = 2500.0,
            type = "INCOME",
            category = "Job",
            note = "Monthly salary",
            date = "01 Oct 2026",
            monthYear = "October 2026"
        )
        assertEquals(101L, transaction.id)
        assertEquals(2500.0, transaction.amount, 0.001)
        assertEquals("INCOME", transaction.type)
        assertEquals("Job", transaction.category)
        assertEquals("Monthly salary", transaction.note)
        assertEquals("01 Oct 2026", transaction.date)
        assertEquals("October 2026", transaction.monthYear)
    }

    @Test
    fun testExpenseTransactionCalculation() {
        val expense = TransactionEntity(
            id = 102L,
            amount = 120.50,
            type = "EXPENSE",
            category = "Utilities",
            note = "Electricity",
            date = "20 Oct 2026",
            monthYear = "October 2026"
        )
        assertEquals("EXPENSE", expense.type)
        assertEquals(120.50, expense.amount, 0.001)
    }
}
