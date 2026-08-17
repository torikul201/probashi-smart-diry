package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "salaries")
data class SalaryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val basicSalary: Double = 0.0,
    val overtime: Double = 0.0,
    val bonus: Double = 0.0,
    val otherIncome: Double = 0.0,
    val date: String, // YYYY-MM-DD
    val note: String = ""
) {
    val totalIncome: Double
        get() = basicSalary + overtime + bonus + otherIncome
}

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val amount: Double,
    val category: String, // Food, Rent, Market, Transport, Mobile Recharge, Electricity, Medical, Family, Bills, Shopping, Other
    val date: String, // YYYY-MM-DD
    val paymentMethod: String = "Cash", // Cash, Card, Mobile Banking
    val note: String = ""
)

@Entity(tableName = "documents")
data class DocumentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val documentName: String, // Passport, Iqama, Visa, Work Contract, Medical, Other
    val documentNumber: String,
    val issueDate: String, // YYYY-MM-DD
    val expiryDate: String, // YYYY-MM-DD
    val note: String = "",
    val imageUri: String = ""
)

@Entity(tableName = "remittances")
data class RemittanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sarAmount: Double, // Foreign currency amount (e.g. SAR)
    val exchangeRate: Double,
    val date: String, // YYYY-MM-DD
    val receiver: String,
    val method: String, // bKash, Nagad, Dutch-Bangla, Western Union, Bank, Other
    val reference: String = "",
    val status: String = "Completed"
) {
    val bdtAmount: Double
        get() = sarAmount * exchangeRate
}

@Entity(tableName = "work_logs")
data class WorkLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String, // YYYY-MM-DD
    val startTime: String, // HH:mm
    val endTime: String, // HH:mm
    val breakMinutes: Int = 0,
    val regularHours: Double = 8.0,
    val overtimeHours: Double = 0.0,
    val overtimeRate: Double = 0.0,
    val note: String = ""
) {
    val estimatedOvertimeIncome: Double
        get() = overtimeHours * overtimeRate
}

@Entity(tableName = "savings_goals")
data class SavingsGoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val goalName: String,
    val targetAmount: Double,
    val currentAmount: Double = 0.0,
    val targetDate: String // YYYY-MM-DD
) {
    val progressPercent: Float
        get() = if (targetAmount > 0) ((currentAmount / targetAmount) * 100).toFloat().coerceIn(0f, 100f) else 0f

    val remainingAmount: Double
        get() = (targetAmount - currentAmount).coerceAtLeast(0.0)
}

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val date: String, // YYYY-MM-DD
    val category: String = "Personal", // Personal, Work, Family, Important, Other
    val isPinned: Boolean = false
)

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val dueDate: String, // YYYY-MM-DD
    val priority: String = "Medium", // Low, Medium, High
    val isCompleted: Boolean = false
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "Torikul Sheikh",
    val profession: String = "Construction Worker",
    val country: String = "Saudi Arabia",
    val phone: String = "+966 50 123 4567",
    val email: String = "torikul60love@gmail.com",
    val photoUri: String = ""
)

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val language: String = "bn", // "bn" or "en"
    val isDarkMode: Boolean = true,
    val monthlyBudget: Double = 1500.0,
    val isAppLockEnabled: Boolean = false,
    val pinCodeHash: String = "" // PIN code
)

@Entity(tableName = "mess_members")
data class MessMemberEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String = "",
    val isActive: Boolean = true,
    val colorIndex: Int = 0
)

@Entity(tableName = "mess_bazaar")
data class MessBazaarEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val memberId: Long,
    val memberName: String,
    val amount: Double,
    val date: String, // YYYY-MM-DD
    val note: String = "",
    val monthKey: String = "" // e.g. "2026-08"
)

@Entity(tableName = "mess_settings")
data class MessSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val roomRent: Double = 500.0,
    val currency: String = "৳",
    val monthYear: String = "আগস্ট ২০২৬"
)

data class MonthlyFinancialData(
    val monthKey: String,       // e.g. "2026-08"
    val monthLabel: String,     // e.g. "আগস্ট"
    val monthLabelEn: String,   // e.g. "Aug"
    val year: String,           // e.g. "2026"
    val income: Double,         // Total income for month
    val expense: Double         // Total expenses for month
) {
    val netSavings: Double get() = income - expense
    val savingsRate: Float get() = if (income > 0) ((income - expense) / income * 100).toFloat().coerceIn(-100f, 100f) else if (expense > 0) -100f else 0f
    val isHealthy: Boolean get() = income >= expense
}

@Entity(tableName = "debts")
data class DebtEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val personName: String,
    val phone: String = "",
    val type: String = "LENT", // "LENT" (আমি পাবো / পাওনা) or "BORROWED" (আমি দেবো / দেনা)
    val amount: Double,
    val paidAmount: Double = 0.0,
    val startDate: String, // YYYY-MM-DD
    val dueDate: String = "", // YYYY-MM-DD
    val note: String = "",
    val isSettled: Boolean = false
) {
    val remainingAmount: Double
        get() = (amount - paidAmount).coerceAtLeast(0.0)

    val progressPercent: Float
        get() = if (amount > 0) ((paidAmount / amount) * 100).toFloat().coerceIn(0f, 100f) else 0f
}

data class BackupPreviewSummary(
    val exportDate: String,
    val appName: String,
    val salaryCount: Int = 0,
    val expenseCount: Int = 0,
    val documentCount: Int = 0,
    val remittanceCount: Int = 0,
    val messBazaarCount: Int = 0,
    val messMemberCount: Int = 0,
    val savingsGoalCount: Int = 0,
    val workLogCount: Int = 0,
    val noteCount: Int = 0,
    val taskCount: Int = 0,
    val debtCount: Int = 0,
    val profileName: String = "",
    val totalFinancialVolume: Double = 0.0,
    val isValid: Boolean = true
) {
    val totalRecords: Int
        get() = salaryCount + expenseCount + documentCount + remittanceCount + messBazaarCount + savingsGoalCount + workLogCount + noteCount + taskCount + debtCount
}


