package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.SavingsGoalEntity
import com.example.ui.components.ConfirmationDialog
import com.example.ui.components.EmptyState
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SavingsScreen(
    viewModel: AppViewModel,
    showAddDialogInitially: Boolean = false
) {
    val savingsGoals by viewModel.savingsGoals.collectAsStateWithLifecycle()

    var showDialog by remember { mutableStateOf(showAddDialogInitially) }
    var editingGoal by remember { mutableStateOf<SavingsGoalEntity?>(null) }

    var addMoneyGoalId by remember { mutableStateOf<Long?>(null) }
    var showAddMoneyDialog by remember { mutableStateOf(false) }

    var deleteTargetId by remember { mutableStateOf<Long?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val totalSavedSum = savingsGoals.sumOf { it.currentAmount }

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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "সঞ্চয় ও লক্ষ্য (Savings Goals)",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        )
                        Text(
                            text = "মোট জমানো সঞ্চয়: ৳${String.format(Locale.US, "%.0f", totalSavedSum)}",
                            style = MaterialTheme.typography.bodySmall.copy(color = EmeraldGlow, fontWeight = FontWeight.Bold)
                        )
                    }

                    Button(
                        onClick = {
                            editingGoal = null
                            showDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("add_savings_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("লক্ষ্য তৈরি")
                    }
                }
            }
        }

        if (savingsGoals.isEmpty()) {
            EmptyState(
                message = "এখনও কোনো সঞ্চয় লক্ষ্য তৈরি করা হয়নি",
                onAddClick = {
                    editingGoal = null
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
                items(savingsGoals) { goal ->
                    SavingsGoalCard(
                        goal = goal,
                        onAddMoney = {
                            addMoneyGoalId = goal.id
                            showAddMoneyDialog = true
                        },
                        onEdit = {
                            editingGoal = goal
                            showDialog = true
                        },
                        onDelete = {
                            deleteTargetId = goal.id
                            showDeleteDialog = true
                        }
                    )
                }
            }
        }
    }

    if (showDialog) {
        SavingsFormDialog(
            goalToEdit = editingGoal,
            onDismiss = { showDialog = false },
            onSave = { goal ->
                if (editingGoal != null) {
                    viewModel.updateSavingsGoal(goal)
                } else {
                    viewModel.addSavingsGoal(goal)
                }
                showDialog = false
            }
        )
    }

    if (showAddMoneyDialog && addMoneyGoalId != null) {
        AddMoneyDialog(
            onDismiss = { showAddMoneyDialog = false },
            onAdd = { amount ->
                addMoneyGoalId?.let { id -> viewModel.addMoneyToSavings(id, amount) }
                showAddMoneyDialog = false
            }
        )
    }

    ConfirmationDialog(
        showDialog = showDeleteDialog,
        onConfirm = {
            deleteTargetId?.let { id -> viewModel.deleteSavingsGoal(id) }
            showDeleteDialog = false
        },
        onDismiss = { showDeleteDialog = false }
    )
}

@Composable
fun SavingsGoalCard(
    goal: SavingsGoalEntity,
    onAddMoney: () -> Unit,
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(EmeraldPrimary.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Savings, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(text = goal.goalName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextPrimary))
                        Text(text = "লক্ষ্যের তারিখ: ${goal.targetDate}", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 11.sp))
                    }
                }

                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = TextSecondary, modifier = Modifier.size(16.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = StatusRed.copy(alpha = 0.8f), modifier = Modifier.size(16.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "বর্তমান জমা: ৳${String.format(Locale.US, "%.0f", goal.currentAmount)}", style = MaterialTheme.typography.bodySmall.copy(color = EmeraldGlow, fontWeight = FontWeight.Bold))
                Text(text = "লক্ষ্য: ৳${String.format(Locale.US, "%.0f", goal.targetAmount)}", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
            }

            Spacer(modifier = Modifier.height(6.dp))

            LinearProgressIndicator(
                progress = { goal.progressPercent / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape),
                color = EmeraldPrimary,
                trackColor = DarkSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "অগ্রগতি: ${String.format(Locale.US, "%.1f", goal.progressPercent)}% (বাকি ৳${String.format(Locale.US, "%.0f", goal.remainingAmount)})",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 11.sp)
                )

                Button(
                    onClick = onAddMoney,
                    colors = ButtonDefaults.buttonColors(containerColor = DarkSurfaceVariant),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("+ টাকা যোগ", color = EmeraldGlow, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun AddMoneyDialog(
    onDismiss: () -> Unit,
    onAdd: (Double) -> Unit
) {
    var amountText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("সঞ্চয়ে টাকা জমা করুন", style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary)) },
        text = {
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text("টাকার পরিমাণ") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedBorderColor = EmeraldPrimary, unfocusedBorderColor = DarkCardBorder)
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountText.toDoubleOrNull() ?: 0.0
                    if (amt > 0) onAdd(amt)
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
            ) {
                Text("জমা দিন", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল", color = TextSecondary) }
        },
        containerColor = DarkSurface
    )
}

@Composable
fun SavingsFormDialog(
    goalToEdit: SavingsGoalEntity?,
    onDismiss: () -> Unit,
    onSave: (SavingsGoalEntity) -> Unit
) {
    var goalName by remember { mutableStateOf(goalToEdit?.goalName ?: "") }
    var targetText by remember { mutableStateOf(goalToEdit?.targetAmount?.toString() ?: "") }
    var currentText by remember { mutableStateOf(goalToEdit?.currentAmount?.toString() ?: "0.0") }
    var targetDate by remember { mutableStateOf(goalToEdit?.targetDate ?: "2027-12-31") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (goalToEdit != null) "সঞ্চয় লক্ষ্য এডিট করুন" else "নতুন সঞ্চয় লক্ষ্য তৈরি করুন",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = TextPrimary)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = goalName,
                    onValueChange = { goalName = it },
                    label = { Text("লক্ষ্যের নাম (Goal Name)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedBorderColor = EmeraldPrimary, unfocusedBorderColor = DarkCardBorder)
                )

                OutlinedTextField(
                    value = targetText,
                    onValueChange = { targetText = it },
                    label = { Text("টার্গেট পরিমাণ (Target Amount)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedBorderColor = EmeraldPrimary, unfocusedBorderColor = DarkCardBorder)
                )

                OutlinedTextField(
                    value = currentText,
                    onValueChange = { currentText = it },
                    label = { Text("বর্তমান জমানো পরিমাণ (Current Amount)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedBorderColor = EmeraldPrimary, unfocusedBorderColor = DarkCardBorder)
                )

                OutlinedTextField(
                    value = targetDate,
                    onValueChange = { targetDate = it },
                    label = { Text("টার্গেট তারিখ (YYYY-MM-DD)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedBorderColor = EmeraldPrimary, unfocusedBorderColor = DarkCardBorder)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val entity = SavingsGoalEntity(
                        id = goalToEdit?.id ?: 0,
                        goalName = goalName,
                        targetAmount = targetText.toDoubleOrNull() ?: 0.0,
                        currentAmount = currentText.toDoubleOrNull() ?: 0.0,
                        targetDate = targetDate
                    )
                    onSave(entity)
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
            ) {
                Text("সংরক্ষণ করুন", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল", color = TextSecondary) }
        },
        containerColor = DarkSurface
    )
}
