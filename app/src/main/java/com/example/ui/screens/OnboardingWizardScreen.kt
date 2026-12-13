package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.data.SavingsGoal
import com.example.ui.components.CtaGradientButton
import com.example.ui.components.GlassCard
import com.example.ui.components.HeroBalanceCard
import com.example.ui.components.XpendAmbientCanvas
import com.example.ui.theme.LedgerTypography
import com.example.ui.theme.LocalXpendColors
import java.util.UUID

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
        loadSampleTransactions: Boolean
    ) -> Unit
) {
    val xc = LocalXpendColors.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val imeVisible = WindowInsets.isImeVisible

    var step by rememberSaveable { mutableIntStateOf(1) }

    // Step 1
    var fullName by rememberSaveable { mutableStateOf(initialName.ifBlank { "Ahsan Raza" }) }
    var country by rememberSaveable { mutableStateOf("Pakistan") }
    var currencyCode by rememberSaveable { mutableStateOf("PKR") }
    var timezone by rememberSaveable { mutableStateOf("Asia/Karachi") }
    var occupation by rememberSaveable { mutableStateOf("Salaried Professional") }
    var aiConsent by rememberSaveable { mutableStateOf(true) }
    val entryModes = remember { mutableStateListOf("Manual", "AI Chat", "AI Voice") }

    // Step 2
    val selectedIncomes = remember { mutableStateListOf("Salary", "Freelancing") }
    var salaryEmployer by rememberSaveable { mutableStateOf("Systems Limited") }
    var salaryAmountText by rememberSaveable { mutableStateOf("185000") }
    var freelancePlatform by rememberSaveable { mutableStateOf("Global Client Retainer") }
    var freelanceAmountText by rememberSaveable { mutableStateOf("65000") }

    var meezanEnabled by rememberSaveable { mutableStateOf(true) }
    var meezanBalText by rememberSaveable { mutableStateOf("165000") }
    var sadapayEnabled by rememberSaveable { mutableStateOf(true) }
    var sadapayBalText by rememberSaveable { mutableStateOf("42500") }
    var cashEnabled by rememberSaveable { mutableStateOf(true) }
    var cashBalText by rememberSaveable { mutableStateOf("18000") }
    var savingsEnabled by rememberSaveable { mutableStateOf(true) }
    var savingsBalText by rememberSaveable { mutableStateOf("110000") }

    // Step 3
    var goalName by rememberSaveable { mutableStateOf("Emergency Reserve (6 Months)") }
    var goalSavedText by rememberSaveable { mutableStateOf("340000") }
    var goalTargetText by rememberSaveable { mutableStateOf("500000") }
    var goalDeadline by rememberSaveable { mutableStateOf("Jun 2027") }
    var includeKamaiti by rememberSaveable { mutableStateOf(true) }
    var goldValueText by rememberSaveable { mutableStateOf("195000") }
    var loanRemainingText by rememberSaveable { mutableStateOf("75000") }
    var loadSampleTransactions by rememberSaveable { mutableStateOf(true) }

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

    val liquidTotalPkr = remember(
        meezanEnabled, meezanBalText, sadapayEnabled, sadapayBalText,
        cashEnabled, cashBalText, savingsEnabled, savingsBalText, currencyCode
    ) {
        val m = if (meezanEnabled) AuditEngine.convertToPkr(meezanBalText.toDoubleOrNull() ?: 0.0, currencyCode) else 0.0
        val s = if (sadapayEnabled) AuditEngine.convertToPkr(sadapayBalText.toDoubleOrNull() ?: 0.0, currencyCode) else 0.0
        val c = if (cashEnabled) AuditEngine.convertToPkr(cashBalText.toDoubleOrNull() ?: 0.0, currencyCode) else 0.0
        val sv = if (savingsEnabled) AuditEngine.convertToPkr(savingsBalText.toDoubleOrNull() ?: 0.0, currencyCode) else 0.0
        m + s + c + sv
    }
    val estMonthlyIncomePkr = remember(selectedIncomes.toList(), salaryAmountText, freelanceAmountText, currencyCode) {
        val sal = if ("Salary" in selectedIncomes) AuditEngine.convertToPkr(salaryAmountText.toDoubleOrNull() ?: 0.0, currencyCode) else 0.0
        val fl = if ("Freelancing" in selectedIncomes) AuditEngine.convertToPkr(freelanceAmountText.toDoubleOrNull() ?: 0.0, currencyCode) else 0.0
        sal + fl
    }

    XpendAmbientCanvas {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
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
                                    listOf("Manual", "AI Chat", "AI Voice").forEach { mode ->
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
                                        Text("Gemini AI Draft Parsing", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = xc.textPrimary)
                                        Text(
                                            "AI parses chat/voice into reviewable drafts; you always confirm before posting.",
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
                        Text(
                            text = "Income streams & liquid wallets",
                            fontSize = 21.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = xc.textPrimary
                        )
                        Text(
                            text = "Select recurring cashflows and opening balances for accurate tracking.",
                            fontSize = 12.sp,
                            color = xc.textSecondary
                        )

                        GlassCard {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Income Sources", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = xc.mint)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf("Salary", "Freelancing", "Business", "Rental", "Pocket Money").forEach { src ->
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

                                if ("Salary" in selectedIncomes) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = salaryEmployer,
                                            onValueChange = { salaryEmployer = it },
                                            label = { Text("Employer") },
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            colors = fieldColors,
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedTextField(
                                            value = salaryAmountText,
                                            onValueChange = { salaryAmountText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                            label = { Text("Monthly (${currency.code})") },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = fieldColors,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                                if ("Freelancing" in selectedIncomes) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = freelancePlatform,
                                            onValueChange = { freelancePlatform = it },
                                            label = { Text("Client / Platform") },
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            colors = fieldColors,
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedTextField(
                                            value = freelanceAmountText,
                                            onValueChange = { freelanceAmountText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                            label = { Text("Monthly (${currency.code})") },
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
                                Text("Liquid Accounts (${currency.code} opening balances)", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = xc.cyan)
                                AccountSetupRow("Meezan Bank Current", meezanEnabled, { meezanEnabled = it }, meezanBalText, { meezanBalText = it }, fieldColors)
                                AccountSetupRow("SadaPay Wallet", sadapayEnabled, { sadapayEnabled = it }, sadapayBalText, { sadapayBalText = it }, fieldColors)
                                AccountSetupRow("Cash in Wallet", cashEnabled, { cashEnabled = it }, cashBalText, { cashBalText = it }, fieldColors)
                                AccountSetupRow("Emergency Savings Pot", savingsEnabled, { savingsEnabled = it }, savingsBalText, { savingsBalText = it }, fieldColors)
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
                            text = "Goals, Kamaiti & Launch",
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
                                    onValueChange = { goalName = it },
                                    label = { Text("Goal Name") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = fieldColors,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = goalSavedText,
                                        onValueChange = { goalSavedText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                        label = { Text("Saved (${currency.code})") },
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
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = fieldColors,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                OutlinedTextField(
                                    value = goalDeadline,
                                    onValueChange = { goalDeadline = it },
                                    label = { Text("Target Deadline") },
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
                                        Text("Active Kamaiti Pool", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = xc.textPrimary)
                                        Text("Include rotating community savings receivable in Net Worth", fontSize = 10.5.sp, color = xc.textSecondary)
                                    }
                                    Switch(
                                        checked = includeKamaiti,
                                        onCheckedChange = { includeKamaiti = it },
                                        colors = SwitchDefaults.colors(checkedTrackColor = xc.mint)
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = goldValueText,
                                        onValueChange = { goldValueText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                        label = { Text("24K Gold (${currency.code})") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = fieldColors,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = loanRemainingText,
                                        onValueChange = { loanRemainingText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                        label = { Text("Loans (${currency.code})") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = fieldColors,
                                        modifier = Modifier.weight(1f)
                                    )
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
                                            text = "Recommended to test Monthly/Yearly Audits & CSV exports right away",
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
                                    val accList = mutableListOf<FinancialAccount>()
                                    if (meezanEnabled) {
                                        accList += FinancialAccount(
                                            "acc-meezan", "Meezan Bank Current", AccountType.BANK,
                                            AuditEngine.convertToPkr(meezanBalText.toDoubleOrNull() ?: 0.0, currencyCode),
                                            0xFF10E584L, true, 1L
                                        )
                                    }
                                    if (sadapayEnabled) {
                                        accList += FinancialAccount(
                                            "acc-sadapay", "SadaPay Wallet", AccountType.WALLET,
                                            AuditEngine.convertToPkr(sadapayBalText.toDoubleOrNull() ?: 0.0, currencyCode),
                                            0xFF38BDF8L, true, 2L
                                        )
                                    }
                                    if (cashEnabled) {
                                        accList += FinancialAccount(
                                            "acc-cash", "Cash in Wallet", AccountType.CASH,
                                            AuditEngine.convertToPkr(cashBalText.toDoubleOrNull() ?: 0.0, currencyCode),
                                            0xFFFBBF24L, true, 3L
                                        )
                                    }
                                    if (savingsEnabled) {
                                        accList += FinancialAccount(
                                            "acc-savings", "Emergency Savings Pot", AccountType.SAVINGS,
                                            AuditEngine.convertToPkr(savingsBalText.toDoubleOrNull() ?: 0.0, currencyCode),
                                            0xFF8B5CF6L, true, 4L
                                        )
                                    }
                                    if (accList.isEmpty()) {
                                        accList += FinancialAccount("acc-cash", "Cash in Wallet", AccountType.CASH, 0.0, 0xFFFBBF24L, true, 1L)
                                    }

                                    val goal = SavingsGoal(
                                        id = "goal-${UUID.randomUUID().toString().take(6)}",
                                        name = goalName.ifBlank { "Emergency Reserve" },
                                        savedAmount = AuditEngine.convertToPkr(goalSavedText.toDoubleOrNull() ?: 0.0, currencyCode),
                                        targetAmount = AuditEngine.convertToPkr(goalTargetText.toDoubleOrNull() ?: 500000.0, currencyCode).coerceAtLeast(1000.0),
                                        deadline = goalDeadline.ifBlank { "Dec 2027" }
                                    )

                                    onCompleteOnboarding(
                                        fullName.ifBlank { "xpend User" },
                                        country,
                                        currencyCode,
                                        timezone,
                                        occupation,
                                        entryModes.toList(),
                                        aiConsent,
                                        selectedIncomes.toList(),
                                        salaryEmployer.ifBlank { "Employer" },
                                        AuditEngine.convertToPkr(salaryAmountText.toDoubleOrNull() ?: 0.0, currencyCode),
                                        freelancePlatform.ifBlank { "Freelancing" },
                                        AuditEngine.convertToPkr(freelanceAmountText.toDoubleOrNull() ?: 0.0, currencyCode),
                                        accList,
                                        goal,
                                        includeKamaiti,
                                        AuditEngine.convertToPkr(goldValueText.toDoubleOrNull() ?: 0.0, currencyCode),
                                        AuditEngine.convertToPkr(loanRemainingText.toDoubleOrNull() ?: 0.0, currencyCode),
                                        loadSampleTransactions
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
}

@Composable
private fun AccountSetupRow(
    name: String,
    enabled: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    amountText: String,
    onAmountChange: (String) -> Unit,
    fieldColors: androidx.compose.material3.TextFieldColors
) {
    val xc = LocalXpendColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(xc.glassSubtle)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Checkbox(
            checked = enabled,
            onCheckedChange = onEnabledChange,
            colors = CheckboxDefaults.colors(checkedColor = xc.mint)
        )
        Text(
            text = name,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (enabled) xc.textPrimary else xc.textMuted,
            modifier = Modifier.weight(1f)
        )
        if (enabled) {
            OutlinedTextField(
                value = amountText,
                onValueChange = { onAmountChange(it.filter { ch -> ch.isDigit() || ch == '.' }) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(10.dp),
                colors = fieldColors,
                modifier = Modifier.width(116.dp)
            )
        }
    }
}
