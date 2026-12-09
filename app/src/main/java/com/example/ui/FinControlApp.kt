package com.example.ui

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.auth.AuthHelper
import com.example.auth.LocalSessionStore
import com.example.auth.StorageMode
import com.example.data.FinanceDataSource
import com.example.data.FinanceRepository
import com.example.data.FinanceTransaction
import com.example.data.UiState
import com.example.data.local.LocalFinanceDatabase
import com.example.data.local.RoomFinanceDataSource
import com.example.ui.components.MainDashboard
import com.example.ui.components.buildMonthlyExportText
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.stringsForLanguage
import com.example.ui.sheets.CategoryManagerSheet
import com.example.ui.sheets.EntryEditorSheet
import com.example.ui.sheets.ResetMonthConfirmDialog
import com.example.ui.sheets.SettingsSheet
import com.example.ui.tabs.AnnualTab
import com.example.ui.tabs.BudgetsTab
import com.example.ui.tabs.LedgerTab
import com.example.ui.tabs.MonthlyTab
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

enum class FinControlTab(
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    DASHBOARD(Icons.Rounded.Home, Icons.Outlined.Home, "tab_dashboard"),
    LEDGER(Icons.Rounded.ReceiptLong, Icons.Outlined.ReceiptLong, "tab_ledger"),
    MONTHLY(Icons.Rounded.PieChart, Icons.Outlined.PieChart, "tab_monthly"),
    ANNUAL(Icons.Rounded.BarChart, Icons.Outlined.BarChart, "tab_annual"),
    BUDGETS(Icons.Rounded.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet, "tab_budgets");

    fun label(strings: AppStrings): String = when (this) {
        DASHBOARD -> strings.tabHome
        LEDGER -> strings.tabLedger
        MONTHLY -> strings.tabMonthly
        ANNUAL -> strings.tabAnnual
        BUDGETS -> strings.tabBudgets
    }
}

@Composable
fun AppContent() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val sessionStore = remember(context) { LocalSessionStore.getInstance(context) }
    val storageMode by sessionStore.storageMode.collectAsStateWithLifecycle()
    val localSession by sessionStore.localSession.collectAsStateWithLifecycle()
    val roomDataSource = remember(context) {
        RoomFinanceDataSource(LocalFinanceDatabase.getInstance(context).financeDao())
    }

    var currentGoogleUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentGoogleUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val activeLocalSession = localSession
    val activeGoogleUser = currentGoogleUser

    when {
        storageMode == StorageMode.LOCAL_DEVICE && activeLocalSession != null -> {
            val uid = activeLocalSession.userId
            key("local_$uid") {
                FinControlShell(
                    currentUserId = uid,
                    userEmail = activeLocalSession.email,
                    storageMode = StorageMode.LOCAL_DEVICE,
                    dataSource = roomDataSource,
                    onSignOut = { sessionStore.signOutLocal() },
                    onSwitchStorageMode = { sessionStore.resetStorageChoice() }
                )
            }
        }

        storageMode != StorageMode.LOCAL_DEVICE && activeGoogleUser != null -> {
            val uid = activeGoogleUser.uid
            key("cloud_$uid") {
                val databaseId = context.getString(R.string.firestore_database_id)
                val cloudRepo = remember(databaseId) {
                    FinanceRepository(FirebaseFirestore.getInstance(databaseId))
                }
                FinControlShell(
                    currentUserId = uid,
                    userEmail = activeGoogleUser.email,
                    storageMode = StorageMode.GOOGLE_CLOUD,
                    dataSource = cloudRepo,
                    onSignOut = { AuthHelper.signOut(credentialManager, scope) },
                    onSwitchStorageMode = {
                        sessionStore.resetStorageChoice()
                        AuthHelper.signOut(credentialManager, scope)
                    }
                )
            }
        }

        else -> {
            AuthScreen(
                storageMode = storageMode,
                roomDataSource = roomDataSource,
                onSelectStorageMode = { mode -> sessionStore.setStorageMode(mode) },
                onGoogleAuthSuccess = {
                    sessionStore.setStorageMode(StorageMode.GOOGLE_CLOUD)
                    currentGoogleUser = Firebase.auth.currentUser
                },
                onLocalAuthSuccess = { session ->
                    sessionStore.setLocalSession(session)
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinControlShell(
    currentUserId: String,
    userEmail: String?,
    storageMode: StorageMode,
    dataSource: FinanceDataSource,
    onSignOut: () -> Unit,
    onSwitchStorageMode: () -> Unit
) {
    val context = LocalContext.current

    val viewModel: FinControlViewModel = viewModel(
        key = "${storageMode.name}_$currentUserId",
        factory = viewModelFactory {
            initializer {
                checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                FinControlViewModel(dataSource, currentUserId)
            }
        }
    )

    var activeTab by rememberSaveable { mutableStateOf(FinControlTab.DASHBOARD) }
    var showEntrySheet by remember { mutableStateOf(false) }
    var editingTransaction by remember { mutableStateOf<FinanceTransaction?>(null) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showCategoryManager by remember { mutableStateOf(false) }
    var showQuickResetMonthDialog by remember { mutableStateOf(false) }

    if (activeTab != FinControlTab.DASHBOARD) {
        BackHandler { activeTab = FinControlTab.DASHBOARD }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val languageCode by viewModel.languageCode.collectAsStateWithLifecycle()
    val selectedMonth by viewModel.selectedMonth.collectAsStateWithLifecycle()
    val selectedAnnualYear by viewModel.selectedAnnualYear.collectAsStateWithLifecycle()
    val currency by viewModel.currencyOption.collectAsStateWithLifecycle()
    val monthlyTarget by viewModel.monthlyTargetBudget.collectAsStateWithLifecycle()
    val allCategories by viewModel.allCategories.collectAsStateWithLifecycle()
    val activeCategories by viewModel.activeCategories.collectAsStateWithLifecycle()
    val categoriesMap by viewModel.categoriesMap.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val categoryFilter by viewModel.selectedCategoryFilter.collectAsStateWithLifecycle()
    val typeFilter by viewModel.entryTypeFilter.collectAsStateWithLifecycle()

    val dailyGroupsState by viewModel.ledgerDailyGroups.collectAsStateWithLifecycle()
    val monthlyOverviewState by viewModel.monthlyOverview.collectAsStateWithLifecycle()
    val monthTransactionsState by viewModel.currentMonthTransactions.collectAsStateWithLifecycle()
    val annualOverviewState by viewModel.annualOverview.collectAsStateWithLifecycle()
    val budgetRowsState by viewModel.budgetAllocationRows.collectAsStateWithLifecycle()

    val appLanguage = remember(languageCode) { AppLanguage.fromCode(languageCode) }
    val strings = remember(languageCode) { stringsForLanguage(languageCode) }
    val layoutDirection = if (appLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(
        LocalAppStrings provides strings,
        LocalLayoutDirection provides layoutDirection
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 700.dp

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    TopAppBar(
                        title = {
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.Visibility,
                                                contentDescription = "Eye for Income",
                                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = strings.brandTitle,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "${currency.code} · ${activeTab.label(strings)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = { showCategoryManager = true },
                                modifier = Modifier.testTag("categories_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Category,
                                    contentDescription = strings.manageCategories
                                )
                            }
                            IconButton(
                                onClick = { showSettingsSheet = true },
                                modifier = Modifier.testTag("settings_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Settings,
                                    contentDescription = strings.settingsTitle
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background
                        )
                    )
                },
                bottomBar = {
                    if (!useNavigationRail) {
                        NavigationBar(
                            windowInsets = WindowInsets.navigationBars,
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            FinControlTab.entries.forEach { tab ->
                                val selected = activeTab == tab
                                val tabLabel = tab.label(strings)
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { activeTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tabLabel
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tabLabel,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    modifier = Modifier.testTag(tab.tag)
                                )
                            }
                        }
                    }
                },
                floatingActionButton = {
                    FloatingActionButton(
                        onClick = {
                            editingTransaction = null
                            showEntrySheet = true
                        },
                        shape = RoundedCornerShape(18.dp),
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("add_entry_fab")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = strings.addEntryTitle
                        )
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavigationRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            FinControlTab.entries.forEach { tab ->
                                val selected = activeTab == tab
                                val tabLabel = tab.label(strings)
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { activeTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tabLabel
                                        )
                                    },
                                    label = { Text(tabLabel) },
                                    modifier = Modifier.testTag(tab.tag)
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        val contentModifier = Modifier.widthIn(max = 760.dp)
                        when (activeTab) {
                            FinControlTab.DASHBOARD -> {
                                MainDashboard(
                                    selectedMonth = selectedMonth,
                                    userProfile = userProfile,
                                    monthlyOverviewState = monthlyOverviewState,
                                    monthTransactionsState = monthTransactionsState,
                                    budgetRowsState = budgetRowsState,
                                    categoriesMap = categoriesMap,
                                    currency = currency,
                                    onPreviousMonth = viewModel::selectPreviousMonth,
                                    onNextMonth = viewModel::selectNextMonth,
                                    onOpenLedger = { activeTab = FinControlTab.LEDGER },
                                    onOpenMonthly = { activeTab = FinControlTab.MONTHLY },
                                    onOpenProfileSettings = { showSettingsSheet = true },
                                    onOpenCategoryManager = { showCategoryManager = true },
                                    onOpenResetMonth = { showQuickResetMonthDialog = true },
                                    onCopyPreviousMonthBudgets = viewModel::copyPreviousMonthBudgets,
                                    onApplyRecurringAndLoans = viewModel::applyRecurringAndLoanDeductions,
                                    onUpdateCategoryBudget = viewModel::updateCategoryBudget,
                                    onSaveCategory = viewModel::saveCategory,
                                    onArchiveCategory = viewModel::archiveCategory,
                                    onDeleteCategory = viewModel::deleteCategory,
                                    onEditTransaction = { tx ->
                                        editingTransaction = tx
                                        showEntrySheet = true
                                    },
                                    modifier = contentModifier
                                )
                            }

                            FinControlTab.LEDGER -> {
                                LedgerTab(
                                    selectedMonth = selectedMonth,
                                    groupsState = dailyGroupsState,
                                    categories = activeCategories,
                                    categoriesMap = categoriesMap,
                                    currency = currency,
                                    searchQuery = searchQuery,
                                    selectedCategoryFilter = categoryFilter,
                                    entryTypeFilter = typeFilter,
                                    onPreviousMonth = viewModel::selectPreviousMonth,
                                    onNextMonth = viewModel::selectNextMonth,
                                    onSearchQueryChange = viewModel::updateSearchQuery,
                                    onToggleCategoryFilter = viewModel::toggleCategoryFilter,
                                    onToggleTypeFilter = viewModel::setEntryTypeFilter,
                                    onEditTransaction = { tx ->
                                        editingTransaction = tx
                                        showEntrySheet = true
                                    },
                                    modifier = contentModifier
                                )
                            }

                            FinControlTab.MONTHLY -> {
                                MonthlyTab(
                                    selectedMonth = selectedMonth,
                                    overviewState = monthlyOverviewState,
                                    monthTransactionsState = monthTransactionsState,
                                    currency = currency,
                                    onPreviousMonth = viewModel::selectPreviousMonth,
                                    onNextMonth = viewModel::selectNextMonth,
                                    onEditTransaction = { tx ->
                                        editingTransaction = tx
                                        showEntrySheet = true
                                    },
                                    modifier = contentModifier
                                )
                            }

                            FinControlTab.ANNUAL -> {
                                AnnualTab(
                                    selectedYear = selectedAnnualYear,
                                    annualState = annualOverviewState,
                                    currency = currency,
                                    onPreviousYear = viewModel::selectPreviousYear,
                                    onNextYear = viewModel::selectNextYear,
                                    modifier = contentModifier
                                )
                            }

                            FinControlTab.BUDGETS -> {
                                BudgetsTab(
                                    selectedMonth = selectedMonth,
                                    allocationsState = budgetRowsState,
                                    monthlyTargetBudget = monthlyTarget,
                                    currency = currency,
                                    onPreviousMonth = viewModel::selectPreviousMonth,
                                    onNextMonth = viewModel::selectNextMonth,
                                    onUpdateCategoryBudget = viewModel::updateCategoryBudget,
                                    onCopyPreviousMonth = viewModel::copyPreviousMonthBudgets,
                                    onApplyRecurringAndLoans = viewModel::applyRecurringAndLoanDeductions,
                                    onSaveCategory = viewModel::saveCategory,
                                    onArchiveCategory = viewModel::archiveCategory,
                                    onDeleteCategory = viewModel::deleteCategory,
                                    onOpenCategoryManager = { showCategoryManager = true },
                                    onUpdateMonthlyTarget = { newTarget ->
                                        viewModel.updateSettings(currency.code, newTarget) {}
                                    },
                                    modifier = contentModifier
                                )
                            }
                        }
                    }
                }
            }
        }

        if (showEntrySheet) {
            EntryEditorSheet(
                editingTransaction = editingTransaction,
                categories = activeCategories,
                currency = currency,
                onDismiss = {
                    showEntrySheet = false
                    editingTransaction = null
                },
                onSave = { existingId, amount, type, categoryId, dateMillis, method, note, recurring, loan ->
                    viewModel.saveTransaction(
                        existingId = existingId,
                        amount = amount,
                        type = type,
                        categoryId = categoryId,
                        dateMillis = dateMillis,
                        paymentMethod = method,
                        note = note,
                        recurring = recurring,
                        loan = loan
                    ) {
                        showEntrySheet = false
                        editingTransaction = null
                    }
                },
                onDelete = { txId ->
                    viewModel.deleteTransaction(txId) {
                        showEntrySheet = false
                        editingTransaction = null
                    }
                }
            )
        }

        if (showCategoryManager) {
            CategoryManagerSheet(
                categories = allCategories,
                onDismiss = { showCategoryManager = false },
                onSaveCategory = viewModel::saveCategory,
                onArchiveCategory = viewModel::archiveCategory,
                onDeleteCategory = viewModel::deleteCategory
            )
        }

        if (showQuickResetMonthDialog) {
            ResetMonthConfirmDialog(
                monthLabel = selectedMonth.displayLabel(),
                onDismiss = { showQuickResetMonthDialog = false },
                onConfirm = { resetBudgets ->
                    viewModel.resetCurrentMonth(resetBudgets) {
                        showQuickResetMonthDialog = false
                    }
                }
            )
        }

        if (showSettingsSheet) {
            SettingsSheet(
                userEmail = userEmail,
                storageMode = storageMode,
                userProfile = userProfile,
                selectedMonthLabel = selectedMonth.displayLabel(),
                currentCurrency = currency,
                currentMonthlyTarget = monthlyTarget,
                onDismiss = { showSettingsSheet = false },
                onSaveProfileAndPreferences = { name, role, langCode, code, target ->
                    viewModel.updateProfileAndSettings(
                        displayName = name,
                        profileRole = role,
                        languageCode = langCode,
                        currencyCode = code,
                        monthlyTargetBudget = target
                    ) {
                        showSettingsSheet = false
                    }
                },
                onOpenCategoryManager = {
                    showSettingsSheet = false
                    showCategoryManager = true
                },
                onShareMonthlySummary = {
                    val stats = (monthlyOverviewState as? UiState.Success)?.data
                    val txs = (monthTransactionsState as? UiState.Success)?.data.orEmpty()
                    if (stats != null) {
                        val text = buildMonthlyExportText(
                            monthLabel = selectedMonth.displayLabel(),
                            currency = currency,
                            stats = stats,
                            transactions = txs,
                            categoriesMap = categoriesMap
                        )
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            putExtra(Intent.EXTRA_SUBJECT, "Eye for Income Summary — ${selectedMonth.displayLabel()}")
                            putExtra(Intent.EXTRA_TEXT, text)
                            type = "text/plain"
                        }
                        context.startActivity(Intent.createChooser(sendIntent, strings.exportShareSummary))
                    }
                },
                onResetMonth = { resetBudgets ->
                    viewModel.resetCurrentMonth(resetBudgets) {
                        showSettingsSheet = false
                    }
                },
                onClearAllEntries = { clearBudgets ->
                    viewModel.clearAllEntries(clearBudgets) {
                        showSettingsSheet = false
                    }
                },
                onSwitchStorageMode = {
                    showSettingsSheet = false
                    onSwitchStorageMode()
                },
                onSignOut = {
                    showSettingsSheet = false
                    onSignOut()
                }
            )
        }
    }
}
