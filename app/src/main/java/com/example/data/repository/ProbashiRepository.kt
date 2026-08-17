package com.example.data.repository

import com.example.data.database.ProbashiDatabase
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ProbashiRepository(private val db: ProbashiDatabase) {

    val salaries: Flow<List<SalaryEntity>> = db.salaryDao().getAllSalaries()
    val expenses: Flow<List<ExpenseEntity>> = db.expenseDao().getAllExpenses()
    val documents: Flow<List<DocumentEntity>> = db.documentDao().getAllDocuments()
    val remittances: Flow<List<RemittanceEntity>> = db.remittanceDao().getAllRemittances()
    val workLogs: Flow<List<WorkLogEntity>> = db.workLogDao().getAllWorkLogs()
    val savingsGoals: Flow<List<SavingsGoalEntity>> = db.savingsDao().getAllSavingsGoals()
    val notes: Flow<List<NoteEntity>> = db.noteDao().getAllNotes()
    val tasks: Flow<List<TaskEntity>> = db.taskDao().getAllTasks()
    val debts: Flow<List<DebtEntity>> = db.debtDao().getAllDebts()
    val userProfile: Flow<UserProfileEntity?> = db.userProfileDao().getUserProfile()
    val appSettings: Flow<AppSettingsEntity?> = db.appSettingsDao().getSettings()
    val messMembers: Flow<List<MessMemberEntity>> = db.messMemberDao().getAllMembers()
    val messBazaar: Flow<List<MessBazaarEntity>> = db.messBazaarDao().getAllBazaarEntries()
    val messSettings: Flow<MessSettingsEntity?> = db.messSettingsDao().getMessSettings()

    suspend fun initializeAppDefaults() {
        val currentSettings = db.appSettingsDao().getSettings().first()
        if (currentSettings == null) {
            db.appSettingsDao().insertOrUpdateSettings(
                AppSettingsEntity(
                    id = 1,
                    language = "bn",
                    isDarkMode = true,
                    monthlyBudget = 0.0,
                    isAppLockEnabled = false,
                    pinCodeHash = ""
                )
            )
        }

        val currentProfile = db.userProfileDao().getUserProfile().first()
        if (currentProfile == null) {
            db.userProfileDao().insertOrUpdateProfile(
                UserProfileEntity(
                    id = 1,
                    name = "",
                    profession = "",
                    country = "সৌদি আরব",
                    phone = "",
                    email = ""
                )
            )
        }

        val currentMessSettings = db.messSettingsDao().getMessSettings().first()
        if (currentMessSettings == null) {
            val currentMonth = SimpleDateFormat("MMMM yyyy", Locale("bn", "BD")).format(Date())
            db.messSettingsDao().insertOrUpdateMessSettings(
                MessSettingsEntity(
                    id = 1,
                    roomRent = 0.0,
                    currency = "৳",
                    monthYear = currentMonth
                )
            )
        }
    }

    suspend fun clearAllData() {
        db.salaryDao().deleteAll()
        db.expenseDao().deleteAll()
        db.documentDao().deleteAll()
        db.remittanceDao().deleteAll()
        db.workLogDao().deleteAll()
        db.savingsDao().deleteAll()
        db.noteDao().deleteAll()
        db.taskDao().deleteAll()
        db.debtDao().deleteAll()
        db.userProfileDao().deleteAll()
        db.appSettingsDao().deleteAll()
        db.messMemberDao().deleteAll()
        db.messBazaarDao().deleteAll()
        db.messSettingsDao().deleteAll()
        initializeAppDefaults()
    }

    suspend fun resetToDemoData() {
        clearAllData()
    }

    // CRUD Helper Functions
    suspend fun insertSalary(salary: SalaryEntity) = db.salaryDao().insertSalary(salary)
    suspend fun updateSalary(salary: SalaryEntity) = db.salaryDao().updateSalary(salary)
    suspend fun deleteSalary(id: Long) = db.salaryDao().deleteSalaryById(id)

    suspend fun insertExpense(expense: ExpenseEntity) = db.expenseDao().insertExpense(expense)
    suspend fun updateExpense(expense: ExpenseEntity) = db.expenseDao().updateExpense(expense)
    suspend fun deleteExpense(id: Long) = db.expenseDao().deleteExpenseById(id)

    suspend fun insertDocument(doc: DocumentEntity) = db.documentDao().insertDocument(doc)
    suspend fun updateDocument(doc: DocumentEntity) = db.documentDao().updateDocument(doc)
    suspend fun deleteDocument(id: Long) = db.documentDao().deleteDocumentById(id)

    suspend fun insertRemittance(remittance: RemittanceEntity) = db.remittanceDao().insertRemittance(remittance)
    suspend fun updateRemittance(remittance: RemittanceEntity) = db.remittanceDao().updateRemittance(remittance)
    suspend fun deleteRemittance(id: Long) = db.remittanceDao().deleteRemittanceById(id)

    suspend fun insertWorkLog(workLog: WorkLogEntity) = db.workLogDao().insertWorkLog(workLog)
    suspend fun updateWorkLog(workLog: WorkLogEntity) = db.workLogDao().updateWorkLog(workLog)
    suspend fun deleteWorkLog(id: Long) = db.workLogDao().deleteWorkLogById(id)

    suspend fun insertSavingsGoal(goal: SavingsGoalEntity) = db.savingsDao().insertSavingsGoal(goal)
    suspend fun updateSavingsGoal(goal: SavingsGoalEntity) = db.savingsDao().updateSavingsGoal(goal)
    suspend fun deleteSavingsGoal(id: Long) = db.savingsDao().deleteSavingsGoalById(id)

    suspend fun insertNote(note: NoteEntity) = db.noteDao().insertNote(note)
    suspend fun updateNote(note: NoteEntity) = db.noteDao().updateNote(note)
    suspend fun deleteNote(id: Long) = db.noteDao().deleteNoteById(id)

    suspend fun insertTask(task: TaskEntity) = db.taskDao().insertTask(task)
    suspend fun updateTask(task: TaskEntity) = db.taskDao().updateTask(task)
    suspend fun deleteTask(id: Long) = db.taskDao().deleteTaskById(id)

    suspend fun insertDebt(debt: DebtEntity) = db.debtDao().insertDebt(debt)
    suspend fun updateDebt(debt: DebtEntity) = db.debtDao().updateDebt(debt)
    suspend fun deleteDebt(id: Long) = db.debtDao().deleteDebtById(id)

    suspend fun saveProfile(profile: UserProfileEntity) = db.userProfileDao().insertOrUpdateProfile(profile)
    suspend fun saveSettings(settings: AppSettingsEntity) = db.appSettingsDao().insertOrUpdateSettings(settings)

    // Mess / Room Helper Functions
    suspend fun insertMember(member: MessMemberEntity) = db.messMemberDao().insertMember(member)
    suspend fun updateMember(member: MessMemberEntity) = db.messMemberDao().updateMember(member)
    suspend fun deleteMember(id: Long) {
        db.messMemberDao().deleteMemberById(id)
        db.messBazaarDao().deleteBazaarByMemberId(id)
    }

    suspend fun insertBazaar(bazaar: MessBazaarEntity) = db.messBazaarDao().insertBazaar(bazaar)
    suspend fun updateBazaar(bazaar: MessBazaarEntity) = db.messBazaarDao().updateBazaar(bazaar)
    suspend fun deleteBazaar(id: Long) = db.messBazaarDao().deleteBazaarById(id)

    suspend fun saveMessSettings(settings: MessSettingsEntity) = db.messSettingsDao().insertOrUpdateMessSettings(settings)

    // Backup & Restore JSON Logic
    suspend fun exportBackupJson(): String {
        val profile = db.userProfileDao().getUserProfile().first()
        val settings = db.appSettingsDao().getSettings().first()
        val salariesList = db.salaryDao().getAllSalaries().first()
        val expensesList = db.expenseDao().getAllExpenses().first()
        val documentsList = db.documentDao().getAllDocuments().first()
        val remittancesList = db.remittanceDao().getAllRemittances().first()
        val workLogsList = db.workLogDao().getAllWorkLogs().first()
        val savingsList = db.savingsDao().getAllSavingsGoals().first()
        val notesList = db.noteDao().getAllNotes().first()
        val tasksList = db.taskDao().getAllTasks().first()

        val root = JSONObject()
        root.put("app", "Probashi Smart Diary")
        root.put("exportDate", SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date()))

        // Profile
        profile?.let { p ->
            val pObj = JSONObject()
            pObj.put("name", p.name)
            pObj.put("profession", p.profession)
            pObj.put("country", p.country)
            pObj.put("phone", p.phone)
            pObj.put("email", p.email)
            root.put("profile", pObj)
        }

        // Settings
        settings?.let { s ->
            val sObj = JSONObject()
            sObj.put("language", s.language)
            sObj.put("isDarkMode", s.isDarkMode)
            sObj.put("monthlyBudget", s.monthlyBudget)
            sObj.put("isAppLockEnabled", s.isAppLockEnabled)
            sObj.put("pinCodeHash", s.pinCodeHash)
            root.put("settings", sObj)
        }

        // Expenses
        val expArray = JSONArray()
        expensesList.forEach { e ->
            val obj = JSONObject()
            obj.put("title", e.title)
            obj.put("amount", e.amount)
            obj.put("category", e.category)
            obj.put("date", e.date)
            obj.put("paymentMethod", e.paymentMethod)
            obj.put("note", e.note)
            expArray.put(obj)
        }
        root.put("expenses", expArray)

        // Salaries
        val salArray = JSONArray()
        salariesList.forEach { s ->
            val obj = JSONObject()
            obj.put("basicSalary", s.basicSalary)
            obj.put("overtime", s.overtime)
            obj.put("bonus", s.bonus)
            obj.put("otherIncome", s.otherIncome)
            obj.put("date", s.date)
            obj.put("note", s.note)
            salArray.put(obj)
        }
        root.put("salaries", salArray)

        // Remittances
        val remArray = JSONArray()
        remittancesList.forEach { r ->
            val obj = JSONObject()
            obj.put("sarAmount", r.sarAmount)
            obj.put("exchangeRate", r.exchangeRate)
            obj.put("date", r.date)
            obj.put("receiver", r.receiver)
            obj.put("method", r.method)
            obj.put("reference", r.reference)
            obj.put("status", r.status)
            remArray.put(obj)
        }
        root.put("remittances", remArray)

        // Documents
        val docArray = JSONArray()
        documentsList.forEach { d ->
            val obj = JSONObject()
            obj.put("documentName", d.documentName)
            obj.put("documentNumber", d.documentNumber)
            obj.put("issueDate", d.issueDate)
            obj.put("expiryDate", d.expiryDate)
            obj.put("note", d.note)
            obj.put("imageUri", d.imageUri)
            docArray.put(obj)
        }
        root.put("documents", docArray)

        // Work Logs
        val workArray = JSONArray()
        workLogsList.forEach { w ->
            val obj = JSONObject()
            obj.put("date", w.date)
            obj.put("startTime", w.startTime)
            obj.put("endTime", w.endTime)
            obj.put("breakMinutes", w.breakMinutes)
            obj.put("regularHours", w.regularHours)
            obj.put("overtimeHours", w.overtimeHours)
            obj.put("overtimeRate", w.overtimeRate)
            obj.put("note", w.note)
            workArray.put(obj)
        }
        root.put("workLogs", workArray)

        // Savings
        val savArray = JSONArray()
        savingsList.forEach { sg ->
            val obj = JSONObject()
            obj.put("goalName", sg.goalName)
            obj.put("targetAmount", sg.targetAmount)
            obj.put("currentAmount", sg.currentAmount)
            obj.put("targetDate", sg.targetDate)
            savArray.put(obj)
        }
        root.put("savingsGoals", savArray)

        // Notes
        val noteArray = JSONArray()
        notesList.forEach { n ->
            val obj = JSONObject()
            obj.put("title", n.title)
            obj.put("description", n.description)
            obj.put("date", n.date)
            obj.put("category", n.category)
            obj.put("isPinned", n.isPinned)
            noteArray.put(obj)
        }
        root.put("notes", noteArray)

        // Tasks
        val taskArray = JSONArray()
        tasksList.forEach { t ->
            val obj = JSONObject()
            obj.put("title", t.title)
            obj.put("dueDate", t.dueDate)
            obj.put("priority", t.priority)
            obj.put("isCompleted", t.isCompleted)
            taskArray.put(obj)
        }
        root.put("tasks", taskArray)

        // Debts & Loans
        val debtsList = db.debtDao().getAllDebts().first()
        val debtArray = JSONArray()
        debtsList.forEach { d ->
            val obj = JSONObject()
            obj.put("personName", d.personName)
            obj.put("phone", d.phone)
            obj.put("type", d.type)
            obj.put("amount", d.amount)
            obj.put("paidAmount", d.paidAmount)
            obj.put("startDate", d.startDate)
            obj.put("dueDate", d.dueDate)
            obj.put("note", d.note)
            obj.put("isSettled", d.isSettled)
            debtArray.put(obj)
        }
        root.put("debts", debtArray)

        // Mess Members
        val membersList = db.messMemberDao().getAllMembers().first()
        val memberArray = JSONArray()
        membersList.forEach { m ->
            val obj = JSONObject()
            obj.put("id", m.id)
            obj.put("name", m.name)
            obj.put("phone", m.phone)
            obj.put("isActive", m.isActive)
            obj.put("colorIndex", m.colorIndex)
            memberArray.put(obj)
        }
        root.put("messMembers", memberArray)

        // Mess Bazaar
        val bazaarList = db.messBazaarDao().getAllBazaarEntries().first()
        val bazaarArray = JSONArray()
        bazaarList.forEach { b ->
            val obj = JSONObject()
            obj.put("memberId", b.memberId)
            obj.put("memberName", b.memberName)
            obj.put("amount", b.amount)
            obj.put("date", b.date)
            obj.put("note", b.note)
            obj.put("monthKey", b.monthKey)
            bazaarArray.put(obj)
        }
        root.put("messBazaar", bazaarArray)

        // Mess Settings
        val mSettings = db.messSettingsDao().getMessSettings().first()
        mSettings?.let { ms ->
            val msObj = JSONObject()
            msObj.put("roomRent", ms.roomRent)
            msObj.put("currency", ms.currency)
            msObj.put("monthYear", ms.monthYear)
            root.put("messSettings", msObj)
        }

        return root.toString(2)
    }

    suspend fun importBackupJson(jsonString: String): Boolean {
        return try {
            val root = JSONObject(jsonString)

            // Clear database before restoring
            clearAllData()

            // Restore Profile
            if (root.has("profile")) {
                val pObj = root.getJSONObject("profile")
                db.userProfileDao().insertOrUpdateProfile(
                    UserProfileEntity(
                        id = 1,
                        name = pObj.optString("name", "Torikul Sheikh"),
                        profession = pObj.optString("profession", "Construction Worker"),
                        country = pObj.optString("country", "Saudi Arabia"),
                        phone = pObj.optString("phone", ""),
                        email = pObj.optString("email", "")
                    )
                )
            }

            // Restore Settings
            if (root.has("settings")) {
                val sObj = root.getJSONObject("settings")
                db.appSettingsDao().insertOrUpdateSettings(
                    AppSettingsEntity(
                        id = 1,
                        language = sObj.optString("language", "bn"),
                        isDarkMode = sObj.optBoolean("isDarkMode", true),
                        monthlyBudget = sObj.optDouble("monthlyBudget", 1500.0),
                        isAppLockEnabled = sObj.optBoolean("isAppLockEnabled", false),
                        pinCodeHash = sObj.optString("pinCodeHash", "")
                    )
                )
            }

            // Restore Expenses
            if (root.has("expenses")) {
                val arr = root.getJSONArray("expenses")
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.expenseDao().insertExpense(
                        ExpenseEntity(
                            title = o.getString("title"),
                            amount = o.getDouble("amount"),
                            category = o.optString("category", "Other"),
                            date = o.getString("date"),
                            paymentMethod = o.optString("paymentMethod", "Cash"),
                            note = o.optString("note", "")
                        )
                    )
                }
            }

            // Restore Salaries
            if (root.has("salaries")) {
                val arr = root.getJSONArray("salaries")
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.salaryDao().insertSalary(
                        SalaryEntity(
                            basicSalary = o.optDouble("basicSalary", 0.0),
                            overtime = o.optDouble("overtime", 0.0),
                            bonus = o.optDouble("bonus", 0.0),
                            otherIncome = o.optDouble("otherIncome", 0.0),
                            date = o.getString("date"),
                            note = o.optString("note", "")
                        )
                    )
                }
            }

            // Restore Remittances
            if (root.has("remittances")) {
                val arr = root.getJSONArray("remittances")
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.remittanceDao().insertRemittance(
                        RemittanceEntity(
                            sarAmount = o.getDouble("sarAmount"),
                            exchangeRate = o.getDouble("exchangeRate"),
                            date = o.getString("date"),
                            receiver = o.getString("receiver"),
                            method = o.optString("method", "bKash"),
                            reference = o.optString("reference", ""),
                            status = o.optString("status", "Completed")
                        )
                    )
                }
            }

            // Restore Documents
            if (root.has("documents")) {
                val arr = root.getJSONArray("documents")
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.documentDao().insertDocument(
                        DocumentEntity(
                            documentName = o.getString("documentName"),
                            documentNumber = o.getString("documentNumber"),
                            issueDate = o.optString("issueDate", ""),
                            expiryDate = o.getString("expiryDate"),
                            note = o.optString("note", ""),
                            imageUri = o.optString("imageUri", "")
                        )
                    )
                }
            }

            // Restore Work Logs
            if (root.has("workLogs")) {
                val arr = root.getJSONArray("workLogs")
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.workLogDao().insertWorkLog(
                        WorkLogEntity(
                            date = o.getString("date"),
                            startTime = o.optString("startTime", "08:00"),
                            endTime = o.optString("endTime", "17:00"),
                            breakMinutes = o.optInt("breakMinutes", 60),
                            regularHours = o.optDouble("regularHours", 8.0),
                            overtimeHours = o.optDouble("overtimeHours", 0.0),
                            overtimeRate = o.optDouble("overtimeRate", 0.0),
                            note = o.optString("note", "")
                        )
                    )
                }
            }

            // Restore Savings
            if (root.has("savingsGoals")) {
                val arr = root.getJSONArray("savingsGoals")
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.savingsDao().insertSavingsGoal(
                        SavingsGoalEntity(
                            goalName = o.getString("goalName"),
                            targetAmount = o.getDouble("targetAmount"),
                            currentAmount = o.optDouble("currentAmount", 0.0),
                            targetDate = o.getString("targetDate")
                        )
                    )
                }
            }

            // Restore Notes
            if (root.has("notes")) {
                val arr = root.getJSONArray("notes")
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.noteDao().insertNote(
                        NoteEntity(
                            title = o.getString("title"),
                            description = o.optString("description", ""),
                            date = o.getString("date"),
                            category = o.optString("category", "Personal"),
                            isPinned = o.optBoolean("isPinned", false)
                        )
                    )
                }
            }

            // Restore Tasks
            if (root.has("tasks")) {
                val arr = root.getJSONArray("tasks")
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.taskDao().insertTask(
                        TaskEntity(
                            title = o.getString("title"),
                            dueDate = o.optString("dueDate", ""),
                            priority = o.optString("priority", "Medium"),
                            isCompleted = o.optBoolean("isCompleted", false)
                        )
                    )
                }
            }

            // Restore Debts & Loans
            if (root.has("debts")) {
                val arr = root.getJSONArray("debts")
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.debtDao().insertDebt(
                        DebtEntity(
                            personName = o.getString("personName"),
                            phone = o.optString("phone", ""),
                            type = o.optString("type", "LENT"),
                            amount = o.getDouble("amount"),
                            paidAmount = o.optDouble("paidAmount", 0.0),
                            startDate = o.getString("startDate"),
                            dueDate = o.optString("dueDate", ""),
                            note = o.optString("note", ""),
                            isSettled = o.optBoolean("isSettled", false)
                        )
                    )
                }
            }

            // Restore Mess Members
            if (root.has("messMembers")) {
                val arr = root.getJSONArray("messMembers")
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.messMemberDao().insertMember(
                        MessMemberEntity(
                            id = o.optLong("id", 0),
                            name = o.getString("name"),
                            phone = o.optString("phone", ""),
                            isActive = o.optBoolean("isActive", true),
                            colorIndex = o.optInt("colorIndex", 0)
                        )
                    )
                }
            }

            // Restore Mess Bazaar
            if (root.has("messBazaar")) {
                val arr = root.getJSONArray("messBazaar")
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.messBazaarDao().insertBazaar(
                        MessBazaarEntity(
                            memberId = o.optLong("memberId", 1),
                            memberName = o.getString("memberName"),
                            amount = o.getDouble("amount"),
                            date = o.getString("date"),
                            note = o.optString("note", ""),
                            monthKey = o.optString("monthKey", "")
                        )
                    )
                }
            }

            // Restore Mess Settings
            if (root.has("messSettings")) {
                val msObj = root.getJSONObject("messSettings")
                db.messSettingsDao().insertOrUpdateMessSettings(
                    MessSettingsEntity(
                        id = 1,
                        roomRent = msObj.optDouble("roomRent", 500.0),
                        currency = msObj.optString("currency", "৳"),
                        monthYear = msObj.optString("monthYear", "আগস্ট ২০২৬")
                    )
                )
            }

            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun parseBackupPreview(jsonString: String): BackupPreviewSummary? {
        return try {
            val root = JSONObject(jsonString)
            val exportDate = root.optString("exportDate", "অজানা তারিখ")
            val appName = root.optString("app", "Probashi Smart Diary")

            val salArr = root.optJSONArray("salaries")
            val expArr = root.optJSONArray("expenses")
            val docArr = root.optJSONArray("documents")
            val remArr = root.optJSONArray("remittances")
            val workArr = root.optJSONArray("workLogs")
            val savArr = root.optJSONArray("savingsGoals")
            val noteArr = root.optJSONArray("notes")
            val taskArr = root.optJSONArray("tasks")
            val debtArr = root.optJSONArray("debts")
            val memArr = root.optJSONArray("messMembers")
            val bazArr = root.optJSONArray("messBazaar")

            var totalFinance = 0.0
            if (salArr != null) {
                for (i in 0 until salArr.length()) {
                    val o = salArr.getJSONObject(i)
                    totalFinance += o.optDouble("basicSalary", 0.0) + o.optDouble("overtime", 0.0) + o.optDouble("bonus", 0.0) + o.optDouble("otherIncome", 0.0)
                }
            }
            if (expArr != null) {
                for (i in 0 until expArr.length()) {
                    val o = expArr.getJSONObject(i)
                    totalFinance += o.optDouble("amount", 0.0)
                }
            }
            if (remArr != null) {
                for (i in 0 until remArr.length()) {
                    val o = remArr.getJSONObject(i)
                    totalFinance += o.optDouble("sarAmount", 0.0)
                }
            }

            var pName = ""
            if (root.has("profile")) {
                pName = root.getJSONObject("profile").optString("name", "")
            }

            BackupPreviewSummary(
                exportDate = exportDate,
                appName = appName,
                salaryCount = salArr?.length() ?: 0,
                expenseCount = expArr?.length() ?: 0,
                documentCount = docArr?.length() ?: 0,
                remittanceCount = remArr?.length() ?: 0,
                messBazaarCount = bazArr?.length() ?: 0,
                messMemberCount = memArr?.length() ?: 0,
                savingsGoalCount = savArr?.length() ?: 0,
                workLogCount = workArr?.length() ?: 0,
                noteCount = noteArr?.length() ?: 0,
                taskCount = taskArr?.length() ?: 0,
                debtCount = debtArr?.length() ?: 0,
                profileName = pName,
                totalFinancialVolume = totalFinance,
                isValid = true
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
