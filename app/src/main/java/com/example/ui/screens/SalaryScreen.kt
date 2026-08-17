package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.example.data.model.SalaryEntity
import com.example.ui.components.ConfirmationDialog
import com.example.ui.components.EmptyState
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SalaryScreen(
    viewModel: AppViewModel,
    showAddDialogInitially: Boolean = false
) {
    val salaries by viewModel.salaries.collectAsStateWithLifecycle()
    var showDialog by remember { mutableStateOf(showAddDialogInitially) }
    var editingSalary by remember { mutableStateOf<SalaryEntity?>(null) }

    var deleteTargetId by remember { mutableStateOf<Long?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val totalIncomeSum = salaries.sumOf { it.totalIncome }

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
                            text = "বেতন ও আয়",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "মোট আয়: ৳${String.format(Locale.US, "%.0f", totalIncomeSum)}",
                            style = MaterialTheme.typography.bodySmall.copy(color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        val context = LocalContext.current
                        IconButton(
                            onClick = {
                                if (salaries.isNotEmpty()) {
                                    ReportExportService.exportSalariesToCsv(context, salaries)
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
                                editingSalary = null
                                showDialog = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("add_salary_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "বেতন যোগ",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        if (salaries.isEmpty()) {
            EmptyState(
                message = "এখনও কোনো বেতনের তথ্য যোগ করা হয়নি",
                onAddClick = {
                    editingSalary = null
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
                items(salaries) { salary ->
                    SalaryCard(
                        salary = salary,
                        onEdit = {
                            editingSalary = salary
                            showDialog = true
                        },
                        onDelete = {
                            deleteTargetId = salary.id
                            showDeleteDialog = true
                        }
                    )
                }
            }
        }
    }

    if (showDialog) {
        SalaryFormDialog(
            salaryToEdit = editingSalary,
            onDismiss = { showDialog = false },
            onSave = { salary ->
                if (editingSalary != null) {
                    viewModel.updateSalary(salary)
                } else {
                    viewModel.addSalary(salary)
                }
                showDialog = false
            }
        )
    }

    ConfirmationDialog(
        showDialog = showDeleteDialog,
        onConfirm = {
            deleteTargetId?.let { id -> viewModel.deleteSalary(id) }
            showDeleteDialog = false
        },
        onDismiss = { showDeleteDialog = false }
    )
}

@Composable
fun SalaryCard(
    salary: SalaryEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, EmeraldPrimary.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "মোট আয়: ৳${String.format(Locale.US, "%.0f", salary.totalIncome)}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = EmeraldPrimary,
                            fontSize = 17.sp
                        )
                    )
                    Text(
                        text = "তারিখ: ${salary.date}",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 11.sp)
                    )
                }

                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = TextSecondary, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = StatusRed.copy(alpha = 0.8f), modifier = Modifier.size(18.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SalarySubItem("মূল বেতন", salary.basicSalary)
                SalarySubItem("ওভারটাইম", salary.overtime)
                SalarySubItem("বোনাস", salary.bonus)
                SalarySubItem("অন্যান্য", salary.otherIncome)
            }

            if (salary.note.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "নোট: ${salary.note}",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, fontSize = 11.sp)
                )
            }
        }
    }
}

@Composable
fun SalarySubItem(label: String, amount: Double) {
    Column {
        Text(text = label, style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 10.sp))
        Text(text = "৳${String.format(Locale.US, "%.0f", amount)}", style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp))
    }
}

@Composable
fun SalaryFormDialog(
    salaryToEdit: SalaryEntity?,
    onDismiss: () -> Unit,
    onSave: (SalaryEntity) -> Unit
) {
    val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    var basicSalary by remember { mutableStateOf(salaryToEdit?.basicSalary?.toString() ?: "") }
    var overtime by remember { mutableStateOf(salaryToEdit?.overtime?.toString() ?: "") }
    var bonus by remember { mutableStateOf(salaryToEdit?.bonus?.toString() ?: "") }
    var otherIncome by remember { mutableStateOf(salaryToEdit?.otherIncome?.toString() ?: "") }
    var date by remember { mutableStateOf(salaryToEdit?.date ?: today) }
    var note by remember { mutableStateOf(salaryToEdit?.note ?: "") }

    var errorMessage by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (salaryToEdit != null) "বেতন আপডেট করুন" else "নতুন বেতন যোগ করুন",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = TextPrimary)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (errorMessage.isNotEmpty()) {
                    Text(errorMessage, color = StatusRed, fontSize = 12.sp)
                }

                OutlinedTextField(
                    value = basicSalary,
                    onValueChange = { basicSalary = it },
                    label = { Text("মূল বেতন (Basic Salary)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = DarkCardBorder
                    )
                )

                OutlinedTextField(
                    value = overtime,
                    onValueChange = { overtime = it },
                    label = { Text("ওভারটাইম (Overtime)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = DarkCardBorder
                    )
                )

                OutlinedTextField(
                    value = bonus,
                    onValueChange = { bonus = it },
                    label = { Text("বোনাস (Bonus)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = DarkCardBorder
                    )
                )

                OutlinedTextField(
                    value = otherIncome,
                    onValueChange = { otherIncome = it },
                    label = { Text("অন্যান্য আয় (Other)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = DarkCardBorder
                    )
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
                    label = { Text("নোট") },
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
                    val basic = basicSalary.toDoubleOrNull() ?: 0.0
                    val ot = overtime.toDoubleOrNull() ?: 0.0
                    val bn = bonus.toDoubleOrNull() ?: 0.0
                    val oth = otherIncome.toDoubleOrNull() ?: 0.0

                    if (basic <= 0 && ot <= 0 && bn <= 0 && oth <= 0) {
                        errorMessage = "অনুগ্রহ করে অন্তত একটি আয়ের পরিমাণ লিখুন"
                        return@Button
                    }

                    val entity = SalaryEntity(
                        id = salaryToEdit?.id ?: 0,
                        basicSalary = basic,
                        overtime = ot,
                        bonus = bn,
                        otherIncome = oth,
                        date = date,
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
