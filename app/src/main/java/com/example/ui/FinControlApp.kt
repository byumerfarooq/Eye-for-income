package com.example.ui

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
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
import com.example.data.AuditExportContext
import com.example.data.DateUtils
import com.example.data.FinanceDataSource
import com.example.data.FinanceRepository
import com.example.data.FinanceTransaction
import com.example.data.XpendErrorMapper
import com.example.data.XpendTxType
import com.example.data.local.LocalFinanceDatabase
import com.example.data.local.RoomFinanceDataSource
import com.example.ui.components.XpendAmbientCanvas
import com.example.ui.components.XpendLogoEmblem
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.stringsForLanguage
import com.example.ui.screens.ActivityLedgerScreen
import com.example.ui.screens.AiChatScreen
import com.example.ui.screens.AiVoiceScreen
import com.example.ui.screens.BudgetsScreen
import com.example.ui.screens.CategoryAuditScreen
import com.example.ui.screens.ExportAuditDialog
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.MonthlyAuditScreen
import com.example.ui.screens.OnboardingOb1Screen
import com.example.ui.screens.OnboardingOb2Screen
import com.example.ui.screens.FinancialOnboardingScreen
import com.example.ui.screens.PlanningKamaitiScreen
import com.example.ui.screens.ProfileWealthScreen
import com.example.ui.screens.XpendSplashScreen
import com.example.ui.screens.YearlyAuditScreen
import com.example.ui.sheets.AddFinancialEventSheet
import com.example.ui.sheets.AlertsNotificationModal
import com.example.ui.sheets.CategoryManagerSheet
import com.example.ui.sheets.ClearAllHistoryConfirmDialog
import com.example.ui.sheets.ManualTxEditorModal
import com.example.ui.sheets.ResetMonthConfirmDialog
import com.example.ui.sheets.TxDoubleEntryAuditModal
import com.example.ui.theme.LocalXpendColors
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

private enum class PreAuthStage {
    SPLASH,
    WELCOME,
    INTRO_SLIDES,
    AUTH
}

enum class XpendRoute {
    HOME,
    ACTIVITY,
    BUDGETS,
    AUDIT_MONTHLY,
    AUDIT_YEARLY,
    AUDIT_CATEGORY,
    PLANNING,
    AI_CHAT,
    AI_VOICE,
    PROFILE
}

private enum class BottomNavTab(
    val route: XpendRoute,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    HOME(XpendRoute.HOME, Icons.Rounded.Home, Icons.Outlined.Home, "tab_home"),
    ACTIVITY(XpendRoute.ACTIVITY, Icons.Rounded.ReceiptLong, Icons.Outlined.ReceiptLong, "tab_activity"),
    BUDGETS(XpendRoute.BUDGETS, Icons.Rounded.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet, "tab_budgets"),
    PROFILE(XpendRoute.PROFILE, Icons.Rounded.Person, Icons.Outlined.Person, "tab_profile");

    fun label(strings: AppStrings): String = when (this) {
        HOME -> strings.tabHome
        ACTIVITY -> strings.tabLedger
        BUDGETS -> strings.tabBudgets
        PROFILE -> strings.tabProfile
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
    val roomDao = remember(context) {
        LocalFinanceDatabase.getInstance(context).financeDao()
    }
    val roomDataSource = remember(roomDao) {
        RoomFinanceDataSource(roomDao)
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
    val isSignedIn = (storageMode == StorageMode.GOOGLE_CLOUD && activeGoogleUser != null) || activeLocalSession != null

    var preAuthStage by rememberSaveable { mutableStateOf(PreAuthStage.SPLASH) }
    var splashCompleted by rememberSaveable { mutableStateOf(false) }
    var initialSignupMode by rememberSaveable { mutableStateOf(false) }

    if (!splashCompleted) {
        XpendSplashScreen(
            isReturningSession = isSignedIn,
            onSplashFinished = {
                if (!isSignedIn) {
                    preAuthStage = if (sessionStore.hasSeenIntro()) PreAuthStage.AUTH else PreAuthStage.WELCOME
                }
                splashCompleted = true
            }
        )
        return
    }

    when {
        storageMode == StorageMode.GOOGLE_CLOUD && activeGoogleUser != null -> {
            val uid = activeGoogleUser.uid
            key("cloud_$uid") {
                val databaseId = context.getString(R.string.firestore_database_id)
                val cloudRepo = remember(databaseId, roomDao) {
                    FinanceRepository(FirebaseFirestore.getInstance(databaseId), localDao = roomDao)
                }
                XpendAuthenticatedRoot(
                    currentUserId = uid,
                    userEmail = activeGoogleUser.email,
                    initialAccountName = activeGoogleUser.displayName ?: "xpend User",
                    storageMode = StorageMode.GOOGLE_CLOUD,
                    themeMode = themeMode,
                    onChangeThemeMode = { sessionStore.setThemeMode(it) },
                    dataSource = cloudRepo,
                    onSignOut = {
                        sessionStore.signOutLocal()
                        sessionStore.setStorageMode(StorageMode.UNDECIDED)
                        AuthHelper.signOut(credentialManager, scope)
                        initialSignupMode = false
                        preAuthStage = PreAuthStage.AUTH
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
                val cloudRepo = remember(databaseId, roomDao) {
                    FinanceRepository(FirebaseFirestore.getInstance(databaseId), localDao = roomDao)
                }
                XpendAuthenticatedRoot(
                    currentUserId = uid,
                    userEmail = activeLocalSession.email,
                    initialAccountName = activeLocalSession.displayName,
                    storageMode = StorageMode.LOCAL_DEVICE,
                    themeMode = themeMode,
                    onChangeThemeMode = { sessionStore.setThemeMode(it) },
                    dataSource = roomDataSource,
                    onSignOut = {
                        sessionStore.signOutLocal()
                        initialSignupMode = false
                        preAuthStage = PreAuthStage.AUTH
                    },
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
                                        showMessage(snapResult.exceptionOrNull()?.let { XpendErrorMapper.formatUserMessage(it, "read local vault") } ?: "Failed to read local vault")
                                        return@launch
                                    }
                                    cloudRepo.backupLocalSnapshot(snap)
                                        .onSuccess { count ->
                                            showMessage("Backed up $count records to Google Cloud")
                                        }
                                        .onFailure { err ->
                                            showMessage(XpendErrorMapper.formatUserMessage(err, "back up to Google Cloud"))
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
                                                    showMessage(XpendErrorMapper.formatUserMessage(err, "restore backup locally"))
                                                }
                                        }
                                        .onFailure { err ->
                                            showMessage(XpendErrorMapper.formatUserMessage(err, "fetch cloud backup"))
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
            val transitionEase = remember { CubicBezierEasing(0.22f, 1f, 0.36f, 1f) }
            AnimatedContent(
                targetState = preAuthStage,
                transitionSpec = {
                    val isForward = targetState.ordinal >= initialState.ordinal
                    if (initialState == PreAuthStage.SPLASH) {
                        (fadeIn(tween(420, easing = transitionEase)) +
                            scaleIn(initialScale = 0.985f, animationSpec = tween(420, easing = transitionEase)))
                            .togetherWith(fadeOut(tween(260, easing = transitionEase)))
                    } else if (isForward) {
                        (fadeIn(tween(340, easing = transitionEase)) +
                            slideInHorizontally(tween(360, easing = transitionEase)) { it / 10 })
                            .togetherWith(
                                fadeOut(tween(240, easing = transitionEase)) +
                                    slideOutHorizontally(tween(320, easing = transitionEase)) { -it / 12 }
                            )
                    } else {
                        (fadeIn(tween(340, easing = transitionEase)) +
                            slideInHorizontally(tween(360, easing = transitionEase)) { -it / 10 })
                            .togetherWith(
                                fadeOut(tween(240, easing = transitionEase)) +
                                    slideOutHorizontally(tween(320, easing = transitionEase)) { it / 12 }
                            )
                    }
                },
                label = "pre_auth_transition"
            ) { stage ->
                when (stage) {
                    PreAuthStage.SPLASH,
                    PreAuthStage.WELCOME -> {
                        OnboardingOb1Screen(
                            onSkipToAuth = {
                                sessionStore.markIntroSeen()
                                initialSignupMode = false
                                preAuthStage = PreAuthStage.AUTH
                            },
                            onContinueToOb2 = {
                                initialSignupMode = false
                                preAuthStage = PreAuthStage.INTRO_SLIDES
                            }
                        )
                    }

                    PreAuthStage.INTRO_SLIDES -> {
                        OnboardingOb2Screen(
                            onBackToOb1 = { preAuthStage = PreAuthStage.WELCOME },
                            onSkipToAuth = {
                                sessionStore.markIntroSeen()
                                initialSignupMode = false
                                preAuthStage = PreAuthStage.AUTH
                            },
                            onContinueToAuth = {
                                sessionStore.markIntroSeen()
                                initialSignupMode = false
                                preAuthStage = PreAuthStage.AUTH
                            }
                        )
                    }

                    PreAuthStage.AUTH -> {
                        AuthScreen(
                            roomDataSource = roomDataSource,
                            initialSignupMode = initialSignupMode,
                            onBack = if (!sessionStore.hasSeenIntro()) {
                                { preAuthStage = PreAuthStage.WELCOME }
                            } else {
                                null
                            },
                            onGoogleAuthSuccess = {
                                sessionStore.markIntroSeen()
                                currentGoogleUser = Firebase.auth.currentUser
                                sessionStore.setStorageMode(StorageMode.GOOGLE_CLOUD)
                            },
                            onLocalAuthSuccess = { session, _ ->
                                sessionStore.markIntroSeen()
                                sessionStore.setLocalSession(session)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun XpendAuthenticatedRoot(
    currentUserId: String,
    userEmail: String?,
    initialAccountName: String,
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
    val xc = LocalXpendColors.current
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

    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    var showOnboardingWizard by rememberSaveable { mutableStateOf(false) }
    var holdingOnboardingConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(userProfile?.onboardingCompleted, holdingOnboardingConfirm) {
        val prof = userProfile
        if (prof != null && !prof.onboardingCompleted) {
            showOnboardingWizard = true
        } else if (prof != null && prof.onboardingCompleted && !holdingOnboardingConfirm) {
            showOnboardingWizard = false
        }
    }

    if (userProfile == null) {
        XpendAmbientCanvas {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = xc.mint)
            }
        }
        return
    }

    if (showOnboardingWizard) {
        FinancialOnboardingScreen(
            initialName = userProfile?.displayName?.ifBlank { initialAccountName } ?: initialAccountName,
            onCompleteOnboarding = { payload, onSaved ->
                holdingOnboardingConfirm = true
                viewModel.completeOnboarding(
                    fullName = payload.fullName,
                    country = payload.country,
                    currencyCode = payload.currencyCode,
                    timezone = payload.timezone,
                    occupation = userProfile?.profileRole?.ifBlank { "Personal Finance" } ?: "Personal Finance",
                    entryModes = listOf("Manual"),
                    aiConsent = false,
                    selectedIncomes = payload.selectedIncomes,
                    salaryEmployer = payload.salaryEmployer,
                    salaryAmount = payload.salaryAmount,
                    freelancePlatform = payload.freelancePlatform,
                    freelanceAmount = payload.freelanceAmount,
                    accounts = payload.accounts,
                    primaryGoal = payload.primaryGoal,
                    includeKamaiti = false,
                    goldValue = payload.goldValue,
                    loanRemaining = payload.loanRemaining,
                    loadSampleTransactions = false,
                    incomeStreams = payload.incomeStreams,
                    wealthAssets = payload.wealthAssets,
                    monthlyTargetBudget = payload.monthlyTargetBudget
                ) {
                    onSaved()
                }
            },
            onNavigateHome = {
                holdingOnboardingConfirm = false
                showOnboardingWizard = false
            }
        )
        return
    }

    XpendMainShell(
        viewModel = viewModel,
        userEmail = userEmail,
        storageMode = storageMode,
        themeMode = themeMode,
        onChangeThemeMode = onChangeThemeMode,
        onRestartOnboarding = { showOnboardingWizard = true },
        onSignOut = onSignOut,
        onBackupLocalToGoogleCloud = onBackupLocalToGoogleCloud,
        onRestoreFromGoogleCloud = onRestoreFromGoogleCloud,
        onSwitchToGoogleCloud = onSwitchToGoogleCloud,
        onSwitchToLocal = onSwitchToLocal
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun XpendMainShell(
    viewModel: FinControlViewModel,
    userEmail: String?,
    storageMode: StorageMode,
    themeMode: AppThemeMode,
    onChangeThemeMode: (AppThemeMode) -> Unit,
    onRestartOnboarding: () -> Unit,
    onSignOut: () -> Unit,
    onBackupLocalToGoogleCloud: (showMessage: (String) -> Unit) -> Unit,
    onRestoreFromGoogleCloud: (showMessage: (String) -> Unit) -> Unit,
    onSwitchToGoogleCloud: (showMessage: (String) -> Unit) -> Unit,
    onSwitchToLocal: () -> Unit
) {
    val xc = LocalXpendColors.current
    val scope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val imeVisible = WindowInsets.isImeVisible

    var activeRoute by rememberSaveable { mutableStateOf(XpendRoute.HOME) }
    var categoryBackRoute by rememberSaveable { mutableStateOf(XpendRoute.HOME) }
    var showAddChooser by remember { mutableStateOf(false) }
    var showManualEditor by remember { mutableStateOf(false) }
    var manualInitialType by remember { mutableStateOf(XpendTxType.EXPENSE) }
    var editingTx by remember { mutableStateOf<FinanceTransaction?>(null) }
    var inspectingTx by remember { mutableStateOf<FinanceTransaction?>(null) }
    var showAlertsModal by remember { mutableStateOf(false) }
    var showCategoryManager by remember { mutableStateOf(false) }
    var showResetMonthDialog by remember { mutableStateOf(false) }
    var showClearAllDialog by remember { mutableStateOf(false) }
    var exportContext by remember { mutableStateOf<AuditExportContext?>(null) }

    val noOverlay = !showAddChooser && !showManualEditor && inspectingTx == null &&
        !showAlertsModal && !showCategoryManager && !showResetMonthDialog && !showClearAllDialog && exportContext == null

    BackHandler(enabled = imeVisible && noOverlay) {
        keyboardController?.hide()
        focusManager.clearFocus()
    }
    BackHandler(
        enabled = !imeVisible && noOverlay && activeRoute in setOf(
            XpendRoute.ACTIVITY,
            XpendRoute.BUDGETS,
            XpendRoute.PLANNING,
            XpendRoute.PROFILE
        )
    ) {
        activeRoute = XpendRoute.HOME
    }

    val currentRouteState by rememberUpdatedState(activeRoute)
    val snackbarHostState = remember { SnackbarHostState() }
    val showSnackbar: (String) -> Unit = remember(scope, snackbarHostState) {
        { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
    }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            if (currentRouteState != XpendRoute.AI_CHAT && currentRouteState != XpendRoute.AI_VOICE) {
                snackbarHostState.showSnackbar(message)
            }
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
    val accounts by viewModel.financialAccounts.collectAsStateWithLifecycle()
    val accountsById by viewModel.accountsById.collectAsStateWithLifecycle()
    val totalLiquidBalance by viewModel.totalLiquidBalance.collectAsStateWithLifecycle()
    val totalSavingsBalance by viewModel.totalSavingsBalance.collectAsStateWithLifecycle()
    val netWorth by viewModel.netWorth.collectAsStateWithLifecycle()
    val savingsGoals by viewModel.savingsGoals.collectAsStateWithLifecycle()
    val kamaitiGroup by viewModel.kamaitiGroup.collectAsStateWithLifecycle()
    val wealthAssets by viewModel.wealthAssets.collectAsStateWithLifecycle()
    val recurringBills by viewModel.recurringBills.collectAsStateWithLifecycle()
    val financialStage by viewModel.financialStage.collectAsStateWithLifecycle()
    val auditSummary by viewModel.currentMonthAuditSummary.collectAsStateWithLifecycle()
    val dailySeries by viewModel.currentMonthDailySeries.collectAsStateWithLifecycle()
    val monthlyOverviewState by viewModel.monthlyOverview.collectAsStateWithLifecycle()
    val monthTransactionsState by viewModel.currentMonthTransactions.collectAsStateWithLifecycle()
    val annualOverviewState by viewModel.annualOverview.collectAsStateWithLifecycle()
    val yearlyMonthlySeries by viewModel.yearlyMonthlySeries.collectAsStateWithLifecycle()
    val allTransactions by viewModel.allTransactions.collectAsStateWithLifecycle()
    val dailyGroupsState by viewModel.ledgerDailyGroups.collectAsStateWithLifecycle()
    val budgetRowsState by viewModel.budgetAllocationRows.collectAsStateWithLifecycle()

    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val xpendActivityFilter by viewModel.xpendActivityFilter.collectAsStateWithLifecycle()
    val isolatedCategoryName by viewModel.isolatedCategoryName.collectAsStateWithLifecycle()

    val auditCategoryName by viewModel.auditCategoryName.collectAsStateWithLifecycle()
    val auditIsAnnualScope by viewModel.auditIsAnnualScope.collectAsStateWithLifecycle()
    val auditReturnToYearly by viewModel.auditReturnToYearly.collectAsStateWithLifecycle()
    val auditFilters by viewModel.auditFilters.collectAsStateWithLifecycle()

    val aiMessages by viewModel.aiMessages.collectAsStateWithLifecycle()
    val pendingAiDraft by viewModel.pendingAiDraft.collectAsStateWithLifecycle()
    val isAiThinking by viewModel.isAiThinking.collectAsStateWithLifecycle()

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
        XpendAmbientCanvas {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavigationRail = maxWidth >= 700.dp
                val isAiScreen = activeRoute == XpendRoute.AI_CHAT || activeRoute == XpendRoute.AI_VOICE

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets.displayCutout,
                    snackbarHost = {
                        if (!isAiScreen) {
                            SnackbarHost(hostState = snackbarHostState)
                        }
                    },
                    topBar = {
                        if (!isAiScreen) {
                            XpendFrostedTopBar(
                                brandTitle = strings.brandTitle,
                                subtitle = "${currency.code} • ${strings.tagline}",
                                themeLabel = strings.themeLabel,
                                isDarkEffective = isDarkEffective,
                                onOpenChat = { activeRoute = XpendRoute.AI_CHAT },
                                onToggleTheme = {
                                    onChangeThemeMode(if (isDarkEffective) AppThemeMode.LIGHT else AppThemeMode.DARK)
                                }
                            )
                        }
                    },
                    bottomBar = {
                        if (!useNavigationRail && !isAiScreen && !imeVisible) {
                            XpendCurvedNotchBottomBar(
                                activeRoute = activeRoute,
                                strings = strings,
                                onSelectTab = { tab ->
                                    keyboardController?.hide()
                                    focusManager.clearFocus()
                                    activeRoute = tab.route
                                },
                                onOpenAddSheet = {
                                    keyboardController?.hide()
                                    focusManager.clearFocus()
                                    showAddChooser = true
                                }
                            )
                        }
                    },
                    floatingActionButton = {
                        if (useNavigationRail && !isAiScreen) {
                            FloatingActionButton(
                                onClick = { showAddChooser = true },
                                containerColor = xc.lime,
                                contentColor = xc.onLime,
                                modifier = Modifier.testTag("add_entry_fab")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = strings.addEntryTitle)
                            }
                        }
                    }
                ) { innerPadding ->
                    val layoutDir = LocalLayoutDirection.current
                    val topInset = if (!isAiScreen) innerPadding.calculateTopPadding() else 0.dp
                    val bottomInset = if (!isAiScreen) innerPadding.calculateBottomPadding() else 0.dp

                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(
                                start = innerPadding.calculateStartPadding(layoutDir),
                                end = innerPadding.calculateEndPadding(layoutDir)
                            )
                            .then(if (!isAiScreen) Modifier.imePadding() else Modifier)
                    ) {
                        if (useNavigationRail) {
                            NavigationRail(
                                containerColor = xc.navBg,
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .padding(top = topInset)
                            ) {
                                BottomNavTab.entries.forEach { tab ->
                                    val selected = isTabActive(tab, activeRoute)
                                    val label = tab.label(strings)
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { activeRoute = tab.route },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = label
                                            )
                                        },
                                        label = { Text(label) },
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
                            when (activeRoute) {
                                XpendRoute.HOME -> {
                                    HomeDashboardScreen(
                                        selectedMonth = selectedMonth,
                                        userProfile = userProfile,
                                        totalLiquidBalance = totalLiquidBalance,
                                        totalSavingsBalance = totalSavingsBalance,
                                        auditSummary = auditSummary,
                                        monthlyOverviewState = monthlyOverviewState,
                                        monthTransactionsState = monthTransactionsState,
                                        accountsById = accountsById,
                                        categoriesById = categoriesMap,
                                        primaryGoal = savingsGoals.firstOrNull(),
                                        currency = currency,
                                        financialStage = financialStage,
                                        isolatedCategoryName = isolatedCategoryName,
                                        alertsCount = recurringBills.size,
                                        onToggleIsolateCategory = viewModel::toggleIsolateCategory,
                                        onPreviousMonth = viewModel::selectPreviousMonth,
                                        onNextMonth = viewModel::selectNextMonth,
                                        onOpenAlerts = { showAlertsModal = true },
                                        onAddIncome = {
                                            manualInitialType = XpendTxType.INCOME
                                            editingTx = null
                                            showManualEditor = true
                                        },
                                        onAddExpense = {
                                            manualInitialType = XpendTxType.EXPENSE
                                            editingTx = null
                                            showManualEditor = true
                                        },
                                        onOpenCategoryAudit = { catName ->
                                            categoryBackRoute = XpendRoute.HOME
                                            viewModel.openCategoryAudit(catName, isAnnualScope = false, returnToYearly = false)
                                            activeRoute = XpendRoute.AUDIT_CATEGORY
                                        },
                                        onOpenPlanning = { activeRoute = XpendRoute.PLANNING },
                                        onSelectTransaction = { inspectingTx = it },
                                        topInset = topInset,
                                        bottomInset = bottomInset,
                                        modifier = contentModifier
                                    )
                                }

                                XpendRoute.ACTIVITY -> {
                                    ActivityLedgerScreen(
                                        dailyGroupsState = dailyGroupsState,
                                        accountsById = accountsById,
                                        categoriesById = categoriesMap,
                                        currency = currency,
                                        searchQuery = searchQuery,
                                        activeTypeFilter = xpendActivityFilter,
                                        onSearchQueryChange = viewModel::updateSearchQuery,
                                        onSelectTypeFilter = viewModel::setXpendActivityFilter,
                                        onOpenAddModal = { showAddChooser = true },
                                        onSelectTransaction = { inspectingTx = it },
                                        topInset = topInset,
                                        bottomInset = bottomInset,
                                        modifier = contentModifier
                                    )
                                }

                                XpendRoute.BUDGETS -> {
                                    BudgetsScreen(
                                        selectedMonth = selectedMonth,
                                        budgetRowsState = budgetRowsState,
                                        auditSummary = auditSummary,
                                        monthlyTargetBudget = monthlyTarget,
                                        currency = currency,
                                        onPreviousMonth = viewModel::selectPreviousMonth,
                                        onNextMonth = viewModel::selectNextMonth,
                                        onUpdateCategoryBudget = viewModel::updateCategoryBudget,
                                        onCopyPreviousMonth = viewModel::copyPreviousMonthBudgets,
                                        onApplyRecurringAndLoans = viewModel::applyRecurringAndLoanDeductions,
                                        onOpenCategoryManager = { showCategoryManager = true },
                                        onOpenPlanning = { activeRoute = XpendRoute.PLANNING },
                                        topInset = topInset,
                                        bottomInset = bottomInset,
                                        modifier = contentModifier
                                    )
                                }

                                XpendRoute.AUDIT_MONTHLY -> {
                                    MonthlyAuditScreen(
                                        selectedMonth = selectedMonth,
                                        auditSummary = auditSummary,
                                        dailySeries = dailySeries,
                                        monthlyOverviewState = monthlyOverviewState,
                                        monthTransactionsState = monthTransactionsState,
                                        accountsById = accountsById,
                                        categoriesById = categoriesMap,
                                        currency = currency,
                                        onPreviousMonth = viewModel::selectPreviousMonth,
                                        onNextMonth = viewModel::selectNextMonth,
                                        onSelectYearAndMonth = viewModel::selectMonth,
                                        onSwitchToYearly = { activeRoute = XpendRoute.AUDIT_YEARLY },
                                        onOpenCategoryAudit = { catName ->
                                            categoryBackRoute = XpendRoute.AUDIT_MONTHLY
                                            viewModel.openCategoryAudit(catName, isAnnualScope = false, returnToYearly = false)
                                            activeRoute = XpendRoute.AUDIT_CATEGORY
                                        },
                                        onSelectTransaction = { inspectingTx = it },
                                        onOpenExport = { exportContext = it },
                                        onBackToProfile = { activeRoute = XpendRoute.PROFILE },
                                        topInset = topInset,
                                        bottomInset = bottomInset,
                                        modifier = contentModifier
                                    )
                                }

                                XpendRoute.AUDIT_YEARLY -> {
                                    val yearTxs = remember(allTransactions, selectedAnnualYear) {
                                        allTransactions.filter { it.yearMonth.startsWith("$selectedAnnualYear-") }
                                    }
                                    YearlyAuditScreen(
                                        selectedYear = selectedAnnualYear,
                                        annualState = annualOverviewState,
                                        monthlySeries = yearlyMonthlySeries,
                                        allYearTransactions = yearTxs,
                                        currency = currency,
                                        onSelectYear = viewModel::selectYear,
                                        onSwitchToMonthly = { activeRoute = XpendRoute.AUDIT_MONTHLY },
                                        onSelectMonthAndOpenAudit = { month1to12 ->
                                            viewModel.selectMonth(selectedAnnualYear, month1to12)
                                            activeRoute = XpendRoute.AUDIT_MONTHLY
                                        },
                                        onOpenCategoryAuditAnnual = { catName ->
                                            categoryBackRoute = XpendRoute.AUDIT_YEARLY
                                            viewModel.openCategoryAudit(catName, isAnnualScope = true, returnToYearly = true)
                                            activeRoute = XpendRoute.AUDIT_CATEGORY
                                        },
                                        onOpenExport = { exportContext = it },
                                        topInset = topInset,
                                        bottomInset = bottomInset,
                                        modifier = contentModifier
                                    )
                                }

                                XpendRoute.AUDIT_CATEGORY -> {
                                    CategoryAuditScreen(
                                        categoryName = auditCategoryName,
                                        isAnnualScope = auditIsAnnualScope,
                                        returnToYearly = auditReturnToYearly,
                                        selectedMonth = selectedMonth,
                                        selectedYear = selectedAnnualYear,
                                        allTransactions = allTransactions,
                                        accountsById = accountsById,
                                        categoriesById = categoriesMap,
                                        currency = currency,
                                        filters = auditFilters,
                                        onUpdateFilters = viewModel::updateAuditFilters,
                                        onClearFilters = viewModel::clearAuditFilters,
                                        onBack = {
                                            activeRoute = if (auditReturnToYearly) XpendRoute.AUDIT_YEARLY else categoryBackRoute
                                        },
                                        onSelectTransaction = { inspectingTx = it },
                                        onOpenExport = { exportContext = it },
                                        topInset = topInset,
                                        bottomInset = bottomInset,
                                        modifier = contentModifier
                                    )
                                }

                                XpendRoute.PLANNING -> {
                                    PlanningKamaitiScreen(
                                        selectedMonth = selectedMonth,
                                        auditSummary = auditSummary,
                                        financialStage = financialStage,
                                        kamaitiGroup = kamaitiGroup,
                                        savingsGoals = savingsGoals,
                                        budgetRowsState = budgetRowsState,
                                        monthlyTargetBudget = monthlyTarget,
                                        currency = currency,
                                        onPreviousMonth = viewModel::selectPreviousMonth,
                                        onNextMonth = viewModel::selectNextMonth,
                                        onUpdateCategoryBudget = viewModel::updateCategoryBudget,
                                        onCopyPreviousMonth = viewModel::copyPreviousMonthBudgets,
                                        onApplyRecurringAndLoans = viewModel::applyRecurringAndLoanDeductions,
                                        onOpenCategoryManager = { showCategoryManager = true },
                                        onSaveSavingsGoal = { goal -> viewModel.saveSavingsGoal(goal) },
                                        onDeleteSavingsGoal = { id -> viewModel.deleteSavingsGoal(id) },
                                        onSaveKamaiti = { kam -> viewModel.saveKamaiti(kam) },
                                        topInset = topInset,
                                        bottomInset = bottomInset,
                                        modifier = contentModifier
                                    )
                                }

                                XpendRoute.AI_CHAT -> {
                                    AiChatScreen(
                                        messages = aiMessages,
                                        pendingDraft = pendingAiDraft,
                                        isThinking = isAiThinking,
                                        accounts = accounts,
                                        categories = activeCategories,
                                        currency = currency,
                                        onSendPrompt = viewModel::sendAiPrompt,
                                        onRetryPrompt = viewModel::retryAiPrompt,
                                        onParseOffline = { viewModel.parsePromptOfflineNow(it) },
                                        onUpdateDraft = viewModel::updatePendingAiDraft,
                                        onDiscardDraft = viewModel::discardPendingAiDraft,
                                        onConfirmDraft = {
                                            viewModel.confirmPendingAiDraft {
                                                activeRoute = XpendRoute.ACTIVITY
                                            }
                                        },
                                        onOpenVoice = { activeRoute = XpendRoute.AI_VOICE },
                                        onBack = { activeRoute = XpendRoute.HOME },
                                        modifier = contentModifier
                                    )
                                }

                                XpendRoute.AI_VOICE -> {
                                    AiVoiceScreen(
                                        onTranscriptReadyForAi = { text ->
                                            viewModel.sendAiPrompt(text)
                                            activeRoute = XpendRoute.AI_CHAT
                                        },
                                        onBack = { activeRoute = XpendRoute.AI_CHAT },
                                        accounts = accounts,
                                        currency = currency,
                                        modifier = contentModifier
                                    )
                                }

                                XpendRoute.PROFILE -> {
                                    ProfileWealthScreen(
                                        userEmail = userEmail,
                                        storageMode = storageMode,
                                        themeMode = themeMode,
                                        userProfile = userProfile,
                                        selectedMonth = selectedMonth,
                                        netWorth = netWorth,
                                        totalLiquidBalance = totalLiquidBalance,
                                        accounts = accounts,
                                        allTransactions = allTransactions,
                                        kamaitiGroup = kamaitiGroup,
                                        wealthAssets = wealthAssets,
                                        currency = currency,
                                        languageCode = languageCode,
                                        monthlyTargetBudget = monthlyTarget,
                                        onChangeThemeMode = onChangeThemeMode,
                                        onSaveProfileAndPreferences = { name, role, langCode, currCode, capPkr ->
                                            viewModel.updateProfileAndSettings(name, role, langCode, currCode, capPkr) {}
                                        },
                                        onSaveFinancialAccount = { acc -> viewModel.saveFinancialAccount(acc) },
                                        onDeleteFinancialAccount = { id -> viewModel.deleteFinancialAccount(id) },
                                        onUpdateWealthAndDebt = { gold, loan, assets -> viewModel.updateWealthAndDebt(gold, loan, assets) },
                                        onOpenTransferModal = {
                                            manualInitialType = XpendTxType.TRANSFER
                                            editingTx = null
                                            showManualEditor = true
                                        },
                                        onOpenAudit = { activeRoute = XpendRoute.AUDIT_MONTHLY },
                                        onOpenPlanning = { activeRoute = XpendRoute.PLANNING },
                                        onLoadSampleData = { viewModel.loadSampleDataset() },
                                        onResetMonthClick = { showResetMonthDialog = true },
                                        onClearAllClick = { showClearAllDialog = true },
                                        onRestartOnboarding = onRestartOnboarding,
                                        onBackupLocalToGoogleCloud = { onBackupLocalToGoogleCloud(showSnackbar) },
                                        onRestoreFromGoogleCloud = { onRestoreFromGoogleCloud(showSnackbar) },
                                        onSwitchToGoogleCloud = { onSwitchToGoogleCloud(showSnackbar) },
                                        onSwitchToLocal = onSwitchToLocal,
                                        onSignOut = onSignOut,
                                        topInset = topInset,
                                        bottomInset = bottomInset,
                                        modifier = contentModifier
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showAddChooser) {
            AddFinancialEventSheet(
                onDismiss = { showAddChooser = false },
                onSelectManual = {
                    showAddChooser = false
                    manualInitialType = XpendTxType.EXPENSE
                    editingTx = null
                    showManualEditor = true
                },
                onSelectAiChat = {
                    showAddChooser = false
                    activeRoute = XpendRoute.AI_CHAT
                },
                onSelectAiVoice = {
                    showAddChooser = false
                    activeRoute = XpendRoute.AI_VOICE
                }
            )
        }

        if (showManualEditor) {
            val defaultMillis = remember(selectedMonth) {
                DateUtils.firstDayNoonMillis(selectedMonth) + (11L * 86_400_000L)
            }
            ManualTxEditorModal(
                editingTx = editingTx,
                initialXpendType = manualInitialType,
                defaultDateMillis = defaultMillis,
                categories = activeCategories,
                accounts = accounts,
                currency = currency,
                onDismiss = {
                    showManualEditor = false
                    editingTx = null
                },
                onSave = { existingId, amountPkr, entryType, xpendType, status, catId, catName, subcat,
                           title, dateMillis, accId, toAccId, pm, pmLabel, note, principalPkr, feePkr, rec, loan ->
                    viewModel.saveTransaction(
                        existingId = existingId,
                        amount = amountPkr,
                        type = entryType,
                        xpendType = xpendType,
                        status = status,
                        categoryId = catId,
                        categoryName = catName,
                        subcategory = subcat,
                        title = title,
                        dateMillis = dateMillis,
                        accountId = accId,
                        toAccountId = toAccId,
                        paymentMethod = pm,
                        paymentMethodLabel = pmLabel,
                        note = note,
                        principalAmount = principalPkr,
                        feeAmount = feePkr,
                        recurring = rec,
                        loan = loan
                    ) {
                        showManualEditor = false
                        editingTx = null
                    }
                },
                onDelete = { txId ->
                    viewModel.deleteTransaction(txId) {
                        showManualEditor = false
                        editingTx = null
                    }
                }
            )
        }

        inspectingTx?.let { tx ->
            TxDoubleEntryAuditModal(
                tx = tx,
                accountsById = accountsById,
                categoriesById = categoriesMap,
                currency = currency,
                onDismiss = { inspectingTx = null },
                onEdit = {
                    val target = inspectingTx
                    inspectingTx = null
                    editingTx = target
                    showManualEditor = true
                },
                onDelete = { txId ->
                    viewModel.deleteTransaction(txId) {
                        inspectingTx = null
                    }
                }
            )
        }

        if (showAlertsModal) {
            AlertsNotificationModal(
                bills = recurringBills,
                currency = currency,
                onDismiss = { showAlertsModal = false },
                onOpenActivity = { activeRoute = XpendRoute.ACTIVITY },
                onOpenPlanning = { activeRoute = XpendRoute.PLANNING }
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

        exportContext?.let { ctx ->
            val yrTxs = remember(allTransactions, ctx.year) {
                allTransactions.filter { it.yearMonth.startsWith("${ctx.year}-") }
            }
            ExportAuditDialog(
                exportContext = ctx,
                userProfile = userProfile,
                accountsById = accountsById,
                categoriesById = categoriesMap,
                allYearTransactions = yrTxs,
                onDismiss = { exportContext = null },
                onExportStatusMessage = showSnackbar
            )
        }

        if (showResetMonthDialog) {
            ResetMonthConfirmDialog(
                monthLabel = selectedMonth.displayLabel(),
                onDismiss = { showResetMonthDialog = false },
                onConfirm = { resetBudgets ->
                    viewModel.resetCurrentMonth(resetBudgets) {
                        showResetMonthDialog = false
                    }
                }
            )
        }

        if (showClearAllDialog) {
            ClearAllHistoryConfirmDialog(
                onDismiss = { showClearAllDialog = false },
                onConfirm = { clearBudgets ->
                    viewModel.clearAllEntries(clearBudgets) {
                        showClearAllDialog = false
                    }
                }
            )
        }
    }
}

private fun isTabActive(tab: BottomNavTab, route: XpendRoute): Boolean = when (tab) {
    BottomNavTab.HOME -> route == XpendRoute.HOME
    BottomNavTab.ACTIVITY -> route == XpendRoute.ACTIVITY
    BottomNavTab.BUDGETS -> route == XpendRoute.BUDGETS || route == XpendRoute.PLANNING
    BottomNavTab.PROFILE -> route == XpendRoute.PROFILE ||
        route == XpendRoute.AUDIT_MONTHLY ||
        route == XpendRoute.AUDIT_YEARLY ||
        route == XpendRoute.AUDIT_CATEGORY
}

@Composable
private fun XpendFrostedTopBar(
    brandTitle: String,
    subtitle: String,
    themeLabel: String,
    isDarkEffective: Boolean,
    onOpenChat: () -> Unit,
    onToggleTheme: () -> Unit
) {
    val xc = LocalXpendColors.current
    Box(modifier = Modifier.fillMaxWidth()) {
        // Blurred translucent backdrop layer keeps foreground typography & icons crisp
        Box(
            modifier = Modifier
                .matchParentSize()
                .then(
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        Modifier.blur(18.dp, BlurredEdgeTreatment.Rectangle)
                    } else {
                        Modifier
                    }
                )
                .background(xc.navBg)
        )

        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    XpendLogoEmblem(size = 34.dp, fontSize = 18.sp, cornerRadius = 10.dp)
                    Column {
                        Text(
                            text = brandTitle,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = xc.textPrimary,
                            maxLines = 1
                        )
                        Text(
                            text = subtitle,
                            fontSize = 10.sp,
                            color = xc.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onOpenChat,
                        modifier = Modifier.testTag("top_ai_chat_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Chat,
                            contentDescription = "Quick Chat",
                            tint = xc.mint
                        )
                    }
                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier.testTag("theme_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (isDarkEffective) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = themeLabel,
                            tint = xc.textPrimary
                        )
                    }
                }
            }
            HorizontalDivider(thickness = 0.8.dp, color = xc.glassBorderStrong)
        }
    }
}

private class BottomBarNotchShape(
    private val fabRadiusPx: Float,
    private val cutoutMarginPx: Float,
    private val cornerRadiusPx: Float,
    private val notchDepthPx: Float
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val path = buildBottomBarNotchPath(
            width = size.width,
            height = size.height,
            fabRadiusPx = fabRadiusPx,
            cutoutMarginPx = cutoutMarginPx,
            cornerRadiusPx = cornerRadiusPx,
            notchDepthPx = notchDepthPx
        )
        return Outline.Generic(path)
    }
}

private fun appendBottomBarTopEdge(
    path: Path,
    width: Float,
    height: Float,
    fabRadiusPx: Float,
    cutoutMarginPx: Float,
    cornerRadiusPx: Float,
    notchDepthPx: Float
) {
    val cx = width / 2f
    val cornerR = cornerRadiusPx.coerceAtMost(width * 0.08f).coerceAtMost(height * 0.35f)
    val notchRadius = fabRadiusPx + cutoutMarginPx
    val shoulder = notchRadius * 0.48f
    val outerSpread = (notchRadius + shoulder).coerceAtMost(cx - cornerR - 4f)
    val depth = notchDepthPx.coerceAtMost(height * 0.72f)

    path.moveTo(0f, cornerR)
    path.quadraticTo(0f, 0f, cornerR, 0f)
    path.lineTo(cx - outerSpread, 0f)
    path.cubicTo(
        cx - notchRadius * 0.85f, 0f,
        cx - notchRadius * 1.05f, depth,
        cx, depth
    )
    path.cubicTo(
        cx + notchRadius * 1.05f, depth,
        cx + notchRadius * 0.85f, 0f,
        cx + outerSpread, 0f
    )
    path.lineTo(width - cornerR, 0f)
    path.quadraticTo(width, 0f, width, cornerR)
}

private fun buildBottomBarNotchPath(
    width: Float,
    height: Float,
    fabRadiusPx: Float,
    cutoutMarginPx: Float,
    cornerRadiusPx: Float,
    notchDepthPx: Float
): Path = Path().apply {
    appendBottomBarTopEdge(
        path = this,
        width = width,
        height = height,
        fabRadiusPx = fabRadiusPx,
        cutoutMarginPx = cutoutMarginPx,
        cornerRadiusPx = cornerRadiusPx,
        notchDepthPx = notchDepthPx
    )
    lineTo(width, height)
    lineTo(0f, height)
    close()
}

private fun buildBottomBarTopStrokePath(
    width: Float,
    height: Float,
    fabRadiusPx: Float,
    cutoutMarginPx: Float,
    cornerRadiusPx: Float,
    notchDepthPx: Float
): Path = Path().apply {
    appendBottomBarTopEdge(
        path = this,
        width = width,
        height = height,
        fabRadiusPx = fabRadiusPx,
        cutoutMarginPx = cutoutMarginPx,
        cornerRadiusPx = cornerRadiusPx,
        notchDepthPx = notchDepthPx
    )
}

@Composable
private fun XpendCurvedNotchBottomBar(
    activeRoute: XpendRoute,
    strings: AppStrings,
    onSelectTab: (BottomNavTab) -> Unit,
    onOpenAddSheet: () -> Unit
) {
    val xc = LocalXpendColors.current
    val density = LocalDensity.current
    val fabRadiusPx = with(density) { 27.dp.toPx() }
    val cutoutMarginPx = with(density) { 7.dp.toPx() }
    val cornerRadiusPx = with(density) { 20.dp.toPx() }
    val notchDepthPx = with(density) { 39.dp.toPx() }
    val notchShape = remember(fabRadiusPx, cutoutMarginPx, cornerRadiusPx, notchDepthPx) {
        BottomBarNotchShape(
            fabRadiusPx = fabRadiusPx,
            cutoutMarginPx = cutoutMarginPx,
            cornerRadiusPx = cornerRadiusPx,
            notchDepthPx = notchDepthPx
        )
    }

    Box(modifier = Modifier.fillMaxWidth()) {
        Surface(
            shape = notchShape,
            color = xc.navBg,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 22.dp)
                .align(Alignment.BottomCenter)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(BottomNavTab.HOME, BottomNavTab.ACTIVITY).forEach { tab ->
                        BotanicalTabItem(
                            tab = tab,
                            selected = isTabActive(tab, activeRoute),
                            strings = strings,
                            onClick = { onSelectTab(tab) },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Reserved spacer slot for centered notched "+" CTA
                    Spacer(modifier = Modifier.weight(1f))

                    listOf(BottomNavTab.BUDGETS, BottomNavTab.PROFILE).forEach { tab ->
                        BotanicalTabItem(
                            tab = tab,
                            selected = isTabActive(tab, activeRoute),
                            strings = strings,
                            onClick = { onSelectTab(tab) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Canvas(modifier = Modifier.matchParentSize()) {
                    val strokePath = buildBottomBarTopStrokePath(
                        width = size.width,
                        height = size.height,
                        fabRadiusPx = fabRadiusPx,
                        cutoutMarginPx = cutoutMarginPx,
                        cornerRadiusPx = cornerRadiusPx,
                        notchDepthPx = notchDepthPx
                    )
                    drawPath(
                        path = strokePath,
                        color = xc.glassBorderStrong,
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
            }
        }

        // Raised center "+" FAB sitting cleanly inside the curved cutout
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(54.dp)
                .shadow(8.dp, CircleShape, ambientColor = xc.glassBorderStrong, spotColor = xc.glassBorderStrong)
                .clip(CircleShape)
                .background(xc.lime)
                .clickable(onClick = onOpenAddSheet)
                .testTag("add_entry_fab"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = strings.addEntryTitle,
                tint = xc.onLime,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
private fun BotanicalTabItem(
    tab: BottomNavTab,
    selected: Boolean,
    strings: AppStrings,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val xc = LocalXpendColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val label = tab.label(strings)

    Column(
        modifier = modifier
            .heightIn(min = 54.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = false, radius = 26.dp),
                role = Role.Tab,
                onClick = onClick
            )
            .padding(vertical = 4.dp)
            .testTag(tab.tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(if (selected) xc.lime else Color.Transparent)
                .padding(horizontal = 12.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                contentDescription = label,
                tint = if (selected) xc.onLime else xc.textSecondary,
                modifier = Modifier.size(21.dp)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 10.5.sp,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
            color = if (selected) xc.textPrimary else xc.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
