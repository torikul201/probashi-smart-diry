package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.AppHeader
import com.example.ui.components.ExpenseCard
import com.example.ui.components.MonthlyFinancialBarChart
import com.example.ui.components.StatCard
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppViewModel
import java.util.Locale

@Composable
fun DashboardScreen(
    viewModel: AppViewModel,
    onNavigateToExpenses: () -> Unit,
    onNavigateToRoomMess: () -> Unit = {},
    onNavigateToSalary: () -> Unit,
    onNavigateToRemittance: () -> Unit,
    onNavigateToDocuments: () -> Unit,
    onNavigateToWork: () -> Unit,
    onNavigateToSavings: () -> Unit,
    onNavigateToNotes: () -> Unit,
    onNavigateToTodo: () -> Unit,
    onNavigateToDebt: () -> Unit = {},
    onNavigateToReports: () -> Unit = {},
    onNavigateToProfile: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onOpenAddExpenseDialog: () -> Unit,
    onOpenAddSalaryDialog: () -> Unit,
    onOpenAddRemittanceDialog: () -> Unit,
    onOpenAddDocumentDialog: () -> Unit,
    onOpenAddWorkDialog: () -> Unit,
    onOpenAddNoteDialog: () -> Unit,
    onOpenAddSavingsDialog: () -> Unit,
    onOpenAddDebtDialog: () -> Unit = {}
) {
    val totalIncome by viewModel.totalIncome.collectAsStateWithLifecycle()
    val monthlyExpense by viewModel.monthlyExpense.collectAsStateWithLifecycle()
    val totalRemittanceSar by viewModel.totalRemittanceSar.collectAsStateWithLifecycle()
    val totalRemittanceBdt by viewModel.totalRemittanceBdt.collectAsStateWithLifecycle()
    val currentBalance by viewModel.currentBalance.collectAsStateWithLifecycle()
    val totalSavings by viewModel.totalSavings.collectAsStateWithLifecycle()
    val appSettings by viewModel.appSettings.collectAsStateWithLifecycle()
    val expenses by viewModel.expenses.collectAsStateWithLifecycle()
    val grandMessTotal by viewModel.grandMessTotal.collectAsStateWithLifecycle()
    val perPersonMessTotal by viewModel.perPersonTotal.collectAsStateWithLifecycle()
    val activeMemberCount by viewModel.activeMemberCount.collectAsStateWithLifecycle()
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val workLogs by viewModel.workLogs.collectAsStateWithLifecycle()
    val expiringDocuments by viewModel.expiringDocuments.collectAsStateWithLifecycle()
    val isExpiryBannerDismissed by viewModel.isExpiryBannerDismissed.collectAsStateWithLifecycle()
    val monthlyFinancialDistribution by viewModel.monthlyFinancialDistribution.collectAsStateWithLifecycle()
    val debts by viewModel.debts.collectAsStateWithLifecycle()
    val totalReceivable by viewModel.totalReceivable.collectAsStateWithLifecycle()
    val totalPayable by viewModel.totalPayable.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()

    val monthlyBudget = appSettings?.monthlyBudget ?: 1500.0
    val budgetProgress = if (monthlyBudget > 0) (monthlyExpense / monthlyBudget).toFloat().coerceIn(0f, 1f) else 0f

    val userCountry = userProfile?.country ?: "Saudi Arabia"
    val userName = if (!userProfile?.name.isNullOrBlank()) userProfile?.name ?: "প্রবাসী বন্ধু" else "প্রবাসী বন্ধু"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        AppHeader(
            title = "প্রবাসী স্মার্ট ডায়েরী",
            subtitle = "স্বাগতম, $userName ($userCountry)",
            onProfileClick = onNavigateToProfile,
            onSettingsClick = onNavigateToSettings
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(bottom = 90.dp)
        ) {
            // Urgent Document Expiry Alert Banner
            if (expiringDocuments.isNotEmpty() && !isExpiryBannerDismissed) {
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF2A1515)),
                        border = androidx.compose.foundation.BorderStroke(
                            1.5.dp,
                            Brush.horizontalGradient(listOf(StatusRed, StatusOrange))
                        )
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(StatusRed.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.Warning,
                                            contentDescription = null,
                                            tint = StatusRed,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "জরুরি সতর্কতা: ডকুমেন্টের মেয়াদ শেষ হচ্ছে!",
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        )
                                        Text(
                                            text = "${expiringDocuments.size} টি ডকুমেন্টের মেয়াদ ৩০ দিন বা তার কম",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = StatusOrange,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    TextButton(
                                        onClick = onNavigateToDocuments,
                                        colors = ButtonDefaults.textButtonColors(contentColor = StatusOrange),
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text("ভল্ট", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        Icon(
                                            Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }

                                    IconButton(
                                        onClick = { viewModel.dismissExpiryBanner() },
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.12f))
                                            .testTag("dismiss_expiry_banner_button")
                                    ) {
                                        Icon(
                                            Icons.Default.Close,
                                            contentDescription = "সতর্কবার্তা কেটে দিন",
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Expiring documents chips
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                expiringDocuments.take(4).forEach { (doc, days) ->
                                    val isExpired = days < 0
                                    val chipColor = if (isExpired) StatusRed else StatusOrange
                                    Surface(
                                        color = chipColor.copy(alpha = 0.15f),
                                        shape = RoundedCornerShape(8.dp),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, chipColor.copy(alpha = 0.4f)),
                                        modifier = Modifier.clickable { onNavigateToDocuments() }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${doc.documentName}: ",
                                                color = Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = if (isExpired) "মেয়াদ শেষ" else if (days == 0L) "আজই শেষ" else "$days দিন বাকি",
                                                color = chipColor,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Enhanced Hero Net Balance & Financial Cockpit Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        EmeraldPrimaryVariant,
                                        Color(0xFF0F2B26),
                                        DarkSurfaceVariant,
                                        DarkSurface
                                    )
                                ),
                                shape = RoundedCornerShape(22.dp)
                            )
                            .border(1.2.dp, EmeraldPrimary.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                            .padding(20.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(EmeraldGlow)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "বর্তমান কার্যকর ব্যালেন্স (Net Balance)",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = TextSecondary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    )
                                }
                                Surface(
                                    color = EmeraldPrimary.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(20.dp)
                                ) {
                                    Text(
                                        text = "১০০% সুরক্ষিত",
                                        color = EmeraldGlow,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "৳ ${String.format(Locale.US, "%,.0f", currentBalance)}",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    fontSize = 30.sp,
                                    letterSpacing = (-0.5).sp
                                )
                            )

                            Spacer(modifier = Modifier.height(16.dp))
                            HorizontalDivider(color = DarkCardBorder.copy(alpha = 0.5f))
                            Spacer(modifier = Modifier.height(14.dp))

                            // 3 Key Pillars: Income, Expense, Remittance
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.clickable { onNavigateToSalary() }) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.ArrowDownward, contentDescription = null, tint = EmeraldGlow, modifier = Modifier.size(12.dp))
                                        Spacer(modifier = Modifier.width(2.dp))
                                        Text(text = "মোট আয়", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 11.sp))
                                    }
                                    Text(text = "৳ ${String.format(Locale.US, "%,.0f", totalIncome)}", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = EmeraldGlow))
                                }

                                Column(modifier = Modifier.clickable { onNavigateToExpenses() }) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.ArrowUpward, contentDescription = null, tint = StatusRed, modifier = Modifier.size(12.dp))
                                        Spacer(modifier = Modifier.width(2.dp))
                                        Text(text = "মাসিক খরচ", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 11.sp))
                                    }
                                    Text(text = "৳ ${String.format(Locale.US, "%,.0f", monthlyExpense)}", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = StatusRed))
                                }

                                Column(modifier = Modifier.clickable { onNavigateToRemittance() }) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Send, contentDescription = null, tint = StatusBlue, modifier = Modifier.size(12.dp))
                                        Spacer(modifier = Modifier.width(2.dp))
                                        Text(text = "রেমিট্যান্স", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 11.sp))
                                    }
                                    Text(text = "${String.format(Locale.US, "%,.0f", totalRemittanceSar)} SAR", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = StatusBlue))
                                }
                            }
                        }
                    }
                }
            }

            // Quick Actions Bar
            item {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "দ্রুত অ্যাকশন (Quick Actions)",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    )
                    Text(
                        text = "সোয়াইপ করুন 👉",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        QuickActionButton("PDF রিপোর্ট", Icons.Default.PictureAsPdf, Color(0xFF00B786), onNavigateToReports)
                    }
                    item {
                        QuickActionButton("খরচ যোগ", Icons.Default.AddCircle, StatusRed, onOpenAddExpenseDialog)
                    }
                    item {
                        QuickActionButton("বেতন যোগ", Icons.Default.Payments, EmeraldPrimary, onOpenAddSalaryDialog)
                    }
                    item {
                        QuickActionButton("ধার-দেনা", Icons.Default.Handshake, TealAccent, onNavigateToDebt)
                    }
                    item {
                        QuickActionButton("রুম মেস", Icons.Default.Apartment, EmeraldPrimary, onNavigateToRoomMess)
                    }
                    item {
                        QuickActionButton("রেমিট্যান্স", Icons.Default.Send, StatusBlue, onOpenAddRemittanceDialog)
                    }
                    item {
                        QuickActionButton("ডকুমেন্ট", Icons.Default.FolderSpecial, StatusOrange, onOpenAddDocumentDialog)
                    }
                    item {
                        QuickActionButton("কাজের হিসাব", Icons.Default.AccessTime, Color(0xFFFBBF24), onOpenAddWorkDialog)
                    }
                    item {
                        QuickActionButton("নোটপ্যাড", Icons.Default.EditNote, StatusBlue, onNavigateToNotes)
                    }
                    item {
                        QuickActionButton("সঞ্চয় লক্ষ্য", Icons.Default.Savings, EmeraldGlow, onOpenAddSavingsDialog)
                    }
                }
            }

            // Enhanced Live Work Hours & Overtime Mini-Cockpit
            if (workLogs.isNotEmpty()) {
                item {
                    val totalRegularHours = workLogs.sumOf { it.regularHours }
                    val totalOvertimeHours = workLogs.sumOf { it.overtimeHours }
                    val totalWorkDays = workLogs.size

                    Spacer(modifier = Modifier.height(14.dp))
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onNavigateToWork() },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = DarkSurface),
                        border = CardDefaults.outlinedCardBorder().copy(
                            brush = Brush.horizontalGradient(listOf(Color(0xFFFBBF24).copy(alpha = 0.5f), Color(0xFF1E293B)))
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFFBBF24).copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AccessTime,
                                        contentDescription = null,
                                        tint = Color(0xFFFBBF24),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "ডিউটি ও ওভারটাইম হিসাব",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                    )
                                    Text(
                                        text = "$totalWorkDays দিন কাজ • নিয়মিত ${totalRegularHours.toInt()} ঘণ্টা • OT ${totalOvertimeHours.toInt()} ঘণ্টা",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = TextSecondary,
                                            fontSize = 12.sp
                                        )
                                    )
                                }
                            }

                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Open Work Hours",
                                tint = Color(0xFFFBBF24),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Budget Progress Card with Overspend Alert
            item {
                Spacer(modifier = Modifier.height(14.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    border = if (budgetProgress >= 0.9f) androidx.compose.foundation.BorderStroke(1.dp, StatusRed.copy(alpha = 0.6f)) else CardDefaults.outlinedCardBorder()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.AccountBalanceWallet,
                                    contentDescription = null,
                                    tint = if (budgetProgress >= 0.9f) StatusRed else EmeraldPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "মাসিক বাজেট ব্যবহার (Budget Tracker)",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = TextPrimary)
                                )
                            }
                            Text(
                                text = "${(budgetProgress * 100).toInt()}%",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (budgetProgress >= 0.9f) StatusRed else EmeraldPrimary
                                )
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { budgetProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape),
                            color = if (budgetProgress >= 0.9f) StatusRed else EmeraldPrimary,
                            trackColor = DarkSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "খরচ: ৳${String.format(Locale.US, "%,.0f", monthlyExpense)}",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, fontSize = 11.sp)
                            )
                            val remainingBudget = (monthlyBudget - monthlyExpense).coerceAtLeast(0.0)
                            Text(
                                text = "বাকি: ৳${String.format(Locale.US, "%,.0f", remainingBudget)} / বাজেট ৳${String.format(Locale.US, "%,.0f", monthlyBudget)}",
                                style = MaterialTheme.typography.bodySmall.copy(color = if (remainingBudget == 0.0) StatusRed else TextSecondary, fontSize = 11.sp)
                            )
                        }
                    }
                }
            }

            // Monthly Financial Distribution Bar Chart (Expenses vs Income Health Check)
            item {
                Spacer(modifier = Modifier.height(16.dp))
                MonthlyFinancialBarChart(
                    dataList = monthlyFinancialDistribution,
                    onAddSalaryClick = onOpenAddSalaryDialog,
                    onAddExpenseClick = onOpenAddExpenseDialog
                )
            }

            // Secondary Stats Grid (Savings, Remittances, Salary)
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(
                        title = "মোট সঞ্চয় (Savings)",
                        value = "৳${String.format(Locale.US, "%,.0f", totalSavings)}",
                        icon = Icons.Default.Savings,
                        iconColor = EmeraldPrimary,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToSavings
                    )
                    StatCard(
                        title = "দেশে পাঠানো টাকা",
                        value = "৳${String.format(Locale.US, "%,.0f", totalRemittanceBdt)}",
                        icon = Icons.Default.Send,
                        iconColor = StatusBlue,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToRemittance
                    )
                }
            }

            // Debt & Loan Ledger Summary Card
            item {
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToDebt() },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = Brush.horizontalGradient(listOf(TealAccent.copy(alpha = 0.5f), Color(0xFF1E293B)))
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(TealAccent.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Handshake,
                                    contentDescription = null,
                                    tint = TealAccent,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "ধার-দেনা ও ঋণ খাতা",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                )
                                val activeDebts = debts.filter { !it.isSettled }
                                val subText = if (activeDebts.isEmpty()) {
                                    "কোনো দেনা-পাওনা বাকি নেই"
                                } else {
                                    "পাবো ৳${totalReceivable.toInt()} • দেবো ৳${totalPayable.toInt()}"
                                }
                                Text(
                                    text = subText,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = TextSecondary,
                                        fontSize = 12.sp
                                    )
                                )
                            }
                        }

                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Open Debt Ledger",
                            tint = TealAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Room / Mess Summary Card
            item {
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToRoomMess() },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    border = CardDefaults.outlinedCardBorder().copy(brush = Brush.horizontalGradient(listOf(Color(0xFF00B786).copy(alpha = 0.5f), Color(0xFF1E293B))))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF00B786).copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Apartment,
                                    contentDescription = null,
                                    tint = Color(0xFF00B786),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "রুম ও মেস বাজার হিসাব",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextPrimary)
                                )
                                Text(
                                    text = "$activeMemberCount জন সদস্য • মোট ৳${grandMessTotal.toInt()}",
                                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, fontSize = 12.sp)
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "মাথাপিছু",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 11.sp)
                            )
                            Text(
                                text = "৳${perPersonMessTotal.toInt()}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold, color = Color(0xFF00D29E))
                            )
                        }
                    }
                }
            }

            // Notepad & To-Do Summary Card
            item {
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToNotes() },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    border = CardDefaults.outlinedCardBorder().copy(brush = Brush.horizontalGradient(listOf(StatusBlue.copy(alpha = 0.5f), Color(0xFF1E293B))))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(StatusBlue.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.EditNote,
                                    contentDescription = null,
                                    tint = StatusBlue,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "স্মার্ট নোটপ্যাড ও ডায়রী",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextPrimary)
                                )
                                val pinned = notes.count { it.isPinned }
                                val subText = if (notes.isEmpty()) "গুরুত্বপূর্ণ তথ্য বা মেমো লিখে রাখুন" else "${notes.size} টি নোট • $pinned টি পিন করা • ${tasks.size} টি টাস্ক"
                                Text(
                                    text = subText,
                                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, fontSize = 12.sp)
                                )
                            }
                        }

                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Open Notepad",
                            tint = StatusBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Recent Expenses Section
            item {
                Spacer(modifier = Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "সাম্প্রতিক খরচসমূহ (Recent Expenses)",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    )
                    TextButton(onClick = onNavigateToExpenses) {
                        Text("সব দেখুন", color = EmeraldPrimary, fontSize = 12.sp)
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(14.dp))
                    }
                }
            }

            if (expenses.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = DarkSurfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.ReceiptLong,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "এখনো কোনো খরচ যুক্ত করা হয়নি",
                                color = TextSecondary,
                                fontSize = 13.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            TextButton(onClick = onOpenAddExpenseDialog) {
                                Text("+ প্রথম খরচ যোগ করুন", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                items(expenses.take(5)) { expense ->
                    ExpenseCard(
                        expense = expense,
                        onEdit = onNavigateToExpenses,
                        onDelete = { viewModel.deleteExpense(expense.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun QuickActionButton(
    label: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() },
        color = DarkSurface
    ) {
        Row(
            modifier = Modifier
                .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    fontSize = 13.sp
                )
            )
        }
    }
}
