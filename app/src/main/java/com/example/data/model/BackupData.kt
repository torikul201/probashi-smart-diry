package com.example.data.model

data class BackupData(
    val version: Int = 1,
    val exportDate: String,
    val profile: UserProfileEntity?,
    val settings: AppSettingsEntity?,
    val salaries: List<SalaryEntity> = emptyList(),
    val expenses: List<ExpenseEntity> = emptyList(),
    val documents: List<DocumentEntity> = emptyList(),
    val remittances: List<RemittanceEntity> = emptyList(),
    val workLogs: List<WorkLogEntity> = emptyList(),
    val savingsGoals: List<SavingsGoalEntity> = emptyList(),
    val notes: List<NoteEntity> = emptyList(),
    val tasks: List<TaskEntity> = emptyList(),
    val messMembers: List<MessMemberEntity> = emptyList(),
    val messBazaar: List<MessBazaarEntity> = emptyList(),
    val messSettings: MessSettingsEntity? = null
)
