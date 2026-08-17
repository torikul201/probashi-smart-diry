package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.DocumentEntity
import com.example.service.DocumentExpiryTracker
import com.example.ui.components.ConfirmationDialog
import com.example.ui.components.DocumentCard
import com.example.ui.components.EmptyState
import com.example.ui.components.FilterChips
import com.example.ui.components.calculateDaysRemaining
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

val DOCUMENT_TYPES = listOf("Iqama", "Passport", "Visa", "Work Contract", "Medical", "Driving License", "Insurance", "Other")

@Composable
fun DocumentVaultScreen(
    viewModel: AppViewModel,
    showAddDialogInitially: Boolean = false
) {
    val documents by viewModel.documents.collectAsStateWithLifecycle()
    val expiringDocuments by viewModel.expiringDocuments.collectAsStateWithLifecycle()

    var showDialog by remember { mutableStateOf(showAddDialogInitially) }
    var editingDocument by remember { mutableStateOf<DocumentEntity?>(null) }

    var deleteTargetId by remember { mutableStateOf<Long?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    var selectedFilter by remember { mutableStateOf("সব") }

    val expiredCount = remember(documents) {
        documents.count { calculateDaysRemaining(it.expiryDate) < 0 }
    }
    val expiringSoonCount = remember(documents) {
        documents.count { calculateDaysRemaining(it.expiryDate) in 0..30 }
    }
    val safeCount = remember(documents) {
        documents.count { calculateDaysRemaining(it.expiryDate) > 30 }
    }

    val filteredDocuments = remember(documents, selectedFilter) {
        when (selectedFilter) {
            "জরুরি সতর্কতা (<= ৩০ দিন)" -> documents.filter { calculateDaysRemaining(it.expiryDate) <= 30 }
            "নিরাপদ (> ৩০ দিন)" -> documents.filter { calculateDaysRemaining(it.expiryDate) > 30 }
            else -> documents
        }
    }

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
                    Column {
                        Text(
                            text = "ডকুমেন্ট ভল্ট (Document Vault)",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        )
                        Text(
                            text = "৩০ দিনের মধ্যে মেয়াদ শেষ হলে স্বয়ংক্রিয় নোটিফিকেশন",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 11.sp)
                        )
                    }

                    Button(
                        onClick = {
                            editingDocument = null
                            showDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("add_doc_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "ডকুমেন্ট যোগ করুন",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Expiry Stats Summary Cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ExpiryStatBox(
                        modifier = Modifier.weight(1f),
                        count = expiredCount,
                        label = "মেয়াদ শেষ",
                        color = StatusRed
                    )
                    ExpiryStatBox(
                        modifier = Modifier.weight(1f),
                        count = expiringSoonCount,
                        label = "৩০ দিনে শেষ",
                        color = StatusOrange
                    )
                    ExpiryStatBox(
                        modifier = Modifier.weight(1f),
                        count = safeCount,
                        label = "নিরাপদ",
                        color = StatusGreen
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Check Expiry Notification Action Button
                OutlinedButton(
                    onClick = {
                        viewModel.triggerDocumentExpiryCheck(forceShow = true)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("trigger_expiry_check_button"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = if (expiringDocuments.isNotEmpty()) StatusOrange else EmeraldPrimary
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (expiringDocuments.isNotEmpty()) StatusOrange.copy(alpha = 0.5f) else EmeraldPrimary.copy(alpha = 0.5f)
                    )
                ) {
                    Icon(
                        Icons.Default.NotificationsActive,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (expiringDocuments.isNotEmpty()) {
                            "মেয়াদ সতর্কতা নোটিফিকেশন পাঠান (${expiringDocuments.size} টি)"
                        } else {
                            "মেয়াদ ট্র্যাকার স্ট্যাটাস চেক ও নোটিফিকেশন"
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Filter Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val filterList = listOf(
                "সব (${documents.size})" to "সব",
                "⚠️ সতর্কতা ($expiredCount+$expiringSoonCount)" to "জরুরি সতর্কতা (<= ৩০ দিন)",
                "🛡️ নিরাপদ ($safeCount)" to "নিরাপদ (> ৩০ দিন)"
            )

            filterList.forEach { (title, key) ->
                val isSelected = selectedFilter == key
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (isSelected) EmeraldPrimary else DarkSurface,
                    modifier = Modifier
                        .clickable { selectedFilter = key }
                        .border(
                            1.dp,
                            if (isSelected) EmeraldPrimary else DarkCardBorder,
                            RoundedCornerShape(20.dp)
                        )
                ) {
                    Text(
                        text = title,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) Color.White else TextSecondary,
                            fontSize = 11.sp
                        )
                    )
                }
            }
        }

        if (filteredDocuments.isEmpty()) {
            EmptyState(
                message = if (selectedFilter != "সব") "এই ক্যাটাগরিতে কোনো ডকুমেন্ট পাওয়া যায়নি" else "এখনও কোনো ডকুমেন্ট যোগ করা হয়নি",
                onAddClick = {
                    editingDocument = null
                    showDialog = true
                }
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(filteredDocuments, key = { "doc_${it.id}" }) { doc ->
                    DocumentCard(
                        document = doc,
                        onEdit = {
                            editingDocument = doc
                            showDialog = true
                        },
                        onDelete = {
                            deleteTargetId = doc.id
                            showDeleteDialog = true
                        }
                    )
                }
            }
        }
    }

    if (showDialog) {
        DocumentFormDialog(
            docToEdit = editingDocument,
            onDismiss = { showDialog = false },
            onSave = { doc ->
                if (editingDocument != null) {
                    viewModel.updateDocument(doc)
                } else {
                    viewModel.addDocument(doc)
                }
                showDialog = false
            }
        )
    }

    ConfirmationDialog(
        showDialog = showDeleteDialog,
        onConfirm = {
            deleteTargetId?.let { id -> viewModel.deleteDocument(id) }
            showDeleteDialog = false
        },
        onDismiss = { showDeleteDialog = false }
    )
}

@Composable
fun ExpiryStatBox(
    modifier: Modifier = Modifier,
    count: Int,
    label: String,
    color: Color
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.12f),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "$count",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = color,
                    fontSize = 18.sp
                )
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = TextSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
fun DocumentFormDialog(
    docToEdit: DocumentEntity?,
    onDismiss: () -> Unit,
    onSave: (DocumentEntity) -> Unit
) {
    val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    var docName by remember { mutableStateOf(docToEdit?.documentName ?: "Iqama") }
    var docNumber by remember { mutableStateOf(docToEdit?.documentNumber ?: "") }
    var issueDate by remember { mutableStateOf(docToEdit?.issueDate ?: today) }
    var expiryDate by remember { mutableStateOf(docToEdit?.expiryDate ?: "") }
    var note by remember { mutableStateOf(docToEdit?.note ?: "") }

    var errorMessage by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (docToEdit != null) "ডকুমেন্ট এডিট করুন" else "নতুন ডকুমেন্ট যোগ করুন",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = TextPrimary)
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (errorMessage.isNotEmpty()) {
                    Text(errorMessage, color = StatusRed, fontSize = 12.sp)
                }

                Text("ডকুমেন্টের ধরণ:", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(DOCUMENT_TYPES) { type ->
                        val isSelected = docName == type
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) EmeraldPrimary else DarkSurface,
                            modifier = Modifier
                                .clickable { docName = type }
                                .border(
                                    1.dp,
                                    if (isSelected) EmeraldPrimary else DarkCardBorder,
                                    RoundedCornerShape(16.dp)
                                )
                        ) {
                            Text(
                                text = type,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) Color.White else TextSecondary,
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = docNumber,
                    onValueChange = { docNumber = it },
                    label = { Text("ডকুমেন্ট নম্বর") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = DarkCardBorder
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("doc_number_input")
                )

                OutlinedTextField(
                    value = issueDate,
                    onValueChange = { issueDate = it },
                    label = { Text("ইস্যু তারিখ (YYYY-MM-DD)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = DarkCardBorder
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("doc_issue_date_input")
                )

                OutlinedTextField(
                    value = expiryDate,
                    onValueChange = { expiryDate = it },
                    label = { Text("মেয়াদ শেষের তারিখ (YYYY-MM-DD)") },
                    placeholder = { Text("যেমন: 2026-12-31") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = DarkCardBorder
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("doc_expiry_date_input")
                )

                // Quick Expiry Preset Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val presets = listOf(
                        "১ মাস" to 1,
                        "৩ মাস" to 3,
                        "৬ মাস" to 6,
                        "১ বছর" to 12
                    )
                    presets.forEach { (label, months) ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DarkBackground,
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    val cal = Calendar.getInstance()
                                    cal.add(Calendar.MONTH, months)
                                    expiryDate = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
                                }
                                .border(1.dp, DarkCardBorder, RoundedCornerShape(12.dp))
                        ) {
                            Text(
                                text = "+$label",
                                modifier = Modifier.padding(vertical = 4.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = EmeraldPrimary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("নোট (ঐচ্ছিক)") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = DarkCardBorder
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("doc_note_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (docNumber.isBlank()) {
                        errorMessage = "অনুগ্রহ করে ডকুমেন্ট নম্বর লিখুন"
                        return@Button
                    }
                    if (expiryDate.isBlank()) {
                        errorMessage = "অনুগ্রহ করে মেয়াদ শেষের তারিখ লিখুন"
                        return@Button
                    }

                    val entity = DocumentEntity(
                        id = docToEdit?.id ?: 0,
                        documentName = docName,
                        documentNumber = docNumber,
                        issueDate = issueDate,
                        expiryDate = expiryDate,
                        note = note
                    )
                    onSave(entity)
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                modifier = Modifier.testTag("save_doc_button")
            ) {
                Text("সংরক্ষণ করুন", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.testTag("cancel_doc_button")) {
                Text("বাতিল", color = TextSecondary)
            }
        },
        containerColor = DarkSurface
    )
}
