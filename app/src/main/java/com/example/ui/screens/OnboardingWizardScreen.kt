package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AccountType
import com.example.data.AuditEngine
import com.example.data.CurrencyOption
import com.example.data.FinancialAccount
import com.example.data.IncomeStreamEntry
import com.example.data.SavingsGoal
import com.example.data.StarterAccounts
import com.example.data.WealthAssetItem
import com.example.ui.components.CtaGradientButton
import com.example.ui.components.GlassCard
import com.example.ui.components.HeroBalanceCard
import com.example.ui.components.XpendAmbientCanvas
import com.example.ui.theme.LedgerTypography
import com.example.ui.theme.LocalXpendColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private data class OnboardingAccountDraft(
    val id: String,
    val name: String,
    val type: AccountType,
    val colorHex: Long,
    val enabled: Boolean,
    val balanceText: String
)

private data class OnboardingAssetDraft(
    val id: String,
    val name: String,
    val category: String,
    val valueText: String
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun OnboardingWizardScreen(
    initialName: String,
    onCompleteOnboarding: (
        fullName: String,
        country: String,
        currencyCode: String,
        timezone: String,
        occupation: String,
        entryModes: List<String>,
        aiConsent: Boolean,
        selectedIncomes: List<String>,
        salaryEmployer: String,
        salaryAmount: Double,
        freelancePlatform: String,
        freelanceAmount: Double,
        accounts: List<FinancialAccount>,
        primaryGoal: SavingsGoal,
        includeKamaiti: Boolean,
        goldValue: Double,
        loanRemaining: Double,
        loadSampleTransactions: Boolean,
        incomeStreams: List<IncomeStreamEntry>,
        wealthAssets: List<WealthAssetItem>
    ) -> Unit
) {
    val xc = LocalXpendColors.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val imeVisible = WindowInsets.isImeVisible

    var step by rememberSaveable { mutableIntStateOf(1) }

    // Step 1 — Empty defaults with clean placeholders
    val cleanInitial = initialName.takeIf { it.isNotBlank() && it != "xpend User" } ?: ""
    var fullName by rememberSaveable { mutableStateOf(cleanInitial) }
    var country by rememberSaveable { mutableStateOf("Pakistan") }
    var currencyCode by rememberSaveable { mutableStateOf("PKR") }
    var timezone by rememberSaveable { mutableStateOf("Asia/Karachi") }
    var occupation by rememberSaveable { mutableStateOf("Salaried Professional") }
    var aiConsent by rememberSaveable { mutableStateOf(true) }
    val entryModes = remember { mutableStateListOf("Manual", "Xpend Chat", "Xpend Voice") }

    // Step 2 — Dynamic income streams (all 5 chips editable) + Dynamic Liquid Accounts
    val incomeSourceTypes = remember { listOf("Salary", "Freelancing", "Business", "Rental", "Pocket Money") }
    val selectedIncomes = remember { mutableStateListOf<String>() }
    val incomeLabels = remember { mutableStateMapOf<String, String>() }
    val incomeAmounts = remember { mutableStateMapOf<String, String>() }

    val accountsList = remember {
        mutableStateListOf(
            *StarterAccounts.blankTemplates.map { acc ->
                OnboardingAccountDraft(
                    id = acc.id,
                    name = acc.name,
                    type = acc.type,
                    colorHex = acc.colorHex,
                    enabled = true,
                    balanceText = ""
                )
            }.toTypedArray()
        )
    }

    var showAccountEditor by remember { mutableStateOf(false) }
    var editingAccountIndex by remember { mutableIntStateOf(-1) }

    // Step 3 — Primary Goal + DatePicker + Collapsible Assets & Liabilities
    var goalName by rememberSaveable { mutableStateOf("") }
    var goalSavedText by rememberSaveable { mutableStateOf("") }
    var goalTargetText by rememberSaveable { mutableStateOf("") }
    var goalDeadline by rememberSaveable { mutableStateOf("") }
    var goalDeadlineNote by rememberSaveable { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }

    var trackAssetsAndPools by rememberSaveable { mutableStateOf(false) }
    var includeKamaiti by rememberSaveable { mutableStateOf(false) }
    var loanRemainingText by rememberSaveable { mutableStateOf("") }
    val wealthAssetsList = remember { mutableStateListOf<OnboardingAssetDraft>() }
    var showAssetEditor by remember { mutableStateOf(false) }
    var editingAssetIndex by remember { mutableIntStateOf(-1) }

    var loadSampleTransactions by rememberSaveable { mutableStateOf(false) }

    var countryExpanded by remember { mutableStateOf(false) }
    var currencyExpanded by remember { mutableStateOf(false) }
    var occupationExpanded by remember { mutableStateOf(false) }

    BackHandler {
        if (imeVisible) {
            keyboardController?.hide()
            focusManager.clearFocus()
        } else if (step > 1) {
            step--
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = xc.inputBg,
        unfocusedContainerColor = xc.inputBg,
        focusedBorderColor = xc.purple,
        unfocusedBorderColor = xc.glassBorderStrong,
        focusedTextColor = xc.textPrimary,
        unfocusedTextColor = xc.textPrimary,
        focusedLabelColor = xc.purple,
        unfocusedLabelColor = xc.textSecondary
    )

    val currency = remember(currencyCode) { CurrencyOption.fromCode(currencyCode) }

    val liquidTotalPkr = accountsList
        .filter { it.enabled }
        .sumOf { AuditEngine.convertToPkr(it.balanceText.toDoubleOrNull() ?: 0.0, currencyCode) }

    val estMonthlyIncomePkr = selectedIncomes.sumOf { src ->
        AuditEngine.convertToPkr(incomeAmounts[src]?.toDoubleOrNull() ?: 0.0, currencyCode)
    }

    XpendAmbientCanvas {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when (step) {
                            1 -> "Step 1 of 3 • Profile"
                            2 -> "Step 2 of 3 • Income & Accounts"
                            else -> "Step 3 of 3 • Goals & Snapshot"
                        },
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = xc.cyan
                    )
                    Text(
                        text = "xpend setup",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = xc.textSecondary
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(xc.textSecondary.copy(alpha = 0.16f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(step / 3f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Brush.horizontalGradient(listOf(xc.purple, xc.mint)))
                    )
                }

                when (step) {
                    1 -> {
                        Text(
                            text = "Personalize your ledger",
                            fontSize = 21.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = xc.textPrimary
                        )
                        Text(
                            text = "Tell xpend where you operate so dashboards & audits adapt to you.",
                            fontSize = 12.sp,
                            color = xc.textSecondary
                        )

                        GlassCard {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                OutlinedTextField(
                                    value = fullName,
                                    onValueChange = { fullName = it.take(40) },
                                    label = { Text("Full Name") },
                                    placeholder = { Text("e.g. Muhammad Ali", color = xc.textMuted) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = fieldColors,
                                    modifier = Modifier.fillMaxWidth().testTag("onboarding_name_input")
                                )

                                ExposedDropdownMenuBox(
                                    expanded = countryExpanded,
                                    onExpandedChange = { countryExpanded = !countryExpanded }
                                ) {
                                    OutlinedTextField(
                                        value = country,
                                        onValueChange = {},
                                        readOnly = true,
                                        label = { Text("Country") },
                                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = countryExpanded) },
                                        shape = RoundedCornerShape(14.dp),
                                        colors = fieldColors,
                                        modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    )
                                    ExposedDropdownMenu(
                                        expanded = countryExpanded,
                                        onDismissRequest = { countryExpanded = false }
                                    ) {
                                        listOf(
                                            Triple("Pakistan", "PKR", "Asia/Karachi"),
                                            Triple("United Arab Emirates", "AED", "Asia/Dubai"),
                                            Triple("United Kingdom", "GBP", "Europe/London"),
                                            Triple("United States", "USD", "America/New_York"),
                                            Triple("India", "INR", "Asia/Kolkata")
                                        ).forEach { (cName, cCurr, cTz) ->
                                            DropdownMenuItem(
                                                text = { Text(cName) },
                                                onClick = {
                                                    country = cName
                                                    currencyCode = cCurr
                                                    timezone = cTz
                                                    countryExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }

                                ExposedDropdownMenuBox(
                                    expanded = currencyExpanded,
                                    onExpandedChange = { currencyExpanded = !currencyExpanded }
                                ) {
                                    OutlinedTextField(
                                        value = currency.displayName,
                                        onValueChange = {},
                                        readOnly = true,
                                        label = { Text("Primary Currency") },
                                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = currencyExpanded) },
                                        shape = RoundedCornerShape(14.dp),
                                        colors = fieldColors,
                                        modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    )
                                    ExposedDropdownMenu(
                                        expanded = currencyExpanded,
                                        onDismissRequest = { currencyExpanded = false }
                                    ) {
                                        CurrencyOption.entries.forEach { opt ->
                                            DropdownMenuItem(
                                                text = { Text(opt.displayName) },
                                                onClick = {
                                                    currencyCode = opt.code
                                                    currencyExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }

                                ExposedDropdownMenuBox(
                                    expanded = occupationExpanded,
                                    onExpandedChange = { occupationExpanded = !occupationExpanded }
                                ) {
                                    OutlinedTextField(
                                        value = occupation,
                                        onValueChange = {},
                                        readOnly = true,
                                        label = { Text("Primary Role / Occupation") },
                                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = occupationExpanded) },
                                        shape = RoundedCornerShape(14.dp),
                                        colors = fieldColors,
                                        modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    )
                                    ExposedDropdownMenu(
                                        expanded = occupationExpanded,
                                        onDismissRequest = { occupationExpanded = false }
                                    ) {
                                        listOf(
                                            "Salaried Professional",
                                            "Freelancer / Remote Consultant",
                                            "Business Owner / Trader",
                                            "Student / Part-Time",
                                            "Household Finance Manager"
                                        ).forEach { role ->
                                            DropdownMenuItem(
                                                text = { Text(role) },
                                                onClick = {
                                                    occupation = role
                                                    occupationExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }

                                Text("Preferred Logging Modes", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = xc.textSecondary)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf("Manual", "Xpend Chat", "Xpend Voice").forEach { mode ->
                                        val checked = mode in entryModes
                                        FilterChip(
                                            selected = checked,
                                            onClick = {
                                                if (checked && entryModes.size > 1) entryModes.remove(mode)
                                                else if (!checked) entryModes.add(mode)
                                            },
                                            label = { Text(mode, fontSize = 11.5.sp) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = xc.purple.copy(alpha = 0.22f),
                                                selectedLabelColor = xc.textPrimary
                                            )
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                                        Text("Xpend Smart Draft Parsing", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = xc.textPrimary)
                                        Text(
                                            "Xpend parses chat & voice into reviewable drafts; you always confirm before posting.",
                                            fontSize = 10.5.sp,
                                            color = xc.textSecondary
                                        )
                                    }
                                    Switch(
                                        checked = aiConsent,
                                        onCheckedChange = { aiConsent = it },
                                        colors = SwitchDefaults.colors(checkedTrackColor = xc.mint)
                                    )
                                }
                            }
                        }

                        CtaGradientButton(
                            text = "Continue to Accounts →",
                            onClick = { step = 2 },
                            modifier = Modifier.fillMaxWidth().testTag("onboarding_next_1")
                        )
                    }

                    2 -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Income streams & liquid wallets",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = xc.textPrimary
                                )
                                Text(
                                    text = "Add your income streams and accounts, or skip for later.",
                                    fontSize = 12.sp,
                                    color = xc.textSecondary
                                )
                            }
                            TextButton(
                                onClick = { step = 3 },
                                modifier = Modifier.testTag("onboarding_skip_2")
                            ) {
                                Text("Skip", fontWeight = FontWeight.Bold, color = xc.cyan)
                            }
                        }

                        GlassCard {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Income Sources (Tap any to enter details)", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = xc.mint)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    incomeSourceTypes.forEach { src ->
                                        val active = src in selectedIncomes
                                        FilterChip(
                                            selected = active,
                                            onClick = {
                                                if (active) selectedIncomes.remove(src)
                                                else selectedIncomes.add(src)
                                            },
                                            label = { Text(src, fontSize = 11.sp) }
                                        )
                                    }
                                }

                                selectedIncomes.forEach { src ->
                                    val labelTitle = when (src) {
                                        "Salary" -> "Employer"
                                        "Freelancing" -> "Client / Platform"
                                        "Business" -> "Business / Shop"
                                        "Rental" -> "Property / Unit"
                                        else -> "Source Note"
                                    }
                                    val labelHint = when (src) {
                                        "Salary" -> "e.g. Acme Tech"
                                        "Freelancing" -> "e.g. Upwork"
                                        "Business" -> "e.g. Retail Store"
                                        "Rental" -> "e.g. Apartment 2B"
                                        else -> "e.g. Allowance"
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = incomeLabels[src] ?: "",
                                            onValueChange = { incomeLabels[src] = it.take(48) },
                                            label = { Text(labelTitle) },
                                            placeholder = { Text(labelHint, color = xc.textMuted, fontSize = 11.sp) },
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            colors = fieldColors,
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedTextField(
                                            value = incomeAmounts[src] ?: "",
                                            onValueChange = { value ->
                                                incomeAmounts[src] = value.filter { ch -> ch.isDigit() || ch == '.' }
                                            },
                                            label = { Text("Monthly (${currency.code})") },
                                            placeholder = { Text("e.g. 50000", color = xc.textMuted, fontSize = 11.sp) },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = fieldColors,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }

                        GlassCard {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Liquid Accounts (${currency.code})",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = xc.cyan
                                    )
                                    TextButton(
                                        onClick = {
                                            editingAccountIndex = -1
                                            showAccountEditor = true
                                        },
                                        modifier = Modifier.testTag("onboarding_add_account_button")
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = xc.mint)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Add", fontWeight = FontWeight.Bold, color = xc.mint)
                                    }
                                }

                                accountsList.forEachIndexed { index, acc ->
                                    AccountSetupRow(
                                        name = acc.name,
                                        typeLabel = acc.type.label,
                                        enabled = acc.enabled,
                                        onEnabledChange = { isChecked ->
                                            accountsList[index] = acc.copy(enabled = isChecked)
                                        },
                                        amountText = acc.balanceText,
                                        onAmountChange = { nextBal ->
                                            accountsList[index] = acc.copy(balanceText = nextBal)
                                        },
                                        onEdit = {
                                            editingAccountIndex = index
                                            showAccountEditor = true
                                        },
                                        onDelete = {
                                            if (accountsList.size > 1) {
                                                accountsList.removeAt(index)
                                            }
                                        },
                                        canDelete = accountsList.size > 1,
                                        fieldColors = fieldColors
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            GlassCard(
                                modifier = Modifier.weight(1f),
                                cornerRadius = 16.dp,
                                contentPadding = PaddingValues(vertical = 13.dp),
                                onClick = { step = 1 }
                            ) {
                                Text("← Back", fontWeight = FontWeight.Bold, color = xc.textPrimary, modifier = Modifier.align(Alignment.CenterHorizontally))
                            }
                            CtaGradientButton(
                                text = "Step 3: Goals →",
                                onClick = { step = 3 },
                                modifier = Modifier.weight(1.4f).testTag("onboarding_next_2")
                            )
                        }
                    }

                    else -> {
                        Text(
                            text = "Goals, Assets & Launch",
                            fontSize = 21.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = xc.textPrimary
                        )

                        HeroBalanceCard {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("INITIAL SNAPSHOT PREVIEW", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = xc.mint)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text("Opening Liquidity", fontSize = 11.sp, color = xc.textSecondary)
                                        Text(AuditEngine.formatMoney(liquidTotalPkr, currency), style = LedgerTypography.cardAmount, color = xc.textPrimary)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("Est. Monthly Income", fontSize = 11.sp, color = xc.textSecondary)
                                        Text(AuditEngine.formatMoney(estMonthlyIncomePkr, currency), style = LedgerTypography.cardAmount, color = xc.mint)
                                    }
                                }
                            }
                        }

                        GlassCard {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Primary Savings Goal", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = xc.purple)
                                OutlinedTextField(
                                    value = goalName,
                                    onValueChange = { goalName = it.take(48) },
                                    label = { Text("Goal Name") },
                                    placeholder = { Text("e.g. Emergency Reserve", color = xc.textMuted) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = fieldColors,
                                    modifier = Modifier.fillMaxWidth().testTag("onboarding_goal_name")
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = goalSavedText,
                                        onValueChange = { goalSavedText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                        label = { Text("Saved (${currency.code})") },
                                        placeholder = { Text("e.g. 50000", color = xc.textMuted, fontSize = 11.sp) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = fieldColors,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = goalTargetText,
                                        onValueChange = { goalTargetText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                        label = { Text("Target (${currency.code})") },
                                        placeholder = { Text("e.g. 500000", color = xc.textMuted, fontSize = 11.sp) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = fieldColors,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                OutlinedTextField(
                                    value = goalDeadline,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Target Deadline") },
                                    placeholder = { Text("Tap calendar to pick target date", color = xc.textMuted) },
                                    trailingIcon = {
                                        IconButton(onClick = { showDatePicker = true }) {
                                            Icon(Icons.Rounded.CalendarMonth, contentDescription = "Pick deadline date", tint = xc.cyan)
                                        }
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = fieldColors,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { showDatePicker = true }
                                )
                                OutlinedTextField(
                                    value = goalDeadlineNote,
                                    onValueChange = { goalDeadlineNote = it.take(80) },
                                    label = { Text("Deadline Note (Optional)") },
                                    placeholder = { Text("e.g. Target by year-end bonus", color = xc.textMuted) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = fieldColors,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        GlassCard {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                        Text("Assets, Kamaiti & Loans", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = xc.textPrimary)
                                        Text(
                                            "Toggle on to add Gold, Crypto, Stocks, Kamaiti, or active loans",
                                            fontSize = 10.5.sp,
                                            color = xc.textSecondary
                                        )
                                    }
                                    Switch(
                                        checked = trackAssetsAndPools,
                                        onCheckedChange = { trackAssetsAndPools = it },
                                        colors = SwitchDefaults.colors(checkedTrackColor = xc.mint)
                                    )
                                }

                                AnimatedVisibility(visible = trackAssetsAndPools) {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(xc.glassSubtle)
                                                .padding(horizontal = 10.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                                Text("Active Kamaiti Pool", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = xc.textPrimary)
                                                Text("Include community committee savings in Net Worth", fontSize = 10.sp, color = xc.textSecondary)
                                            }
                                            Switch(
                                                checked = includeKamaiti,
                                                onCheckedChange = { includeKamaiti = it },
                                                colors = SwitchDefaults.colors(checkedTrackColor = xc.mint)
                                            )
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Assets & Holdings", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = xc.mint)
                                            TextButton(
                                                onClick = {
                                                    editingAssetIndex = -1
                                                    showAssetEditor = true
                                                },
                                                modifier = Modifier.testTag("onboarding_add_asset_button")
                                            ) {
                                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = xc.mint)
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Add Asset", fontWeight = FontWeight.Bold, color = xc.mint)
                                            }
                                        }

                                        if (wealthAssetsList.isEmpty()) {
                                            Text(
                                                text = "No assets added yet. Tap + Add Asset for Gold, Crypto, Stocks, or Property.",
                                                fontSize = 11.sp,
                                                color = xc.textMuted
                                            )
                                        } else {
                                            wealthAssetsList.forEachIndexed { idx, asset ->
                                                var menuOpen by remember { mutableStateOf(false) }
                                                val valPkr = AuditEngine.convertToPkr(asset.valueText.toDoubleOrNull() ?: 0.0, currencyCode)
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(xc.glassSubtle)
                                                        .padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(asset.name, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = xc.textPrimary)
                                                        Text(asset.category, fontSize = 10.sp, color = xc.cyan)
                                                    }
                                                    Text(
                                                        AuditEngine.formatMoney(valPkr, currency),
                                                        style = LedgerTypography.rowAmount,
                                                        fontWeight = FontWeight.Bold,
                                                        color = xc.mint
                                                    )
                                                    Box {
                                                        IconButton(onClick = { menuOpen = true }) {
                                                            Icon(Icons.Rounded.MoreVert, contentDescription = "Asset actions", tint = xc.textSecondary)
                                                        }
                                                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                                                            DropdownMenuItem(
                                                                text = { Text("Edit") },
                                                                onClick = {
                                                                    menuOpen = false
                                                                    editingAssetIndex = idx
                                                                    showAssetEditor = true
                                                                }
                                                            )
                                                            DropdownMenuItem(
                                                                text = { Text("Delete", color = xc.rose) },
                                                                onClick = {
                                                                    menuOpen = false
                                                                    wealthAssetsList.removeAt(idx)
                                                                }
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        OutlinedTextField(
                                            value = loanRemainingText,
                                            onValueChange = { loanRemainingText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                            label = { Text("Loans Remaining (${currency.code})") },
                                            placeholder = { Text("e.g. 75000", color = xc.textMuted) },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = fieldColors,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(xc.glassSubtle)
                                        .clickable { loadSampleTransactions = !loadSampleTransactions }
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = loadSampleTransactions,
                                        onCheckedChange = { loadSampleTransactions = it },
                                        colors = CheckboxDefaults.colors(checkedColor = xc.mint)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Load Rich 2025–2026 Audit Sample Dataset",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = xc.textPrimary
                                        )
                                        Text(
                                            text = "Optional: load sample records instead of starting with a clean ledger",
                                            fontSize = 10.5.sp,
                                            color = xc.textSecondary
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            GlassCard(
                                modifier = Modifier.weight(1f),
                                cornerRadius = 16.dp,
                                contentPadding = PaddingValues(vertical = 13.dp),
                                onClick = { step = 2 }
                            ) {
                                Text("← Back", fontWeight = FontWeight.Bold, color = xc.textPrimary, modifier = Modifier.align(Alignment.CenterHorizontally))
                            }
                            CtaGradientButton(
                                text = "🚀 Launch My Dashboard",
                                onClick = {
                                    val accList = accountsList
                                        .filter { it.enabled }
                                        .mapIndexed { idx, acc ->
                                            FinancialAccount(
                                                id = acc.id,
                                                name = acc.name.trim().ifEmpty { "Account ${idx + 1}" },
                                                type = acc.type,
                                                openingBalance = AuditEngine.convertToPkr(acc.balanceText.toDoubleOrNull() ?: 0.0, currencyCode),
                                                colorHex = acc.colorHex,
                                                enabled = true,
                                                sortOrder = (idx + 1).toLong()
                                            )
                                        }
                                        .ifEmpty {
                                            listOf(
                                                FinancialAccount("acc-cash", "Cash in Wallet", AccountType.CASH, 0.0, 0xFFFBBF24L, true, 1L)
                                            )
                                        }

                                    val cleanGoalName = goalName.trim()
                                    val goalSaved = AuditEngine.convertToPkr(goalSavedText.toDoubleOrNull() ?: 0.0, currencyCode)
                                    val goalTarget = AuditEngine.convertToPkr(goalTargetText.toDoubleOrNull() ?: 0.0, currencyCode)
                                    val goal = SavingsGoal(
                                        id = "goal-${UUID.randomUUID().toString().take(6)}",
                                        name = cleanGoalName,
                                        savedAmount = goalSaved,
                                        targetAmount = if (cleanGoalName.isNotEmpty() && goalTarget <= 0.0) maxOf(goalSaved, 1000.0) else goalTarget,
                                        deadline = goalDeadline.trim(),
                                        deadlineNote = goalDeadlineNote.trim()
                                    )

                                    val streams = selectedIncomes.map { src ->
                                        IncomeStreamEntry(
                                            type = src,
                                            label = incomeLabels[src]?.trim().orEmpty(),
                                            monthlyAmount = AuditEngine.convertToPkr(incomeAmounts[src]?.toDoubleOrNull() ?: 0.0, currencyCode)
                                        )
                                    }

                                    val salaryStream = streams.firstOrNull { it.type == "Salary" }
                                    val freelanceStream = streams.firstOrNull { it.type == "Freelancing" }

                                    val assets = if (trackAssetsAndPools) {
                                        wealthAssetsList.map { item ->
                                            WealthAssetItem(
                                                id = item.id,
                                                name = item.name,
                                                category = item.category,
                                                valuePkr = AuditEngine.convertToPkr(item.valueText.toDoubleOrNull() ?: 0.0, currencyCode)
                                            )
                                        }
                                    } else {
                                        emptyList()
                                    }

                                    val loansPkr = if (trackAssetsAndPools) {
                                        AuditEngine.convertToPkr(loanRemainingText.toDoubleOrNull() ?: 0.0, currencyCode)
                                    } else {
                                        0.0
                                    }

                                    onCompleteOnboarding(
                                        fullName.trim().ifBlank { "xpend User" },
                                        country,
                                        currencyCode,
                                        timezone,
                                        occupation,
                                        entryModes.toList(),
                                        aiConsent,
                                        selectedIncomes.toList(),
                                        salaryStream?.label.orEmpty(),
                                        salaryStream?.monthlyAmount ?: 0.0,
                                        freelanceStream?.label.orEmpty(),
                                        freelanceStream?.monthlyAmount ?: 0.0,
                                        accList,
                                        goal,
                                        trackAssetsAndPools && includeKamaiti,
                                        0.0,
                                        loansPkr,
                                        loadSampleTransactions,
                                        streams,
                                        assets
                                    )
                                },
                                modifier = Modifier.weight(1.5f).testTag("onboarding_launch_button")
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            goalDeadline = SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date(millis))
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Set Date", fontWeight = FontWeight.Bold, color = xc.mint)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showAccountEditor) {
        val editing = if (editingAccountIndex in accountsList.indices) accountsList[editingAccountIndex] else null
        var accName by remember(editingAccountIndex) { mutableStateOf(editing?.name ?: "") }
        var accType by remember(editingAccountIndex) { mutableStateOf(editing?.type ?: AccountType.BANK) }
        var accBal by remember(editingAccountIndex) { mutableStateOf(editing?.balanceText ?: "") }

        AlertDialog(
            onDismissRequest = { showAccountEditor = false },
            title = { Text(if (editing == null) "Add Liquid Account" else "Edit Account", fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = accName,
                        onValueChange = { accName = it.take(36) },
                        label = { Text("Account Name") },
                        placeholder = { Text("e.g. Meezan Bank / Wallet", color = xc.textMuted) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AccountType.entries.forEach { t ->
                            FilterChip(
                                selected = accType == t,
                                onClick = { accType = t },
                                label = { Text(t.label, fontSize = 11.sp) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = accBal,
                        onValueChange = { accBal = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Opening Balance (${currency.code})") },
                        placeholder = { Text("e.g. 25000", color = xc.textMuted) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val cleanName = accName.trim().ifEmpty { "${accType.label} Account" }
                        val colorHex = when (accType) {
                            AccountType.BANK -> 0xFF10E584L
                            AccountType.WALLET -> 0xFF38BDF8L
                            AccountType.CASH -> 0xFFFBBF24L
                            AccountType.SAVINGS -> 0xFF8B5CF6L
                        }
                        if (editing != null && editingAccountIndex in accountsList.indices) {
                            accountsList[editingAccountIndex] = editing.copy(
                                name = cleanName,
                                type = accType,
                                colorHex = colorHex,
                                balanceText = accBal
                            )
                        } else {
                            accountsList.add(
                                OnboardingAccountDraft(
                                    id = "acc-${UUID.randomUUID().toString().take(8)}",
                                    name = cleanName,
                                    type = accType,
                                    colorHex = colorHex,
                                    enabled = true,
                                    balanceText = accBal
                                )
                            )
                        }
                        showAccountEditor = false
                    }
                ) {
                    Text("Save", fontWeight = FontWeight.Bold, color = xc.mint)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAccountEditor = false }) { Text("Cancel") }
            }
        )
    }

    if (showAssetEditor) {
        val editing = if (editingAssetIndex in wealthAssetsList.indices) wealthAssetsList[editingAssetIndex] else null
        var assetName by remember(editingAssetIndex) { mutableStateOf(editing?.name ?: "") }
        var assetCat by remember(editingAssetIndex) { mutableStateOf(editing?.category ?: "24K Gold") }
        var assetVal by remember(editingAssetIndex) { mutableStateOf(editing?.valueText ?: "") }

        AlertDialog(
            onDismissRequest = { showAssetEditor = false },
            title = { Text(if (editing == null) "Add Asset" else "Edit Asset", fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = assetName,
                        onValueChange = { assetName = it.take(40) },
                        label = { Text("Asset Name") },
                        placeholder = { Text("e.g. Gold Biscuits / BTC / PSX", color = xc.textMuted) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("24K Gold", "Crypto", "Stocks", "Property", "Other").forEach { cat ->
                            FilterChip(
                                selected = assetCat == cat,
                                onClick = { assetCat = cat },
                                label = { Text(cat, fontSize = 11.sp) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = assetVal,
                        onValueChange = { assetVal = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Estimated Value (${currency.code})") },
                        placeholder = { Text("e.g. 150000", color = xc.textMuted) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val cleanName = assetName.trim().ifEmpty { assetCat }
                        if (editing != null && editingAssetIndex in wealthAssetsList.indices) {
                            wealthAssetsList[editingAssetIndex] = editing.copy(
                                name = cleanName,
                                category = assetCat,
                                valueText = assetVal
                            )
                        } else {
                            wealthAssetsList.add(
                                OnboardingAssetDraft(
                                    id = "asset-${UUID.randomUUID().toString().take(8)}",
                                    name = cleanName,
                                    category = assetCat,
                                    valueText = assetVal
                                )
                            )
                        }
                        showAssetEditor = false
                    }
                ) {
                    Text("Save", fontWeight = FontWeight.Bold, color = xc.mint)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAssetEditor = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun AccountSetupRow(
    name: String,
    typeLabel: String,
    enabled: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    amountText: String,
    onAmountChange: (String) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    canDelete: Boolean,
    fieldColors: androidx.compose.material3.TextFieldColors
) {
    val xc = LocalXpendColors.current
    var menuOpen by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(xc.glassSubtle)
            .padding(start = 6.dp, top = 6.dp, bottom = 6.dp, end = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Checkbox(
            checked = enabled,
            onCheckedChange = onEnabledChange,
            colors = CheckboxDefaults.colors(checkedColor = xc.mint)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = name,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (enabled) xc.textPrimary else xc.textMuted
            )
            Text(
                text = typeLabel,
                fontSize = 9.5.sp,
                color = xc.cyan
            )
        }
        if (enabled) {
            OutlinedTextField(
                value = amountText,
                onValueChange = { onAmountChange(it.filter { ch -> ch.isDigit() || ch == '.' }) },
                placeholder = { Text("0", color = xc.textMuted) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(10.dp),
                colors = fieldColors,
                modifier = Modifier.width(104.dp)
            )
        }
        Box {
            IconButton(onClick = { menuOpen = true }) {
                Icon(Icons.Rounded.MoreVert, contentDescription = "Account options", tint = xc.textSecondary)
            }
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                DropdownMenuItem(
                    text = { Text("Edit") },
                    onClick = {
                        menuOpen = false
                        onEdit()
                    }
                )
                if (canDelete) {
                    DropdownMenuItem(
                        text = { Text("Delete", color = xc.rose) },
                        onClick = {
                            menuOpen = false
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}
