package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.dao.*
import com.example.data.model.*

@Database(
    entities = [
        SalaryEntity::class,
        ExpenseEntity::class,
        DocumentEntity::class,
        RemittanceEntity::class,
        WorkLogEntity::class,
        SavingsGoalEntity::class,
        NoteEntity::class,
        TaskEntity::class,
        UserProfileEntity::class,
        AppSettingsEntity::class,
        MessMemberEntity::class,
        MessBazaarEntity::class,
        MessSettingsEntity::class,
        DebtEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class ProbashiDatabase : RoomDatabase() {
    abstract fun salaryDao(): SalaryDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun documentDao(): DocumentDao
    abstract fun remittanceDao(): RemittanceDao
    abstract fun workLogDao(): WorkLogDao
    abstract fun savingsDao(): SavingsDao
    abstract fun noteDao(): NoteDao
    abstract fun taskDao(): TaskDao
    abstract fun userProfileDao(): UserProfileDao
    abstract fun appSettingsDao(): AppSettingsDao
    abstract fun messMemberDao(): MessMemberDao
    abstract fun messBazaarDao(): MessBazaarDao
    abstract fun messSettingsDao(): MessSettingsDao
    abstract fun debtDao(): DebtDao

    companion object {
        @Volatile
        private var INSTANCE: ProbashiDatabase? = null

        fun getDatabase(context: Context): ProbashiDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ProbashiDatabase::class.java,
                    "probashi_smart_diary.db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
