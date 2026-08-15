package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MonthlyFinancialData
import com.example.ui.theme.*
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max

@Composable
fun MonthlyFinancialBarChart(
    dataList: List<MonthlyFinancialData>,
    onAddSalaryClick: () -> Unit = {},
    onAddExpenseClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (dataList.isEmpty()) return

    // Default select the latest month (last in list)
    var selectedMonthKey by remember(dataList) {
        mutableStateOf(dataList.lastOrNull()?.monthKey ?: "")
    }

    val selectedData = dataList.find { it.monthKey == selectedMonthKey } ?: dataList.last()

    // Calculate maximum amount to scale bars proportionally
    val maxFinancialValue = remember(dataList) {
        val maxVal = dataList.maxOfOrNull { max(it.income, it.expense) } ?: 3000.0
        if (maxVal <= 0.0) 3000.0 else maxVal
    }

    val totalIncomeAll = dataList.sumOf { it.income }
    val totalExpenseAll = dataList.sumOf { it.expense }
    val totalSavingsAll = totalIncomeAll - totalExpenseAll
    val overallSavingsRate = if (totalIncomeAll > 0) ((totalSavingsAll / totalIncomeAll) * 100).toInt() else 0

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("monthly_financial_bar_chart"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            Brush.horizontalGradient(
                listOf(
                    EmeraldPrimary.copy(alpha = 0.5f),
                    DarkSurfaceVariant,
                    StatusBlue.copy(alpha = 0.3f)
                )
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header: Title, Subtitle & Health Status Badge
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
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(EmeraldPrimary.copy(alpha = 0.25f), TealAccent.copy(alpha = 0.15f))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.BarChart,
                            contentDescription = null,
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "মাসিক আয় বনাম ব্যয়",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        )
                        Text(
                            text = "আর্থিক স্বাস্থ্য ও সঞ্চয় বিশ্লেষণ",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        )
                    }
                }

                // Health status badge
                val isZeroData = totalIncomeAll == 0.0 && totalExpenseAll == 0.0
                Surface(
                    color = if (isZeroData) TealAccent.copy(alpha = 0.12f)
                    else if (overallSavingsRate >= 20) EmeraldPrimary.copy(alpha = 0.15f)
                    else if (overallSavingsRate >= 0) StatusOrange.copy(alpha = 0.15f)
                    else StatusRed.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(20.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isZeroData) TealAccent.copy(alpha = 0.35f)
                        else if (overallSavingsRate >= 20) EmeraldPrimary.copy(alpha = 0.4f)
                        else if (overallSavingsRate >= 0) StatusOrange.copy(alpha = 0.4f)
                        else StatusRed.copy(alpha = 0.4f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isZeroData) Icons.Default.Savings
                            else if (overallSavingsRate >= 20) Icons.Default.CheckCircle
                            else if (overallSavingsRate >= 0) Icons.Default.Savings
                            else Icons.Default.Warning,
                            contentDescription = null,
                            tint = if (isZeroData) TealAccent
                            else if (overallSavingsRate >= 20) EmeraldGlow
                            else if (overallSavingsRate >= 0) StatusOrange
                            else StatusRed,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isZeroData) "হিসাব ০.০০"
                            else if (overallSavingsRate >= 20) "স্বাস্থ্যকর (+$overallSavingsRate%)"
                            else if (overallSavingsRate >= 0) "ভারসাম্যপূর্ণ ($overallSavingsRate%)"
                            else "ঘাটতি ($overallSavingsRate%)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isZeroData) TealAccent
                            else if (overallSavingsRate >= 20) EmeraldGlow
                            else if (overallSavingsRate >= 0) StatusOrange
                            else StatusRed
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Legend Row (আয় vs ব্যয় vs গড় সঞ্চয়)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkSurfaceVariant.copy(alpha = 0.4f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Income Legend
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(EmeraldPrimary)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "আয় (Income)",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp
                        )
                    )
                }

                // Expense Legend
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(StatusRed)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "ব্যয় (Expense)",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp
                        )
                    )
                }

                // Net Savings Note
                Text(
                    text = "৬ মাসের গড়",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Bar Chart Area
            val maxBarHeight = 110.dp

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
            ) {
                // Background Grid Lines
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 30.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    HorizontalDivider(color = DarkCardBorder.copy(alpha = 0.3f), thickness = 0.7.dp)
                    HorizontalDivider(color = DarkCardBorder.copy(alpha = 0.2f), thickness = 0.5.dp)
                    HorizontalDivider(color = DarkCardBorder.copy(alpha = 0.2f), thickness = 0.5.dp)
                    HorizontalDivider(color = DarkCardBorder.copy(alpha = 0.4f), thickness = 1.dp)
                }

                // Bars Row for 6 Months
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    dataList.forEach { monthData ->
                        val isSelected = monthData.monthKey == selectedMonthKey

                        // Proportional Bar Heights with minimum 4dp if non-zero
                        val incomeRatio = (monthData.income / maxFinancialValue).toFloat().coerceIn(0f, 1f)
                        val expenseRatio = (monthData.expense / maxFinancialValue).toFloat().coerceIn(0f, 1f)

                        val incomeHeight by animateDpAsState(
                            targetValue = if (monthData.income > 0) (maxBarHeight * incomeRatio).coerceAtLeast(6.dp) else 2.dp,
                            animationSpec = tween(durationMillis = 500),
                            label = "income_bar_height"
                        )

                        val expenseHeight by animateDpAsState(
                            targetValue = if (monthData.expense > 0) (maxBarHeight * expenseRatio).coerceAtLeast(6.dp) else 2.dp,
                            animationSpec = tween(durationMillis = 500),
                            label = "expense_bar_height"
                        )

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedMonthKey = monthData.monthKey }
                                .background(
                                    if (isSelected) EmeraldPrimary.copy(alpha = 0.08f)
                                    else Color.Transparent
                                )
                                .padding(vertical = 4.dp)
                        ) {
                            // Paired Bars Container
                            Box(
                                modifier = Modifier
                                    .height(maxBarHeight + 14.dp)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.Bottom,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    // Income Bar (Green Gradient)
                                    Box(
                                        modifier = Modifier
                                            .width(11.dp)
                                            .height(incomeHeight)
                                            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(
                                                        if (isSelected) EmeraldGlow else EmeraldPrimary,
                                                        EmeraldPrimaryVariant
                                                    )
                                                )
                                            )
                                    )

                                    Spacer(modifier = Modifier.width(3.dp))

                                    // Expense Bar (Red/Orange Gradient)
                                    Box(
                                        modifier = Modifier
                                            .width(11.dp)
                                            .height(expenseHeight)
                                            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(
                                                        if (isSelected) StatusOrange else StatusRed,
                                                        Color(0xFF991B1B)
                                                    )
                                                )
                                            )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            // Month Label
                            Surface(
                                color = if (isSelected) EmeraldPrimary else Color.Transparent,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = monthData.monthLabel,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 11.sp,
                                        color = if (isSelected) Color.White else TextSecondary
                                    ),
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Selected Month Detailed Breakdown Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = DarkBackground.copy(alpha = 0.7f),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "📊 ${selectedData.monthLabel} ${selectedData.year} - মাসিক বিশ্লেষণ",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                fontSize = 13.sp
                            )
                        )

                        Text(
                            text = if (selectedData.netSavings >= 0) "+৳${String.format(Locale.US, "%.0f", selectedData.netSavings)} উদ্বৃত্ত"
                            else "-৳${String.format(Locale.US, "%.0f", abs(selectedData.netSavings))} ঘাটতি",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (selectedData.netSavings >= 0) EmeraldGlow else StatusRed,
                                fontSize = 12.sp
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // 3 Metric Pills (Income, Expense, Net Savings)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Income Pill
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            color = DarkSurfaceVariant.copy(alpha = 0.5f)
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Text(
                                    text = "আয়",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = TextMuted,
                                        fontSize = 10.sp
                                    )
                                )
                                Text(
                                    text = "৳${String.format(Locale.US, "%.0f", selectedData.income)}",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldGlow,
                                        fontSize = 13.sp
                                    )
                                )
                            }
                        }

                        // Expense Pill
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            color = DarkSurfaceVariant.copy(alpha = 0.5f)
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Text(
                                    text = "ব্যয়",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = TextMuted,
                                        fontSize = 10.sp
                                    )
                                )
                                Text(
                                    text = "৳${String.format(Locale.US, "%.0f", selectedData.expense)}",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = StatusRed,
                                        fontSize = 13.sp
                                    )
                                )
                            }
                        }

                        // Savings Rate Pill
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            color = DarkSurfaceVariant.copy(alpha = 0.5f)
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Text(
                                    text = "সঞ্চয় হার",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = TextMuted,
                                        fontSize = 10.sp
                                    )
                                )
                                Text(
                                    text = "${selectedData.savingsRate.toInt()}%",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = if (selectedData.savingsRate >= 20) EmeraldGlow
                                        else if (selectedData.savingsRate >= 0) StatusOrange
                                        else StatusRed,
                                        fontSize = 13.sp
                                    )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Financial Health Diagnostic Advice
                    val adviceText = when {
                        selectedData.income <= 0 && selectedData.expense <= 0 ->
                            "ℹ️ এই মাসের আয় ও খরচের এন্ট্রি যুক্ত করুন।"
                        selectedData.savingsRate >= 30 ->
                            "🌟 চমৎকার সঞ্চয়! আয়ের ৩০% এর বেশি সঞ্চয় হয়েছে, যা ভবিষ্যৎ নিরাপত্তার জন্য আদর্শ।"
                        selectedData.savingsRate >= 10 ->
                            "✅ স্বাস্থ্যকর ব্যালেন্স! খরচ নিয়ন্ত্রণে রয়েছে এবং নিয়মিত সঞ্চয় বজায় আছে।"
                        selectedData.savingsRate >= 0 ->
                            "🟡 সীমিত সঞ্চয়। আয় ও ব্যয়ের ব্যবধান কম, অপ্রয়োজনীয় খরচ কমানোর পরামর্শ রইল।"
                        else ->
                            "⚠️ খরচের চাপ! এই মাসে আয়ের তুলনায় খরচ বেশি হয়েছে। বাজেট নিয়ন্ত্রণ জরুরি।"
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (selectedData.savingsRate >= 20) EmeraldPrimary.copy(alpha = 0.1f)
                                else if (selectedData.savingsRate >= 0) StatusOrange.copy(alpha = 0.1f)
                                else StatusRed.copy(alpha = 0.1f)
                            )
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (selectedData.savingsRate >= 20) Icons.Default.TrendingUp
                            else if (selectedData.savingsRate >= 0) Icons.Default.Savings
                            else Icons.Default.TrendingDown,
                            contentDescription = null,
                            tint = if (selectedData.savingsRate >= 20) EmeraldGlow
                            else if (selectedData.savingsRate >= 0) StatusOrange
                            else StatusRed,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = adviceText,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = TextPrimary,
                                fontSize = 11.sp,
                                lineHeight = 15.sp
                            )
                        )
                    }
                }
            }
        }
    }
}
