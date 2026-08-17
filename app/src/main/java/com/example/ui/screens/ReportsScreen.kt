package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.service.ReportExportService
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppViewModel
import java.util.Locale

@Composable
fun ReportsScreen(
    viewModel: AppViewModel
) {
    val context = LocalContext.current
    val totalIncome by viewModel.totalIncome.collectAsStateWithLifecycle()
    val totalExpense by viewModel.totalExpense.collectAsStateWithLifecycle()
    val totalRemittanceSar by viewModel.totalRemittanceSar.collectAsStateWithLifecycle()
    val totalRemittanceBdt by viewModel.totalRemittanceBdt.collectAsStateWithLifecycle()
    val totalSavings by viewModel.totalSavings.collectAsStateWithLifecycle()
    val currentBalance by viewModel.currentBalance.collectAsStateWithLifecycle()
    val expenses by viewModel.expenses.collectAsStateWithLifecycle()
    val salaries by viewModel.salaries.collectAsStateWithLifecycle()
    val remittances by viewModel.remittances.collectAsStateWithLifecycle()
    val debts by viewModel.debts.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()

    val messMembers by viewModel.messMembers.collectAsStateWithLifecycle()
    val messBazaar by viewModel.messBazaar.collectAsStateWithLifecycle()
    val messSettings by viewModel.messSettings.collectAsStateWithLifecycle()
    val totalMessRent by viewModel.totalMessRent.collectAsStateWithLifecycle()

    val categoryMap = expenses.groupBy { it.category }
        .mapValues { entry -> entry.value.sumOf { it.amount } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .testTag("reports_screen")
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = DarkSurface
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "আর্থিক রিপোর্ট ও এক্সপোর্ট (Reports & Export)",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                )
                Text(
                    text = "পিডিএফ (PDF) ও এক্সেল (Excel/CSV) ডাউনলোড ও শেয়ার",
                    style = MaterialTheme.typography.bodySmall.copy(color = EmeraldPrimary)
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentPadding = PaddingValues(bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // PDF & Excel Quick Export Hub
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFF0F2A3F),
                                        Color(0xFF0B192C)
                                    )
                                )
                            )
                            .border(1.dp, Color(0xFF00B786).copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                            .padding(16.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF00B786).copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PictureAsPdf,
                                            contentDescription = null,
                                            tint = Color(0xFF00D29E),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "রিপোর্ট তৈরি ও ডাউনলোড",
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            fontSize = 15.sp
                                        )
                                        Text(
                                            text = "মালিক বা পরিবারকে পাঠাতে এক ক্লিকে এক্সপোর্ট",
                                            color = Color(0xFF94A3B8),
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Main PDF Button
                            Button(
                                onClick = {
                                    try {
                                        ReportExportService.exportAndShareFinancialPdf(
                                            context = context,
                                            userProfile = userProfile,
                                            totalIncome = totalIncome,
                                            totalExpense = totalExpense,
                                            totalRemittanceSar = totalRemittanceSar,
                                            totalRemittanceBdt = totalRemittanceBdt,
                                            totalSavings = totalSavings,
                                            currentBalance = currentBalance,
                                            expenses = expenses,
                                            salaries = salaries,
                                            remittances = remittances,
                                            debts = debts
                                        )
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "PDF তৈরিতে সমস্যা: ${e.message}", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("btn_export_pdf"),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00B786)),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(vertical = 12.dp)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "📄 পূর্ণাঙ্গ আর্থিক PDF রিপোর্ট শেয়ার করুন",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Excel CSV Options Grid
                            Text(
                                text = "এক্সেল শিট (Excel CSV) হিসেবে ডাউনলোড:",
                                fontSize = 11.sp,
                                color = Color(0xFF94A3B8),
                                fontWeight = FontWeight.SemiBold
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ExportOptionButton(
                                    title = "খরচের শিট",
                                    icon = Icons.Default.ReceiptLong,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        if (expenses.isEmpty()) {
                                            Toast.makeText(context, "কোনো খরচের ডেটা নেই!", Toast.LENGTH_SHORT).show()
                                        } else {
                                            ReportExportService.exportExpensesToCsv(context, expenses)
                                        }
                                    }
                                )

                                ExportOptionButton(
                                    title = "বেতনের শিট",
                                    icon = Icons.Default.AccountBalanceWallet,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        if (salaries.isEmpty()) {
                                            Toast.makeText(context, "কোনো বেতনের রেকর্ড নেই!", Toast.LENGTH_SHORT).show()
                                        } else {
                                            ReportExportService.exportSalariesToCsv(context, salaries)
                                        }
                                    }
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ExportOptionButton(
                                    title = "রেমিট্যান্স শিট",
                                    icon = Icons.Default.Send,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        if (remittances.isEmpty()) {
                                            Toast.makeText(context, "কোনো রেমিট্যান্স রেকর্ড নেই!", Toast.LENGTH_SHORT).show()
                                        } else {
                                            ReportExportService.exportRemittancesToCsv(context, remittances)
                                        }
                                    }
                                )

                                ExportOptionButton(
                                    title = "মেস বাজার শিট",
                                    icon = Icons.Default.Apartment,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        if (messMembers.isEmpty() && messBazaar.isEmpty()) {
                                            Toast.makeText(context, "কোনো মেসের ডেটা নেই!", Toast.LENGTH_SHORT).show()
                                        } else {
                                            ReportExportService.exportMessBazaarToCsv(
                                                context = context,
                                                members = messMembers,
                                                bazaarList = messBazaar,
                                                rent = totalMessRent,
                                                currency = messSettings?.currency ?: "SAR"
                                            )
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Overview Breakdown Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, EmeraldPrimary.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "মোট আয়-ব্যয় সামারি",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextPrimary)
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        ReportStatRow("মোট আয় (Total Income)", totalIncome, EmeraldGlow)
                        ReportStatRow("মোট খরচ (Total Expense)", totalExpense, StatusRed)
                        ReportStatRow("দেশে পাঠানো (Remittance)", totalRemittanceSar, StatusBlue, "SAR")
                        ReportStatRow("মোট সঞ্চয় (Total Savings)", totalSavings, TealAccent)
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = DarkCardBorder)
                        ReportStatRow("অবশিষ্ট ব্যালেন্স (Remaining Balance)", currentBalance, Color.White, isBold = true)
                    }
                }
            }

            // Visual Comparison Bar Chart
            item {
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
                        Text(
                            text = "আয় বনাম খরচ বনাম রেমিট্যান্স",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextPrimary)
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        val maxVal = maxOf(totalIncome, totalExpense, totalRemittanceSar, 1.0)

                        CustomComparisonBarChart(
                            income = totalIncome,
                            expense = totalExpense,
                            remittance = totalRemittanceSar,
                            maxVal = maxVal
                        )
                    }
                }
            }

            // Category-wise Expense Distribution
            item {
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
                        Text(
                            text = "ক্যাটাগরি ভিত্তিক খরচের চিত্র",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextPrimary)
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        if (categoryMap.isEmpty()) {
                            Text("কোনো খরচের ডেটা নেই", color = TextMuted, fontSize = 12.sp)
                        } else {
                            val maxExpenseCat = categoryMap.values.maxOrNull() ?: 1.0
                            categoryMap.forEach { (cat, amt) ->
                                CategoryExpenseRow(category = cat, amount = amt, maxAmount = maxExpenseCat)
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExportOptionButton(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFF1E293B),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF334155))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = Color(0xFF00D29E), modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
        }
    }
}

@Composable
fun ReportStatRow(label: String, value: Double, color: Color, unit: String = "৳", isBold: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = if (isBold) TextPrimary else TextSecondary,
                fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal
            )
        )
        Text(
            text = "$unit ${String.format(Locale.US, "%.0f", value)}",
            style = MaterialTheme.typography.bodyMedium.copy(
                color = color,
                fontWeight = FontWeight.Bold
            )
        )
    }
}

@Composable
fun CustomComparisonBarChart(
    income: Double,
    expense: Double,
    remittance: Double,
    maxVal: Double
) {
    val incRatio = (income / maxVal).toFloat().coerceIn(0.05f, 1f)
    val expRatio = (expense / maxVal).toFloat().coerceIn(0.05f, 1f)
    val remRatio = (remittance / maxVal).toFloat().coerceIn(0.05f, 1f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        BarItem("আয়", incRatio, EmeraldPrimary, income)
        BarItem("খরচ", expRatio, StatusRed, expense)
        BarItem("রেমিট্যান্স", remRatio, StatusBlue, remittance)
    }
}

@Composable
fun BarItem(label: String, ratio: Float, color: Color, amount: Double) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom,
        modifier = Modifier.fillMaxHeight()
    ) {
        Text(
            text = "৳${String.format(Locale.US, "%.0f", amount)}",
            style = MaterialTheme.typography.bodySmall.copy(color = color, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .width(36.dp)
                .fillMaxHeight(ratio * 0.75f)
                .background(color, shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = label, style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, fontSize = 11.sp))
    }
}

@Composable
fun CategoryExpenseRow(category: String, amount: Double, maxAmount: Double) {
    val ratio = (amount / maxAmount).toFloat().coerceIn(0.05f, 1f)

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = category, style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary))
            Text(text = "৳${String.format(Locale.US, "%.0f", amount)}", style = MaterialTheme.typography.bodySmall.copy(color = StatusRed, fontWeight = FontWeight.Bold))
        }
        Spacer(modifier = Modifier.height(2.dp))
        LinearProgressIndicator(
            progress = { ratio },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp),
            color = StatusRed,
            trackColor = DarkSurfaceVariant
        )
    }
}
