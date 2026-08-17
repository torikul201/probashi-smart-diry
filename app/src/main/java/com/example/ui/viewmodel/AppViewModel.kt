package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.ProbashiDatabase
import com.example.data.model.*
import com.example.data.repository.ProbashiRepository
import com.example.service.DocumentExpiryTracker
import com.example.ui.localization.AppLanguage
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ProbashiRepository

    init {
        val db = ProbashiDatabase.getDatabase(application)
        repository = ProbashiRepository(db)
        viewModelScope.launch {
            repository.initializeAppDefaults()
            DocumentExpiryTracker.createNotificationChannel(application)
            DocumentExpiryTracker.scheduleDailyCheck(application)
            // Initial check for any expiring documents
            DocumentExpiryTracker.checkAndNotifyFromDatabase(application)
        }
    }

    val salaries: StateFlow<List<SalaryEntity>> = repository.salaries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val expenses: StateFlow<List<ExpenseEntity>> = repository.expenses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val documents: StateFlow<List<DocumentEntity>> = repository.documents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val expiringDocuments: StateFlow<List<Pair<DocumentEntity, Long>>> = documents.map { list ->
        DocumentExpiryTracker.getExpiringDocuments(list)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val expiringDocumentsCount: StateFlow<Int> = expiringDocuments.map { it.size }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val _isExpiryBannerDismissed = MutableStateFlow(false)
    val isExpiryBannerDismissed: StateFlow<Boolean> = _isExpiryBannerDismissed.asStateFlow()

    fun dismissExpiryBanner() {
        _isExpiryBannerDismissed.value = true
        _toastMessage.value = "সতর্কবার্তাটি ড্যাশবোর্ড থেকে সরানো হয়েছে।"
    }

    fun showExpiryBanner() {
        _isExpiryBannerDismissed.value = false
    }

    val remittances: StateFlow<List<RemittanceEntity>> = repository.remittances
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val workLogs: StateFlow<List<WorkLogEntity>> = repository.workLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savingsGoals: StateFlow<List<SavingsGoalEntity>> = repository.savingsGoals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notes: StateFlow<List<NoteEntity>> = repository.notes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasks: StateFlow<List<TaskEntity>> = repository.tasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val debts: StateFlow<List<DebtEntity>> = repository.debts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalReceivable: StateFlow<Double> = debts.map { list ->
        list.filter { it.type == "LENT" && !it.isSettled }.sumOf { it.remainingAmount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalPayable: StateFlow<Double> = debts.map { list ->
        list.filter { it.type == "BORROWED" && !it.isSettled }.sumOf { it.remainingAmount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val netDebtBalance: StateFlow<Double> = combine(totalReceivable, totalPayable) { rec, pay ->
        rec - pay
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val overdueDebtsCount: StateFlow<Int> = debts.map { list ->
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        list.count { !it.isSettled && it.dueDate.isNotEmpty() && it.dueDate < todayStr }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val userProfile: StateFlow<UserProfileEntity?> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val appSettings: StateFlow<AppSettingsEntity?> = repository.appSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val messMembers: StateFlow<List<MessMemberEntity>> = repository.messMembers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val messBazaar: StateFlow<List<MessBazaarEntity>> = repository.messBazaar
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val messSettings: StateFlow<MessSettingsEntity?> = repository.messSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Mess / Room Calculations
    val totalMessBazaar: StateFlow<Double> = messBazaar.map { list ->
        list.sumOf { it.amount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalMessRent: StateFlow<Double> = messSettings.map {
        it?.roomRent ?: 500.0
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 500.0)

    val grandMessTotal: StateFlow<Double> = combine(totalMessBazaar, totalMessRent) { b, r ->
        b + r
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val activeMemberCount: StateFlow<Int> = messMembers.map { list ->
        list.count { it.isActive }.coerceAtLeast(1)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1)

    val perPersonBazaar: StateFlow<Double> = combine(totalMessBazaar, activeMemberCount) { total, count ->
        if (count > 0) total / count else 0.0
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val perPersonRent: StateFlow<Double> = combine(totalMessRent, activeMemberCount) { rent, count ->
        if (count > 0) rent / count else 0.0
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val perPersonTotal: StateFlow<Double> = combine(perPersonBazaar, perPersonRent) { b, r ->
        b + r
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val memberBalances: StateFlow<List<MemberBalance>> = combine(
        messMembers,
        messBazaar,
        perPersonBazaar,
        perPersonRent
    ) { members, bazaarList, ppb, ppr ->
        members.filter { it.isActive }.map { member ->
            val memberBazaars = bazaarList.filter { it.memberId == member.id }
            val totalPaid = memberBazaars.sumOf { it.amount }
            val count = memberBazaars.size
            val net = totalPaid - ppb
            MemberBalance(
                member = member,
                totalBazaarPaid = totalPaid,
                bazaarCount = count,
                perPersonBazaarShare = ppb,
                perPersonRentShare = ppr,
                netBalance = net
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settlements: StateFlow<List<SettlementTransfer>> = memberBalances.map { balances ->
        val results = mutableListOf<SettlementTransfer>()
        val debtors = balances.filter { it.netBalance < -0.5 }
            .map { it.member to kotlin.math.abs(it.netBalance) }
            .toMutableList()
        val creditors = balances.filter { it.netBalance > 0.5 }
            .map { it.member to it.netBalance }
            .toMutableList()

        var dIdx = 0
        var cIdx = 0

        while (dIdx < debtors.size && cIdx < creditors.size) {
            val (debtor, debtAmt) = debtors[dIdx]
            val (creditor, credAmt) = creditors[cIdx]

            val transfer = kotlin.math.min(debtAmt, credAmt)
            if (transfer > 0.5) {
                results.add(SettlementTransfer(debtor, creditor, transfer))
            }

            debtors[dIdx] = debtor to (debtAmt - transfer)
            creditors[cIdx] = creditor to (credAmt - transfer)

            if (debtors[dIdx].second < 0.5) dIdx++
            if (creditors[cIdx].second < 0.5) cIdx++
        }
        results
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Language State
    val currentLanguage: StateFlow<AppLanguage> = appSettings.map {
        if (it?.language == "en") AppLanguage.ENGLISH else AppLanguage.BANGLA
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppLanguage.BANGLA)

    // App Lock State
    private val _isAppUnlocked = MutableStateFlow(true)
    val isAppUnlocked: StateFlow<Boolean> = _isAppUnlocked.asStateFlow()

    init {
        viewModelScope.launch {
            appSettings.collect { settings ->
                if (settings?.isAppLockEnabled == true && settings.pinCodeHash.isNotEmpty()) {
                    _isAppUnlocked.value = false
                } else {
                    _isAppUnlocked.value = true
                }
            }
        }
    }

    fun verifyPin(enteredPin: String): Boolean {
        val storedPin = appSettings.value?.pinCodeHash ?: ""
        return if (enteredPin == storedPin) {
            _isAppUnlocked.value = true
            true
        } else {
            false
        }
    }

    // UI Toast / Message State
    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    fun clearToastMessage() {
        _toastMessage.value = null
    }

    // Calculated Dashboard Totals
    val totalIncome: StateFlow<Double> = salaries.map { list ->
        list.sumOf { it.totalIncome }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val monthlyExpense: StateFlow<Double> = expenses.map { list ->
        val currentMonth = SimpleDateFormat("yyyy-MM", Locale.US).format(Date())
        list.filter { it.date.startsWith(currentMonth) }.sumOf { it.amount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalExpense: StateFlow<Double> = expenses.map { list ->
        list.sumOf { it.amount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalRemittanceSar: StateFlow<Double> = remittances.map { list ->
        list.sumOf { it.sarAmount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalRemittanceBdt: StateFlow<Double> = remittances.map { list ->
        list.sumOf { it.bdtAmount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalSavings: StateFlow<Double> = savingsGoals.map { list ->
        list.sumOf { it.currentAmount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val currentBalance: StateFlow<Double> = combine(totalIncome, totalExpense, totalRemittanceSar) { income, exp, remSar ->
        income - exp - remSar
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val monthlyFinancialDistribution: StateFlow<List<MonthlyFinancialData>> = combine(
        salaries,
        expenses
    ) { salaryList, expenseList ->
        val bnMonthNames = listOf("জানু", "ফেব্রু", "মার্চ", "এপ্রিল", "মে", "জুন", "জুলাই", "আগস্ট", "সেপ্টে", "অক্টো", "নভে", "ডিসে")
        val enMonthNames = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
        
        val result = mutableListOf<MonthlyFinancialData>()
        val cal = Calendar.getInstance()
        val sdf = SimpleDateFormat("yyyy-MM", Locale.US)
        
        // Compute last 6 months from oldest to newest
        for (i in 5 downTo 0) {
            val monthCal = (cal.clone() as Calendar).apply {
                add(Calendar.MONTH, -i)
            }
            val monthKey = sdf.format(monthCal.time)
            val monthIdx = monthCal.get(Calendar.MONTH)
            val year = monthCal.get(Calendar.YEAR).toString()
            
            val monthIncome = salaryList.filter { it.date.startsWith(monthKey) }.sumOf { it.totalIncome }
            val monthExpense = expenseList.filter { it.date.startsWith(monthKey) }.sumOf { it.amount }
            
            result.add(
                MonthlyFinancialData(
                    monthKey = monthKey,
                    monthLabel = bnMonthNames[monthIdx],
                    monthLabelEn = enMonthNames[monthIdx],
                    year = year,
                    income = monthIncome,
                    expense = monthExpense
                )
            )
        }
        result
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Actions: Salary CRUD
    fun addSalary(salary: SalaryEntity) = viewModelScope.launch {
        try {
            repository.insertSalary(salary)
        } catch (e: Exception) {
            _toastMessage.value = "দুঃখিত, তথ্যটি সংরক্ষণ করা যায়নি। আবার চেষ্টা করুন।"
        }
    }

    fun updateSalary(salary: SalaryEntity) = viewModelScope.launch {
        try {
            repository.updateSalary(salary)
        } catch (e: Exception) {
            _toastMessage.value = "দুঃখিত, আপডেট করা যায়নি।"
        }
    }

    fun deleteSalary(id: Long) = viewModelScope.launch {
        repository.deleteSalary(id)
    }

    // Actions: Expense CRUD
    fun addExpense(expense: ExpenseEntity) = viewModelScope.launch {
        try {
            repository.insertExpense(expense)
        } catch (e: Exception) {
            _toastMessage.value = "দুঃখিত, খরচ যোগ করা যায়নি।"
        }
    }

    fun updateExpense(expense: ExpenseEntity) = viewModelScope.launch {
        try {
            repository.updateExpense(expense)
        } catch (e: Exception) {
            _toastMessage.value = "দুঃখিত, আপডেট করা যায়নি।"
        }
    }

    fun deleteExpense(id: Long) = viewModelScope.launch {
        repository.deleteExpense(id)
    }

    // Actions: Document CRUD
    fun addDocument(doc: DocumentEntity) = viewModelScope.launch {
        try {
            repository.insertDocument(doc)
            _isExpiryBannerDismissed.value = false
            DocumentExpiryTracker.checkAndNotifyFromDatabase(getApplication())
        } catch (e: Exception) {
            _toastMessage.value = "দুঃখিত, ডকুমেন্ট যোগ করা যায়নি।"
        }
    }

    fun updateDocument(doc: DocumentEntity) = viewModelScope.launch {
        try {
            repository.updateDocument(doc)
            _isExpiryBannerDismissed.value = false
            DocumentExpiryTracker.checkAndNotifyFromDatabase(getApplication())
        } catch (e: Exception) {
            _toastMessage.value = "দুঃখিত, আপডেট করা যায়নি।"
        }
    }

    fun deleteDocument(id: Long) = viewModelScope.launch {
        repository.deleteDocument(id)
    }

    fun triggerDocumentExpiryCheck(forceShow: Boolean = true) {
        _isExpiryBannerDismissed.value = false
        val list = expiringDocuments.value
        DocumentExpiryTracker.showExpiryNotification(getApplication(), list, forceShow = forceShow)
        if (list.isEmpty()) {
            _toastMessage.value = "✅ কোনো ডকুমেন্টের মেয়াদ ৩০ দিনের মধ্যে শেষ হওয়ার নেই।"
        } else {
            _toastMessage.value = "⚠️ ${list.size} টি সতর্কতামূলক ডকুমেন্টের নোটিফিকেশন পাঠানো হয়েছে।"
        }
    }

    // Actions: Remittance CRUD
    fun addRemittance(remittance: RemittanceEntity) = viewModelScope.launch {
        try {
            repository.insertRemittance(remittance)
        } catch (e: Exception) {
            _toastMessage.value = "দুঃখিত, রেমিট্যান্স তথ্য যোগ করা যায়নি।"
        }
    }

    fun updateRemittance(remittance: RemittanceEntity) = viewModelScope.launch {
        try {
            repository.updateRemittance(remittance)
        } catch (e: Exception) {
            _toastMessage.value = "দুঃখিত, আপডেট করা যায়নি।"
        }
    }

    fun deleteRemittance(id: Long) = viewModelScope.launch {
        repository.deleteRemittance(id)
    }

    // Actions: WorkLog CRUD
    fun addWorkLog(workLog: WorkLogEntity) = viewModelScope.launch {
        try {
            repository.insertWorkLog(workLog)
        } catch (e: Exception) {
            _toastMessage.value = "দুঃখিত, কাজের হিসাব যোগ করা যায়নি।"
        }
    }

    fun updateWorkLog(workLog: WorkLogEntity) = viewModelScope.launch {
        try {
            repository.updateWorkLog(workLog)
        } catch (e: Exception) {
            _toastMessage.value = "দুঃখিত, আপডেট করা যায়নি।"
        }
    }

    fun deleteWorkLog(id: Long) = viewModelScope.launch {
        repository.deleteWorkLog(id)
    }

    // Actions: Savings Goals CRUD
    fun addSavingsGoal(goal: SavingsGoalEntity) = viewModelScope.launch {
        try {
            repository.insertSavingsGoal(goal)
        } catch (e: Exception) {
            _toastMessage.value = "দুঃখিত, সঞ্চয় লক্ষ্য যোগ করা যায়নি।"
        }
    }

    fun updateSavingsGoal(goal: SavingsGoalEntity) = viewModelScope.launch {
        try {
            repository.updateSavingsGoal(goal)
        } catch (e: Exception) {
            _toastMessage.value = "দুঃখিত, আপডেট করা যায়নি।"
        }
    }

    fun deleteSavingsGoal(id: Long) = viewModelScope.launch {
        repository.deleteSavingsGoal(id)
    }

    fun addMoneyToSavings(goalId: Long, addAmount: Double) = viewModelScope.launch {
        val currentGoal = savingsGoals.value.find { it.id == goalId }
        if (currentGoal != null) {
            val updated = currentGoal.copy(currentAmount = currentGoal.currentAmount + addAmount)
            repository.updateSavingsGoal(updated)
        }
    }

    // Actions: Notes CRUD
    fun addNote(note: NoteEntity) = viewModelScope.launch {
        try {
            repository.insertNote(note)
        } catch (e: Exception) {
            _toastMessage.value = "দুঃখিত, নোট তৈরি করা যায়নি।"
        }
    }

    fun updateNote(note: NoteEntity) = viewModelScope.launch {
        try {
            repository.updateNote(note)
        } catch (e: Exception) {
            _toastMessage.value = "দুঃখিত, আপডেট করা যায়নি।"
        }
    }

    fun toggleNotePin(note: NoteEntity) = viewModelScope.launch {
        repository.updateNote(note.copy(isPinned = !note.isPinned))
    }

    fun deleteNote(id: Long) = viewModelScope.launch {
        repository.deleteNote(id)
    }

    // Actions: Tasks CRUD
    fun addTask(task: TaskEntity) = viewModelScope.launch {
        try {
            repository.insertTask(task)
        } catch (e: Exception) {
            _toastMessage.value = "দুঃখিত, টাস্ক যোগ করা যায়নি।"
        }
    }

    fun updateTask(task: TaskEntity) = viewModelScope.launch {
        try {
            repository.updateTask(task)
        } catch (e: Exception) {
            _toastMessage.value = "দুঃখিত, আপডেট করা যায়নি।"
        }
    }

    fun toggleTaskCompletion(task: TaskEntity) = viewModelScope.launch {
        repository.updateTask(task.copy(isCompleted = !task.isCompleted))
    }

    fun deleteTask(id: Long) = viewModelScope.launch {
        repository.deleteTask(id)
    }

    // Actions: Debts & Loans (ধার-দেনা) CRUD
    fun addDebt(debt: DebtEntity) = viewModelScope.launch {
        try {
            repository.insertDebt(debt)
            _toastMessage.value = if (debt.type == "LENT") "পাওনা হিসাব সফলভাবে যোগ হয়েছে" else "দেনা হিসাব সফলভাবে যোগ হয়েছে"
        } catch (e: Exception) {
            _toastMessage.value = "দুঃখিত, হিসাব যোগ করা যায়নি।"
        }
    }

    fun updateDebt(debt: DebtEntity) = viewModelScope.launch {
        try {
            repository.updateDebt(debt)
            _toastMessage.value = "হিসাব আপডেট করা হয়েছে"
        } catch (e: Exception) {
            _toastMessage.value = "দুঃখিত, আপডেট করা যায়নি।"
        }
    }

    fun deleteDebt(id: Long) = viewModelScope.launch {
        repository.deleteDebt(id)
        _toastMessage.value = "হিসাব মুছে ফেলা হয়েছে"
    }

    fun addDebtPayment(debtId: Long, paymentAmount: Double) = viewModelScope.launch {
        val debt = debts.value.find { it.id == debtId }
        if (debt != null) {
            val newPaid = debt.paidAmount + paymentAmount
            val isNowSettled = newPaid >= debt.amount
            val updated = debt.copy(
                paidAmount = newPaid,
                isSettled = isNowSettled
            )
            repository.updateDebt(updated)
            if (isNowSettled) {
                _toastMessage.value = "🎉 সম্পূর্ণ পরিশোধ সম্পন্ন হয়েছে!"
            } else {
                _toastMessage.value = "পরিশোধের তথ্য জমা হয়েছে। অবশিষ্ট: ৳${String.format(Locale.US, "%.0f", updated.remainingAmount)}"
            }
        }
    }

    fun toggleDebtSettled(debt: DebtEntity) = viewModelScope.launch {
        val newSettledState = !debt.isSettled
        val updated = debt.copy(
            isSettled = newSettledState,
            paidAmount = if (newSettledState) debt.amount else debt.paidAmount
        )
        repository.updateDebt(updated)
        _toastMessage.value = if (newSettledState) "পরিশোধ সম্পন্ন হিসেবে মার্ক করা হয়েছে" else "বাকি হিসেবে চিহ্নিত করা হয়েছে"
    }

    fun sendDebtReminder(context: Context, debt: DebtEntity, appLanguage: String = "bn") {
        try {
            val message = if (appLanguage == "en") {
                "Hello ${debt.personName}, this is a gentle reminder regarding the remaining balance of ${String.format(Locale.US, "%.0f", debt.remainingAmount)} ৳ from our previous transaction.${if (debt.dueDate.isNotEmpty()) " Agreed repayment date: ${debt.dueDate}." else ""} Thank you!"
            } else {
                "আসসালামু আলাইকুম ${debt.personName} ভাই, আশা করি ভালো আছেন। আমাদের পূর্বের লেনদেনের অবশিষ্ট বাকি ৳${String.format(Locale.US, "%.0f", debt.remainingAmount)} টাকা পরিশোধের একটি বিনীত তাগিদ পাঠাচ্ছি।${if (debt.dueDate.isNotEmpty()) " সম্ভাব্য তারিখ ছিল: ${debt.dueDate}।" else ""} সুযোগমতো জানালে উপকৃত হব। ধন্যবাদ।"
            }

            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
            }
            val chooser = Intent.createChooser(sendIntent, "রিমাইন্ডার বার্তা পাঠান")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (e: Exception) {
            _toastMessage.value = "বার্তা পাঠানো যায়নি।"
        }
    }

    fun callPerson(context: Context, phone: String) {
        if (phone.isBlank()) {
            _toastMessage.value = "ফোন নম্বর পাওয়া যায়নি।"
            return
        }
        try {
            val intent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:$phone")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            _toastMessage.value = "কল ডায়াল করা সম্ভব হয়নি।"
        }
    }

    // Actions: Profile & Settings
    fun saveProfile(profile: UserProfileEntity) = viewModelScope.launch {
        repository.saveProfile(profile)
        _toastMessage.value = "প্রোফাইল সফলভাবে আপডেট করা হয়েছে"
    }

    fun saveSettings(settings: AppSettingsEntity) = viewModelScope.launch {
        repository.saveSettings(settings)
        _toastMessage.value = "সেটিংস সংরক্ষণ করা হয়েছে"
    }

    fun resetDemoData() = viewModelScope.launch {
        repository.resetToDemoData()
        _toastMessage.value = "ডেমো তথ্য সফলভাবে রিসেট করা হয়েছে"
    }

    fun clearAllData() = viewModelScope.launch {
        repository.clearAllData()
        _toastMessage.value = "সমস্ত তথ্য মুছে ফেলা হয়েছে"
    }

    // Actions: Mess / Room Management
    fun addMessMember(name: String, phone: String = "", colorIndex: Int = 0) = viewModelScope.launch {
        try {
            repository.insertMember(
                MessMemberEntity(
                    name = name.trim(),
                    phone = phone.trim(),
                    isActive = true,
                    colorIndex = colorIndex
                )
            )
            _toastMessage.value = "সদস্য সফলভাবে যোগ করা হয়েছে"
        } catch (e: Exception) {
            _toastMessage.value = "দুঃখিত, সদস্য যোগ করা যায়নি।"
        }
    }

    fun updateMessMember(member: MessMemberEntity) = viewModelScope.launch {
        try {
            repository.updateMember(member)
            _toastMessage.value = "সদস্যের তথ্য আপডেট করা হয়েছে"
        } catch (e: Exception) {
            _toastMessage.value = "দুঃখিত, আপডেট করা যায়নি।"
        }
    }

    fun deleteMessMember(id: Long) = viewModelScope.launch {
        try {
            repository.deleteMember(id)
            _toastMessage.value = "সদস্য মুছে ফেলা হয়েছে"
        } catch (e: Exception) {
            _toastMessage.value = "দুঃখিত, মুছে ফেলা যায়নি।"
        }
    }

    fun addMessBazaar(memberId: Long, memberName: String, amount: Double, date: String, note: String) = viewModelScope.launch {
        try {
            repository.insertBazaar(
                MessBazaarEntity(
                    memberId = memberId,
                    memberName = memberName,
                    amount = amount,
                    date = date,
                    note = note
                )
            )
            _toastMessage.value = "বাজার খরচ সফলভাবে যোগ করা হয়েছে"
        } catch (e: Exception) {
            _toastMessage.value = "দুঃখিত, বাজার যোগ করা যায়নি।"
        }
    }

    fun updateMessBazaar(bazaar: MessBazaarEntity) = viewModelScope.launch {
        try {
            repository.updateBazaar(bazaar)
            _toastMessage.value = "বাজারের তথ্য আপডেট করা হয়েছে"
        } catch (e: Exception) {
            _toastMessage.value = "দুঃখিত, আপডেট করা যায়নি।"
        }
    }

    fun deleteMessBazaar(id: Long) = viewModelScope.launch {
        try {
            repository.deleteBazaar(id)
            _toastMessage.value = "বাজার খরচ মুছে ফেলা হয়েছে"
        } catch (e: Exception) {
            _toastMessage.value = "দুঃখিত, মুছে ফেলা যায়নি।"
        }
    }

    fun updateMessRent(rent: Double) = viewModelScope.launch {
        try {
            val current = messSettings.value ?: MessSettingsEntity()
            repository.saveMessSettings(current.copy(roomRent = rent))
            _toastMessage.value = "রুম ভাড়া আপডেট করা হয়েছে"
        } catch (e: Exception) {
            _toastMessage.value = "দুঃখিত, ভাড়া আপডেট করা যায়নি।"
        }
    }

    // Export & Import Backup JSON
    suspend fun getExportJson(): String {
        return repository.exportBackupJson()
    }

    suspend fun restoreFromJson(jsonString: String): Boolean {
        val success = repository.importBackupJson(jsonString)
        if (success) {
            _toastMessage.value = "ব্যাকআপ সফলভাবে রিস্টোর করা হয়েছে!"
        } else {
            _toastMessage.value = "ব্যাকআপ ফাইল রিস্টোর করতে সমস্যা হয়েছে"
        }
        return success
    }

    fun parseBackupPreview(jsonString: String): BackupPreviewSummary? {
        return repository.parseBackupPreview(jsonString)
    }

    fun writeBackupToUri(context: Context, uri: Uri, jsonString: String): Boolean {
        return try {
            context.contentResolver.openOutputStream(uri)?.use { stream ->
                stream.write(jsonString.toByteArray(Charsets.UTF_8))
                stream.flush()
            }
            _toastMessage.value = "ব্যাকআপ ফাইল ডিভাইসে সফলভাবে সংরক্ষিত হয়েছে!"
            true
        } catch (e: Exception) {
            e.printStackTrace()
            _toastMessage.value = "ফাইল সংরক্ষণ ব্যর্থ হয়েছে: ${e.localizedMessage}"
            false
        }
    }

    fun readBackupFromUri(context: Context, uri: Uri): String? {
        return try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            _toastMessage.value = "ফাইল পড়তে সমস্যা হয়েছে: ${e.localizedMessage}"
            null
        }
    }

    fun shareBackupFile(context: Context, jsonString: String) {
        try {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(
                    Intent.EXTRA_SUBJECT,
                    "Probashi Smart Diary Backup (${SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())})"
                )
                putExtra(Intent.EXTRA_TEXT, jsonString)
            }
            val chooser = Intent.createChooser(sendIntent, "প্রবাসী ব্যাকআপ শেয়ার করুন")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (e: Exception) {
            _toastMessage.value = "শেয়ার করতে সমস্যা হয়েছে"
        }
    }
}

data class MemberBalance(
    val member: MessMemberEntity,
    val totalBazaarPaid: Double,
    val bazaarCount: Int,
    val perPersonBazaarShare: Double,
    val perPersonRentShare: Double,
    val netBalance: Double
)

data class SettlementTransfer(
    val fromMember: MessMemberEntity,
    val toMember: MessMemberEntity,
    val amount: Double
)

