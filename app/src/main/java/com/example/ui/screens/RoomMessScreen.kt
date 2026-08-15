package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MessBazaarEntity
import com.example.data.model.MessMemberEntity
import com.example.ui.localization.Strings
import com.example.ui.viewmodel.AppViewModel
import com.example.ui.viewmodel.MemberBalance
import com.example.ui.viewmodel.SettlementTransfer
import java.text.SimpleDateFormat
import java.util.*

val avatarColors = listOf(
    Color(0xFF0D9488), // Teal
    Color(0xFFD97706), // Amber
    Color(0xFFE11D48), // Rose
    Color(0xFF7C3AED), // Purple
    Color(0xFF2563EB), // Blue
    Color(0xFF059669), // Emerald
    Color(0xFFEA580C)  // Orange
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomMessScreen(
    viewModel: AppViewModel,
    modifier: Modifier = Modifier,
    onNavigateToProfile: () -> Unit = {}
) {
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

    var selectedTab by remember { mutableIntStateOf(0) } // 0: সদস্যের তালিকা, 1: হিসাব নিকাশ, 2: সদস্য পরিচালনা
    var showAddBazaarDialog by remember { mutableStateOf(false) }
    var showAddMemberDialog by remember { mutableStateOf(false) }
    var showRentDialog by remember { mutableStateOf(false) }
    var selectedMemberForBazaar by remember { mutableStateOf<MessMemberEntity?>(null) }
    var memberToEdit by remember { mutableStateOf<MessMemberEntity?>(null) }

    val currency = messSettings?.currency ?: "৳"
    val monthYearText = messSettings?.monthYear ?: "আগস্ট ২০২৬"

    Scaffold(
        modifier = modifier.testTag("room_mess_screen"),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddBazaarDialog = true },
                containerColor = Color(0xFF00B786),
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier
                    .size(56.dp)
                    .testTag("fab_add_bazaar")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Bazaar", modifier = Modifier.size(28.dp))
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFF0F172A)) // Deep slate dark background
        ) {
            // Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = Strings.get("app_name", language),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00D29E)
                    )
                    Text(
                        text = Strings.get("room_mess", language),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF94A3B8)
                    )
                }

                // Profile Avatar Button
                IconButton(
                    onClick = onNavigateToProfile,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1E293B))
                        .border(1.5.dp, Color(0xFF00D29E), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Profile",
                        tint = Color(0xFF00D29E)
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Top Green Hero Card
                item {
                    MessSummaryHeroCard(
                        monthYear = monthYearText,
                        grandTotal = grandTotal,
                        totalBazaar = totalBazaar,
                        totalRent = totalRent,
                        perPersonTotal = perPersonTotal,
                        transactionCount = bazaarList.size,
                        currency = currency,
                        onChangeRentClick = { showRentDialog = true }
                    )
                }

                // 3-Tab Segment Selector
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
                            Strings.get("member_list", language),
                            Strings.get("settlement", language),
                            Strings.get("manage_members", language)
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
                                    fontSize = 13.sp,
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
                        // TAB 1: সদস্যের তালিকা (Member List)
                        item {
                            // Balance Report Header Banner
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E2433))
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = Strings.get("balance_report", language),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "মাথাপিছু বাজার: $currency${perPersonBazaar.toInt()} + ভাড়া $currency${perPersonRent.toInt()} = মোট $currency${perPersonTotal.toInt()}",
                                        fontSize = 13.sp,
                                        color = Color(0xFF94A3B8)
                                    )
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
                            items(memberBalances, key = { it.member.id }) { item ->
                                MemberBalanceCard(
                                    balance = item,
                                    currency = currency,
                                    onAddBazaarClick = {
                                        selectedMemberForBazaar = item.member
                                        showAddBazaarDialog = true
                                    }
                                )
                            }
                        }
                    }

                    1 -> {
                        // TAB 2: হিসাব নিকাশ (Settlement / কে কাকে কতো দেবে)
                        item {
                            Text(
                                text = Strings.get("who_owes_whom", language),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }

                        if (settlements.isEmpty()) {
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E2433))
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
                                            modifier = Modifier.size(48.dp)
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
                                            text = "কারো কোনো পাওনা বা দেনা বাকি নেই।",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color(0xFF94A3B8)
                                        )
                                    }
                                }
                            }
                        } else {
                            items(settlements) { settlement ->
                                SettlementCard(settlement = settlement, currency = currency)
                            }
                        }
                    }

                    2 -> {
                        // TAB 3: সদস্য পরিচালনা (Manage Members)
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "রুম সদস্যবৃন্দ (${members.size} জন)",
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

                        items(members, key = { it.id }) { member ->
                            ManageMemberCard(
                                member = member,
                                onEdit = { memberToEdit = member },
                                onDelete = { viewModel.deleteMessMember(member.id) }
                            )
                        }

                        // Recent Bazaar Transactions Log in Manage tab
                        if (bazaarList.isNotEmpty()) {
                            item {
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "সাম্প্রতিক বাজার তালিকা (${bazaarList.size}টি)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }

                            items(bazaarList, key = { it.id }) { bazaar ->
                                BazaarItemCard(
                                    bazaar = bazaar,
                                    currency = currency,
                                    onDelete = { viewModel.deleteMessBazaar(bazaar.id) }
                                )
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(60.dp))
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
    transactionCount: Int,
    currency: String,
    onChangeRentClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF00B786)) // Emerald green from screenshot
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // Month Header
            Text(
                text = "$monthYear — সব মিলিয়ে",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = 0.9f)
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Grand Total
            Text(
                text = "$currency${grandTotal.toInt()}",
                fontSize = 36.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 4 Column Metric Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetricItem(icon = "🛒", label = "বাজার", value = "$currency${totalBazaar.toInt()}")
                MetricItem(icon = "🏠", label = "ভাড়া", value = "$currency${totalRent.toInt()}")
                MetricItem(icon = "👤", label = "মাথাপিছু মোট", value = "$currency${perPersonTotal.toInt()}")
                MetricItem(icon = "📋", label = "লেনদেন", value = "${transactionCount}টি")
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Change Rent Button
            Button(
                onClick = onChangeRentClick,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.25f)),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(vertical = 10.dp)
            ) {
                Text(
                    text = "🏠 ভাড়া পরিবর্তন করুন ($currency${totalRent.toInt()})",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun MetricItem(icon: String, label: String, value: String) {
    Column(horizontalAlignment = Alignment.Start) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = icon, fontSize = 12.sp)
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = label, fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f))
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

@Composable
fun MemberBalanceCard(
    balance: MemberBalance,
    currency: String,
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
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E2433))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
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
                        text = "${balance.bazaarCount}টি বাজার • মোট $currency${balance.totalBazaarPaid.toInt()} + ভাড়া $currency${balance.perPersonRentShare.toInt()}",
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
    }
}

@Composable
fun SettlementCard(settlement: SettlementTransfer, currency: String) {
    val fromColor = avatarColors.getOrElse(settlement.fromMember.colorIndex % avatarColors.size) { avatarColors[0] }
    val toColor = avatarColors.getOrElse(settlement.toMember.colorIndex % avatarColors.size) { avatarColors[1] }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E2433)),
        border = CardDefaults.outlinedCardBorder().copy(brush = Brush.horizontalGradient(listOf(Color(0xFF2A3548), Color(0xFF1E293B))))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Row: Avatar -> Text -> Avatar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                // Debtor Avatar
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(fromColor.copy(alpha = 0.25f))
                        .border(1.5.dp, fromColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = settlement.fromMember.name.firstOrNull()?.toString() ?: "",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = fromColor
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = "${settlement.fromMember.name} দেবে ${settlement.toMember.name}-কে",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.width(12.dp))

                // Creditor Avatar
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(toColor.copy(alpha = 0.25f))
                        .border(1.5.dp, toColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = settlement.toMember.name.firstOrNull()?.toString() ?: "",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = toColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Highlighted Amount Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF131B2E))
                    .border(1.dp, Color(0xFFD97706).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$currency${settlement.amount.toInt()}",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFF59E0B) // Golden Amber
                )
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
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E2433))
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
                            text = member.phone,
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
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF182030))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = bazaar.memberName,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = bazaar.date,
                        fontSize = 12.sp,
                        color = Color(0xFF64748B)
                    )
                }
                if (bazaar.note.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = bazaar.note,
                        fontSize = 12.sp,
                        color = Color(0xFF94A3B8)
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "$currency${bazaar.amount.toInt()}",
                    fontSize = 15.sp,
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
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E2433))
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

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "🛒 নতুন বাজার যোগ করুন", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(text = "কে বাজার করেছেন?", fontSize = 13.sp, fontWeight = FontWeight.Medium)

                // Member Choice Chips (All members scrollable)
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
                            label = { Text(member.name, fontSize = 12.sp) }
                        )
                    }
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("টাকার পরিমাণ ($currency)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("বাজারের বিবরণ (চাল, মাছ, তরকারি...)") },
                    modifier = Modifier.fillMaxWidth()
                )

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
        title = { Text(text = "👤 নতুন সদস্য যোগ করুন", fontWeight = FontWeight.Bold) },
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

                Text(text = "অ্যাভাটার রঙ নির্বাচন করুন:", fontSize = 12.sp)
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
        title = { Text(text = "সদস্য এডিট করুন", fontWeight = FontWeight.Bold) },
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
