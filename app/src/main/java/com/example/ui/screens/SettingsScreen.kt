package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AppSettingsEntity
import com.example.data.model.UserProfileEntity
import com.example.ui.components.ConfirmationDialog
import com.example.ui.localization.AppLanguage
import com.example.ui.localization.Strings
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppViewModel
import kotlinx.coroutines.launch

data class CountryOption(
    val countryLabel: String,
    val currencyCode: String,
    val currencySymbol: String,
    val countryEn: String
)

@Composable
fun SettingsScreen(
    viewModel: AppViewModel,
    onNavigateToProfile: () -> Unit = {},
    onNavigateToBackupRestore: () -> Unit = {}
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val coroutineScope = rememberCoroutineScope()
    val appSettings by viewModel.appSettings.collectAsStateWithLifecycle()
    val currentLanguage by viewModel.currentLanguage.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    
    // Live vault stats
    val salaries by viewModel.salaries.collectAsStateWithLifecycle()
    val expenses by viewModel.expenses.collectAsStateWithLifecycle()
    val documents by viewModel.documents.collectAsStateWithLifecycle()
    val messMembers by viewModel.messMembers.collectAsStateWithLifecycle()

    val settings = appSettings ?: AppSettingsEntity()
    val profile = userProfile ?: UserProfileEntity()

    // File launchers for direct file backup / restore
    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                val json = viewModel.getExportJson()
                viewModel.writeBackupToUri(context, uri, json)
            }
        }
    }

    val openDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                val jsonText = viewModel.readBackupFromUri(context, uri)
                if (!jsonText.isNullOrBlank()) {
                    val success = viewModel.restoreFromJson(jsonText)
                    if (success) {
                        Toast.makeText(context, "ডাটা সফলভাবে রিস্টোর হয়েছে", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    // Dialog state controllers
    var showProfileDialog by remember { mutableStateOf(false) }
    var showCountryDialog by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }
    var pinConfirmInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }

    var showBudgetDialog by remember { mutableStateOf(false) }
    var budgetInput by remember { mutableStateOf(settings.monthlyBudget.toString()) }

    var showExportDialog by remember { mutableStateOf(false) }
    var exportJsonString by remember { mutableStateOf("") }

    var showImportDialog by remember { mutableStateOf(false) }
    var importJsonInput by remember { mutableStateOf("") }

    var showResetDialog by remember { mutableStateOf(false) }
    var showClearDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showHelpDeskDialog by remember { mutableStateOf(false) }

    // Quick Country & Currency List
    val countryCurrencyList = listOf(
        CountryOption("🇸🇦 সৌদি আরব (Saudi Arabia)", "SAR", "﷼", "Saudi Arabia"),
        CountryOption("🇦🇪 সংযুক্ত আরব আমিরাত (UAE)", "AED", "د.إ", "UAE"),
        CountryOption("🇶🇦 কাতার (Qatar)", "QAR", "ر.ق", "Qatar"),
        CountryOption("🇰🇼 কুয়েত (Kuwait)", "KWD", "د.ك", "Kuwait"),
        CountryOption("🇴🇲 ওমান (Oman)", "OMR", "ر.ع", "Oman"),
        CountryOption("🇧🇭 বাহরাইন (Bahrain)", "BHD", "BD", "Bahrain"),
        CountryOption("🇲🇾 মালয়েশিয়া (Malaysia)", "MYR", "RM", "Malaysia"),
        CountryOption("🇸🇬 সিঙ্গাপুর (Singapore)", "SGD", "S$", "Singapore"),
        CountryOption("🇧🇩 বাংলাদেশ (Bangladesh)", "BDT", "৳", "Bangladesh"),
        CountryOption("🇺🇸 যুক্তরাষ্ট্র (USA)", "USD", "$", "United States"),
        CountryOption("🇬🇧 যুক্তরাজ্য (UK)", "GBP", "£", "United Kingdom"),
        CountryOption("🇪🇺 ইতালি / ইউরোপ (Europe)", "EUR", "€", "Italy / Europe")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            // Enhanced Profile Navigation Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onNavigateToProfile() }
                        .testTag("settings_profile_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = Brush.linearGradient(listOf(EmeraldPrimary.copy(alpha = 0.6f), TealAccent.copy(alpha = 0.3f)))
                    )
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(listOf(EmeraldPrimary, TealAccent))
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (profile.name.isNotBlank()) profile.name else "প্রবাসী ভাই / বন্ধু",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary,
                                        fontSize = 17.sp
                                    )
                                )
                                Text(
                                    text = if (profile.profession.isNotBlank()) "${profile.profession} • ${profile.country}" else profile.country.ifBlank { "প্রবাসী স্মার্ট ডায়েরী" },
                                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "প্রোফাইল ও বিস্তারিত দেখুন",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = EmeraldGlow,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 11.sp
                                        )
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = EmeraldGlow,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                            IconButton(
                                onClick = { showProfileDialog = true },
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(DarkSurfaceVariant)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "প্রোফাইল সম্পাদনা",
                                    tint = EmeraldPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = DarkCardBorder.copy(alpha = 0.6f))
                        Spacer(modifier = Modifier.height(12.dp))

                        // Offline Guarantee Pill
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Security,
                                    contentDescription = null,
                                    tint = EmeraldGlow,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "১০০% অফলাইন ও নিরাপদ (Local Encrypted)",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = EmeraldGlow,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                )
                            }
                            TextButton(
                                onClick = { showPrivacyDialog = true },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "বিস্তারিত",
                                    color = TealAccent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Live Vault Storage Status Section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Storage,
                                    contentDescription = null,
                                    tint = StatusBlue,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "সংরক্ষিত ডাটা পরিসংখ্যান (Vault Stats)",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                )
                            }
                            Surface(
                                color = StatusBlue.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = "ডাটাবেজ v3",
                                    color = StatusBlue,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            VaultStatBadge(
                                label = "বেতন",
                                count = salaries.size,
                                icon = Icons.Default.AccountBalance,
                                color = EmeraldPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            VaultStatBadge(
                                label = "খরচ",
                                count = expenses.size,
                                icon = Icons.Default.ReceiptLong,
                                color = StatusOrange,
                                modifier = Modifier.weight(1f)
                            )
                            VaultStatBadge(
                                label = "কাগজপত্র",
                                count = documents.size,
                                icon = Icons.Default.FolderShared,
                                color = StatusBlue,
                                modifier = Modifier.weight(1f)
                            )
                            VaultStatBadge(
                                label = "মেস সদস্য",
                                count = messMembers.size,
                                icon = Icons.Default.Groups,
                                color = TealAccent,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Profile & Account Management Section
            item {
                SettingsSectionTitle(title = "প্রোফাইল ও একাউন্ট (Profile & Account)")
            }

            item {
                SettingsItemCard(
                    icon = Icons.Default.AccountCircle,
                    iconTint = EmeraldPrimary,
                    title = "আমার প্রোফাইল ও বিস্তারিত (My Profile)",
                    subtitle = "নাম, পেশা, মোবাইল, দেশ ও ব্যক্তিগত তথ্য পরিচালনা করুন",
                    trailing = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    onClick = onNavigateToProfile
                )
            }

            // Region & Financial Preferences Section
            item {
                SettingsSectionTitle(title = "অঞ্চল, মুদ্রা ও বাজেট (Preferences)")
            }

            item {
                SettingsItemCard(
                    icon = Icons.Default.Public,
                    iconTint = EmeraldPrimary,
                    title = "কর্মস্থলের দেশ ও মুদ্রা (Country & Currency)",
                    subtitle = profile.country.ifBlank { "সৌদি আরব (SAR - ﷼)" },
                    onClick = { showCountryDialog = true }
                )
            }

            item {
                SettingsItemCard(
                    icon = Icons.Default.Language,
                    iconTint = StatusBlue,
                    title = "ভাষা নির্বাচন (App Language)",
                    subtitle = if (currentLanguage == AppLanguage.BANGLA) "বাংলা (Bangla)" else "English (English)",
                    trailing = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(
                                onClick = {
                                    val nextLang = if (currentLanguage == AppLanguage.BANGLA) "en" else "bn"
                                    viewModel.saveSettings(settings.copy(language = nextLang))
                                }
                            ) {
                                Text(
                                    text = if (currentLanguage == AppLanguage.BANGLA) "Switch to English" else "বাংলা করুন",
                                    color = EmeraldPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    },
                    onClick = {
                        val nextLang = if (currentLanguage == AppLanguage.BANGLA) "en" else "bn"
                        viewModel.saveSettings(settings.copy(language = nextLang))
                    }
                )
            }

            item {
                SettingsItemCard(
                    icon = Icons.Default.AccountBalanceWallet,
                    iconTint = StatusOrange,
                    title = Strings.get("monthly_budget", currentLanguage),
                    subtitle = if (settings.monthlyBudget > 0) "৳${settings.monthlyBudget} / মাসিক লক্ষ্যমাত্রা" else "বাজেট সেট করা হয়নি (০.০০)",
                    onClick = {
                        budgetInput = if (settings.monthlyBudget > 0) settings.monthlyBudget.toString() else ""
                        showBudgetDialog = true
                    }
                )
            }

            // Security & App Lock Section
            item {
                SettingsSectionTitle(title = "নিরাপত্তা ও লক (Security & PIN)")
            }

            item {
                SettingsItemCard(
                    icon = Icons.Default.Lock,
                    iconTint = if (settings.isAppLockEnabled) EmeraldPrimary else TextMuted,
                    title = Strings.get("app_lock", currentLanguage),
                    subtitle = if (settings.isAppLockEnabled) "লক সক্রিয় করা আছে (PIN দিয়ে সুরক্ষিত)" else "লক বন্ধ আছে",
                    trailing = {
                        Switch(
                            checked = settings.isAppLockEnabled,
                            onCheckedChange = { isEnabled ->
                                if (isEnabled) {
                                    if (settings.pinCodeHash.isEmpty()) {
                                        showPinDialog = true
                                    } else {
                                        viewModel.saveSettings(settings.copy(isAppLockEnabled = true))
                                    }
                                } else {
                                    viewModel.saveSettings(settings.copy(isAppLockEnabled = false))
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = EmeraldPrimary,
                                uncheckedTrackColor = DarkSurfaceVariant
                            )
                        )
                    },
                    onClick = {
                        showPinDialog = true
                    }
                )
            }

            if (settings.isAppLockEnabled) {
                item {
                    SettingsItemCard(
                        icon = Icons.Default.LockReset,
                        iconTint = TealAccent,
                        title = "PIN কোড পরিবর্তন করুন (Change PIN)",
                        subtitle = "নতুন ৪-সংখ্যার পাসকোড সেট করুন",
                        onClick = { showPinDialog = true }
                    )
                }
            }

            // Data & Backup Management
            item {
                SettingsSectionTitle(title = "ডাটা ব্যাকআপ ও রিস্টোর (Backup & Data)")
            }

            // Featured Backup & Restore Utility Center Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onNavigateToBackupRestore() }
                        .testTag("settings_backup_restore_hub_card"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = androidx.compose.ui.graphics.SolidColor(EmeraldPrimary.copy(alpha = 0.5f))
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(EmeraldPrimary.copy(alpha = 0.15f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudSync,
                                contentDescription = null,
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "ব্যাকআপ ও রিস্টোর হাব (Backup Utility)",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary,
                                        fontSize = 15.sp
                                    )
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    color = EmeraldPrimary.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "নতুন",
                                        color = EmeraldPrimary,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "লোকাল ফাইল হিসেবে এক্সপোর্ট, শেয়ার ও ব্যাকআপ রিস্টোর",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            item {
                SettingsItemCard(
                    icon = Icons.Default.SaveAlt,
                    iconTint = EmeraldPrimary,
                    title = "ডিভাইসে ফাইল সেভ করুন (.json Export)",
                    subtitle = "ফোনের মেমোরিতে সরাসরি ব্যাকআপ ফাইল সেভ করুন",
                    onClick = {
                        createDocumentLauncher.launch("probashi_smart_diary_backup.json")
                    }
                )
            }

            item {
                SettingsItemCard(
                    icon = Icons.Default.FileOpen,
                    iconTint = StatusBlue,
                    title = "ফাইল থেকে রিস্টোর করুন (.json Import)",
                    subtitle = "ফোন থেকে পূর্বে সেভ করা ব্যাকআপ ফাইল নির্বাচন করুন",
                    onClick = {
                        openDocumentLauncher.launch(arrayOf("application/json", "text/*", "*/*"))
                    }
                )
            }

            item {
                SettingsItemCard(
                    icon = Icons.Default.Share,
                    iconTint = TealAccent,
                    title = "ডাটা শেয়ার ও কোড কপি (Quick Share)",
                    subtitle = "হোয়াটসঅ্যাপ/ড্রাইভে ব্যাকআপ শেয়ার বা টেক্সট কোড দেখুন",
                    onClick = {
                        coroutineScope.launch {
                            exportJsonString = viewModel.getExportJson()
                            showExportDialog = true
                        }
                    }
                )
            }

            item {
                SettingsItemCard(
                    icon = Icons.Default.RestartAlt,
                    iconTint = StatusOrange,
                    title = "হিসাব ০.০০ তে রিসেট করুন (Reset to 00)",
                    subtitle = "সমস্ত হিসাব ও তালিকা ডিফল্ট ০.০০ অবস্থায় রিসেট করুন",
                    onClick = { showResetDialog = true }
                )
            }

            item {
                SettingsItemCard(
                    icon = Icons.Default.DeleteForever,
                    iconTint = StatusRed,
                    title = "সমস্ত তথ্য মুছে ফেলুন (Clear All Data)",
                    subtitle = "অ্যাপের সকল তথ্য ডাটাবেজ থেকে সম্পূর্ণ পরিষ্কার করুন",
                    onClick = { showClearDialog = true }
                )
            }

            // Probashi Welfare & Helplines Section
            item {
                SettingsSectionTitle(title = "জরুরি সেবা ও হেল্পলাইন (Probashi Helplines)")
            }

            item {
                SettingsItemCard(
                    icon = Icons.Default.ContactPhone,
                    iconTint = TealAccent,
                    title = "প্রবাসী কল্যাণ ও দূতাবাস হেল্পলাইন",
                    subtitle = "ওয়েজ আর্নার্স কল্যাণ বোর্ড (16135) ও জরুরি সেবা সমূহ",
                    onClick = { showHelpDeskDialog = true }
                )
            }

            // Developer & About Section
            item {
                SettingsSectionTitle(title = "ডেভেলপার পরিচিতি (About Developer)")
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val intent = Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("https://www.facebook.com/share/19UCs1ghMV/")
                            )
                            context.startActivity(intent)
                        },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, EmeraldPrimary.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(listOf(EmeraldPrimary, TealAccent))
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Code,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = Strings.get("developer_name", currentLanguage),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary,
                                        fontSize = 17.sp
                                    )
                                )
                                Text(
                                    text = Strings.get("developer_title", currentLanguage),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = EmeraldPrimary,
                                        fontSize = 12.sp
                                    )
                                )
                                Text(
                                    text = "প্রবাসী স্মার্ট ডায়েরী - সম্পূর্ণ অফলাইন ও নিরাপদ",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = TextSecondary,
                                        fontSize = 11.sp
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = DarkCardBorder.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Facebook: /share/19UCs1ghMV",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = StatusBlue,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = StatusBlue.copy(alpha = 0.2f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = StatusBlue,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = Strings.get("visit_facebook", currentLanguage),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = StatusBlue,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Footer
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "প্রবাসী স্মার্ট ডায়েরী • v1.1.0 (Build 2026)",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                    )
                    Text(
                        text = "Made with ❤️ for Bangladeshi Expatriates Worldwide",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 11.sp)
                    )
                }
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }

    // Edit Profile Dialog
    if (showProfileDialog) {
        var nameInput by remember { mutableStateOf(profile.name) }
        var profInput by remember { mutableStateOf(profile.profession) }
        var phoneInput by remember { mutableStateOf(profile.phone) }

        AlertDialog(
            onDismissRequest = { showProfileDialog = false },
            title = {
                Text(
                    text = "প্রোফাইল সম্পাদনা",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = TextPrimary)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("আপনার নাম") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = DarkSurface,
                            unfocusedContainerColor = DarkSurface,
                            focusedBorderColor = EmeraldPrimary,
                            unfocusedBorderColor = DarkCardBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                    OutlinedTextField(
                        value = profInput,
                        onValueChange = { profInput = it },
                        label = { Text("পেশা / কাজ (Profession)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = DarkSurface,
                            unfocusedContainerColor = DarkSurface,
                            focusedBorderColor = EmeraldPrimary,
                            unfocusedBorderColor = DarkCardBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                    OutlinedTextField(
                        value = phoneInput,
                        onValueChange = { phoneInput = it },
                        label = { Text("মোবাইল নম্বর") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = DarkSurface,
                            unfocusedContainerColor = DarkSurface,
                            focusedBorderColor = EmeraldPrimary,
                            unfocusedBorderColor = DarkCardBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.saveProfile(
                            profile.copy(
                                name = nameInput.trim(),
                                profession = profInput.trim(),
                                phone = phoneInput.trim()
                            )
                        )
                        showProfileDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Text("সংরক্ষণ করুন", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showProfileDialog = false }) {
                    Text("বাতিল", color = TextSecondary)
                }
            },
            containerColor = DarkSurface,
            shape = RoundedCornerShape(16.dp)
        )
    }

    // Country & Currency Selection Dialog
    if (showCountryDialog) {
        AlertDialog(
            onDismissRequest = { showCountryDialog = false },
            title = {
                Text(
                    text = "কর্মস্থলের দেশ ও মুদ্রা নির্বাচন",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = TextPrimary)
                )
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "আপনি কোন দেশে কর্মরত আছেন তা নির্বাচন করুন:",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 320.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(countryCurrencyList.size) { index ->
                            val item = countryCurrencyList[index]
                            val isSelected = profile.country.contains(item.countryEn, ignoreCase = true) || profile.country.contains(item.currencyCode, ignoreCase = true)
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        viewModel.saveProfile(profile.copy(country = item.countryLabel))
                                        showCountryDialog = false
                                        Toast.makeText(context, "${item.countryLabel} সেট করা হয়েছে", Toast.LENGTH_SHORT).show()
                                    },
                                color = if (isSelected) EmeraldPrimary.copy(alpha = 0.15f) else DarkSurfaceVariant,
                                border = if (isSelected) CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(EmeraldPrimary, TealAccent))) else null,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = item.countryLabel,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = if (isSelected) EmeraldGlow else TextPrimary,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                        )
                                    )
                                    Surface(
                                        color = if (isSelected) EmeraldPrimary else DarkSurface,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = item.currencySymbol,
                                            color = if (isSelected) Color.White else TextSecondary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showCountryDialog = false }) {
                    Text("বন্ধ করুন", color = TextSecondary)
                }
            },
            containerColor = DarkSurface,
            shape = RoundedCornerShape(16.dp)
        )
    }

    // Set PIN Dialog
    if (showPinDialog) {
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = {
                Text(
                    text = "অ্যাপ লক পিন সেট করুন",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = TextPrimary)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "একটি ৪-ডিজিট পিন কোড প্রদান করুন:",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                    )
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { if (it.length <= 4) pinInput = it },
                        label = { Text("নতুন ৪-সংখ্যার PIN") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = DarkSurface,
                            unfocusedContainerColor = DarkSurface,
                            focusedBorderColor = EmeraldPrimary,
                            unfocusedBorderColor = DarkCardBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    OutlinedTextField(
                        value = pinConfirmInput,
                        onValueChange = { if (it.length <= 4) pinConfirmInput = it },
                        label = { Text("PIN নিশ্চিত করুন") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = DarkSurface,
                            unfocusedContainerColor = DarkSurface,
                            focusedBorderColor = EmeraldPrimary,
                            unfocusedBorderColor = DarkCardBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    pinError?.let {
                        Text(text = it, color = StatusRed, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (pinInput.length != 4) {
                            pinError = "PIN অবশ্যই ৪ সংখ্যার হতে হবে।"
                        } else if (pinInput != pinConfirmInput) {
                            pinError = "উভয় PIN মেলেনি।"
                        } else {
                            viewModel.saveSettings(
                                settings.copy(
                                    isAppLockEnabled = true,
                                    pinCodeHash = pinInput
                                )
                            )
                            showPinDialog = false
                            pinInput = ""
                            pinConfirmInput = ""
                            pinError = null
                            Toast.makeText(context, "PIN সফলভাবে সংরক্ষিত হয়েছে", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Text("সংরক্ষণ করুন", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPinDialog = false }) {
                    Text("বাতিল", color = TextSecondary)
                }
            },
            containerColor = DarkSurface,
            shape = RoundedCornerShape(16.dp)
        )
    }

    // Monthly Budget Dialog with Quick Preset Chips
    if (showBudgetDialog) {
        val quickBudgets = listOf(500.0, 1000.0, 1500.0, 2000.0, 3000.0, 5000.0)
        AlertDialog(
            onDismissRequest = { showBudgetDialog = false },
            title = {
                Text(
                    text = "মাসিক বাজেট নির্ধারণ",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = TextPrimary)
                )
            },
            text = {
                Column {
                    Text(
                        text = "আপনার প্রতি মাসের খরচের সর্বোচ্চ সীমা নির্ধারণ করুন:",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = budgetInput,
                        onValueChange = { budgetInput = it },
                        label = { Text("বাজেট পরিমাণ (SAR / ৳)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = DarkSurface,
                            unfocusedContainerColor = DarkSurface,
                            focusedBorderColor = EmeraldPrimary,
                            unfocusedBorderColor = DarkCardBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "দ্রুত নির্বাচন (Quick Presets):",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 11.sp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        quickBudgets.take(3).forEach { amount ->
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { budgetInput = amount.toInt().toString() },
                                color = DarkSurfaceVariant,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "${amount.toInt()}",
                                    color = EmeraldPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 6.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        quickBudgets.drop(3).forEach { amount ->
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { budgetInput = amount.toInt().toString() },
                                color = DarkSurfaceVariant,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "${amount.toInt()}",
                                    color = EmeraldPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val newBudget = budgetInput.toDoubleOrNull() ?: 0.0
                        viewModel.saveSettings(settings.copy(monthlyBudget = newBudget))
                        showBudgetDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Text("সংরক্ষণ করুন", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showBudgetDialog = false }) {
                    Text("বাতিল", color = TextSecondary)
                }
            },
            containerColor = DarkSurface,
            shape = RoundedCornerShape(16.dp)
        )
    }

    // Export Backup Dialog
    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = {
                Text(
                    text = "ডাটা ব্যাকআপ (Export Backup)",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = TextPrimary)
                )
            },
            text = {
                Column {
                    Text(
                        text = "নিচের ব্যাকআপ কোডটি কপি করে নিরাপদ স্থানে রাখুন অথবা হোয়াটসঅ্যাপ/ড্রাইভে শেয়ার করুন:",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = exportJsonString,
                        onValueChange = {},
                        readOnly = true,
                        maxLines = 8,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = DarkSurfaceVariant,
                            unfocusedContainerColor = DarkSurfaceVariant,
                            focusedBorderColor = EmeraldPrimary,
                            unfocusedBorderColor = DarkCardBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(exportJsonString))
                                Toast.makeText(context, "ব্যাকআপ কোড ক্লিপবোর্ডে কপি করা হয়েছে", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("কপি করুন")
                        }

                        Button(
                            onClick = {
                                val sendIntent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(Intent.EXTRA_TEXT, exportJsonString)
                                    type = "text/plain"
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "প্রবাসী ডায়েরী ব্যাকআপ শেয়ার করুন"))
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("শেয়ার করুন")
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showExportDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = DarkSurfaceVariant)
                ) {
                    Text("সম্পন্ন", color = TextPrimary)
                }
            },
            containerColor = DarkSurface,
            shape = RoundedCornerShape(16.dp)
        )
    }

    // Import Restore Dialog
    if (showImportDialog) {
        var importError by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = {
                Text(
                    text = "ডাটা রিস্টোর করুন (Restore)",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = TextPrimary)
                )
            },
            text = {
                Column {
                    Text(
                        text = "পূর্বে ব্যাকআপ নেওয়া সম্পূর্ণ JSON কোডটি নিচে পেস্ট করুন:",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = importJsonInput,
                        onValueChange = {
                            importJsonInput = it
                            importError = null
                        },
                        placeholder = { Text("ব্যাকআপ কোড পেস্ট করুন...") },
                        maxLines = 8,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = DarkSurface,
                            unfocusedContainerColor = DarkSurface,
                            focusedBorderColor = EmeraldPrimary,
                            unfocusedBorderColor = DarkCardBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                    importError?.let {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = it, color = StatusRed, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (importJsonInput.isBlank()) {
                            importError = "অনুগ্রহ করে ব্যাকআপ কোড পেস্ট করুন"
                        } else {
                            coroutineScope.launch {
                                val success = viewModel.restoreFromJson(importJsonInput.trim())
                                if (success) {
                                    showImportDialog = false
                                    Toast.makeText(context, "ডাটা সফলভাবে রিস্টোর হয়েছে", Toast.LENGTH_SHORT).show()
                                } else {
                                    importError = "ত্রুটিপূর্ণ ব্যাকআপ ফরম্যাট! সঠিক কোড দিন।"
                                }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Text("রিস্টোর করুন", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) {
                    Text("বাতিল", color = TextSecondary)
                }
            },
            containerColor = DarkSurface,
            shape = RoundedCornerShape(16.dp)
        )
    }

    // Reset to 00 Confirmation
    ConfirmationDialog(
        showDialog = showResetDialog,
        title = "হিসাব ০.০০ রিসেট",
        message = "আপনি কি নিশ্চিত যে সমস্ত হিসাব ০.০০ ডিফল্ট অবস্থায় রিসেট করতে চান?",
        onConfirm = { viewModel.clearAllData() },
        onDismiss = { showResetDialog = false }
    )

    // Clear All Confirmation
    ConfirmationDialog(
        showDialog = showClearDialog,
        title = "সমস্ত তথ্য মুছে ফেলুন",
        message = "সতর্কতা: আপনার সকল বেতন, মেসের বাজার, খরচ ও ডকুমেন্টের তথ্য স্থায়ীভাবে মুছে যাবে। আপনি কি নিশ্চিত?",
        onConfirm = { viewModel.clearAllData() },
        onDismiss = { showClearDialog = false }
    )

    // Privacy & Encryption Dialog
    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Security, contentDescription = null, tint = EmeraldPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("১০০% অফলাইন ও নিরাপদ ডাটা", style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary, fontWeight = FontWeight.Bold))
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "• আপনার কোনো আর্থিক হিসাব বা ব্যক্তিগত তথ্য ইন্টারনেটে বা কোনো সার্ভারে আপলোড করা হয় না।",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                    )
                    Text(
                        text = "• সমস্ত ডাটা আপনার ডিভাইসের নিজস্ব সুরক্ষিত Room SQLite ডাটাবেজে এনক্রিপ্ট হয়ে আজীবন জমা থাকে।",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                    )
                    Text(
                        text = "• আপনি নিজেই যখন ইচ্ছা 'Export Backup' দিয়ে নিজের ব্যাকআপ সংরক্ষণ বা ট্রান্সফার করতে পারবেন।",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showPrivacyDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Text("বুঝেছি", color = Color.White)
                }
            },
            containerColor = DarkSurface,
            shape = RoundedCornerShape(16.dp)
        )
    }

    // Helpline Dialog
    if (showHelpDeskDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDeskDialog = false },
            title = {
                Text(
                    text = "প্রবাসী জরুরি সেবা ও হেল্পলাইন",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = TextPrimary)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HelplineContactItem(
                        title = "ওয়েজ আর্নার্স কল্যাণ বোর্ড",
                        number = "16135",
                        desc = "টোল ফ্রি কল সেন্টার (বাংলাদেশ থেকে)",
                        onCall = {
                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:16135"))
                            context.startActivity(intent)
                        }
                    )
                    HelplineContactItem(
                        title = "প্রবাসী কল্যাণ কল সেন্টার (বিদেশ থেকে)",
                        number = "+880 9610 102030",
                        desc = "২৪ ঘন্টা প্রবাসী সহায়তা হটলাইন",
                        onCall = {
                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+8809610102030"))
                            context.startActivity(intent)
                        }
                    )
                    HelplineContactItem(
                        title = "প্রবাসী কল্যাণ মন্ত্রণালয় কন্ট্রোল রুম",
                        number = "+880 2 9334888",
                        desc = "জরুরি প্রশাসনিক সহায়তা",
                        onCall = {
                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+88029334888"))
                            context.startActivity(intent)
                        }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showHelpDeskDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = DarkSurfaceVariant)
                ) {
                    Text("বন্ধ করুন", color = TextPrimary)
                }
            },
            containerColor = DarkSurface,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
fun VaultStatBadge(
    label: String,
    count: Int,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = DarkSurfaceVariant,
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    fontSize = 14.sp
                )
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = TextSecondary,
                    fontSize = 10.sp
                )
            )
        }
    }
}

@Composable
fun SettingsSectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall.copy(
            fontWeight = FontWeight.Bold,
            color = EmeraldPrimary,
            fontSize = 13.sp
        ),
        modifier = Modifier.padding(start = 4.dp, top = 4.dp)
    )
}

@Composable
fun SettingsItemCard(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    trailing: @Composable (() -> Unit)? = null,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, DarkCardBorder, RoundedCornerShape(14.dp))
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(iconTint.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary,
                            fontSize = 14.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    )
                }
            }

            trailing?.invoke()
        }
    }
}

@Composable
fun HelplineContactItem(
    title: String,
    number: String,
    desc: String,
    onCall: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onCall() },
        color = DarkSurfaceVariant,
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                )
                Text(
                    text = number,
                    style = MaterialTheme.typography.bodySmall.copy(color = EmeraldGlow, fontWeight = FontWeight.SemiBold)
                )
                Text(
                    text = desc,
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, fontSize = 10.sp)
                )
            }
            IconButton(
                onClick = onCall,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(EmeraldPrimary)
            ) {
                Icon(
                    imageVector = Icons.Default.Call,
                    contentDescription = "Call",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
