package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Share
import androidx.compose.ui.platform.LocalContext
import com.example.service.ReportExportService
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.ExpenseEntity
import com.example.ui.components.ConfirmationDialog
import com.example.ui.components.EmptyState
import com.example.ui.components.ExpenseCard
import com.example.ui.components.FilterChips
import com.example.ui.components.SearchBar
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

val EXPENSE_CATEGORIES = listOf(
    "সব",
    "Food",
    "Rent",
    "Market",
    "Transport",
    "Mobile Recharge",
    "Electricity",
    "Medical",
    "Family",
    "Bills",
    "Shopping",
    "Other"
)

@Composable
fun ExpenseScreen(
    viewModel: AppViewModel,
    showAddDialogInitially: Boolean = false
) {
    val expenses by viewModel.expenses.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("সব") }
    var showDialog by remember { mutableStateOf(showAddDialogInitially) }
    var editingExpense by remember { mutableStateOf<ExpenseEntity?>(null) }

    var deleteTargetId by remember { mutableStateOf<Long?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val filteredExpenses = expenses.filter { expense ->
        val matchesSearch = expense.title.contains(searchQuery, ignoreCase = true) ||
                expense.category.contains(searchQuery, ignoreCase = true) ||
                expense.note.contains(searchQuery, ignoreCase = true)

        val matchesCategory = if (selectedCategory == "সব") true else expense.category.equals(selectedCategory, ignoreCase = true)

        matchesSearch && matchesCategory
    }

    val totalFilteredAmount = filteredExpenses.sumOf { it.amount }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // Top Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = DarkSurface
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "দৈনন্দিন খরচ",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "মোট খরচ: ৳${String.format(Locale.US, "%.0f", totalFilteredAmount)}",
                            style = MaterialTheme.typography.bodySmall.copy(color = StatusRed, fontWeight = FontWeight.Bold)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        val context = LocalContext.current
                        IconButton(
                            onClick = {
                                if (expenses.isNotEmpty()) {
                                    ReportExportService.exportExpensesToCsv(context, expenses)
                                }
                            },
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = DarkCardBorder.copy(alpha = 0.5f),
                                contentColor = EmeraldPrimary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Export Excel CSV",
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Button(
                            onClick = {
                                editingExpense = null
                                showDialog = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("add_expense_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "খরচ যোগ",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                maxLines = 1
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                SearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholder = "খরচের নাম বা বিবরণ খুঁজুন..."
                )

                FilterChips(
                    categories = EXPENSE_CATEGORIES,
                    selectedCategory = selectedCategory,
                    onCategorySelected = { selectedCategory = it }
                )
            }
        }

        if (filteredExpenses.isEmpty()) {
            EmptyState(
                message = "এখনও কোনো খরচ যোগ করা হয়নি",
                onAddClick = {
                    editingExpense = null
                    showDialog = true
                }
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(filteredExpenses) { expense ->
                    ExpenseCard(
                        expense = expense,
                        onEdit = {
                            editingExpense = expense
                            showDialog = true
                        },
                        onDelete = {
                            deleteTargetId = expense.id
                            showDeleteDialog = true
                        }
                    )
                }
            }
        }
    }

    if (showDialog) {
        ExpenseFormDialog(
            expenseToEdit = editingExpense,
            onDismiss = { showDialog = false },
            onSave = { expense ->
                if (editingExpense != null) {
                    viewModel.updateExpense(expense)
                } else {
                    viewModel.addExpense(expense)
                }
                showDialog = false
            }
        )
    }

    ConfirmationDialog(
        showDialog = showDeleteDialog,
        onConfirm = {
            deleteTargetId?.let { id -> viewModel.deleteExpense(id) }
            showDeleteDialog = false
        },
        onDismiss = { showDeleteDialog = false }
    )
}

@Composable
fun ExpenseFormDialog(
    expenseToEdit: ExpenseEntity?,
    onDismiss: () -> Unit,
    onSave: (ExpenseEntity) -> Unit
) {
    val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    var title by remember { mutableStateOf(expenseToEdit?.title ?: "") }
    var amountText by remember { mutableStateOf(expenseToEdit?.amount?.toString() ?: "") }
    var category by remember { mutableStateOf(expenseToEdit?.category ?: "Food") }
    var paymentMethod by remember { mutableStateOf(expenseToEdit?.paymentMethod ?: "Cash") }
    var date by remember { mutableStateOf(expenseToEdit?.date ?: today) }
    var note by remember { mutableStateOf(expenseToEdit?.note ?: "") }

    var errorMessage by remember { mutableStateOf("") }

    val categories = EXPENSE_CATEGORIES.filter { it != "সব" }
    val paymentMethods = listOf("Cash", "Card", "Mobile Banking")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (expenseToEdit != null) "খরচ এডিট করুন" else "নতুন খরচ যোগ করুন",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = TextPrimary)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (errorMessage.isNotEmpty()) {
                    Text(errorMessage, color = StatusRed, fontSize = 12.sp)
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("খরচের বিষয় (Title)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = DarkCardBorder
                    )
                )

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("পরিমাণ (Amount)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = DarkCardBorder
                    )
                )

                // Category Dropdown/Selector
                Text("ক্যাটাগরি:", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                FilterChips(
                    categories = categories,
                    selectedCategory = category,
                    onCategorySelected = { category = it }
                )

                // Payment Method Selector
                Text("পেমেন্ট পদ্ধতি:", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                FilterChips(
                    categories = paymentMethods,
                    selectedCategory = paymentMethod,
                    onCategorySelected = { paymentMethod = it }
                )

                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("তারিখ (YYYY-MM-DD)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = DarkCardBorder
                    )
                )

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("নোট (Note)") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = DarkCardBorder
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountText.toDoubleOrNull()
                    if (title.isBlank()) {
                        errorMessage = "অনুগ্রহ করে খরচের বিষয়টি লিখুন"
                        return@Button
                    }
                    if (amount == null || amount <= 0) {
                        errorMessage = "অনুগ্রহ করে সঠিক টাকার পরিমাণ লিখুন"
                        return@Button
                    }

                    val entity = ExpenseEntity(
                        id = expenseToEdit?.id ?: 0,
                        title = title,
                        amount = amount,
                        category = category,
                        date = date,
                        paymentMethod = paymentMethod,
                        note = note
                    )
                    onSave(entity)
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
            ) {
                Text("সংরক্ষণ করুন", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল", color = TextSecondary)
            }
        },
        containerColor = DarkSurface
    )
}
