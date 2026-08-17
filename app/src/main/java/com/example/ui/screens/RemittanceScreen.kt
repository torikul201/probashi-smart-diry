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
import com.example.data.model.RemittanceEntity
import com.example.ui.components.ConfirmationDialog
import com.example.ui.components.EmptyState
import com.example.ui.components.FilterChips
import com.example.ui.components.RemittanceCard
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

val REMITTANCE_METHODS = listOf("bKash", "Nagad", "Dutch-Bangla", "Western Union", "Bank", "Other")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemittanceScreen(
    viewModel: AppViewModel,
    showAddDialogInitially: Boolean = false
) {
    val remittances by viewModel.remittances.collectAsStateWithLifecycle()

    var showDialog by remember { mutableStateOf(showAddDialogInitially) }
    var editingRemittance by remember { mutableStateOf<RemittanceEntity?>(null) }

    var deleteTargetId by remember { mutableStateOf<Long?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val totalSar = remittances.sumOf { it.sarAmount }
    val totalBdt = remittances.sumOf { it.bdtAmount }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingRemittance = null
                    showDialog = true
                },
                containerColor = EmeraldPrimary,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.testTag("fab_add_remittance")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "হিসাব যোগ",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color.White
                    )
                }
            }
        },
        containerColor = DarkBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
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
                                text = "রেমিট্যান্স ট্র্যাকার",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "মোট পাঠানো: ${String.format(Locale.US, "%.0f", totalSar)} SAR (৳${String.format(Locale.US, "%.0f", totalBdt)})",
                                style = MaterialTheme.typography.bodySmall.copy(color = StatusBlue, fontWeight = FontWeight.Bold)
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            val context = LocalContext.current
                            IconButton(
                                onClick = {
                                    if (remittances.isNotEmpty()) {
                                        ReportExportService.exportRemittancesToCsv(context, remittances)
                                    }
                                },
                                colors = IconButtonDefaults.iconButtonColors(
                                    containerColor = DarkCardBorder.copy(alpha = 0.5f),
                                    contentColor = StatusBlue
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Export Remittance CSV",
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            Button(
                                onClick = {
                                    editingRemittance = null
                                    showDialog = true
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("add_remittance_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "হিসাব যোগ",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            if (remittances.isEmpty()) {
                EmptyState(
                    message = "এখনও কোনো টাকা পাঠানোর হিসাব নেই",
                    onAddClick = {
                        editingRemittance = null
                        showDialog = true
                    }
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    contentPadding = PaddingValues(bottom = 88.dp)
                ) {
                    items(remittances) { rem ->
                        RemittanceCard(
                            remittance = rem,
                            onEdit = {
                                editingRemittance = rem
                                showDialog = true
                            },
                            onDelete = {
                                deleteTargetId = rem.id
                                showDeleteDialog = true
                            }
                        )
                    }
                }
            }
        }
    }

    if (showDialog) {
        RemittanceFormDialog(
            remToEdit = editingRemittance,
            onDismiss = { showDialog = false },
            onSave = { rem ->
                if (editingRemittance != null) {
                    viewModel.updateRemittance(rem)
                } else {
                    viewModel.addRemittance(rem)
                }
                showDialog = false
            }
        )
    }

    ConfirmationDialog(
        showDialog = showDeleteDialog,
        onConfirm = {
            deleteTargetId?.let { id -> viewModel.deleteRemittance(id) }
            showDeleteDialog = false
        },
        onDismiss = { showDeleteDialog = false }
    )
}

@Composable
fun RemittanceFormDialog(
    remToEdit: RemittanceEntity?,
    onDismiss: () -> Unit,
    onSave: (RemittanceEntity) -> Unit
) {
    val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    var sarText by remember { mutableStateOf(remToEdit?.sarAmount?.toString() ?: "") }
    var rateText by remember { mutableStateOf(remToEdit?.exchangeRate?.toString() ?: "32.5") }
    var receiver by remember { mutableStateOf(remToEdit?.receiver ?: "") }
    var method by remember { mutableStateOf(remToEdit?.method ?: "bKash") }
    var reference by remember { mutableStateOf(remToEdit?.reference ?: "") }
    var date by remember { mutableStateOf(remToEdit?.date ?: today) }

    var errorMessage by remember { mutableStateOf("") }

    val sarVal = sarText.toDoubleOrNull() ?: 0.0
    val rateVal = rateText.toDoubleOrNull() ?: 0.0
    val calculatedBdt = sarVal * rateVal

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (remToEdit != null) "রেমিট্যান্স হিসাব এডিট করুন" else "নতুন রেমিট্যান্স হিসাব যোগ করুন",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = TextPrimary)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (errorMessage.isNotEmpty()) {
                    Text(errorMessage, color = StatusRed, fontSize = 12.sp)
                }

                OutlinedTextField(
                    value = sarText,
                    onValueChange = { sarText = it },
                    label = { Text("বৈদেশিক পরিমাণ (SAR/AED)") },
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
                    value = rateText,
                    onValueChange = { rateText = it },
                    label = { Text("এক্সচেঞ্জ রেট (Exchange Rate)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = DarkCardBorder
                    )
                )

                Text(
                    text = "মোট বিডিটি: ৳${String.format(Locale.US, "%.0f", calculatedBdt)}",
                    style = MaterialTheme.typography.titleMedium.copy(color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                )

                OutlinedTextField(
                    value = receiver,
                    onValueChange = { receiver = it },
                    label = { Text("প্রাপকের নাম (Receiver Name)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = DarkCardBorder
                    )
                )

                Text("পদ্ধতি:", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                FilterChips(
                    categories = REMITTANCE_METHODS,
                    selectedCategory = method,
                    onCategorySelected = { method = it }
                )

                OutlinedTextField(
                    value = reference,
                    onValueChange = { reference = it },
                    label = { Text("রেফারেন্স / ট্রানজেকশন আইডি") },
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
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (sarVal <= 0) {
                        errorMessage = "অনুগ্রহ করে টাকার পরিমাণ লিখুন"
                        return@Button
                    }
                    if (receiver.isBlank()) {
                        errorMessage = "অনুগ্রহ করে প্রাপকের নাম লিখুন"
                        return@Button
                    }

                    val entity = RemittanceEntity(
                        id = remToEdit?.id ?: 0,
                        sarAmount = sarVal,
                        exchangeRate = rateVal,
                        date = date,
                        receiver = receiver,
                        method = method,
                        reference = reference,
                        status = "Completed"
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
