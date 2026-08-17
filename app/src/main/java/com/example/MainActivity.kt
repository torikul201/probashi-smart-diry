package com.example
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.InsertDriveFile
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.service.DocumentExpiryTracker
import com.example.ui.components.AppHeader
import com.example.ui.localization.AppLanguage
import com.example.ui.localization.Strings
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppViewModel

enum class Screen(val titleKey: String, val icon: ImageVector) {
    DASHBOARD("dashboard", Icons.Default.Dashboard),
    EXPENSES("expenses", Icons.Default.ReceiptLong),
    ROOM_MESS("room", Icons.Default.Apartment),
    SALARY("salary", Icons.Default.AccountBalanceWallet),
    REMITTANCE("remittance", Icons.Default.Send),
    DOCUMENTS("documents", Icons.AutoMirrored.Filled.InsertDriveFile),
    WORK_TRACKER("work", Icons.Default.AccessTime),
    SAVINGS("savings", Icons.Default.Savings),
    REPORTS("reports", Icons.Default.BarChart),
    NOTES("notes", Icons.AutoMirrored.Filled.Notes),
    TODO("todo", Icons.Default.Checklist),
    DEBT_LOAN("debt_loan", Icons.Default.Handshake),
    PROFILE("profile", Icons.Default.Person),
    SETTINGS("settings", Icons.Default.Settings),
    BACKUP_RESTORE("backup_restore", Icons.Default.CloudSync)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val initialDestination = intent?.getStringExtra(DocumentExpiryTracker.EXTRA_SCREEN_DESTINATION)

        setContent {
            ProbashiTheme {
                ProbashiSmartDiaryApp(initialDestination = initialDestination)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }
}

@Composable
fun ProbashiSmartDiaryApp(
    viewModel: AppViewModel = viewModel(),
    initialDestination: String? = null
) {
    val context = LocalContext.current
    val isAppUnlocked by viewModel.isAppUnlocked.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val currentLanguage by viewModel.currentLanguage.collectAsStateWithLifecycle()

    val startScreen = if (initialDestination == DocumentExpiryTracker.DESTINATION_DOCUMENTS) {
        Screen.DOCUMENTS
    } else {
        Screen.DASHBOARD
    }

    var currentScreen by remember { mutableStateOf(startScreen) }

    // Request Notification Permission on Android 13+
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            viewModel.triggerDocumentExpiryCheck(forceShow = false)
        }
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val hasPermission = ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!hasPermission) {
                notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    // Dialog trigger states from dashboard quick actions
    var openAddExpense by remember { mutableStateOf(false) }
    var openAddSalary by remember { mutableStateOf(false) }
    var openAddRemittance by remember { mutableStateOf(false) }
    var openAddDocument by remember { mutableStateOf(false) }
    var openAddWork by remember { mutableStateOf(false) }
    var openAddNote by remember { mutableStateOf(false) }
    var openAddSavings by remember { mutableStateOf(false) }

    LaunchedEffect(toastMessage) {
        toastMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.clearToastMessage()
        }
    }

    if (!isAppUnlocked) {
        AppLockScreen(
            viewModel = viewModel,
            onUnlocked = {}
        )
    } else {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBackground),
            containerColor = DarkBackground,
            topBar = {
                if (currentScreen == Screen.DASHBOARD || currentScreen == Screen.ROOM_MESS || currentScreen == Screen.BACKUP_RESTORE) {
                    // Custom internal header handled inside Dashboard, RoomMess & BackupRestore
                } else {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding(),
                        color = DarkBackground
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { currentScreen = Screen.DASHBOARD },
                                modifier = Modifier.testTag("back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = TextPrimary
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = Strings.get(currentScreen.titleKey, currentLanguage),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    fontSize = 19.sp
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { currentScreen = Screen.SETTINGS },
                                modifier = Modifier.testTag("top_settings_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = "Settings",
                                    tint = TextSecondary
                                )
                            }
                        }
                    }
                }
            },
            bottomBar = {
                NavigationBar(
                    containerColor = DarkSurface,
                    contentColor = TextPrimary,
                    tonalElevation = 8.dp,
                    modifier = Modifier.navigationBarsPadding()
                ) {
                    val bottomNavItems = listOf(
                        Screen.DASHBOARD,
                        Screen.EXPENSES,
                        Screen.ROOM_MESS,
                        Screen.SALARY,
                        Screen.SETTINGS
                    )

                    bottomNavItems.forEach { screen ->
                        val isSelected = currentScreen == screen
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { currentScreen = screen },
                            icon = {
                                Icon(
                                    imageVector = screen.icon,
                                    contentDescription = Strings.get(screen.titleKey, currentLanguage)
                                )
                            },
                            label = {
                                Text(
                                    text = Strings.get(screen.titleKey, currentLanguage),
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.White,
                                selectedTextColor = EmeraldPrimary,
                                unselectedIconColor = TextMuted,
                                unselectedTextColor = TextMuted,
                                indicatorColor = EmeraldPrimary
                            ),
                            modifier = Modifier.testTag("nav_${screen.name.lowercase()}")
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(DarkBackground)
            ) {
                when (currentScreen) {
                    Screen.DASHBOARD -> DashboardScreen(
                        viewModel = viewModel,
                        onNavigateToExpenses = { currentScreen = Screen.EXPENSES },
                        onNavigateToRoomMess = { currentScreen = Screen.ROOM_MESS },
                        onNavigateToSalary = { currentScreen = Screen.SALARY },
                        onNavigateToRemittance = { currentScreen = Screen.REMITTANCE },
                        onNavigateToDocuments = { currentScreen = Screen.DOCUMENTS },
                        onNavigateToWork = { currentScreen = Screen.WORK_TRACKER },
                        onNavigateToSavings = { currentScreen = Screen.SAVINGS },
                        onNavigateToNotes = { currentScreen = Screen.NOTES },
                        onNavigateToTodo = { currentScreen = Screen.TODO },
                        onNavigateToDebt = { currentScreen = Screen.DEBT_LOAN },
                        onNavigateToReports = { currentScreen = Screen.REPORTS },
                        onNavigateToProfile = { currentScreen = Screen.PROFILE },
                        onNavigateToSettings = { currentScreen = Screen.SETTINGS },
                        onOpenAddExpenseDialog = {
                            currentScreen = Screen.EXPENSES
                        },
                        onOpenAddSalaryDialog = {
                            openAddSalary = true
                            currentScreen = Screen.SALARY
                        },
                        onOpenAddRemittanceDialog = {
                            openAddRemittance = true
                            currentScreen = Screen.REMITTANCE
                        },
                        onOpenAddDocumentDialog = {
                            openAddDocument = true
                            currentScreen = Screen.DOCUMENTS
                        },
                        onOpenAddWorkDialog = {
                            openAddWork = true
                            currentScreen = Screen.WORK_TRACKER
                        },
                        onOpenAddNoteDialog = {
                            openAddNote = true
                            currentScreen = Screen.NOTES
                        },
                        onOpenAddSavingsDialog = {
                            openAddSavings = true
                            currentScreen = Screen.SAVINGS
                        }
                    )

                    Screen.EXPENSES -> ExpenseScreen(
                        viewModel = viewModel
                    )

                    Screen.ROOM_MESS -> RoomMessScreen(
                        viewModel = viewModel,
                        onNavigateToProfile = { currentScreen = Screen.PROFILE }
                    )

                    Screen.SALARY -> {
                        SalaryScreen(
                            viewModel = viewModel,
                            showAddDialogInitially = openAddSalary
                        )
                        openAddSalary = false
                    }

                    Screen.REMITTANCE -> {
                        RemittanceScreen(
                            viewModel = viewModel,
                            showAddDialogInitially = openAddRemittance
                        )
                        openAddRemittance = false
                    }

                    Screen.DOCUMENTS -> {
                        DocumentVaultScreen(
                            viewModel = viewModel,
                            showAddDialogInitially = openAddDocument
                        )
                        openAddDocument = false
                    }

                    Screen.WORK_TRACKER -> {
                        WorkTrackerScreen(
                            viewModel = viewModel,
                            showAddDialogInitially = openAddWork
                        )
                        openAddWork = false
                    }

                    Screen.SAVINGS -> {
                        SavingsScreen(
                            viewModel = viewModel,
                            showAddDialogInitially = openAddSavings
                        )
                        openAddSavings = false
                    }

                    Screen.REPORTS -> ReportsScreen(
                        viewModel = viewModel
                    )

                    Screen.NOTES -> {
                        NotesScreen(
                            viewModel = viewModel,
                            showAddDialogInitially = openAddNote
                        )
                        openAddNote = false
                    }

                    Screen.TODO -> TodoScreen(
                        viewModel = viewModel
                    )

                    Screen.DEBT_LOAN -> DebtLoanScreen(
                        viewModel = viewModel
                    )

                    Screen.PROFILE -> ProfileScreen(
                        viewModel = viewModel,
                        onBack = { currentScreen = Screen.SETTINGS },
                        onNavigateToDocuments = { currentScreen = Screen.DOCUMENTS }
                    )

                    Screen.SETTINGS -> SettingsScreen(
                        viewModel = viewModel,
                        onNavigateToProfile = { currentScreen = Screen.PROFILE },
                        onNavigateToBackupRestore = { currentScreen = Screen.BACKUP_RESTORE }
                    )

                    Screen.BACKUP_RESTORE -> BackupRestoreScreen(
                        viewModel = viewModel,
                        onBack = { currentScreen = Screen.SETTINGS }
                    )
                }
            }
        }
    }
}
