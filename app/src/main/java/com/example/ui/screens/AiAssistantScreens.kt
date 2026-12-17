package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.AiParsedTransactionDraft
import com.example.data.AuditEngine
import com.example.data.ChatMessageItem
import com.example.data.CurrencyOption
import com.example.data.EntryType
import com.example.data.FinanceCategory
import com.example.data.FinancialAccount
import com.example.data.XpendTxType
import com.example.ui.components.CtaGradientButton
import com.example.ui.components.GlassCard
import com.example.ui.components.HeroBalanceCard
import com.example.ui.theme.LocalXpendColors
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AiChatScreen(
    messages: List<ChatMessageItem>,
    pendingDraft: AiParsedTransactionDraft?,
    isThinking: Boolean,
    accounts: List<FinancialAccount>,
    categories: List<FinanceCategory>,
    currency: CurrencyOption,
    onSendPrompt: (String) -> Unit,
    onRetryPrompt: (String) -> Unit,
    onParseOffline: (String) -> Unit,
    onUpdateDraft: ((AiParsedTransactionDraft) -> AiParsedTransactionDraft) -> Unit,
    onDiscardDraft: () -> Unit,
    onConfirmDraft: () -> Unit,
    onOpenVoice: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val xc = LocalXpendColors.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val imeVisible = WindowInsets.isImeVisible

    var inputText by remember { mutableStateOf("") }

    BackHandler {
        if (imeVisible) {
            keyboardController?.hide()
            focusManager.clearFocus()
        } else {
            onBack()
        }
    }

    val primaryAccName = accounts.firstOrNull()?.name ?: "Primary Bank"
    val secondaryAccName = accounts.getOrNull(1)?.name ?: "Wallet"
    val quickPrompts = remember(currency.code, primaryAccName, secondaryAccName) {
        val sym = currency.symbol.trim()
        listOf(
            "Spent $sym 1200 on fuel at Shell from $secondaryAccName",
            "Earned $sym 45000 freelance payment in $primaryAccName",
            "Moved $sym 15000 from $primaryAccName to $secondaryAccName",
            "Paid internet bill 4850 from $primaryAccName"
        )
    }

    val submitCurrentInput = {
        val payload = inputText.trim()
        if (payload.isNotEmpty() && !isThinking) {
            inputText = ""
            keyboardController?.hide()
            focusManager.clearFocus()
            onSendPrompt(payload)
        }
    }

    val listState = rememberLazyListState()
    LaunchedEffect(messages.size, isThinking, pendingDraft?.id) {
        val total = messages.size + (if (isThinking) 1 else 0) + (if (pendingDraft != null) 1 else 0)
        if (total > 0) {
            listState.animateScrollToItem(total - 1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = xc.glassBg,
                border = BorderStroke(1.dp, xc.glassBorder),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onBack)
            ) {
                Text(
                    text = "← Back",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = xc.textPrimary,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 6.dp)
            ) {
                Text(
                    text = "Quick Chat",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = xc.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Type to add a transaction",
                    fontSize = 10.sp,
                    color = xc.mint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = xc.cyan.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, xc.cyan),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onOpenVoice)
                    .testTag("ai_open_voice_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.Mic, contentDescription = "Voice", tint = xc.cyan, modifier = Modifier.size(15.dp))
                    Text("Voice", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = xc.cyan, maxLines = 1, softWrap = false)
                }
            }
        }

        // Quick Prompts Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            quickPrompts.forEach { sample ->
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = xc.glassBg,
                    border = BorderStroke(1.dp, xc.glassBorder),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(enabled = !isThinking) { onSendPrompt(sample) }
                ) {
                    Text(
                        text = sample,
                        fontSize = 11.sp,
                        color = xc.textSecondary,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // Conversation + Draft Card
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = true),
            contentPadding = PaddingValues(vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = if (msg.isUser) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    if (msg.isError) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = xc.rose.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, xc.rose.copy(alpha = 0.65f)),
                            modifier = Modifier.fillMaxWidth(0.92f)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ErrorOutline,
                                        contentDescription = null,
                                        tint = xc.rose,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = msg.errorTitle ?: "Notice",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = xc.rose
                                    )
                                }
                                Text(
                                    text = msg.text,
                                    fontSize = 12.sp,
                                    lineHeight = 17.sp,
                                    color = xc.textPrimary
                                )
                                if (!msg.recoveryHint.isNullOrBlank()) {
                                    Text(
                                        text = msg.recoveryHint,
                                        fontSize = 11.sp,
                                        lineHeight = 15.sp,
                                        color = xc.textSecondary
                                    )
                                }
                                val retryPrompt = msg.promptForRetry
                                if (!retryPrompt.isNullOrBlank()) {
                                    Row(
                                        modifier = Modifier.padding(top = 4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = xc.glassSubtle,
                                            border = BorderStroke(1.dp, xc.glassBorderStrong),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable(enabled = !isThinking) { onRetryPrompt(retryPrompt) }
                                                .testTag("ai_error_retry_button")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(Icons.Rounded.Refresh, contentDescription = null, tint = xc.cyan, modifier = Modifier.size(14.dp))
                                                Text("Try Again", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = xc.cyan)
                                            }
                                        }
                                        if (msg.canParseOffline) {
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = xc.mint.copy(alpha = 0.16f),
                                                border = BorderStroke(1.dp, xc.mint.copy(alpha = 0.6f)),
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .clickable(enabled = !isThinking) { onParseOffline(retryPrompt) }
                                                    .testTag("ai_error_offline_button")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, tint = xc.mint, modifier = Modifier.size(14.dp))
                                                    Text("Add Offline", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = xc.mint)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (msg.isUser) xc.purple.copy(alpha = 0.28f) else xc.glassBg,
                            border = BorderStroke(
                                1.dp,
                                if (msg.isUser) xc.purple else xc.glassBorder
                            ),
                            modifier = Modifier.fillMaxWidth(0.86f)
                        ) {
                            Text(
                                text = msg.text,
                                fontSize = 12.5.sp,
                                lineHeight = 18.sp,
                                color = xc.textPrimary,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }

            if (isThinking) {
                item {
                    GlassCard(cornerRadius = 14.dp, contentPadding = PaddingValues(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = xc.cyan)
                            Text("Preparing your entry...", fontSize = 12.sp, color = xc.textSecondary)
                        }
                    }
                }
            }

            if (pendingDraft != null) {
                item(key = "draft_${pendingDraft.id}") {
                    EditableDraftReviewCard(
                        draft = pendingDraft,
                        accounts = accounts,
                        categories = categories,
                        currency = currency,
                        onUpdateDraft = onUpdateDraft,
                        onDiscard = onDiscardDraft,
                        onConfirm = onConfirmDraft
                    )
                }
            }
        }

        // Bottom prompt box
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = {
                    Text(
                        "Describe expense, income, or transfer...",
                        fontSize = 12.sp,
                        color = xc.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                maxLines = 3,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { submitCurrentInput() }),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = xc.inputBg,
                    unfocusedContainerColor = xc.inputBg,
                    focusedBorderColor = xc.purple,
                    unfocusedBorderColor = xc.glassBorderStrong,
                    focusedTextColor = xc.textPrimary,
                    unfocusedTextColor = xc.textPrimary
                ),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 52.dp)
                    .testTag("ai_chat_input")
            )
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (inputText.isNotBlank() && !isThinking) xc.purple else xc.purple.copy(alpha = 0.45f),
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(enabled = inputText.isNotBlank() && !isThinking) {
                        submitCurrentInput()
                    }
                    .testTag("ai_chat_send_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = xc.onAccent)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditableDraftReviewCard(
    draft: AiParsedTransactionDraft,
    accounts: List<FinancialAccount>,
    categories: List<FinanceCategory>,
    currency: CurrencyOption,
    onUpdateDraft: ((AiParsedTransactionDraft) -> AiParsedTransactionDraft) -> Unit,
    onDiscard: () -> Unit,
    onConfirm: () -> Unit
) {
    val xc = LocalXpendColors.current
    var amtInput by remember(draft.id, currency.code) {
        val displayVal = if (draft.amount <= 0.0) {
            ""
        } else {
            BigDecimal.valueOf(AuditEngine.convertFromPkr(draft.amount, currency.code))
                .setScale(2, RoundingMode.HALF_UP)
                .stripTrailingZeros()
                .toPlainString()
        }
        mutableStateOf(displayVal)
    }
    var accExpanded by remember { mutableStateOf(false) }
    var toAccExpanded by remember { mutableStateOf(false) }
    var catExpanded by remember { mutableStateOf(false) }

    val accountName = accounts.firstOrNull { it.id == draft.accountId }?.name ?: "Primary Account"
    val destinationAccounts = remember(accounts, draft.accountId) {
        accounts.filter { it.id != draft.accountId }
    }
    val toAccountName = destinationAccounts.firstOrNull { it.id == draft.toAccountId }?.name
        ?: destinationAccounts.firstOrNull()?.name
        ?: "Destination Account"

    val catNames = remember(categories, draft.type) {
        val defaultsForSpecial = when (draft.type) {
            XpendTxType.TRANSFER -> listOf("Own Transfer")
            XpendTxType.SAVINGS -> listOf("Emergency Fund", "Savings Pot")
            XpendTxType.INVESTMENT -> listOf("Gold & Funds", "Investments")
            XpendTxType.LOAN_REPAYMENT -> listOf("Personal Loan", "Debt Repayment")
            XpendTxType.INCOME -> categories.filter { it.entryType() == EntryType.INCOME }.map { it.name }
                .ifEmpty { listOf("Salary", "Freelancing", "Business Draw", "Rental & Dividends") }
            XpendTxType.EXPENSE -> categories.filter { it.entryType() == EntryType.EXPENSE }.map { it.name }
                .ifEmpty { listOf("Food & Dining", "Transport", "Travel", "Shopping", "Bills & Utilities", "Housing", "Health") }
        }
        (defaultsForSpecial + categories.map { it.name }).distinct()
    }

    HeroBalanceCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("REVIEW ENTRY", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = xc.mint)
            Text(
                text = draft.confidenceLabel,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (draft.amount <= 0.0) xc.rose else xc.cyan
            )
        }
        Spacer(modifier = Modifier.height(8.dp))

        // Type chips
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            XpendTxType.entries.forEach { t ->
                val selected = draft.type == t
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (selected) xc.purple else xc.glassSubtle,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(999.dp))
                        .clickable {
                            onUpdateDraft { current ->
                                val nextDest = if (t == XpendTxType.TRANSFER || t == XpendTxType.SAVINGS) {
                                    current.toAccountId?.takeIf { it != current.accountId }
                                        ?: accounts.firstOrNull { it.id != current.accountId }?.id
                                } else {
                                    null
                                }
                                current.copy(type = t, toAccountId = nextDest)
                            }
                        }
                ) {
                    Text(
                        text = t.label,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) xc.onAccent else xc.textSecondary,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = draft.title,
            onValueChange = { txt -> onUpdateDraft { it.copy(title = txt) } },
            label = { Text("Description / Title") },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = xc.textPrimary, unfocusedTextColor = xc.textPrimary),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = amtInput,
                onValueChange = { raw ->
                    val sanitized = raw.filter { it.isDigit() || it == '.' }
                    if (sanitized.count { it == '.' } <= 1) {
                        amtInput = sanitized
                        val parsed = sanitized.toDoubleOrNull() ?: 0.0
                        onUpdateDraft {
                            it.copy(
                                amount = if (parsed > 0.0) AuditEngine.convertToPkr(parsed, currency.code) else 0.0
                            )
                        }
                    }
                },
                label = { Text("Amount (${currency.code})") },
                placeholder = { Text("0.00") },
                isError = draft.amount <= 0.0,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = xc.textPrimary, unfocusedTextColor = xc.textPrimary),
                modifier = Modifier.weight(1f)
            )
            ExposedDropdownMenuBox(
                expanded = catExpanded,
                onExpandedChange = { catExpanded = !catExpanded },
                modifier = Modifier.weight(1.2f)
            ) {
                OutlinedTextField(
                    value = draft.category,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Category") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = catExpanded) },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = xc.textPrimary, unfocusedTextColor = xc.textPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                )
                ExposedDropdownMenu(expanded = catExpanded, onDismissRequest = { catExpanded = false }) {
                    catNames.forEach { cn ->
                        DropdownMenuItem(
                            text = { Text(cn) },
                            onClick = {
                                onUpdateDraft { it.copy(category = cn) }
                                catExpanded = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        ExposedDropdownMenuBox(
            expanded = accExpanded,
            onExpandedChange = { accExpanded = !accExpanded }
        ) {
            OutlinedTextField(
                value = accountName,
                onValueChange = {},
                readOnly = true,
                label = { Text(if (draft.type == XpendTxType.TRANSFER || draft.type == XpendTxType.SAVINGS) "From Account" else "Account") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = accExpanded) },
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = xc.textPrimary, unfocusedTextColor = xc.textPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
            )
            ExposedDropdownMenu(expanded = accExpanded, onDismissRequest = { accExpanded = false }) {
                accounts.forEach { acc ->
                    DropdownMenuItem(
                        text = { Text(acc.name) },
                        onClick = {
                            onUpdateDraft { current ->
                                val adjustedDest = if (current.toAccountId == acc.id) {
                                    accounts.firstOrNull { it.id != acc.id }?.id
                                } else {
                                    current.toAccountId
                                }
                                current.copy(
                                    accountId = acc.id,
                                    toAccountId = adjustedDest,
                                    paymentMethodLabel = acc.type.label
                                )
                            }
                            accExpanded = false
                        }
                    )
                }
            }
        }

        if ((draft.type == XpendTxType.TRANSFER || draft.type == XpendTxType.SAVINGS) && destinationAccounts.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            ExposedDropdownMenuBox(
                expanded = toAccExpanded,
                onExpandedChange = { toAccExpanded = !toAccExpanded }
            ) {
                OutlinedTextField(
                    value = toAccountName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("To Account") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = toAccExpanded) },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = xc.textPrimary, unfocusedTextColor = xc.textPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                )
                ExposedDropdownMenu(expanded = toAccExpanded, onDismissRequest = { toAccExpanded = false }) {
                    destinationAccounts.forEach { acc ->
                        DropdownMenuItem(
                            text = { Text(acc.name) },
                            onClick = {
                                onUpdateDraft { it.copy(toAccountId = acc.id) }
                                toAccExpanded = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GlassCard(
                modifier = Modifier.weight(1f),
                cornerRadius = 14.dp,
                contentPadding = PaddingValues(vertical = 11.dp),
                onClick = onDiscard
            ) {
                Text("Discard", fontWeight = FontWeight.Bold, color = xc.rose, modifier = Modifier.align(Alignment.CenterHorizontally))
            }
            CtaGradientButton(
                text = "✓ Confirm & Save",
                onClick = onConfirm,
                enabled = draft.amount > 0.0,
                modifier = Modifier
                    .weight(1.5f)
                    .testTag("ai_draft_confirm_button")
            )
        }
    }
}

@Composable
fun AiVoiceScreen(
    onTranscriptReadyForAi: (String) -> Unit,
    onBack: () -> Unit,
    accounts: List<FinancialAccount> = emptyList(),
    currency: CurrencyOption = CurrencyOption.PKR,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val xc = LocalXpendColors.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }
    var isListening by remember { mutableStateOf(false) }
    var transcript by remember { mutableStateOf("") }
    var voiceStatus by remember { mutableStateOf("Tap the microphone to dictate a natural transaction.") }

    val speechAvailable = remember(context) {
        SpeechRecognizer.isRecognitionAvailable(context)
    }

    val speechRecognizer = remember(context, speechAvailable) {
        if (speechAvailable) {
            runCatching { SpeechRecognizer.createSpeechRecognizer(context) }.getOrNull()
        } else {
            null
        }
    }

    val buildSpeechIntent = remember(context) {
        {
            Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.packageName)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().toLanguageTag())
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 2200L)
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak a transaction, e.g. Spent 500 on fuel")
            }
        }
    }

    val systemVoiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        isListening = false
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
                .orEmpty()
            if (spoken.isNotBlank()) {
                transcript = spoken
                voiceStatus = "Got it! Review or tap Review Entry below."
            } else {
                voiceStatus = "No speech was captured. Try speaking clearly or type below."
            }
        } else {
            voiceStatus = "Voice dialog closed. Tap the mic to try again or edit below."
        }
    }

    val launchSystemVoiceDialog = {
        runCatching {
            systemVoiceLauncher.launch(buildSpeechIntent())
            voiceStatus = "Opening device voice input..."
        }.onFailure {
            voiceStatus = "No voice input app found on this device. Type or pick a sample below."
        }
    }

    DisposableEffect(speechRecognizer) {
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                isListening = true
                voiceStatus = "Listening... speak naturally."
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                isListening = false
                voiceStatus = "Processing audio..."
            }
            override fun onError(error: Int) {
                isListening = false
                voiceStatus = mapSpeechRecognizerError(error)
            }
            override fun onResults(results: Bundle?) {
                isListening = false
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val first = matches?.firstOrNull()?.trim().orEmpty()
                if (first.isNotBlank()) {
                    transcript = first
                    voiceStatus = "Got it! Ready to review."
                } else {
                    voiceStatus = "Could not catch that clearly. Please speak again or edit below."
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (!partial.isNullOrBlank()) transcript = partial
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        onDispose {
            runCatching { speechRecognizer?.cancel() }
            runCatching { speechRecognizer?.destroy() }
        }
    }

    val startRecognition = {
        if (speechRecognizer == null) {
            launchSystemVoiceDialog()
        } else {
            runCatching {
                speechRecognizer.cancel()
                speechRecognizer.startListening(buildSpeechIntent())
                voiceStatus = "Starting microphone..."
            }.onFailure {
                isListening = false
                launchSystemVoiceDialog()
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasAudioPermission = granted
        if (granted) {
            startRecognition()
        } else {
            voiceStatus = "Microphone permission denied. Enable mic permission or type/use a sample phrase below."
        }
    }

    BackHandler { onBack() }

    val pulseTransition = rememberInfiniteTransition(label = "voice_pulse")
    val eq1 by pulseTransition.animateFloat(
        initialValue = 0.35f, targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(420, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "eq1"
    )
    val eq2 by pulseTransition.animateFloat(
        initialValue = 1.0f, targetValue = 0.3f,
        animationSpec = infiniteRepeatable(tween(520, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "eq2"
    )

    val sym = currency.symbol.trim()
    val sampleAccount = accounts.firstOrNull()?.name ?: "Bank"
    val voiceSamples = remember(sym, sampleAccount) {
        listOf(
            "Spent $sym 950 on coffee and burger",
            "Paid 4850 internet bill from $sampleAccount"
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = xc.glassBg,
                border = BorderStroke(1.dp, xc.glassBorder),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onBack)
            ) {
                Text(
                    "← Back",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = xc.textPrimary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }
            Text("Voice Entry", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = xc.textPrimary)
            Spacer(modifier = Modifier.width(60.dp))
        }

        HeroBalanceCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isListening) xc.rose else xc.purple,
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .clickable {
                            keyboardController?.hide()
                            focusManager.clearFocus()
                            if (isListening) {
                                runCatching { speechRecognizer?.stopListening() }
                                isListening = false
                                voiceStatus = "Stopped listening. Review or edit below."
                            } else if (hasAudioPermission) {
                                startRecognition()
                            } else {
                                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                        .testTag("voice_mic_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                            contentDescription = if (isListening) "Stop listening" else "Start voice capture",
                            tint = xc.onAccent,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }

                // Equalizer bars
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.height(28.dp)
                ) {
                    listOf(eq1, eq2, eq1 * 0.8f, eq2 * 0.9f, eq1).forEach { factor ->
                        Box(
                            modifier = Modifier
                                .width(5.dp)
                                .height((if (isListening) 26f * factor else 6f).dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (isListening) xc.mint else xc.textMuted.copy(alpha = 0.4f))
                        )
                    }
                }

                Text(voiceStatus, fontSize = 12.sp, color = xc.textSecondary)

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = xc.glassSubtle,
                    border = BorderStroke(1.dp, xc.glassBorderStrong),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(999.dp))
                        .clickable {
                            if (hasAudioPermission) {
                                launchSystemVoiceDialog()
                            } else {
                                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                        .testTag("voice_system_dialog_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = xc.cyan, modifier = Modifier.size(14.dp))
                        Text(
                            "Use System Voice Popup",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = xc.cyan
                        )
                    }
                }

                Text(
                    text = "🔒 Audio is processed for transcription only — never saved to disk.",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = xc.mint
                )
            }
        }

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text("Transcript Preview (Editable)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = xc.textSecondary)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = transcript,
                onValueChange = { transcript = it },
                label = { Text("Transaction Phrase") },
                placeholder = { Text("e.g. Spent $sym 1500 on groceries using $sampleAccount", color = xc.textMuted) },
                minLines = 3,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = xc.inputBg,
                    unfocusedContainerColor = xc.inputBg,
                    focusedBorderColor = xc.purple,
                    unfocusedBorderColor = xc.glassBorderStrong,
                    focusedLabelColor = xc.purple,
                    unfocusedLabelColor = xc.textSecondary,
                    cursorColor = xc.purple,
                    focusedTextColor = xc.textPrimary,
                    unfocusedTextColor = xc.textPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("voice_transcript_input")
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                voiceSamples.forEach { sample ->
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = xc.glassSubtle,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { transcript = sample }
                    ) {
                        Text(sample, fontSize = 10.5.sp, color = xc.cyan, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                    }
                }
            }
        }

        CtaGradientButton(
            text = "Review Entry →",
            onClick = {
                val clean = transcript.trim()
                if (clean.isNotEmpty()) {
                    keyboardController?.hide()
                    focusManager.clearFocus()
                    onTranscriptReadyForAi(clean)
                }
            },
            enabled = transcript.trim().isNotEmpty(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("voice_parse_button")
        )
    }
}

private fun mapSpeechRecognizerError(errorCode: Int): String = when (errorCode) {
    SpeechRecognizer.ERROR_AUDIO -> "Microphone audio capture failed. Check mic access or try System Voice Popup."
    SpeechRecognizer.ERROR_CLIENT -> "Inline speech engine isn't responding on this device. Tap 'Use System Voice Popup' above."
    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is required for voice capture."
    SpeechRecognizer.ERROR_NETWORK,
    SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Voice engine needs a network connection right now, or tap 'Use System Voice Popup'."
    SpeechRecognizer.ERROR_NO_MATCH -> "Didn't catch any words. Tap the mic and speak clearly, or edit below."
    SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Speech recognizer is busy. Wait a moment and tap the mic again."
    SpeechRecognizer.ERROR_SERVER -> "Speech service encountered a server error. Try 'Use System Voice Popup'."
    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech detected before timeout. Tap the mic and start speaking right away."
    SpeechRecognizer.ERROR_TOO_MANY_REQUESTS -> "Too many speech requests. Wait a few seconds and try again."
    else -> "Could not capture voice right now. Try 'Use System Voice Popup' or type your phrase below."
}
