package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppViewModel
import java.util.Locale

@Composable
fun ReportsScreen(
    viewModel: AppViewModel
) {
    val totalIncome by viewModel.totalIncome.collectAsStateWithLifecycle()
    val totalExpense by viewModel.totalExpense.collectAsStateWithLifecycle()
    val totalRemittanceSar by viewModel.totalRemittanceSar.collectAsStateWithLifecycle()
    val totalSavings by viewModel.totalSavings.collectAsStateWithLifecycle()
    val currentBalance by viewModel.currentBalance.collectAsStateWithLifecycle()
    val expenses by viewModel.expenses.collectAsStateWithLifecycle()

    val categoryMap = expenses.groupBy { it.category }
        .mapValues { entry -> entry.value.sumOf { it.amount } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = DarkSurface
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "আর্থিক রিপোর্ট ও বিশ্লেষণ (Reports)",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                )
                Text(
                    text = "বাস্তব ডেটাবেজ ভিত্তিক স্বয়ংক্রিয় গ্রাফ",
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
                        Divider(modifier = Modifier.padding(vertical = 8.dp), color = DarkCardBorder)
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
