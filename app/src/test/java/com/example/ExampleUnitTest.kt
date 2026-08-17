package com.example

import com.example.data.model.DebtEntity
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun debtEntity_remainingAmount_and_progress_areCorrect() {
        val debt = DebtEntity(
            id = 1L,
            personName = "রাফিক ভাই",
            phone = "01700000000",
            type = "LENT",
            amount = 1000.0,
            paidAmount = 400.0,
            startDate = "2026-08-01",
            dueDate = "2026-08-30",
            note = "জরুরি প্রয়োজন",
            isSettled = false
        )

        assertEquals(600.0, debt.remainingAmount, 0.001)
        assertEquals(40.0f, debt.progressPercent, 0.001f)
        assertFalse(debt.isSettled)
    }

    @Test
    fun debtEntity_fullyPaid_calculation() {
        val debt = DebtEntity(
            id = 2L,
            personName = "করিম",
            phone = "01800000000",
            type = "BORROWED",
            amount = 500.0,
            paidAmount = 500.0,
            startDate = "2026-08-10",
            isSettled = true
        )

        assertEquals(0.0, debt.remainingAmount, 0.001)
        assertEquals(100.0f, debt.progressPercent, 0.001f)
        assertTrue(debt.isSettled)
    }
}

