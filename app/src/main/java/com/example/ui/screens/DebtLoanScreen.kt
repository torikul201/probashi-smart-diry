package com.example.ui.screens

import android.content.Context
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.DebtEntity
import com.example.ui.localization.AppLanguage
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.*

enum class DebtTabFilter {
    ALL,
    RECEIVABLE, // আমি পাবো (LENT)
    PAYABLE,    // আমি দেবো (BORROWED)
    SETTLED     // পরিশোধিত
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebtLoanScreen(
    viewModel: AppViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val debts by viewModel.debts.collectAsStateWithLifecycle()
    val totalReceivable by viewModel.totalReceivable.collectAsStateWithLifecycle()
    val totalPayable by viewModel.totalPayable.collectAsStateWithLifecycle()
    val netDebtBalance by viewModel.netDebtBalance.collectAsStateWithLifecycle()
    val overdueCount by viewModel.overdueDebtsCount.collectAsStateWithLifecycle()
    val currentLanguage by viewModel.currentLanguage.collectAsStateWithLifecycle()
    val isBangla = currentLanguage == AppLanguage.BANGLA

    var selectedTab by remember { mutableStateOf(DebtTabFilter.ALL) }
    var searchQuery by remember { mutableStateOf("") }

    var showAddDialog by remember { mutableStateOf(false) }
    var debtToEdit by remember { mutableStateOf<DebtEntity?>(null) }
    var debtForPayment by remember { mutableStateOf<DebtEntity?>(null) }
    var debtToDelete by remember { mutableStateOf<DebtEntity?>(null) }

    val todayStr = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    val filteredDebts = remember(debts, selectedTab, searchQuery) {
        debts.filter { debt ->
            val matchesTab = when (selectedTab) {
                DebtTabFilter.ALL -> !debt.isSettled
                DebtTabFilter.RECEIVABLE -> debt.type == "LENT" && !debt.isSettled
                DebtTabFilter.PAYABLE -> debt.type == "BORROWED" && !debt.isSettled
                DebtTabFilter.SETTLED -> debt.isSettled
            }
            val matchesSearch = searchQuery.isBlank() ||
                    debt.personName.contains(searchQuery, ignoreCase = true) ||
                    debt.note.contains(searchQuery, ignoreCase = true) ||
                    debt.phone.contains(searchQuery, ignoreCase = true)
            matchesTab && matchesSearch
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DarkBackground,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    debtToEdit = null
                    showAddDialog = true
                },
                containerColor = EmeraldPrimary,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.testTag("add_debt_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = if (isBangla) "নতুন ধার-দেনা যোগ" else "Add Debt")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { Spacer(modifier = Modifier.height(4.dp)) }

            // Summary Financial Hero Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("debt_summary_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFF134E4A), // Deep Teal
                                        DarkSurfaceVariant,
                                        DarkSurface
                                    )
                                )
                            )
                            .padding(18.dp)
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
                                            .size(36.dp)
                                            .background(EmeraldPrimary.copy(alpha = 0.2f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Handshake,
                                            contentDescription = null,
                                            tint = EmeraldGlow,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = if (isBangla) "ধার-দেনা ও ঋণ ট্র্যাকার" else "Debt & Loan Ledger",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = TextPrimary
                                            )
                                        )
                                        Text(
                                            text = if (isBangla) "লেনদেন ও বাকি পরিশোধের খাতা" else "Track borrowings and lendings",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = TextMuted,
                                                fontSize = 11.sp
                                            )
                                        )
                                    }
                                }

                                if (overdueCount > 0) {
                                    Surface(
                                        color = StatusRed.copy(alpha = 0.2f),
                                        shape = RoundedCornerShape(8.dp),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, StatusRed.copy(alpha = 0.4f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                Icons.Default.Warning,
                                                contentDescription = null,
                                                tint = StatusRed,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (isBangla) "$overdueCount টি মেয়াদ শেষ" else "$overdueCount Overdue",
                                                color = StatusRed,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Metric Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Receivable (পাওনা)
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    color = DarkSurface.copy(alpha = 0.8f),
                                    shape = RoundedCornerShape(14.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.3f))
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.ArrowDownward,
                                                contentDescription = null,
                                                tint = EmeraldGlow,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (isBangla) "আমি পাবো (পাওনা)" else "I will get",
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    color = TextSecondary,
                                                    fontSize = 11.sp
                                                )
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "৳ ${String.format(Locale.US, "%.0f", totalReceivable)}",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = EmeraldGlow
                                            )
                                        )
                                    }
                                }

                                // Payable (দেনা)
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    color = DarkSurface.copy(alpha = 0.8f),
                                    shape = RoundedCornerShape(14.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, StatusRed.copy(alpha = 0.3f))
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.ArrowUpward,
                                                contentDescription = null,
                                                tint = StatusRed,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (isBangla) "আমি দেবো (দেনা)" else "I have to give",
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    color = TextSecondary,
                                                    fontSize = 11.sp
                                                )
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "৳ ${String.format(Locale.US, "%.0f", totalPayable)}",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = StatusRed
                                            )
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Net Balance Summary
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(DarkBackground.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isBangla) "নেট আর্থিক অবস্থান:" else "Net Debt Position:",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = TextMuted,
                                        fontSize = 12.sp
                                    )
                                )
                                val isPositive = netDebtBalance >= 0
                                Text(
                                    text = "${if (isPositive) "+" else ""}৳ ${String.format(Locale.US, "%.0f", netDebtBalance)} (${if (isPositive) if (isBangla) "পাওনা বেশি" else "Surplus" else if (isBangla) "দেনা বেশি" else "Deficit"})",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = if (isPositive) EmeraldPrimary else StatusOrange
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Tab Filter Chips
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DebtTabChip(
                        label = if (isBangla) "চলতি হিসাব" else "Active",
                        count = debts.count { !it.isSettled },
                        isSelected = selectedTab == DebtTabFilter.ALL,
                        onClick = { selectedTab = DebtTabFilter.ALL },
                        modifier = Modifier.weight(1f)
                    )
                    DebtTabChip(
                        label = if (isBangla) "পাবো" else "Receivable",
                        count = debts.count { it.type == "LENT" && !it.isSettled },
                        isSelected = selectedTab == DebtTabFilter.RECEIVABLE,
                        activeColor = EmeraldPrimary,
                        onClick = { selectedTab = DebtTabFilter.RECEIVABLE },
                        modifier = Modifier.weight(1f)
                    )
                    DebtTabChip(
                        label = if (isBangla) "দেবো" else "Payable",
                        count = debts.count { it.type == "BORROWED" && !it.isSettled },
                        isSelected = selectedTab == DebtTabFilter.PAYABLE,
                        activeColor = StatusRed,
                        onClick = { selectedTab = DebtTabFilter.PAYABLE },
                        modifier = Modifier.weight(1f)
                    )
                    DebtTabChip(
                        label = if (isBangla) "পরিশোধিত" else "Settled",
                        count = debts.count { it.isSettled },
                        isSelected = selectedTab == DebtTabFilter.SETTLED,
                        activeColor = StatusBlue,
                        onClick = { selectedTab = DebtTabFilter.SETTLED },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = if (isBangla) "নাম, বিবরণ বা ফোন দিয়ে খুঁজুন..." else "Search by name, note, or phone...",
                            color = TextMuted,
                            fontSize = 13.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = "Search",
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Clear",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("debt_search_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = DarkCardBorder,
                        focusedContainerColor = DarkSurface,
                        unfocusedContainerColor = DarkSurface,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    singleLine = true
                )
            }

            // Debt List or Empty State
            if (filteredDebts.isEmpty()) {
                item {
                    EmptyDebtState(
                        isBangla = isBangla,
                        selectedTab = selectedTab,
                        searchQuery = searchQuery,
                        onAddClick = {
                            debtToEdit = null
                            showAddDialog = true
                        }
                    )
                }
            } else {
                items(
                    items = filteredDebts,
                    key = { "debt_${it.id}" }
                ) { debt ->
                    DebtItemCard(
                        debt = debt,
                        todayStr = todayStr,
                        isBangla = isBangla,
                        onAddPayment = { debtForPayment = debt },
                        onSendReminder = { viewModel.sendDebtReminder(context, debt, if (isBangla) "bn" else "en") },
                        onCallPerson = { viewModel.callPerson(context, debt.phone) },
                        onEdit = {
                            debtToEdit = debt
                            showAddDialog = true
                        },
                        onDelete = { debtToDelete = debt },
                        onToggleSettled = { viewModel.toggleDebtSettled(debt) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(60.dp)) }
        }
    }

    // Add / Edit Debt Dialog
    if (showAddDialog) {
        AddEditDebtDialog(
            existingDebt = debtToEdit,
            isBangla = isBangla,
            onDismiss = { showAddDialog = false },
            onSave = { debt ->
                if (debt.id == 0L) {
                    viewModel.addDebt(debt)
                } else {
                    viewModel.updateDebt(debt)
                }
                showAddDialog = false
            }
        )
    }

    // Add Repayment Dialog
    debtForPayment?.let { debt ->
        AddPaymentDialog(
            debt = debt,
            isBangla = isBangla,
            onDismiss = { debtForPayment = null },
            onSavePayment = { amount ->
                viewModel.addDebtPayment(debt.id, amount)
                debtForPayment = null
            }
        )
    }

    // Delete Confirmation Dialog
    debtToDelete?.let { debt ->
        AlertDialog(
            onDismissRequest = { debtToDelete = null },
            title = {
                Text(
                    text = if (isBangla) "হিসাব মুছে ফেলতে চান?" else "Delete Record?",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = if (isBangla)
                        "${debt.personName}-এর ৳${String.format(Locale.US, "%.0f", debt.amount)} টাকার হিসাবটি স্থায়ীভাবে মুছে ফেলা হবে।"
                    else
                        "The debt record of ৳${String.format(Locale.US, "%.0f", debt.amount)} for ${debt.personName} will be permanently deleted.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteDebt(debt.id)
                        debtToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusRed)
                ) {
                    Text(if (isBangla) "মুছুন" else "Delete", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { debtToDelete = null }) {
                    Text(if (isBangla) "বাতিল" else "Cancel", color = TextSecondary)
                }
            },
            containerColor = DarkSurface
        )
    }
}

@Composable
fun DebtTabChip(
    label: String,
    count: Int,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    activeColor: Color = EmeraldPrimary,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (isSelected) activeColor.copy(alpha = 0.2f) else DarkSurface,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isSelected) activeColor else DarkCardBorder
        ),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) activeColor else TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "$count",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) Color.White else TextMuted
            )
        }
    }
}

@Composable
fun DebtItemCard(
    debt: DebtEntity,
    todayStr: String,
    isBangla: Boolean,
    onAddPayment: () -> Unit,
    onSendReminder: () -> Unit,
    onCallPerson: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggleSettled: () -> Unit
) {
    val isLent = debt.type == "LENT" // I will receive
    val isOverdue = !debt.isSettled && debt.dueDate.isNotEmpty() && debt.dueDate < todayStr
    val typeColor = if (isLent) EmeraldPrimary else StatusRed

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("debt_card_${debt.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (debt.isSettled) DarkSurface.copy(alpha = 0.6f) else DarkSurface
        ),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(
                if (isOverdue) StatusRed.copy(alpha = 0.6f)
                else if (debt.isSettled) DarkCardBorder.copy(alpha = 0.4f)
                else typeColor.copy(alpha = 0.35f)
            )
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row: Type Badge + Name + Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = typeColor.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, typeColor.copy(alpha = 0.3f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isLent) Icons.Default.CallReceived else Icons.Default.CallMade,
                                contentDescription = null,
                                tint = typeColor,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isLent) {
                                    if (isBangla) "পাবো" else "Receivable"
                                } else {
                                    if (isBangla) "দেবো" else "Payable"
                                },
                                color = typeColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(
                            text = debt.personName,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (debt.isSettled) TextSecondary else TextPrimary
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (debt.phone.isNotEmpty()) {
                            Text(
                                text = debt.phone,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = TextMuted,
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }
                }

                // Quick Call & Options
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (debt.phone.isNotEmpty()) {
                        IconButton(
                            onClick = onCallPerson,
                            modifier = Modifier
                                .size(32.dp)
                                .background(TealAccent.copy(alpha = 0.15f), CircleShape)
                                .testTag("call_button_${debt.id}")
                        ) {
                            Icon(
                                Icons.Default.Call,
                                contentDescription = "Call",
                                tint = TealAccent,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                    }

                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Edit",
                            tint = TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = StatusRed.copy(alpha = 0.8f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Amount Details & Progress Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = if (isBangla) "মূল পরিমাণ" else "Total Amount",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 11.sp)
                    )
                    Text(
                        text = "৳ ${String.format(Locale.US, "%.0f", debt.amount)}",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (isBangla) "পরিশোধিত" else "Paid",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 11.sp)
                    )
                    Text(
                        text = "৳ ${String.format(Locale.US, "%.0f", debt.paidAmount)}",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = EmeraldPrimary
                        )
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (debt.isSettled) (if (isBangla) "স্ট্যাটাস" else "Status") else (if (isBangla) "অবশিষ্ট বাকি" else "Remaining"),
                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 11.sp)
                    )
                    if (debt.isSettled) {
                        Surface(
                            color = StatusBlue.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = if (isBangla) "✓ পরিশোধিত" else "✓ Settled",
                                color = StatusBlue,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    } else {
                        Text(
                            text = "৳ ${String.format(Locale.US, "%.0f", debt.remainingAmount)}",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isLent) EmeraldGlow else StatusRed
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Linear Progress Bar for Repayment
            LinearProgressIndicator(
                progress = { debt.progressPercent / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = if (debt.isSettled) StatusBlue else EmeraldPrimary,
                trackColor = DarkSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Dates & Note Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.CalendarToday,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${if (isBangla) "নেওয়া/দেওয়া: " else "Start: "}${debt.startDate}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    )
                }

                if (debt.dueDate.isNotEmpty()) {
                    Surface(
                        color = if (isOverdue) StatusRed.copy(alpha = 0.15f) else DarkSurfaceVariant,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Event,
                                contentDescription = null,
                                tint = if (isOverdue) StatusRed else TextSecondary,
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "${if (isOverdue) (if (isBangla) "⚠️ মেয়াদ উত্তীর্ণ: " else "⚠️ Overdue: ") else (if (isBangla) "মেয়াদ: " else "Due: ")}${debt.dueDate}",
                                color = if (isOverdue) StatusRed else TextSecondary,
                                fontSize = 10.sp,
                                fontWeight = if (isOverdue) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }

            if (debt.note.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = DarkBackground.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Notes,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = debt.note,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = TextSecondary,
                                fontSize = 11.sp
                            ),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!debt.isSettled) {
                    // Add Repayment Button
                    Button(
                        onClick = onAddPayment,
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                            .testTag("add_payment_btn_${debt.id}"),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Icon(
                            Icons.Default.PriceCheck,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isBangla) "পরিশোধ যোগ" else "Repay",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Send Reminder (for Receivable / Lent)
                    if (isLent) {
                        OutlinedButton(
                            onClick = onSendReminder,
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .testTag("reminder_btn_${debt.id}"),
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, StatusBlue),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.Send,
                                contentDescription = null,
                                tint = StatusBlue,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isBangla) "তাগিদ পাঠান" else "Reminder",
                                fontSize = 12.sp,
                                color = StatusBlue,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // Quick Toggle Settled State
                OutlinedButton(
                    onClick = onToggleSettled,
                    modifier = Modifier
                        .then(if (debt.isSettled) Modifier.fillMaxWidth() else Modifier.weight(1f))
                        .height(38.dp)
                        .testTag("settle_toggle_${debt.id}"),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (debt.isSettled) StatusOrange else TextMuted
                    ),
                    contentPadding = PaddingValues(horizontal = 6.dp)
                ) {
                    Icon(
                        imageVector = if (debt.isSettled) Icons.Default.Refresh else Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = if (debt.isSettled) StatusOrange else TextSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (debt.isSettled) {
                            if (isBangla) "পুনরায় বাকি করুন" else "Re-open"
                        } else {
                            if (isBangla) "পরিশোধ সম্পন্ন" else "Mark Settled"
                        },
                        fontSize = 11.sp,
                        color = if (debt.isSettled) StatusOrange else TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyDebtState(
    isBangla: Boolean,
    selectedTab: DebtTabFilter,
    searchQuery: String,
    onAddClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 40.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(DarkSurfaceVariant, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Handshake,
                    contentDescription = null,
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(32.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = when {
                    searchQuery.isNotEmpty() -> if (isBangla) "\"$searchQuery\" দিয়ে কোনো হিসাব পাওয়া যায়নি" else "No records found for \"$searchQuery\""
                    selectedTab == DebtTabFilter.RECEIVABLE -> if (isBangla) "আপনার কোনো পাওনা টাকা বাকি নেই" else "No receivable records"
                    selectedTab == DebtTabFilter.PAYABLE -> if (isBangla) "আপনার কোনো দেনা বা ঋণ নেই" else "No payable debts"
                    selectedTab == DebtTabFilter.SETTLED -> if (isBangla) "কোনো পরিশোধিত হিসাবের ইতিহাস নেই" else "No settled records yet"
                    else -> if (isBangla) "কোনো ধার-দেনার হিসাব যোগ করা হয়নি" else "No debt records added yet"
                },
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (isBangla)
                    "কাউকে টাকা ধার দিলে বা কারো কাছ থেকে ঋণ নিলে নির্ভুল হিসাব রাখতে যোগ করুন।"
                else
                    "Track money lent to or borrowed from others seamlessly.",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = TextSecondary,
                    fontSize = 12.sp
                ),
                modifier = Modifier.padding(horizontal = 24.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onAddClick,
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("empty_state_add_debt_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isBangla) "নতুন হিসাব যোগ করুন" else "Add New Record")
            }
        }
    }
}

@Composable
fun AddEditDebtDialog(
    existingDebt: DebtEntity?,
    isBangla: Boolean,
    onDismiss: () -> Unit,
    onSave: (DebtEntity) -> Unit
) {
    val isEdit = existingDebt != null
    var personName by remember { mutableStateOf(existingDebt?.personName ?: "") }
    var phone by remember { mutableStateOf(existingDebt?.phone ?: "") }
    var type by remember { mutableStateOf(existingDebt?.type ?: "LENT") } // "LENT" or "BORROWED"
    var amountText by remember { mutableStateOf(existingDebt?.amount?.let { String.format(Locale.US, "%.0f", it) } ?: "") }
    var paidAmountText by remember { mutableStateOf(existingDebt?.paidAmount?.let { String.format(Locale.US, "%.0f", it) } ?: "0") }
    var startDate by remember {
        mutableStateOf(existingDebt?.startDate ?: SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()))
    }
    var dueDate by remember { mutableStateOf(existingDebt?.dueDate ?: "") }
    var note by remember { mutableStateOf(existingDebt?.note ?: "") }

    var isError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isEdit) {
                    if (isBangla) "হিসাব সম্পাদনা করুন" else "Edit Debt Record"
                } else {
                    if (isBangla) "নতুন ধার-দেনা যোগ" else "Add Debt / Loan"
                },
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = TextPrimary)
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Type Selector Tabs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = { type = "LENT" },
                        shape = RoundedCornerShape(10.dp),
                        color = if (type == "LENT") EmeraldPrimary.copy(alpha = 0.2f) else DarkSurfaceVariant,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (type == "LENT") EmeraldPrimary else Color.Transparent
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                Icons.Default.CallReceived,
                                contentDescription = null,
                                tint = if (type == "LENT") EmeraldGlow else TextMuted,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isBangla) "আমি পাবো (পাওনা)" else "I will get (Lent)",
                                fontSize = 11.sp,
                                fontWeight = if (type == "LENT") FontWeight.Bold else FontWeight.Normal,
                                color = if (type == "LENT") EmeraldGlow else TextSecondary
                            )
                        }
                    }

                    Surface(
                        onClick = { type = "BORROWED" },
                        shape = RoundedCornerShape(10.dp),
                        color = if (type == "BORROWED") StatusRed.copy(alpha = 0.2f) else DarkSurfaceVariant,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (type == "BORROWED") StatusRed else Color.Transparent
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                Icons.Default.CallMade,
                                contentDescription = null,
                                tint = if (type == "BORROWED") StatusRed else TextMuted,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isBangla) "আমি দেবো (দেনা)" else "I owe (Borrowed)",
                                fontSize = 11.sp,
                                fontWeight = if (type == "BORROWED") FontWeight.Bold else FontWeight.Normal,
                                color = if (type == "BORROWED") StatusRed else TextSecondary
                            )
                        }
                    }
                }

                // Person / Shop Name
                OutlinedTextField(
                    value = personName,
                    onValueChange = {
                        personName = it
                        if (it.isNotBlank()) isError = false
                    },
                    label = { Text(if (isBangla) "ব্যক্তির নাম / দোকান *" else "Person / Shop Name *") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = EmeraldPrimary) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("debt_name_input"),
                    shape = RoundedCornerShape(10.dp),
                    isError = isError && personName.isBlank(),
                    singleLine = true
                )

                // Phone Number
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(if (isBangla) "মোবাইল নম্বর (ঐচ্ছিক)" else "Phone Number (Optional)") },
                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = TealAccent) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("debt_phone_input"),
                    shape = RoundedCornerShape(10.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true
                )

                // Amount
                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it
                        if (it.isNotBlank()) isError = false
                    },
                    label = { Text(if (isBangla) "টাকার পরিমাণ (৳) *" else "Amount (৳) *") },
                    leadingIcon = { Icon(Icons.Default.AttachMoney, contentDescription = null, tint = EmeraldPrimary) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("debt_amount_input"),
                    shape = RoundedCornerShape(10.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = isError && (amountText.toDoubleOrNull() ?: 0.0) <= 0.0,
                    singleLine = true
                )

                // Start Date & Due Date Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = startDate,
                        onValueChange = { startDate = it },
                        label = { Text(if (isBangla) "শুরুর তারিখ" else "Start Date") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("debt_start_date_input"),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = dueDate,
                        onValueChange = { dueDate = it },
                        label = { Text(if (isBangla) "ফেরতের তারিখ" else "Due Date") },
                        placeholder = { Text("YYYY-MM-DD", fontSize = 11.sp, color = TextMuted) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("debt_due_date_input"),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true
                    )
                }

                // Note
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(if (isBangla) "বিবরণ / কারণ (ঐচ্ছিক)" else "Note (Optional)") },
                    leadingIcon = { Icon(Icons.Default.Notes, contentDescription = null, tint = TextSecondary) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("debt_note_input"),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountText.toDoubleOrNull() ?: 0.0
                    val paid = paidAmountText.toDoubleOrNull() ?: 0.0
                    if (personName.isBlank() || amount <= 0.0) {
                        isError = true
                        return@Button
                    }
                    val isSettled = paid >= amount
                    val newDebt = DebtEntity(
                        id = existingDebt?.id ?: 0L,
                        personName = personName.trim(),
                        phone = phone.trim(),
                        type = type,
                        amount = amount,
                        paidAmount = paid,
                        startDate = startDate.trim(),
                        dueDate = dueDate.trim(),
                        note = note.trim(),
                        isSettled = isSettled
                    )
                    onSave(newDebt)
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("save_debt_button")
            ) {
                Text(if (isBangla) "সংরক্ষণ করুন" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isBangla) "বাতিল" else "Cancel", color = TextSecondary)
            }
        },
        containerColor = DarkSurface
    )
}

@Composable
fun AddPaymentDialog(
    debt: DebtEntity,
    isBangla: Boolean,
    onDismiss: () -> Unit,
    onSavePayment: (Double) -> Unit
) {
    var paymentText by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isBangla) "পরিশোধ / জমা যোগ করুন" else "Add Repayment",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = TextPrimary)
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = DarkSurfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "${debt.personName} (${if (debt.type == "LENT") if (isBangla) "পাওনা" else "Receivable" else if (isBangla) "দেনা" else "Payable"})",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = TextPrimary)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${if (isBangla) "মোট: " else "Total: "}৳${String.format(Locale.US, "%.0f", debt.amount)}",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, fontSize = 11.sp)
                            )
                            Text(
                                text = "${if (isBangla) "পরিশোধিত: " else "Paid: "}৳${String.format(Locale.US, "%.0f", debt.paidAmount)}",
                                style = MaterialTheme.typography.bodySmall.copy(color = EmeraldPrimary, fontSize = 11.sp)
                            )
                            Text(
                                text = "${if (isBangla) "বাকি: " else "Due: "}৳${String.format(Locale.US, "%.0f", debt.remainingAmount)}",
                                style = MaterialTheme.typography.bodySmall.copy(color = StatusRed, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            )
                        }
                    }
                }

                // Quick Preset Suggestions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val fullDue = debt.remainingAmount
                    val halfDue = (debt.remainingAmount / 2).coerceAtLeast(1.0)

                    Surface(
                        onClick = { paymentText = String.format(Locale.US, "%.0f", fullDue) },
                        shape = RoundedCornerShape(8.dp),
                        color = EmeraldPrimary.copy(alpha = 0.15f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.3f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (isBangla) "সম্পূর্ণ বাকি (৳${String.format(Locale.US, "%.0f", fullDue)})" else "Full (৳${String.format(Locale.US, "%.0f", fullDue)})",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldGlow,
                            modifier = Modifier.padding(vertical = 6.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }

                    if (halfDue > 0 && halfDue < fullDue) {
                        Surface(
                            onClick = { paymentText = String.format(Locale.US, "%.0f", halfDue) },
                            shape = RoundedCornerShape(8.dp),
                            color = StatusBlue.copy(alpha = 0.15f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, StatusBlue.copy(alpha = 0.3f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = if (isBangla) "অর্ধেক (৳${String.format(Locale.US, "%.0f", halfDue)})" else "50% (৳${String.format(Locale.US, "%.0f", halfDue)})",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = StatusBlue,
                                modifier = Modifier.padding(vertical = 6.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = paymentText,
                    onValueChange = {
                        paymentText = it
                        if (it.isNotBlank()) isError = false
                    },
                    label = { Text(if (isBangla) "জমা / পরিশোধের পরিমাণ (৳) *" else "Repayment Amount (৳) *") },
                    leadingIcon = { Icon(Icons.Default.Payments, contentDescription = null, tint = EmeraldPrimary) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("payment_amount_input"),
                    shape = RoundedCornerShape(10.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = isError && (paymentText.toDoubleOrNull() ?: 0.0) <= 0.0,
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = paymentText.toDoubleOrNull() ?: 0.0
                    if (amount <= 0.0) {
                        isError = true
                        return@Button
                    }
                    onSavePayment(amount)
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("confirm_payment_button")
            ) {
                Text(if (isBangla) "জমা দিন" else "Confirm Payment")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isBangla) "বাতিল" else "Cancel", color = TextSecondary)
            }
        },
        containerColor = DarkSurface
    )
}
