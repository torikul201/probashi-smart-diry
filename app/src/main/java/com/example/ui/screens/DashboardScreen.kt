package com.example.ui.screens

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
    onNavigateToProfile: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onOpenAddExpenseDialog: () -> Unit,
    onOpenAddSalaryDialog: () -> Unit,
    onOpenAddRemittanceDialog: () -> Unit,
    onOpenAddDocumentDialog: () -> Unit,
    onOpenAddWorkDialog: () -> Unit,
    onOpenAddNoteDialog: () -> Unit,
    onOpenAddSavingsDialog: () -> Unit
) {
    val totalIncome by viewModel.totalIncome.collectAsStateWithLifecycle()
    val monthlyExpense by viewModel.monthlyExpense.collectAsStateWithLifecycle()
    val totalRemittanceSar by viewModel.totalRemittanceSar.collectAsStateWithLifecycle()
    val currentBalance by viewModel.currentBalance.collectAsStateWithLifecycle()
    val totalSavings by viewModel.totalSavings.collectAsStateWithLifecycle()
    val appSettings by viewModel.appSettings.collectAsStateWithLifecycle()
    val expenses by viewModel.expenses.collectAsStateWithLifecycle()
    val grandMessTotal by viewModel.grandMessTotal.collectAsStateWithLifecycle()
    val perPersonMessTotal by viewModel.perPersonTotal.collectAsStateWithLifecycle()
    val activeMemberCount by viewModel.activeMemberCount.collectAsStateWithLifecycle()
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val expiringDocuments by viewModel.expiringDocuments.collectAsStateWithLifecycle()
    val isExpiryBannerDismissed by viewModel.isExpiryBannerDismissed.collectAsStateWithLifecycle()
    val monthlyFinancialDistribution by viewModel.monthlyFinancialDistribution.collectAsStateWithLifecycle()

    val monthlyBudget = appSettings?.monthlyBudget ?: 1500.0
    val budgetProgress = if (monthlyBudget > 0) (monthlyExpense / monthlyBudget).toFloat().coerceIn(0f, 1f) else 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        AppHeader(
            title = "প্রবাসী স্মার্ট ডায়েরী",
            subtitle = "স্মার্ট প্রবাসী অ্যাকাউন্ট ও ভল্ট",
            onProfileClick = onNavigateToProfile,
            onSettingsClick = onNavigateToSettings
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            // Urgent Document Expiry Alert Banner (if any within 30 days and not dismissed)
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
            // Main Hero Balance Banner
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        EmeraldPrimaryVariant,
                                        DarkSurfaceVariant,
                                        DarkSurface
                                    )
                                ),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .border(1.dp, EmeraldPrimary.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                            .padding(20.dp)
                    ) {
                        Column {
                            Text(
                                text = "বর্তমান ব্যালেন্স (Current Balance)",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, fontSize = 12.sp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "৳ ${String.format(Locale.US, "%.0f", currentBalance)}",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 28.sp
                                )
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(text = "মোট আয়", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 11.sp))
                                    Text(text = "৳ ${String.format(Locale.US, "%.0f", totalIncome)}", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = EmeraldGlow))
                                }
                                Column {
                                    Text(text = "মাসিক খরচ", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 11.sp))
                                    Text(text = "৳ ${String.format(Locale.US, "%.0f", monthlyExpense)}", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = StatusRed))
                                }
                                Column {
                                    Text(text = "দেশে পাঠানো", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 11.sp))
                                    Text(text = "${String.format(Locale.US, "%.0f", totalRemittanceSar)} SAR", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = StatusBlue))
                                }
                            }
                        }
                    }
                }
            }

            // Quick Actions Bar
            item {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "দ্রুত অ্যাকশন (Quick Actions)",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                )
                Spacer(modifier = Modifier.height(10.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        QuickActionButton("রুম বাজার", Icons.Default.Apartment, EmeraldPrimary, onNavigateToRoomMess)
                    }
                    item {
                        QuickActionButton("খরচ যোগ", Icons.Default.AddCircle, StatusRed, onOpenAddExpenseDialog)
                    }
                    item {
                        QuickActionButton("বেতন যোগ", Icons.Default.Payments, EmeraldPrimary, onOpenAddSalaryDialog)
                    }
                    item {
                        QuickActionButton("রেমিট্যান্স", Icons.Default.Send, StatusBlue, onOpenAddRemittanceDialog)
                    }
                    item {
                        QuickActionButton("ডকুমেন্ট যোগ", Icons.Default.FolderSpecial, StatusOrange, onOpenAddDocumentDialog)
                    }
                    item {
                        QuickActionButton("কাজের হিসাব", Icons.Default.AccessTime, TealAccent, onOpenAddWorkDialog)
                    }
                    item {
                        QuickActionButton("নোটপ্যাড", Icons.Default.EditNote, StatusBlue, onNavigateToNotes)
                    }
                    item {
                        QuickActionButton("সঞ্চয় লক্ষ্য", Icons.Default.Savings, EmeraldGlow, onOpenAddSavingsDialog)
                    }
                }
            }

            // Budget Progress Card
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface)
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
                            Text(
                                text = "মাসিক বাজেট ব্যবহার",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = TextPrimary)
                            )
                            Text(
                                text = "${(budgetProgress * 100).toInt()}%",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (budgetProgress > 0.9f) StatusRed else EmeraldPrimary
                                )
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { budgetProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape),
                            color = if (budgetProgress > 0.9f) StatusRed else EmeraldPrimary,
                            trackColor = DarkSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "খরচ: ৳${String.format(Locale.US, "%.0f", monthlyExpense)}",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, fontSize = 11.sp)
                            )
                            Text(
                                text = "বাজেট: ৳${String.format(Locale.US, "%.0f", monthlyBudget)}",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, fontSize = 11.sp)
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

            // Secondary Stats Grid
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(
                        title = "মোট সঞ্চয় (Savings)",
                        value = "৳${String.format(Locale.US, "%.0f", totalSavings)}",
                        icon = Icons.Default.Savings,
                        iconColor = EmeraldPrimary,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToSavings
                    )
                    StatCard(
                        title = "মোট বেতন (Salary)",
                        value = "৳${String.format(Locale.US, "%.0f", totalIncome)}",
                        icon = Icons.Default.AccountBalanceWallet,
                        iconColor = StatusBlue,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToSalary
                    )
                }
            }

            // Room / Mess Summary Card
            item {
                Spacer(modifier = Modifier.height(16.dp))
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

            // Notepad Summary Card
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
                                val subText = if (notes.isEmpty()) "গুরুত্বপূর্ণ তথ্য বা মেমো লিখে রাখুন" else "${notes.size} টি নোট সংরক্ষিত • $pinned টি পিন করা"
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
                .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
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
