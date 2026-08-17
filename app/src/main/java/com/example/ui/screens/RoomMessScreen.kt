package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MessBazaarEntity
import com.example.data.model.MessMemberEntity
import com.example.ui.localization.Strings
import com.example.service.ReportExportService
import com.example.ui.viewmodel.AppViewModel
import com.example.ui.viewmodel.MemberBalance
import com.example.ui.viewmodel.SettlementTransfer
import java.text.SimpleDateFormat
import java.util.*

val avatarColors = listOf(
    Color(0xFF00B786), // Emerald
    Color(0xFF0D9488), // Teal
    Color(0xFFD97706), // Amber
    Color(0xFF3B82F6), // Blue
    Color(0xFF8B5CF6), // Purple
    Color(0xFFEC4899), // Pink
    Color(0xFFF97316)  // Orange
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomMessScreen(
    viewModel: AppViewModel,
    modifier: Modifier = Modifier,
    onNavigateToProfile: () -> Unit = {}
) {
    val context = LocalContext.current
    val language by viewModel.currentLanguage.collectAsState()
    val members by viewModel.messMembers.collectAsState()
    val bazaarList by viewModel.messBazaar.collectAsState()
    val messSettings by viewModel.messSettings.collectAsState()

    val totalBazaar by viewModel.totalMessBazaar.collectAsState()
    val totalRent by viewModel.totalMessRent.collectAsState()
    val grandTotal by viewModel.grandMessTotal.collectAsState()
    val memberCount by viewModel.activeMemberCount.collectAsState()
    val perPersonBazaar by viewModel.perPersonBazaar.collectAsState()
    val perPersonRent by viewModel.perPersonRent.collectAsState()
    val perPersonTotal by viewModel.perPersonTotal.collectAsState()

    val memberBalances by viewModel.memberBalances.collectAsState()
    val settlements by viewModel.settlements.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) } // 0: সদস্য হিসাব, 1: লেনদেন হিস্ট্রি, 2: নিষ্পত্তি (Settlement), 3: সদস্য পরিচালনা
    var showAddBazaarDialog by remember { mutableStateOf(false) }
    var showAddMemberDialog by remember { mutableStateOf(false) }
    var showRentDialog by remember { mutableStateOf(false) }
    var selectedMemberForBazaar by remember { mutableStateOf<MessMemberEntity?>(null) }
    var memberToEdit by remember { mutableStateOf<MessMemberEntity?>(null) }

    // Search and filter in Bazaar history
    var bazaarSearchQuery by remember { mutableStateOf("") }
    var selectedMemberFilterId by remember { mutableStateOf<Long?>(null) }

    val currency = messSettings?.currency ?: "৳"
    val monthYearText = messSettings?.monthYear ?: "চলতি মাস"

    // Function to share mess summary report via WhatsApp / SMS
    fun shareMessReport() {
        val reportBuilder = StringBuilder()
        reportBuilder.append("📋 *প্রবাসী রুম ও মেস বাজার হিসাব বিবরণী*\n")
        reportBuilder.append("📅 মাস: $monthYearText\n")
        reportBuilder.append("━━━━━━━━━━━━━━━━━━\n")
        reportBuilder.append("🏠 মোট রুম ভাড়া: $currency${totalRent.toInt()}\n")
        reportBuilder.append("🛒 মোট বাজার খরচ: $currency${totalBazaar.toInt()}\n")
        reportBuilder.append("💰 সর্বমোট ব্যয়: $currency${grandTotal.toInt()}\n")
        reportBuilder.append("👥 মোট সদস্য: $memberCount জন\n")
        reportBuilder.append("👤 মাথাপিছু মোট: $currency${perPersonTotal.toInt()} (ভাড়া: $currency${perPersonRent.toInt()} + বাজার: $currency${perPersonBazaar.toInt()})\n")
        reportBuilder.append("━━━━━━━━━━━━━━━━━━\n\n")

        reportBuilder.append("📊 *সদস্যদের হিসাবের অবস্থা:*\n")
        memberBalances.forEach { b ->
            val status = if (b.netBalance >= 0.5) "পাবে 🟢 +$currency${b.netBalance.toInt()}"
            else if (b.netBalance <= -0.5) "দেবে 🔴 -$currency${kotlin.math.abs(b.netBalance).toInt()}"
            else "সমান ⚪ $currency 0"
            reportBuilder.append("• ${b.member.name}: $status (বাজার করেছে: $currency${b.totalBazaarPaid.toInt()})\n")
        }

        if (settlements.isNotEmpty()) {
            reportBuilder.append("\n🤝 *কে কাকে টাকা দেবে (নিষ্পত্তি):*\n")
            settlements.forEach { s ->
                reportBuilder.append("👉 ${s.fromMember.name} ➡️ ${s.toMember.name}: $currency${s.amount.toInt()}\n")
            }
        }
        reportBuilder.append("\n_প্রবাসী স্মার্ট ডায়েরী অ্যাপ থেকে তৈরি_")

        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, reportBuilder.toString())
            type = "text/plain"
        }
        context.startActivity(Intent.createChooser(sendIntent, "মেস রিপোর্ট শেয়ার করুন"))
    }

    Scaffold(
        modifier = modifier.testTag("room_mess_screen"),
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddBazaarDialog = true },
                containerColor = Color(0xFF00B786),
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                icon = { Icon(Icons.Default.AddShoppingCart, contentDescription = "Add Bazaar", modifier = Modifier.size(22.dp)) },
                text = { Text("বাজার যোগ", fontWeight = FontWeight.Bold) },
                modifier = Modifier.testTag("fab_add_bazaar")
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFF0B132B))
        ) {
            // Enhanced Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "রুম ও মেস হিসাব",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            color = Color(0xFF00B786).copy(alpha = 0.2f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "$memberCount জন সদস্য",
                                color = Color(0xFF00D29E),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = "প্রবাসী রুমমেটদের নিখুঁত মিল ও বাজার ক্যালকুলেটর",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF94A3B8)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Excel CSV Export Button
                    IconButton(
                        onClick = {
                            ReportExportService.exportMessBazaarToCsv(
                                context = context,
                                members = members,
                                bazaarList = bazaarList,
                                rent = totalRent,
                                currency = currency
                            )
                        },
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1E293B))
                            .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.6f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = "Export Excel CSV",
                            tint = Color(0xFF38BDF8),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // WhatsApp / Report Share Button
                    IconButton(
                        onClick = { shareMessReport() },
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1E293B))
                            .border(1.dp, Color(0xFF00D29E).copy(alpha = 0.5f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share Report",
                            tint = Color(0xFF00D29E),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // Profile Avatar Button
                    IconButton(
                        onClick = onNavigateToProfile,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1E293B))
                            .border(1.dp, Color(0xFF00D29E), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Profile",
                            tint = Color(0xFF00D29E),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Top Master Cockpit Hero Card
                item {
                    MessSummaryHeroCard(
                        monthYear = monthYearText,
                        grandTotal = grandTotal,
                        totalBazaar = totalBazaar,
                        totalRent = totalRent,
                        perPersonTotal = perPersonTotal,
                        perPersonBazaar = perPersonBazaar,
                        perPersonRent = perPersonRent,
                        transactionCount = bazaarList.size,
                        currency = currency,
                        onChangeRentClick = { showRentDialog = true },
                        onAddBazaarClick = { showAddBazaarDialog = true },
                        onShareClick = { shareMessReport() }
                    )
                }

                // 4-Tab Segment Selector
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF1E293B))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val tabs = listOf(
                            "সদস্য হিসাব",
                            "বাজার হিস্ট্রি",
                            "নিষ্পত্তি",
                            "সদস্য খাতা"
                        )

                        tabs.forEachIndexed { index, tabTitle ->
                            val isSelected = selectedTab == index
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) Color(0xFF00B786) else Color.Transparent)
                                    .clickable { selectedTab = index }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tabTitle,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else Color(0xFF94A3B8),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                // Content Based on Selected Tab
                when (selectedTab) {
                    0 -> {
                        // TAB 1: সদস্য হিসাব (Member Balance Report)
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF162032))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "মাথাপিছু খরচের সমীকরণ",
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "ভাড়া: $currency${perPersonRent.toInt()} + বাজার: $currency${perPersonBazaar.toInt()} = মোট $currency${perPersonTotal.toInt()}",
                                            fontSize = 12.sp,
                                            color = Color(0xFF00D29E),
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    IconButton(
                                        onClick = { showAddMemberDialog = true },
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF00B786).copy(alpha = 0.2f))
                                    ) {
                                        Icon(Icons.Default.PersonAdd, contentDescription = "Add Member", tint = Color(0xFF00D29E), modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }

                        if (memberBalances.isEmpty()) {
                            item {
                                EmptyMessState(
                                    title = "কোনো সদস্য নেই",
                                    subtitle = "মেসের হিসাব শুরু করতে সদস্য যোগ করুন",
                                    onAddClick = { showAddMemberDialog = true }
                                )
                            }
                        } else {
                            items(memberBalances, key = { "balance_${it.member.id}" }) { item ->
                                MemberBalanceCard(
                                    balance = item,
                                    currency = currency,
                                    perPersonTotal = perPersonTotal,
                                    onAddBazaarClick = {
                                        selectedMemberForBazaar = item.member
                                        showAddBazaarDialog = true
                                    }
                                )
                            }
                        }
                    }

                    1 -> {
                        // TAB 2: বাজার হিস্ট্রি ও ফিল্টার (Bazaar History & Logs)
                        item {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                // Search bar
                                OutlinedTextField(
                                    value = bazaarSearchQuery,
                                    onValueChange = { bazaarSearchQuery = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    placeholder = { Text("বাজারের বিবরণ বা সদস্য খুঁজুন...", fontSize = 13.sp, color = Color(0xFF64748B)) },
                                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF64748B)) },
                                    trailingIcon = {
                                        if (bazaarSearchQuery.isNotEmpty()) {
                                            IconButton(onClick = { bazaarSearchQuery = "" }) {
                                                Icon(Icons.Default.Close, contentDescription = "Clear", tint = Color(0xFF94A3B8))
                                            }
                                        }
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = Color(0xFF1E2433),
                                        unfocusedContainerColor = Color(0xFF1E2433),
                                        focusedBorderColor = Color(0xFF00B786),
                                        unfocusedBorderColor = Color(0xFF2A3548)
                                    )
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                // Member Filter Chips
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilterChip(
                                        selected = selectedMemberFilterId == null,
                                        onClick = { selectedMemberFilterId = null },
                                        label = { Text("সকল (${bazaarList.size})", fontSize = 12.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = Color(0xFF00B786),
                                            selectedLabelColor = Color.White
                                        )
                                    )
                                    members.forEach { member ->
                                        val count = bazaarList.count { it.memberId == member.id }
                                        FilterChip(
                                            selected = selectedMemberFilterId == member.id,
                                            onClick = {
                                                selectedMemberFilterId = if (selectedMemberFilterId == member.id) null else member.id
                                            },
                                            label = { Text("${member.name} ($count)", fontSize = 12.sp) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = Color(0xFF00B786),
                                                selectedLabelColor = Color.White
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        val filteredBazaar = bazaarList.filter { bazaar ->
                            val matchSearch = bazaarSearchQuery.isBlank() ||
                                    bazaar.memberName.contains(bazaarSearchQuery, ignoreCase = true) ||
                                    bazaar.note.contains(bazaarSearchQuery, ignoreCase = true) ||
                                    bazaar.date.contains(bazaarSearchQuery, ignoreCase = true)
                            val matchMember = selectedMemberFilterId == null || bazaar.memberId == selectedMemberFilterId
                            matchSearch && matchMember
                        }

                        if (filteredBazaar.isEmpty()) {
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFF162032))
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(32.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = Color(0xFF64748B), modifier = Modifier.size(44.dp))
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(text = "কোনো বাজার এন্ট্রি পাওয়া যায়নি", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(text = "নতুন বাজার খরচ যোগ করতে নিচে বোতামে চাপুন", color = Color(0xFF94A3B8), fontSize = 12.sp)
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Button(
                                            onClick = { showAddBazaarDialog = true },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00B786)),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text("+ বাজার যোগ করুন")
                                        }
                                    }
                                }
                            }
                        } else {
                            items(filteredBazaar, key = { "bazaar_${it.id}" }) { bazaar ->
                                BazaarItemCard(
                                    bazaar = bazaar,
                                    currency = currency,
                                    onDelete = { viewModel.deleteMessBazaar(bazaar.id) }
                                )
                            }
                        }
                    }

                    2 -> {
                        // TAB 3: হিসাব নিকাশ / নিষ্পত্তি (Settlement)
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "কে কাকে কতো টাকা পরিশোধ করবে?",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                )
                                Text(
                                    text = "${settlements.size}টি লেনদেন",
                                    fontSize = 12.sp,
                                    color = Color(0xFFF59E0B),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (settlements.isEmpty()) {
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFF162032))
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(32.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(
                                            Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = Color(0xFF00B786),
                                            modifier = Modifier.size(52.dp)
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(
                                            text = "সকল হিসাব সমান ও পরিশোধিত!",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "কারো কোনো পাওনা বা দেনা বাকি নেই। সবার হিসাব মিলে গেছে!",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color(0xFF94A3B8),
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        } else {
                            items(settlements, key = { "settlement_${it.fromMember.id}_${it.toMember.id}" }) { settlement ->
                                SettlementCard(settlement = settlement, currency = currency)
                            }
                        }
                    }

                    3 -> {
                        // TAB 4: সদস্য পরিচালনা (Manage Members)
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "মেস সদস্য খাতা (${members.size} জন)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )

                                Button(
                                    onClick = { showAddMemberDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00B786)),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = "নতুন সদস্য", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        items(members, key = { "member_${it.id}" }) { member ->
                            ManageMemberCard(
                                member = member,
                                onEdit = { memberToEdit = member },
                                onDelete = { viewModel.deleteMessMember(member.id) }
                            )
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(70.dp))
                }
            }
        }
    }

    // Dialog: Add / Log Bazaar
    if (showAddBazaarDialog) {
        AddBazaarDialog(
            members = members,
            initialMember = selectedMemberForBazaar ?: members.firstOrNull(),
            currency = currency,
            onDismiss = {
                showAddBazaarDialog = false
                selectedMemberForBazaar = null
            },
            onSave = { member, amount, date, note ->
                viewModel.addMessBazaar(
                    memberId = member.id,
                    memberName = member.name,
                    amount = amount,
                    date = date,
                    note = note
                )
                showAddBazaarDialog = false
                selectedMemberForBazaar = null
            }
        )
    }

    // Dialog: Add Member
    if (showAddMemberDialog) {
        AddMemberDialog(
            onDismiss = { showAddMemberDialog = false },
            onSave = { name, phone, colorIndex ->
                viewModel.addMessMember(name, phone, colorIndex)
                showAddMemberDialog = false
            }
        )
    }

    // Dialog: Edit Member
    memberToEdit?.let { member ->
        EditMemberDialog(
            member = member,
            onDismiss = { memberToEdit = null },
            onSave = { updated ->
                viewModel.updateMessMember(updated)
                memberToEdit = null
            }
        )
    }

    // Dialog: Change Room Rent
    if (showRentDialog) {
        ChangeRentDialog(
            currentRent = totalRent,
            currency = currency,
            onDismiss = { showRentDialog = false },
            onSave = { newRent ->
                viewModel.updateMessRent(newRent)
                showRentDialog = false
            }
        )
    }
}

@Composable
fun MessSummaryHeroCard(
    monthYear: String,
    grandTotal: Double,
    totalBazaar: Double,
    totalRent: Double,
    perPersonTotal: Double,
    perPersonBazaar: Double,
    perPersonRent: Double,
    transactionCount: Int,
    currency: String,
    onChangeRentClick: () -> Unit,
    onAddBazaarClick: () -> Unit,
    onShareClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF00B786),
                            Color(0xFF059669),
                            Color(0xFF047857)
                        )
                    )
                )
                .padding(18.dp)
        ) {
            Column {
                // Header: Month & Share Action
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(
                            text = "📅 $monthYear এর সার্বিক হিসাব",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        IconButton(
                            onClick = onShareClick,
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f))
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Share", tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Grand Total
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = "সর্বমোট মেস খরচ (Grand Total)",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.85f),
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "$currency${grandTotal.toInt()}",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            letterSpacing = (-0.5).sp
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "মাথাপিছু মোট",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.85f),
                            fontWeight = FontWeight.Medium
                        )
                        Surface(
                            color = Color.White.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "$currency${perPersonTotal.toInt()}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.2f))
                Spacer(modifier = Modifier.height(12.dp))

                // 4 Column Metric Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MetricItem(icon = "🛒", label = "মোট বাজার", value = "$currency${totalBazaar.toInt()}")
                    MetricItem(icon = "🏠", label = "রুম ভাড়া", value = "$currency${totalRent.toInt()}")
                    MetricItem(icon = "🥣", label = "মাথাপিছু বাজার", value = "$currency${perPersonBazaar.toInt()}")
                    MetricItem(icon = "🧾", label = "লেনদেন", value = "${transactionCount}টি")
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Action Buttons Row: Change Rent & Add Bazaar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onChangeRentClick,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.25f)),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.Home, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "ভাড়া ($currency${totalRent.toInt()})",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }

                    Button(
                        onClick = onAddBazaarClick,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color(0xFF047857))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "বাজার যোগ",
                            color = Color(0xFF047857),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MetricItem(icon: String, label: String, value: String) {
    Column(horizontalAlignment = Alignment.Start) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = icon, fontSize = 11.sp)
            Spacer(modifier = Modifier.width(3.dp))
            Text(text = label, fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f))
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

@Composable
fun MemberBalanceCard(
    balance: MemberBalance,
    currency: String,
    perPersonTotal: Double,
    onAddBazaarClick: () -> Unit
) {
    val member = balance.member
    val color = avatarColors.getOrElse(member.colorIndex % avatarColors.size) { avatarColors[0] }
    val initialLetter = member.name.firstOrNull()?.toString() ?: "স"

    val isPositive = balance.netBalance >= 0.5
    val isNegative = balance.netBalance <= -0.5
    val netAmountInt = kotlin.math.abs(balance.netBalance).toInt()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF162032)),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.horizontalGradient(
                listOf(
                    if (isPositive) Color(0xFF00D29E).copy(alpha = 0.4f) else if (isNegative) Color(0xFFFF5252).copy(alpha = 0.4f) else Color(0xFF2A3548),
                    Color(0xFF1E293B)
                )
            )
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    // Avatar Circle
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(color.copy(alpha = 0.25f))
                            .border(1.5.dp, color, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initialLetter,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = color
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = member.name,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${balance.bazaarCount}টি বাজার • জমা $currency${balance.totalBazaarPaid.toInt()}",
                            fontSize = 12.sp,
                            color = Color(0xFF94A3B8)
                        )
                    }
                }

                // Net Balance Status Badge
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(horizontalAlignment = Alignment.End) {
                        val balanceTextColor = when {
                            isPositive -> Color(0xFF00D29E)
                            isNegative -> Color(0xFFFF5252)
                            else -> Color(0xFF94A3B8)
                        }
                        val balancePrefix = if (isPositive) "+" else if (isNegative) "-" else ""

                        Text(
                            text = "$balancePrefix$currency$netAmountInt",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = balanceTextColor
                        )

                        Spacer(modifier = Modifier.height(3.dp))

                        val (badgeText, badgeColor) = when {
                            isPositive -> "পাবে" to Color(0xFF00D29E)
                            isNegative -> "দেবে" to Color(0xFFFF5252)
                            else -> "সমান" to Color(0xFF94A3B8)
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(badgeColor.copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = badgeText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = badgeColor
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Quick Add Bazaar for this member
                    IconButton(
                        onClick = onAddBazaarClick,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF00B786).copy(alpha = 0.2f))
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Add for member",
                            tint = Color(0xFF00B786),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = Color(0xFF2A3548).copy(alpha = 0.6f))
            Spacer(modifier = Modifier.height(8.dp))

            // Breakdown Line: Due share vs Paid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "প্রদেয় ভাগ: $currency${perPersonTotal.toInt()} (ভাড়া $currency${balance.perPersonRentShare.toInt()} + বাজার $currency${balance.perPersonBazaarShare.toInt()})",
                    fontSize = 11.sp,
                    color = Color(0xFF94A3B8)
                )
            }
        }
    }
}

@Composable
fun SettlementCard(settlement: SettlementTransfer, currency: String) {
    val fromColor = avatarColors.getOrElse(settlement.fromMember.colorIndex % avatarColors.size) { avatarColors[0] }
    val toColor = avatarColors.getOrElse(settlement.toMember.colorIndex % avatarColors.size) { avatarColors[1] }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF162032)),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.horizontalGradient(
                listOf(
                    Color(0xFFF59E0B).copy(alpha = 0.3f),
                    Color(0xFF1E293B)
                )
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Debtor (Who pays)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(fromColor.copy(alpha = 0.25f))
                            .border(1.5.dp, fromColor, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = settlement.fromMember.name.firstOrNull()?.toString() ?: "",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = fromColor
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = settlement.fromMember.name,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "টাকা দেবে",
                            fontSize = 11.sp,
                            color = Color(0xFFFF5252)
                        )
                    }
                }

                // Arrow with Amount Badge
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    Text(
                        text = "$currency${settlement.amount.toInt()}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFF59E0B)
                    )
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = Color(0xFFF59E0B),
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Creditor (Who receives)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = settlement.toMember.name,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "টাকা পাবে",
                            fontSize = 11.sp,
                            color = Color(0xFF00D29E)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(toColor.copy(alpha = 0.25f))
                            .border(1.5.dp, toColor, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = settlement.toMember.name.firstOrNull()?.toString() ?: "",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = toColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ManageMemberCard(
    member: MessMemberEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val color = avatarColors.getOrElse(member.colorIndex % avatarColors.size) { avatarColors[0] }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF162032)),
        border = CardDefaults.outlinedCardBorder().copy(brush = Brush.horizontalGradient(listOf(Color(0xFF2A3548), Color(0xFF1E293B))))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(color.copy(alpha = 0.25f))
                        .border(1.dp, color, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = member.name.firstOrNull()?.toString() ?: "",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = color
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = member.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    if (member.phone.isNotEmpty()) {
                        Text(
                            text = "📞 ${member.phone}",
                            fontSize = 12.sp,
                            color = Color(0xFF94A3B8)
                        )
                    }
                }
            }

            Row {
                IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color(0xFF00D29E), modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFFF5252), modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
fun BazaarItemCard(
    bazaar: MessBazaarEntity,
    currency: String,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF162032)),
        border = CardDefaults.outlinedCardBorder().copy(brush = Brush.horizontalGradient(listOf(Color(0xFF2A3548), Color(0xFF1E293B))))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF00B786).copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = Color(0xFF00B786), modifier = Modifier.size(18.dp))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = bazaar.memberName,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "• ${bazaar.date}",
                            fontSize = 11.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                    if (bazaar.note.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = bazaar.note,
                            fontSize = 12.sp,
                            color = Color(0xFF94A3B8),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "$currency${bazaar.amount.toInt()}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF00D29E)
                )

                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = Color(0xFF64748B), modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
fun EmptyMessState(title: String, subtitle: String, onAddClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF162032))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.Group, contentDescription = null, tint = Color(0xFF64748B), modifier = Modifier.size(48.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = subtitle, fontSize = 13.sp, color = Color(0xFF94A3B8), textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onAddClick,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00B786)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("সদস্য যোগ করুন")
            }
        }
    }
}

// Dialogs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBazaarDialog(
    members: List<MessMemberEntity>,
    initialMember: MessMemberEntity?,
    currency: String,
    onDismiss: () -> Unit,
    onSave: (MessMemberEntity, Double, String, String) -> Unit
) {
    var selectedMember by remember { mutableStateOf(initialMember ?: members.firstOrNull()) }
    var amountText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    var dateText by remember {
        mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()))
    }

    // Quick presets for bazaar items
    val quickItemSuggestions = listOf("চাল ও তেল", "মাছ ও মাংস", "সবজি ও তরকারি", "মসলা ও পেঁয়াজ", "ডিম ও দুধ", "গ্যাস সিলিন্ডার")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "🛒 নতুন বাজার যোগ করুন", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(text = "কে বাজার করেছেন?", fontSize = 13.sp, fontWeight = FontWeight.Medium)

                // Member Choice Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    members.forEach { member ->
                        val isSelected = selectedMember?.id == member.id
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedMember = member },
                            label = { Text(member.name, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF00B786),
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("টাকার পরিমাণ ($currency) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("বাজারের বিবরণ") },
                    modifier = Modifier.fillMaxWidth()
                )

                // Quick item presets
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickItemSuggestions.forEach { item ->
                        Surface(
                            color = Color(0xFF1E293B),
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF00B786).copy(alpha = 0.4f)),
                            modifier = Modifier.clickable {
                                noteText = if (noteText.isBlank()) item else "$noteText, $item"
                            }
                        ) {
                            Text(
                                text = "+ $item",
                                fontSize = 11.sp,
                                color = Color(0xFF00D29E),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = dateText,
                    onValueChange = { dateText = it },
                    label = { Text("তারিখ (YYYY-MM-DD)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountText.toDoubleOrNull() ?: 0.0
                    val m = selectedMember
                    if (m != null && amount > 0) {
                        onSave(m, amount, dateText, noteText)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00B786))
            ) {
                Text("সংরক্ষণ করুন")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল")
            }
        }
    )
}

@Composable
fun AddMemberDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, Int) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var selectedColorIndex by remember { mutableIntStateOf(0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "👤 নতুন রুমমেট যোগ করুন", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("সদস্যের নাম *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("মোবাইল নম্বর (ঐচ্ছিক)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Text(text = "প্রোফাইল কালার:", fontSize = 12.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    avatarColors.forEachIndexed { index, color ->
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (selectedColorIndex == index) 2.5.dp else 0.dp,
                                    color = if (selectedColorIndex == index) Color.White else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { selectedColorIndex = index }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(name, phone, selectedColorIndex)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00B786))
            ) {
                Text("যোগ করুন")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল")
            }
        }
    )
}

@Composable
fun EditMemberDialog(
    member: MessMemberEntity,
    onDismiss: () -> Unit,
    onSave: (MessMemberEntity) -> Unit
) {
    var name by remember { mutableStateOf(member.name) }
    var phone by remember { mutableStateOf(member.phone) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "সদস্য তথ্য এডিট করুন", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("সদস্যের নাম") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("মোবাইল নম্বর") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(member.copy(name = name.trim(), phone = phone.trim()))
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00B786))
            ) {
                Text("আপডেট করুন")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল")
            }
        }
    )
}

@Composable
fun ChangeRentDialog(
    currentRent: Double,
    currency: String,
    onDismiss: () -> Unit,
    onSave: (Double) -> Unit
) {
    var rentText by remember { mutableStateOf(currentRent.toInt().toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "🏠 মোট রুম ভাড়া নির্ধারণ", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "মেসের সম্পূর্ণ রুম ভাড়া প্রবেশ করান। এটি সকল সক্রিয় সদস্যের মধ্যে সমানভাবে বণ্টন হবে।",
                    fontSize = 13.sp,
                    color = Color.Gray
                )

                OutlinedTextField(
                    value = rentText,
                    onValueChange = { rentText = it },
                    label = { Text("মোট রুম ভাড়া ($currency)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val newRent = rentText.toDoubleOrNull() ?: 0.0
                    if (newRent >= 0) {
                        onSave(newRent)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00B786))
            ) {
                Text("আপডেট করুন")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল")
            }
        }
    )
}
