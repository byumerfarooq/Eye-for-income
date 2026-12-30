package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.FinObDarkPalette
import com.example.ui.theme.FinObLightPalette
import com.example.ui.theme.FinObThemePalette
import com.example.ui.theme.LocalXpendColors
import com.example.ui.theme.PlusJakartaSansFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun FinancialOnboardingScreen(
    initialName: String,
    onCompleteOnboarding: (payload: FinObCompletionPayload, onSaved: () -> Unit, onError: () -> Unit) -> Unit,
    onNavigateHome: () -> Unit
) {
    val isDark = LocalXpendColors.current.isDark
    val palette = if (isDark) FinObDarkPalette else FinObLightPalette
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()

    var currentStep by rememberSaveable { mutableIntStateOf(1) }
    var nextId by rememberSaveable { mutableIntStateOf(100) }
    var isSaving by remember { mutableStateOf(false) }
    var showSuccessOverlay by remember { mutableStateOf(false) }

    // Step 1 — Personal Profile (pre-filled from registration profile)
    var fullName by rememberSaveable { mutableStateOf(initialName.trim()) }
    var fullNameError by remember { mutableStateOf<String?>(null) }
    var countryName by rememberSaveable { mutableStateOf("Pakistan") }
    var currencyCode by rememberSaveable { mutableStateOf("PKR") }
    var dateOfBirth by rememberSaveable { mutableStateOf("") }

    // Step 2 — Income & Accounts (preserved across Back/Continue/Edit)
    val incomes = remember {
        mutableStateListOf(FinObIncomeDraft(id = 1, source = "Salary", frequency = "Monthly", amount = ""))
    }
    val accounts = remember {
        mutableStateListOf(FinObAccountDraft(id = 2, name = "", type = "Bank Account", balance = ""))
    }
    var showStep2Errors by remember { mutableStateOf(false) }

    // Step 3 — Financial Position (expandable sections, empty by default to avoid fake zeros)
    val expenses = remember { mutableStateListOf<FinObExpenseDraft>() }
    val savings = remember { mutableStateListOf<FinObSavingsDraft>() }
    val assets = remember { mutableStateListOf<FinObAssetDraft>() }
    val liabilities = remember { mutableStateListOf<FinObLiabilityDraft>() }
    var showStep3Errors by remember { mutableStateOf(false) }

    val fullNameErrMsg = stringResource(R.string.fin_ob_full_name_err)

    val snapshot = remember(
        incomes.toList(),
        accounts.toList(),
        expenses.toList(),
        savings.toList(),
        assets.toList(),
        liabilities.toList()
    ) {
        computeFinancialSnapshot(
            incomes = incomes,
            accounts = accounts,
            expenses = expenses,
            savings = savings,
            assets = assets,
            liabilities = liabilities
        )
    }

    fun allocateId(): Int {
        nextId += 1
        return nextId
    }

    fun goBack() {
        focusManager.clearFocus()
        if (currentStep > 1 && !isSaving && !showSuccessOverlay) {
            currentStep -= 1
        }
    }

    fun handleNext(isSkip: Boolean) {
        focusManager.clearFocus()
        when (currentStep) {
            1 -> {
                if (fullName.trim().length < 2) {
                    fullNameError = fullNameErrMsg
                    return
                }
                fullNameError = null
                currentStep = 2
            }
            2 -> {
                if (!isSkip) {
                    val hasInvalid = incomes.any { isInvalidFinObAmount(it.amount) } ||
                        accounts.any { isInvalidFinObAmount(it.balance) }
                    if (hasInvalid) {
                        showStep2Errors = true
                        return
                    }
                }
                showStep2Errors = false
                currentStep = 3
            }
            3 -> {
                if (!isSkip) {
                    val hasInvalid = expenses.any { isInvalidFinObAmount(it.amount) } ||
                        savings.any { isInvalidFinObAmount(it.value) } ||
                        assets.any { isInvalidFinObAmount(it.value) } ||
                        liabilities.any { isInvalidFinObAmount(it.amount) }
                    if (hasInvalid) {
                        showStep3Errors = true
                        return
                    }
                }
                showStep3Errors = false
                currentStep = 4
            }
            4 -> {
                if (isSaving || showSuccessOverlay) return
                isSaving = true
                val payload = buildFinObCompletionPayload(
                    fullName = fullName,
                    countryName = countryName,
                    currencyCode = currencyCode,
                    incomes = incomes,
                    accounts = accounts,
                    expenses = expenses,
                    savings = savings,
                    assets = assets,
                    liabilities = liabilities
                )
                onCompleteOnboarding(
                    payload,
                    {
                        isSaving = false
                        showSuccessOverlay = true
                        scope.launch {
                            delay(1150L)
                            onNavigateHome()
                        }
                    },
                    {
                        isSaving = false
                    }
                )
            }
        }
    }

    BackHandler(enabled = currentStep > 1 && !isSaving && !showSuccessOverlay) {
        goBack()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        FinObAmbientBackground(palette = palette)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .imePadding()
        ) {
            FinObTopBar(
                step = currentStep,
                palette = palette,
                showBack = currentStep > 1,
                showSkip = currentStep == 2 || currentStep == 3,
                onBack = { goBack() },
                onSkip = { handleNext(isSkip = true) },
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .align(Alignment.CenterHorizontally)
            )

            AnimatedContent(
                targetState = currentStep,
                transitionSpec = {
                    val isForward = targetState >= initialState
                    (fadeIn(tween(260, easing = FinObEaseOut)) +
                        slideInHorizontally(tween(280, easing = FinObEaseOut)) {
                            if (isForward) it / 10 else -it / 10
                        })
                        .togetherWith(
                            fadeOut(tween(180, easing = FinObEaseOut)) +
                                slideOutHorizontally(tween(240, easing = FinObEaseOut)) {
                                    if (isForward) -it / 12 else it / 12
                                }
                        )
                },
                label = "fin_ob_step",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { step ->
                val scrollState = rememberScrollState()
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth()) {
                        when (step) {
                            1 -> FinObStep1ProfileScreen(
                                fullName = fullName,
                                fullNameError = fullNameError,
                                countryName = countryName,
                                currencyCode = currencyCode,
                                dateOfBirth = dateOfBirth,
                                palette = palette,
                                onFullNameChange = {
                                    fullName = it.take(50)
                                    if (fullNameError != null) fullNameError = null
                                },
                                onCountrySelect = { opt ->
                                    countryName = opt.name
                                    currencyCode = opt.currencyCode
                                },
                                onCurrencySelect = { currencyCode = it },
                                onDobChange = { dateOfBirth = it }
                            )

                            2 -> FinObStep2IncomeAccountsScreen(
                                currencyCode = currencyCode,
                                incomes = incomes,
                                accounts = accounts,
                                showValidationErrors = showStep2Errors,
                                palette = palette,
                                onAddIncome = {
                                    incomes.add(
                                        FinObIncomeDraft(
                                            id = allocateId(),
                                            source = "Freelancing",
                                            frequency = "Monthly",
                                            amount = ""
                                        )
                                    )
                                },
                                onUpdateIncome = { id, transform ->
                                    val idx = incomes.indexOfFirst { it.id == id }
                                    if (idx >= 0) incomes[idx] = transform(incomes[idx])
                                },
                                onRemoveIncome = { id -> incomes.removeAll { it.id == id } },
                                onAddAccount = {
                                    accounts.add(
                                        FinObAccountDraft(
                                            id = allocateId(),
                                            name = "",
                                            type = "Mobile Wallet",
                                            balance = ""
                                        )
                                    )
                                },
                                onUpdateAccount = { id, transform ->
                                    val idx = accounts.indexOfFirst { it.id == id }
                                    if (idx >= 0) accounts[idx] = transform(accounts[idx])
                                },
                                onRemoveAccount = { id -> accounts.removeAll { it.id == id } }
                            )

                            3 -> FinObStep3PositionScreen(
                                expenses = expenses,
                                savings = savings,
                                assets = assets,
                                liabilities = liabilities,
                                showValidationErrors = showStep3Errors,
                                palette = palette,
                                onAddExpense = {
                                    expenses.add(FinObExpenseDraft(id = allocateId()))
                                },
                                onUpdateExpense = { id, transform ->
                                    val idx = expenses.indexOfFirst { it.id == id }
                                    if (idx >= 0) expenses[idx] = transform(expenses[idx])
                                },
                                onRemoveExpense = { id -> expenses.removeAll { it.id == id } },
                                onAddSavings = {
                                    savings.add(FinObSavingsDraft(id = allocateId()))
                                },
                                onUpdateSavings = { id, transform ->
                                    val idx = savings.indexOfFirst { it.id == id }
                                    if (idx >= 0) savings[idx] = transform(savings[idx])
                                },
                                onRemoveSavings = { id -> savings.removeAll { it.id == id } },
                                onAddAsset = {
                                    assets.add(FinObAssetDraft(id = allocateId()))
                                },
                                onUpdateAsset = { id, transform ->
                                    val idx = assets.indexOfFirst { it.id == id }
                                    if (idx >= 0) assets[idx] = transform(assets[idx])
                                },
                                onRemoveAsset = { id -> assets.removeAll { it.id == id } },
                                onAddLiability = {
                                    liabilities.add(FinObLiabilityDraft(id = allocateId()))
                                },
                                onUpdateLiability = { id, transform ->
                                    val idx = liabilities.indexOfFirst { it.id == id }
                                    if (idx >= 0) liabilities[idx] = transform(liabilities[idx])
                                },
                                onRemoveLiability = { id -> liabilities.removeAll { it.id == id } }
                            )

                            else -> FinObStep4SnapshotScreen(
                                fullName = fullName,
                                countryName = countryName,
                                currencyCode = currencyCode,
                                snapshot = snapshot,
                                palette = palette,
                                onJumpToStep = { target -> currentStep = target.coerceIn(1, 3) }
                            )
                        }
                    }
                }
            }

            FinObStickyFooter(
                primaryLabel = when (currentStep) {
                    3 -> stringResource(R.string.fin_ob_review_cta)
                    4 -> stringResource(R.string.fin_ob_complete_cta)
                    else -> stringResource(R.string.fin_ob_continue)
                },
                loadingLabel = stringResource(R.string.fin_ob_saving_cta),
                isLoading = isSaving,
                primaryEnabled = true,
                palette = palette,
                showEditButton = currentStep == 4,
                onPrimaryClick = { handleNext(isSkip = false) },
                onEditClick = { currentStep = 2 }
            )
        }

        // Confirmation overlay shown briefly before entering Home Dashboard
        AnimatedVisibility(
            visible = showSuccessOverlay,
            enter = fadeIn(tween(240)) + scaleIn(initialScale = 0.94f, animationSpec = tween(260, easing = FinObEaseOut)),
            exit = fadeOut(tween(180))
        ) {
            FinObSuccessConfirmation(palette = palette)
        }
    }
}

@Composable
private fun FinObSuccessConfirmation(palette: FinObThemePalette) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bgBottom.copy(alpha = 0.92f))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 320.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(palette.surfaceElevated)
                .border(1.dp, palette.border, RoundedCornerShape(24.dp))
                .padding(horizontal = 28.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(palette.success, Color(0xFF10B981)))),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(34.dp)
                )
            }
            Text(
                text = stringResource(R.string.fin_ob_success_title),
                color = palette.textPrimary,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 22.sp,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.fin_ob_success_subtitle),
                color = palette.textSecondary,
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}
