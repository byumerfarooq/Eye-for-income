package com.example.ui.sheets

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AuditEngine
import com.example.data.CurrencyOption
import com.example.data.DateUtils
import com.example.data.EntryType
import com.example.data.FinanceCategory
import com.example.data.FinanceTransaction
import com.example.data.FinancialAccount
import com.example.data.PaymentMethod
import com.example.data.RecurringBill
import com.example.data.TxStatus
import com.example.data.XpendTxType
import com.example.ui.components.CtaGradientButton
import com.example.ui.components.GlassCard
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LedgerTypography
import com.example.ui.theme.LocalXpendColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddFinancialEventSheet(
    onDismiss: () -> Unit,
    onSelectManual: () -> Unit,
    onSelectAiChat: () -> Unit,
    onSelectAiVoice: () -> Unit
) {
    val xc = LocalXpendColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = xc.glassElevated
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Add Financial Event", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = xc.textPrimary)
            Text("Choose how you want to record this transaction.", fontSize = 12.sp, color = xc.textSecondary)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                EventChoiceCard("✍️", "Manual", "Full Ledger Form", xc.mint, Modifier.weight(1f).testTag("add_mode_manual")) {
                    onSelectManual()
                }
                EventChoiceCard("💬", "Xpend Chat", "Natural Text Draft", xc.purple, Modifier.weight(1f).testTag("add_mode_ai_chat")) {
                    onSelectAiChat()
                }
                EventChoiceCard("🎙️", "Voice", "Speech Transcript", xc.cyan, Modifier.weight(1f).testTag("add_mode_ai_voice")) {
                    onSelectAiVoice()
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun EventChoiceCard(
    emoji: String,
    title: String,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val xc = LocalXpendColors.current
    GlassCard(
        modifier = modifier,
        cornerRadius = 18.dp,
        borderColor = accent.copy(alpha = 0.45f),
        contentPadding = PaddingValues(12.dp),
        onClick = onClick
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(emoji, fontSize = 26.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Text(title, fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, color = accent)
            Text(subtitle, fontSize = 9.5.sp, color = xc.textSecondary)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ManualTxEditorModal(
    editingTx: FinanceTransaction?,
    initialXpendType: XpendTxType,
    defaultDateMillis: Long,
    categories: List<FinanceCategory>,
    accounts: List<FinancialAccount>,
    currency: CurrencyOption,
    onDismiss: () -> Unit,
    onSave: (
        existingId: String?,
        amountPkr: Double,
        entryType: EntryType,
        xpendType: XpendTxType,
        status: TxStatus,
        categoryId: String,
        categoryName: String,
        subcategory: String,
        title: String,
        dateMillis: Long,
        accountId: String,
        toAccountId: String?,
        method: PaymentMethod,
        methodLabel: String,
        note: String,
        principalPkr: Double,
        feePkr: Double,
        recurring: Boolean,
        loan: Boolean
    ) -> Unit,
    onDelete: ((String) -> Unit)? = null
) {
    val xc = LocalXpendColors.current
    val strings = LocalAppStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val imeVisible = WindowInsets.isImeVisible

    var txType by remember(editingTx, initialXpendType) {
        mutableStateOf(editingTx?.resolvedXpendType() ?: initialXpendType)
    }
    var amountText by remember(editingTx) {
        mutableStateOf(
            if (editingTx != null) {
                AuditEngine.convertFromPkr(editingTx.amount, currency.code)
                    .toBigDecimal().stripTrailingZeros().toPlainString()
            } else ""
        )
    }
    var titleText by remember(editingTx) { mutableStateOf(editingTx?.title ?: "") }
    var subcategoryText by remember(editingTx) { mutableStateOf(editingTx?.subcategory ?: "") }
    var noteText by remember(editingTx) { mutableStateOf(editingTx?.note ?: "") }
    var principalText by remember(editingTx) {
        mutableStateOf(
            if ((editingTx?.principalAmount ?: 0.0) > 0.0) {
                AuditEngine.convertFromPkr(editingTx!!.principalAmount, currency.code)
                    .toBigDecimal().stripTrailingZeros().toPlainString()
            } else ""
        )
    }
    var feeText by remember(editingTx) {
        mutableStateOf(
            if ((editingTx?.feeAmount ?: 0.0) > 0.0) {
                AuditEngine.convertFromPkr(editingTx!!.feeAmount, currency.code)
                    .toBigDecimal().stripTrailingZeros().toPlainString()
            } else ""
        )
    }

    val matchingCategories = remember(categories, txType) {
        val wantIncome = txType == XpendTxType.INCOME
        val filtered = categories.filter {
            (it.entryType() == EntryType.INCOME) == wantIncome
        }
        filtered.ifEmpty { categories }
    }
    var selectedCategoryId by remember(editingTx, matchingCategories) {
        mutableStateOf(
            editingTx?.categoryId?.takeIf { id -> matchingCategories.any { it.id == id } }
                ?: matchingCategories.firstOrNull()?.id
                ?: "cat_other"
        )
    }
    var selectedAccountId by remember(editingTx, accounts) {
        mutableStateOf(
            editingTx?.accountId?.takeIf { id -> accounts.any { it.id == id } }
                ?: accounts.firstOrNull()?.id
                ?: "acc-meezan"
        )
    }
    var selectedToAccountId by remember(editingTx, accounts) {
        mutableStateOf(
            editingTx?.toAccountId
                ?: accounts.firstOrNull { it.id != selectedAccountId }?.id
                ?: accounts.lastOrNull()?.id
        )
    }
    var paymentMethod by remember(editingTx) {
        mutableStateOf(editingTx?.method() ?: PaymentMethod.WALLET)
    }
    var status by remember(editingTx) {
        mutableStateOf(editingTx?.resolvedStatus() ?: TxStatus.COMPLETED)
    }
    var dateMillis by remember(editingTx, defaultDateMillis) {
        mutableLongStateOf(editingTx?.dateMillis?.takeIf { it > 0L } ?: defaultDateMillis)
    }
    var recurring by remember(editingTx) { mutableStateOf(editingTx?.recurring ?: false) }
    var loan by remember(editingTx, txType) {
        mutableStateOf(editingTx?.loan ?: (txType == XpendTxType.LOAN_REPAYMENT))
    }

    var error by remember { mutableStateOf<String?>(null) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var catExpanded by remember { mutableStateOf(false) }
    var accExpanded by remember { mutableStateOf(false) }
    var toAccExpanded by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = xc.glassElevated,
        properties = ModalBottomSheetProperties(shouldDismissOnBackPress = false)
    ) {
        BackHandler(enabled = !showDeleteConfirm) {
            if (imeVisible) {
                keyboardController?.hide()
                focusManager.clearFocus()
            } else {
                onDismiss()
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (editingTx == null) "Log Double-Entry Record" else "Edit Entry",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = xc.textPrimary
                )
                if (editingTx != null && onDelete != null) {
                    TextButton(onClick = { showDeleteConfirm = true }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = xc.rose, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(strings.deleteLabel, color = xc.rose, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Transaction Type Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                XpendTxType.entries.forEach { t ->
                    val selected = txType == t
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (selected) xc.purple else xc.glassSubtle,
                        border = BorderStroke(1.dp, if (selected) xc.purple else xc.glassBorder),
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable {
                                txType = t
                                if (t == XpendTxType.LOAN_REPAYMENT) loan = true
                            }
                    ) {
                        Text(
                            text = t.label,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) Color.White else xc.textSecondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            OutlinedTextField(
                value = amountText,
                onValueChange = {
                    amountText = it.filter { ch -> ch.isDigit() || ch == '.' }
                    error = null
                },
                label = { Text("Amount (${currency.code})") },
                prefix = { Text(currency.symbol) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = xc.inputBg,
                    unfocusedContainerColor = xc.inputBg,
                    focusedTextColor = xc.textPrimary,
                    unfocusedTextColor = xc.textPrimary
                ),
                modifier = Modifier.fillMaxWidth().testTag("manual_tx_amount_input")
            )

            OutlinedTextField(
                value = titleText,
                onValueChange = { titleText = it },
                label = { Text("Title / Merchant / Description") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = xc.inputBg,
                    unfocusedContainerColor = xc.inputBg,
                    focusedTextColor = xc.textPrimary,
                    unfocusedTextColor = xc.textPrimary
                ),
                modifier = Modifier.fillMaxWidth().testTag("manual_tx_title_input")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val catObj = matchingCategories.firstOrNull { it.id == selectedCategoryId } ?: matchingCategories.firstOrNull()
                ExposedDropdownMenuBox(
                    expanded = catExpanded,
                    onExpandedChange = { catExpanded = !catExpanded },
                    modifier = Modifier.weight(1.2f)
                ) {
                    OutlinedTextField(
                        value = catObj?.name ?: txType.label,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = catExpanded) },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = xc.textPrimary, unfocusedTextColor = xc.textPrimary),
                        modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(expanded = catExpanded, onDismissRequest = { catExpanded = false }) {
                        matchingCategories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.name) },
                                onClick = {
                                    selectedCategoryId = cat.id
                                    catExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = subcategoryText,
                    onValueChange = { subcategoryText = it },
                    label = { Text("Subcategory") },
                    placeholder = { Text("e.g. Fuel, Groceries", color = xc.textMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = xc.textPrimary, unfocusedTextColor = xc.textPrimary),
                    modifier = Modifier.weight(1f)
                )
            }

            // Account / Destination Account
            val accObj = accounts.firstOrNull { it.id == selectedAccountId } ?: accounts.firstOrNull()
            ExposedDropdownMenuBox(
                expanded = accExpanded,
                onExpandedChange = { accExpanded = !accExpanded }
            ) {
                OutlinedTextField(
                    value = accObj?.name ?: "Primary Account",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(if (txType == XpendTxType.TRANSFER || txType == XpendTxType.SAVINGS) "From Account" else "Account") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = accExpanded) },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = xc.textPrimary, unfocusedTextColor = xc.textPrimary),
                    modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                )
                ExposedDropdownMenu(expanded = accExpanded, onDismissRequest = { accExpanded = false }) {
                    accounts.forEach { acc ->
                        DropdownMenuItem(
                            text = { Text(acc.name) },
                            onClick = {
                                selectedAccountId = acc.id
                                accExpanded = false
                            }
                        )
                    }
                }
            }

            if (txType == XpendTxType.TRANSFER || txType == XpendTxType.SAVINGS) {
                val toAccObj = accounts.firstOrNull { it.id == selectedToAccountId } ?: accounts.lastOrNull()
                ExposedDropdownMenuBox(
                    expanded = toAccExpanded,
                    onExpandedChange = { toAccExpanded = !toAccExpanded }
                ) {
                    OutlinedTextField(
                        value = toAccObj?.name ?: "Destination Account",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Destination Account") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = toAccExpanded) },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = xc.textPrimary, unfocusedTextColor = xc.textPrimary),
                        modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(expanded = toAccExpanded, onDismissRequest = { toAccExpanded = false }) {
                        accounts.forEach { acc ->
                            DropdownMenuItem(
                                text = { Text(acc.name) },
                                onClick = {
                                    selectedToAccountId = acc.id
                                    toAccExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            if (txType == XpendTxType.LOAN_REPAYMENT) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = principalText,
                        onValueChange = { principalText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Principal (${currency.code})") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = xc.textPrimary, unfocusedTextColor = xc.textPrimary),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = feeText,
                        onValueChange = { feeText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Fee/Markup (${currency.code})") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = xc.textPrimary, unfocusedTextColor = xc.textPrimary),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Payment method chips
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PaymentMethod.entries.forEach { pm ->
                    val selected = paymentMethod == pm
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) xc.cyan.copy(alpha = 0.22f) else xc.glassSubtle,
                        border = BorderStroke(1.dp, if (selected) xc.cyan else xc.glassBorder),
                        modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).clickable { paymentMethod = pm }
                    ) {
                        Text(
                            text = pm.label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) xc.cyan else xc.textSecondary,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            modifier = Modifier.padding(vertical = 7.dp)
                        )
                    }
                }
            }

            // Date selector strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(xc.glassSubtle)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = { dateMillis -= 86_400_000L }) { Text("← Prev Day", fontSize = 11.sp) }
                Text(DateUtils.formatFullDate(dateMillis), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = xc.textPrimary)
                TextButton(onClick = { dateMillis += 86_400_000L }) { Text("Next Day →", fontSize = 11.sp) }
            }

            // Deduction Options: Recurring & Loan + Status
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = recurring,
                    onClick = { recurring = !recurring },
                    label = { Text(strings.recurringLabel, fontSize = 11.sp) },
                    leadingIcon = { Icon(Icons.Rounded.Repeat, contentDescription = null, modifier = Modifier.size(15.dp)) },
                    modifier = Modifier.testTag("entry_recurring_chip")
                )
                FilterChip(
                    selected = loan,
                    onClick = { loan = !loan },
                    label = { Text(strings.loanLabel, fontSize = 11.sp) },
                    leadingIcon = { Icon(Icons.Rounded.AccountBalance, contentDescription = null, modifier = Modifier.size(15.dp)) },
                    modifier = Modifier.testTag("entry_loan_chip")
                )
                FilterChip(
                    selected = status == TxStatus.CANCELLED,
                    onClick = {
                        status = if (status == TxStatus.COMPLETED) TxStatus.CANCELLED else TxStatus.COMPLETED
                    },
                    label = { Text(if (status == TxStatus.CANCELLED) "CANCELLED" else "COMPLETED", fontSize = 11.sp) }
                )
            }

            if (error != null) {
                Text(error ?: "", fontSize = 11.5.sp, color = xc.rose)
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassCard(
                    modifier = Modifier.weight(1f),
                    cornerRadius = 16.dp,
                    contentPadding = PaddingValues(vertical = 12.dp),
                    onClick = onDismiss
                ) {
                    Text(strings.cancel, fontWeight = FontWeight.Bold, color = xc.textSecondary, modifier = Modifier.align(Alignment.CenterHorizontally))
                }
                CtaGradientButton(
                    text = if (editingTx == null) "Post Entry ✓" else "Update Entry ✓",
                    onClick = {
                        val parsedDisplay = amountText.trim().toDoubleOrNull()
                        if (parsedDisplay == null || parsedDisplay <= 0.0) {
                            error = "Enter a positive amount."
                            return@CtaGradientButton
                        }
                        val amtPkr = AuditEngine.convertToPkr(parsedDisplay, currency.code)
                        val pPkr = AuditEngine.convertToPkr(principalText.toDoubleOrNull() ?: parsedDisplay, currency.code)
                        val fPkr = AuditEngine.convertToPkr(feeText.toDoubleOrNull() ?: 0.0, currency.code)
                        val catObj = matchingCategories.firstOrNull { it.id == selectedCategoryId } ?: matchingCategories.firstOrNull()
                        val entryType = if (txType == XpendTxType.INCOME) EntryType.INCOME else EntryType.EXPENSE
                        val resolvedCatName = when (txType) {
                            XpendTxType.TRANSFER -> "Own Transfer"
                            XpendTxType.SAVINGS -> "Emergency Fund"
                            XpendTxType.INVESTMENT -> "Gold & Funds"
                            XpendTxType.LOAN_REPAYMENT -> "Personal Loan"
                            else -> catObj?.name ?: "General"
                        }
                        keyboardController?.hide()
                        focusManager.clearFocus()
                        onSave(
                            editingTx?.id,
                            amtPkr,
                            entryType,
                            txType,
                            status,
                            catObj?.id ?: "cat_other",
                            resolvedCatName,
                            subcategoryText.ifBlank { "General" },
                            titleText.ifBlank { "$resolvedCatName Entry" },
                            dateMillis,
                            selectedAccountId,
                            if (txType == XpendTxType.TRANSFER || txType == XpendTxType.SAVINGS) selectedToAccountId else null,
                            paymentMethod,
                            accObj?.name ?: paymentMethod.label,
                            noteText.ifBlank { titleText },
                            if (txType == XpendTxType.LOAN_REPAYMENT) pPkr else 0.0,
                            if (txType == XpendTxType.LOAN_REPAYMENT) fPkr else 0.0,
                            recurring,
                            loan
                        )
                    },
                    modifier = Modifier.weight(1.6f).testTag("save_manual_tx_button")
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }

    if (showDeleteConfirm && editingTx != null && onDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = xc.glassElevated,
            title = { Text(strings.deleteEntryConfirmTitle, color = xc.textPrimary) },
            text = { Text(strings.deleteEntryConfirmBody, color = xc.textSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete(editingTx.id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text(strings.deleteLabel) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text(strings.cancel) }
            }
        )
    }
}

@Composable
fun TxDoubleEntryAuditModal(
    tx: FinanceTransaction,
    accountsById: Map<String, FinancialAccount>,
    categoriesById: Map<String, FinanceCategory>,
    currency: CurrencyOption,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onDelete: (String) -> Unit
) {
    val xc = LocalXpendColors.current
    val strings = LocalAppStrings.current
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val legs = remember(tx, accountsById, categoriesById, currency) {
        AuditEngine.getDoubleEntryLegs(tx, accountsById, categoriesById, currency)
    }
    val catName = categoriesById[tx.categoryId]?.name ?: tx.categoryName.ifBlank { "General" }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = xc.glassElevated,
        title = {
            Column {
                Text("Double-Entry Audit Record", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = xc.cyan)
                Text(tx.displayTitle(catName), fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = xc.textPrimary)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = AuditEngine.formatMoney(tx.amount, currency),
                    style = LedgerTypography.heroAmount.copy(fontSize = 24.sp),
                    color = if (tx.resolvedXpendType() == XpendTxType.INCOME) xc.mint else xc.rose
                )
                Text(
                    text = "${DateUtils.formatFullDate(tx.dateMillis)} • ${tx.timeLabel} • ${tx.resolvedStatus().label}",
                    fontSize = 11.5.sp,
                    color = xc.textSecondary
                )
                Text(
                    text = "Category: $catName (${tx.subcategory.ifBlank { "General" }}) • ${tx.paymentMethodLabel}",
                    fontSize = 11.5.sp,
                    color = xc.textSecondary
                )
                GlassCard(cornerRadius = 12.dp, contentPadding = PaddingValues(10.dp)) {
                    Text("DEBIT LEG (+)", fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold, color = xc.mint)
                    Text(legs.debit, style = LedgerTypography.axisLabel, color = xc.textPrimary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("CREDIT LEG (-)", fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold, color = xc.rose)
                    Text(legs.credit, style = LedgerTypography.axisLabel, color = xc.textPrimary)
                }
                Text("TX ID: ${tx.id}", fontSize = 10.sp, color = xc.textMuted)
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { showDeleteConfirm = true }) {
                    Text(strings.deleteLabel, color = xc.rose, fontWeight = FontWeight.Bold)
                }
                Button(onClick = onEdit) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Edit")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = xc.glassElevated,
            title = { Text(strings.deleteEntryConfirmTitle, color = xc.textPrimary) },
            text = { Text(strings.deleteEntryConfirmBody, color = xc.textSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete(tx.id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text(strings.deleteLabel) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text(strings.cancel) }
            }
        )
    }
}

@Composable
fun AlertsNotificationModal(
    bills: List<RecurringBill>,
    currency: CurrencyOption,
    onDismiss: () -> Unit,
    onOpenActivity: () -> Unit,
    onOpenPlanning: () -> Unit
) {
    val xc = LocalXpendColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = xc.glassElevated,
        title = { Text("Upcoming Bills & Alerts 🔔", fontWeight = FontWeight.ExtraBold, color = xc.textPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (bills.isEmpty()) {
                    Text("All recurring bills are reconciled.", fontSize = 12.sp, color = xc.textSecondary)
                } else {
                    bills.forEach { bill ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(xc.glassSubtle)
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(bill.name, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = xc.textPrimary)
                                Text("Due ${bill.dueLabel} • ${bill.accountName}", fontSize = 10.5.sp, color = xc.textSecondary)
                            }
                            Text(AuditEngine.formatMoney(bill.amount, currency), style = LedgerTypography.rowAmount, color = xc.amber)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { onDismiss(); onOpenActivity() }) { Text("Activity") }
                Button(onClick = { onDismiss(); onOpenPlanning() }) { Text("Planning") }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun ResetMonthConfirmDialog(
    monthLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (resetBudgets: Boolean) -> Unit
) {
    val strings = LocalAppStrings.current
    val xc = LocalXpendColors.current
    var alsoResetBudgets by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = xc.glassElevated,
        title = { Text("${strings.resetMonthConfirmTitle} ($monthLabel)", color = xc.textPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(strings.resetMonthConfirmBody, color = xc.textSecondary)
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { alsoResetBudgets = !alsoResetBudgets },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = alsoResetBudgets, onCheckedChange = { alsoResetBudgets = it })
                    Text(strings.alsoResetBudgets, fontSize = 12.sp, color = xc.textPrimary)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(alsoResetBudgets) },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) { Text(strings.confirm) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}

@Composable
fun ClearAllHistoryConfirmDialog(
    onDismiss: () -> Unit,
    onConfirm: (clearBudgets: Boolean) -> Unit
) {
    val strings = LocalAppStrings.current
    val xc = LocalXpendColors.current
    var clearBudgets by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = xc.glassElevated,
        title = { Text(strings.clearAllConfirmTitle, color = xc.textPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(strings.clearAllConfirmBody, color = xc.textSecondary)
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { clearBudgets = !clearBudgets },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = clearBudgets, onCheckedChange = { clearBudgets = it })
                    Text("Also clear category budgets across all months", fontSize = 12.sp, color = xc.textPrimary)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(clearBudgets) },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) { Text(strings.confirm) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}
