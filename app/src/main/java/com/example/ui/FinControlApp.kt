package com.example.ui

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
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
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ripple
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.auth.AppThemeMode
import com.example.auth.AuthHelper
import com.example.auth.LocalSessionStore
import com.example.auth.StorageMode
import com.example.data.EntryType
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
import kotlinx.coroutines.launch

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
    val themeMode by sessionStore.themeMode.collectAsStateWithLifecycle()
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
        storageMode == StorageMode.GOOGLE_CLOUD && activeGoogleUser != null -> {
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
                    themeMode = themeMode,
                    onChangeThemeMode = { sessionStore.setThemeMode(it) },
                    dataSource = cloudRepo,
                    onSignOut = {
                        sessionStore.setStorageMode(StorageMode.LOCAL_DEVICE)
                        AuthHelper.signOut(credentialManager, scope)
                    },
                    onBackupLocalToGoogleCloud = {},
                    onRestoreFromGoogleCloud = {},
                    onSwitchToGoogleCloud = {},
                    onSwitchToLocal = {
                        sessionStore.setStorageMode(StorageMode.LOCAL_DEVICE)
                    }
                )
            }
        }

        activeLocalSession != null -> {
            val uid = activeLocalSession.userId
            key("local_$uid") {
                val databaseId = context.getString(R.string.firestore_database_id)
                val cloudRepo = remember(databaseId) {
                    FinanceRepository(FirebaseFirestore.getInstance(databaseId))
                }
                FinControlShell(
                    currentUserId = uid,
                    userEmail = activeLocalSession.email,
                    storageMode = StorageMode.LOCAL_DEVICE,
                    themeMode = themeMode,
                    onChangeThemeMode = { sessionStore.setThemeMode(it) },
                    dataSource = roomDataSource,
                    onSignOut = { sessionStore.signOutLocal() },
                    onBackupLocalToGoogleCloud = { showMessage ->
                        AuthHelper.onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            scope = scope,
                            onAuthSuccess = {
                                scope.launch {
                                    val snapResult = roomDataSource.exportLocalSnapshot(uid)
                                    val snap = snapResult.getOrNull()
                                    if (snap == null) {
                                        showMessage(snapResult.exceptionOrNull()?.localizedMessage ?: "Failed to read local data")
                                        return@launch
                                    }
                                    cloudRepo.backupLocalSnapshot(snap)
                                        .onSuccess { count ->
                                            showMessage("Backed up $count items to Google Cloud")
                                        }
                                        .onFailure { err ->
                                            showMessage(err.localizedMessage ?: "Cloud backup failed")
                                        }
                                }
                            },
                            onAuthError = { msg -> showMessage(msg) }
                        )
                    },
                    onRestoreFromGoogleCloud = { showMessage ->
                        AuthHelper.onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            scope = scope,
                            onAuthSuccess = {
                                scope.launch {
                                    cloudRepo.fetchCloudSnapshot()
                                        .onSuccess { cloudSnap ->
                                            roomDataSource.importBackupToLocal(uid, cloudSnap)
                                                .onSuccess {
                                                    showMessage(
                                                        "Restored ${cloudSnap.transactions.size} entries and ${cloudSnap.categories.size} categories from Google Cloud"
                                                    )
                                                }
                                                .onFailure { err ->
                                                    showMessage(err.localizedMessage ?: "Local restore failed")
                                                }
                                        }
                                        .onFailure { err ->
                                            showMessage(err.localizedMessage ?: "Cloud fetch failed")
                                        }
                                }
                            },
                            onAuthError = { msg -> showMessage(msg) }
                        )
                    },
                    onSwitchToGoogleCloud = { showMessage ->
                        AuthHelper.onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            scope = scope,
                            onAuthSuccess = {
                                scope.launch {
                                    val snap = roomDataSource.exportLocalSnapshot(uid).getOrNull()
                                    if (snap != null && (snap.transactions.isNotEmpty() || snap.categories.isNotEmpty())) {
                                        cloudRepo.backupLocalSnapshot(snap)
                                    }
                                    currentGoogleUser = Firebase.auth.currentUser
                                    sessionStore.setStorageMode(StorageMode.GOOGLE_CLOUD)
                                }
                            },
                            onAuthError = { msg -> showMessage(msg) }
                        )
                    },
                    onSwitchToLocal = {
                        sessionStore.setStorageMode(StorageMode.LOCAL_DEVICE)
                    }
                )
            }
        }

        else -> {
            AuthScreen(
                roomDataSource = roomDataSource,
                onLocalAuthSuccess = { session ->
                    sessionStore.setLocalSession(session)
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FinControlShell(
    currentUserId: String,
    userEmail: String?,
    storageMode: StorageMode,
    themeMode: AppThemeMode,
    onChangeThemeMode: (AppThemeMode) -> Unit,
    dataSource: FinanceDataSource,
    onSignOut: () -> Unit,
    onBackupLocalToGoogleCloud: (showMessage: (String) -> Unit) -> Unit,
    onRestoreFromGoogleCloud: (showMessage: (String) -> Unit) -> Unit,
    onSwitchToGoogleCloud: (showMessage: (String) -> Unit) -> Unit,
    onSwitchToLocal: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val imeVisible = WindowInsets.isImeVisible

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
    var initialEntryType by remember { mutableStateOf(EntryType.EXPENSE) }
    var editingTransaction by remember { mutableStateOf<FinanceTransaction?>(null) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showCategoryManager by remember { mutableStateOf(false) }
    var showQuickResetMonthDialog by remember { mutableStateOf(false) }

    val noOverlayOpen = !showEntrySheet && !showSettingsSheet && !showCategoryManager && !showQuickResetMonthDialog
    BackHandler(enabled = imeVisible && noOverlayOpen) {
        keyboardController?.hide()
        focusManager.clearFocus()
    }
    BackHandler(enabled = !imeVisible && activeTab != FinControlTab.DASHBOARD && noOverlayOpen) {
        activeTab = FinControlTab.DASHBOARD
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val showSnackbar: (String) -> Unit = remember(scope, snackbarHostState) {
        { msg ->
            scope.launch { snackbarHostState.showSnackbar(msg) }
        }
    }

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
    val isDarkEffective = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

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
                                onClick = {
                                    onChangeThemeMode(
                                        if (isDarkEffective) AppThemeMode.LIGHT else AppThemeMode.DARK
                                    )
                                },
                                modifier = Modifier.testTag("theme_toggle_button")
                            ) {
                                Icon(
                                    imageVector = if (isDarkEffective) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                    contentDescription = strings.themeLabel
                                )
                            }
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
                        IosBottomTabBar(
                            activeTab = activeTab,
                            strings = strings,
                            onSelectTab = { tab ->
                                keyboardController?.hide()
                                focusManager.clearFocus()
                                activeTab = tab
                            }
                        )
                    }
                },
                floatingActionButton = {
                    FloatingActionButton(
                        onClick = {
                            initialEntryType = EntryType.EXPENSE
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
                                    onClick = {
                                        keyboardController?.hide()
                                        focusManager.clearFocus()
                                        activeTab = tab
                                    },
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
                                    categoriesMap = categoriesMap,
                                    currency = currency,
                                    onPreviousMonth = viewModel::selectPreviousMonth,
                                    onNextMonth = viewModel::selectNextMonth,
                                    onOpenLedger = { activeTab = FinControlTab.LEDGER },
                                    onOpenMonthly = { activeTab = FinControlTab.MONTHLY },
                                    onOpenBudgets = { activeTab = FinControlTab.BUDGETS },
                                    onOpenProfileSettings = { showSettingsSheet = true },
                                    onAddIncome = {
                                        initialEntryType = EntryType.INCOME
                                        editingTransaction = null
                                        showEntrySheet = true
                                    },
                                    onEditTransaction = { tx ->
                                        initialEntryType = tx.entryType()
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
                                        initialEntryType = tx.entryType()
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
                                    categoriesMap = categoriesMap,
                                    currency = currency,
                                    onPreviousMonth = viewModel::selectPreviousMonth,
                                    onNextMonth = viewModel::selectNextMonth,
                                    onAddIncome = {
                                        initialEntryType = EntryType.INCOME
                                        editingTransaction = null
                                        showEntrySheet = true
                                    },
                                    onEditTransaction = { tx ->
                                        initialEntryType = tx.entryType()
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
                initialEntryType = initialEntryType,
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
                themeMode = themeMode,
                onChangeThemeMode = onChangeThemeMode,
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
                onBackupLocalToGoogleCloud = {
                    showSettingsSheet = false
                    onBackupLocalToGoogleCloud(showSnackbar)
                },
                onRestoreFromGoogleCloud = {
                    showSettingsSheet = false
                    onRestoreFromGoogleCloud(showSnackbar)
                },
                onSwitchToGoogleCloud = {
                    showSettingsSheet = false
                    onSwitchToGoogleCloud(showSnackbar)
                },
                onSwitchToLocal = {
                    showSettingsSheet = false
                    onSwitchToLocal()
                },
                onSignOut = {
                    showSettingsSheet = false
                    onSignOut()
                }
            )
        }
    }
}

@Composable
private fun IosBottomTabBar(
    activeTab: FinControlTab,
    strings: AppStrings,
    onSelectTab: (FinControlTab) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FinControlTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    val label = tab.label(strings)
                    val iconScale by animateFloatAsState(
                        targetValue = if (selected) 1.08f else 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "tab_icon_scale"
                    )
                    val tint by animateColorAsState(
                        targetValue = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        label = "tab_item_color"
                    )
                    val interactionSource = remember { MutableInteractionSource() }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 56.dp)
                            .clickable(
                                interactionSource = interactionSource,
                                indication = ripple(bounded = false, radius = 28.dp),
                                role = Role.Tab,
                                onClick = { onSelectTab(tab) }
                            )
                            .padding(vertical = 6.dp)
                            .testTag(tab.tag),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = label,
                            tint = tint,
                            modifier = Modifier
                                .size(24.dp)
                                .scale(iconScale)
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            lineHeight = 13.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            color = tint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
