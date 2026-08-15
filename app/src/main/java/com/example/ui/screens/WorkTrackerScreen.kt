package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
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
import com.example.data.model.WorkLogEntity
import com.example.ui.components.ConfirmationDialog
import com.example.ui.components.EmptyState
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WorkTrackerScreen(
    viewModel: AppViewModel,
    showAddDialogInitially: Boolean = false
) {
    val workLogs by viewModel.workLogs.collectAsStateWithLifecycle()

    var showDialog by remember { mutableStateOf(showAddDialogInitially) }
    var editingWorkLog by remember { mutableStateOf<WorkLogEntity?>(null) }

    var deleteTargetId by remember { mutableStateOf<Long?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val totalOvertimeHours = workLogs.sumOf { it.overtimeHours }
    val totalEstIncome = workLogs.sumOf { it.estimatedOvertimeIncome }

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
                            text = "কাজের হিসাব ও ওভারটাইম (Work Tracker)",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        )
                        Text(
                            text = "মোট ওভারটাইম: ${String.format(Locale.US, "%.1f", totalOvertimeHours)} ঘণ্টা (৳${String.format(Locale.US, "%.0f", totalEstIncome)})",
                            style = MaterialTheme.typography.bodySmall.copy(color = TealAccent, fontWeight = FontWeight.Bold)
                        )
                    }

                    Button(
                        onClick = {
                            editingWorkLog = null
                            showDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("add_work_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("কাজের হিসাব")
                    }
                }
            }
        }

        if (workLogs.isEmpty()) {
            EmptyState(
                message = "এখনও কোনো কাজের হিসাব যোগ করা হয়নি",
                onAddClick = {
                    editingWorkLog = null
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
                items(workLogs) { log ->
                    WorkLogCard(
                        log = log,
                        onEdit = {
                            editingWorkLog = log
                            showDialog = true
                        },
                        onDelete = {
                            deleteTargetId = log.id
                            showDeleteDialog = true
                        }
                    )
                }
            }
        }
    }

    if (showDialog) {
        WorkLogFormDialog(
            logToEdit = editingWorkLog,
            onDismiss = { showDialog = false },
            onSave = { log ->
                if (editingWorkLog != null) {
                    viewModel.updateWorkLog(log)
                } else {
                    viewModel.addWorkLog(log)
                }
                showDialog = false
            }
        )
    }

    ConfirmationDialog(
        showDialog = showDeleteDialog,
        onConfirm = {
            deleteTargetId?.let { id -> viewModel.deleteWorkLog(id) }
            showDeleteDialog = false
        },
        onDismiss = { showDeleteDialog = false }
    )
}

@Composable
fun WorkLogCard(
    log: WorkLogEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, TealAccent.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "তারিখ: ${log.date}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextPrimary)
                    )
                    Text(
                        text = "সময়: ${log.startTime} - ${log.endTime} (${log.breakMinutes} মিম ব্রেক)",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 11.sp)
                    )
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

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "সাধারণ ঘণ্টা: ${log.regularHours}h", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, fontSize = 12.sp))
                Text(text = "ওভারটাইম: ${log.overtimeHours}h", style = MaterialTheme.typography.bodySmall.copy(color = StatusOrange, fontWeight = FontWeight.Bold, fontSize = 12.sp))
                Text(text = "আনুমানিক আয়: ৳${String.format(Locale.US, "%.0f", log.estimatedOvertimeIncome)}", style = MaterialTheme.typography.bodySmall.copy(color = EmeraldPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp))
            }

            if (log.note.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = "নোট: ${log.note}", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 11.sp))
            }
        }
    }
}

@Composable
fun WorkLogFormDialog(
    logToEdit: WorkLogEntity?,
    onDismiss: () -> Unit,
    onSave: (WorkLogEntity) -> Unit
) {
    val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    var date by remember { mutableStateOf(logToEdit?.date ?: today) }
    var startTime by remember { mutableStateOf(logToEdit?.startTime ?: "08:00") }
    var endTime by remember { mutableStateOf(logToEdit?.endTime ?: "18:00") }
    var breakMinutesText by remember { mutableStateOf(logToEdit?.breakMinutes?.toString() ?: "60") }
    var regularHoursText by remember { mutableStateOf(logToEdit?.regularHours?.toString() ?: "8.0") }
    var overtimeHoursText by remember { mutableStateOf(logToEdit?.overtimeHours?.toString() ?: "2.0") }
    var overtimeRateText by remember { mutableStateOf(logToEdit?.overtimeRate?.toString() ?: "25.0") }
    var note by remember { mutableStateOf(logToEdit?.note ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (logToEdit != null) "কাজের হিসাব এডিট করুন" else "নতুন কাজের হিসাব যোগ করুন",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = TextPrimary)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("তারিখ (YYYY-MM-DD)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedBorderColor = EmeraldPrimary, unfocusedBorderColor = DarkCardBorder)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = startTime,
                        onValueChange = { startTime = it },
                        label = { Text("শুরু সময়") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedBorderColor = EmeraldPrimary, unfocusedBorderColor = DarkCardBorder)
                    )
                    OutlinedTextField(
                        value = endTime,
                        onValueChange = { endTime = it },
                        label = { Text("শেষ সময়") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedBorderColor = EmeraldPrimary, unfocusedBorderColor = DarkCardBorder)
                    )
                }

                OutlinedTextField(
                    value = breakMinutesText,
                    onValueChange = { breakMinutesText = it },
                    label = { Text("ব্রেক সময় (মিনিট)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedBorderColor = EmeraldPrimary, unfocusedBorderColor = DarkCardBorder)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = regularHoursText,
                        onValueChange = { regularHoursText = it },
                        label = { Text("সাধারণ ঘণ্টা") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedBorderColor = EmeraldPrimary, unfocusedBorderColor = DarkCardBorder)
                    )
                    OutlinedTextField(
                        value = overtimeHoursText,
                        onValueChange = { overtimeHoursText = it },
                        label = { Text("ওভারটাইম ঘণ্টা") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedBorderColor = EmeraldPrimary, unfocusedBorderColor = DarkCardBorder)
                    )
                }

                OutlinedTextField(
                    value = overtimeRateText,
                    onValueChange = { overtimeRateText = it },
                    label = { Text("ওভারটাইম রেট (প্রতি ঘণ্টা)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedBorderColor = EmeraldPrimary, unfocusedBorderColor = DarkCardBorder)
                )

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("নোট") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedBorderColor = EmeraldPrimary, unfocusedBorderColor = DarkCardBorder)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val entity = WorkLogEntity(
                        id = logToEdit?.id ?: 0,
                        date = date,
                        startTime = startTime,
                        endTime = endTime,
                        breakMinutes = breakMinutesText.toIntOrNull() ?: 0,
                        regularHours = regularHoursText.toDoubleOrNull() ?: 8.0,
                        overtimeHours = overtimeHoursText.toDoubleOrNull() ?: 0.0,
                        overtimeRate = overtimeRateText.toDoubleOrNull() ?: 0.0,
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
