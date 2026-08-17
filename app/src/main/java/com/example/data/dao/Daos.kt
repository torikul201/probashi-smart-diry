package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SalaryDao {
    @Query("SELECT * FROM salaries ORDER BY date DESC")
    fun getAllSalaries(): Flow<List<SalaryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSalary(salary: SalaryEntity): Long

    @Update
    suspend fun updateSalary(salary: SalaryEntity)

    @Query("DELETE FROM salaries WHERE id = :id")
    suspend fun deleteSalaryById(id: Long)

    @Query("DELETE FROM salaries")
    suspend fun deleteAll()
}

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses ORDER BY date DESC")
    fun getAllExpenses(): Flow<List<ExpenseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: ExpenseEntity): Long

    @Update
    suspend fun updateExpense(expense: ExpenseEntity)

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun deleteExpenseById(id: Long)

    @Query("DELETE FROM expenses")
    suspend fun deleteAll()
}

@Dao
interface DocumentDao {
    @Query("SELECT * FROM documents ORDER BY expiryDate ASC")
    fun getAllDocuments(): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents ORDER BY expiryDate ASC")
    suspend fun getAllDocumentsList(): List<DocumentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(document: DocumentEntity): Long

    @Update
    suspend fun updateDocument(document: DocumentEntity)

    @Query("DELETE FROM documents WHERE id = :id")
    suspend fun deleteDocumentById(id: Long)

    @Query("DELETE FROM documents")
    suspend fun deleteAll()
}

@Dao
interface RemittanceDao {
    @Query("SELECT * FROM remittances ORDER BY date DESC")
    fun getAllRemittances(): Flow<List<RemittanceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRemittance(remittance: RemittanceEntity): Long

    @Update
    suspend fun updateRemittance(remittance: RemittanceEntity)

    @Query("DELETE FROM remittances WHERE id = :id")
    suspend fun deleteRemittanceById(id: Long)

    @Query("DELETE FROM remittances")
    suspend fun deleteAll()
}

@Dao
interface WorkLogDao {
    @Query("SELECT * FROM work_logs ORDER BY date DESC")
    fun getAllWorkLogs(): Flow<List<WorkLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkLog(workLog: WorkLogEntity): Long

    @Update
    suspend fun updateWorkLog(workLog: WorkLogEntity)

    @Query("DELETE FROM work_logs WHERE id = :id")
    suspend fun deleteWorkLogById(id: Long)

    @Query("DELETE FROM work_logs")
    suspend fun deleteAll()
}

@Dao
interface SavingsDao {
    @Query("SELECT * FROM savings_goals ORDER BY targetDate ASC")
    fun getAllSavingsGoals(): Flow<List<SavingsGoalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavingsGoal(savingsGoal: SavingsGoalEntity): Long

    @Update
    suspend fun updateSavingsGoal(savingsGoal: SavingsGoalEntity)

    @Query("DELETE FROM savings_goals WHERE id = :id")
    suspend fun deleteSavingsGoalById(id: Long)

    @Query("DELETE FROM savings_goals")
    suspend fun deleteAll()
}

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY isPinned DESC, date DESC")
    fun getAllNotes(): Flow<List<NoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteEntity): Long

    @Update
    suspend fun updateNote(note: NoteEntity)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteNoteById(id: Long)

    @Query("DELETE FROM notes")
    suspend fun deleteAll()
}

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY isCompleted ASC, dueDate ASC")
    fun getAllTasks(): Flow<List<TaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity): Long

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteTaskById(id: Long)

    @Query("DELETE FROM tasks")
    suspend fun deleteAll()
}

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun getUserProfile(): Flow<UserProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(profile: UserProfileEntity)

    @Query("DELETE FROM user_profile")
    suspend fun deleteAll()
}

@Dao
interface AppSettingsDao {
    @Query("SELECT * FROM app_settings WHERE id = 1 LIMIT 1")
    fun getSettings(): Flow<AppSettingsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateSettings(settings: AppSettingsEntity)

    @Query("DELETE FROM app_settings")
    suspend fun deleteAll()
}

@Dao
interface MessMemberDao {
    @Query("SELECT * FROM mess_members ORDER BY id ASC")
    fun getAllMembers(): Flow<List<MessMemberEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: MessMemberEntity): Long

    @Update
    suspend fun updateMember(member: MessMemberEntity)

    @Query("DELETE FROM mess_members WHERE id = :id")
    suspend fun deleteMemberById(id: Long)

    @Query("DELETE FROM mess_members")
    suspend fun deleteAll()
}

@Dao
interface MessBazaarDao {
    @Query("SELECT * FROM mess_bazaar ORDER BY date DESC, id DESC")
    fun getAllBazaarEntries(): Flow<List<MessBazaarEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBazaar(bazaar: MessBazaarEntity): Long

    @Update
    suspend fun updateBazaar(bazaar: MessBazaarEntity)

    @Query("DELETE FROM mess_bazaar WHERE id = :id")
    suspend fun deleteBazaarById(id: Long)

    @Query("DELETE FROM mess_bazaar WHERE memberId = :memberId")
    suspend fun deleteBazaarByMemberId(memberId: Long)

    @Query("DELETE FROM mess_bazaar")
    suspend fun deleteAll()
}

@Dao
interface MessSettingsDao {
    @Query("SELECT * FROM mess_settings WHERE id = 1 LIMIT 1")
    fun getMessSettings(): Flow<MessSettingsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateMessSettings(settings: MessSettingsEntity)

    @Query("DELETE FROM mess_settings")
    suspend fun deleteAll()
}

@Dao
interface DebtDao {
    @Query("SELECT * FROM debts ORDER BY isSettled ASC, id DESC")
    fun getAllDebts(): Flow<List<DebtEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDebt(debt: DebtEntity): Long

    @Update
    suspend fun updateDebt(debt: DebtEntity)

    @Query("DELETE FROM debts WHERE id = :id")
    suspend fun deleteDebtById(id: Long)

    @Query("DELETE FROM debts")
    suspend fun deleteAll()
}


