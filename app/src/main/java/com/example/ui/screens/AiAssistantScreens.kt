package com.example.ui.screens

import android.Manifest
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.AiParsedTransactionDraft
import com.example.data.AuditEngine
import com.example.data.ChatMessageItem
import com.example.data.CurrencyOption
import com.example.data.FinanceCategory
import com.example.data.FinancialAccount
import com.example.data.XpendTxType
import com.example.ui.components.CtaGradientButton
import com.example.ui.components.GlassCard
import com.example.ui.components.HeroBalanceCard
import com.example.ui.theme.LocalXpendColors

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

    val quickPrompts = remember {
        listOf(
            "Spent Rs. 1200 on fuel at Shell from SadaPay",
            "Earned 45000 freelance payment in Meezan",
            "Moved 15000 from Meezan Bank to SadaPay",
            "Paid StormFiber wifi bill 4850 from Bank"
        )
    }

    val listState = rememberLazyListState()
    LaunchedEffect(messages.size, isThinking, pendingDraft != null) {
        val total = messages.size + (if (isThinking) 1 else 0) + (if (pendingDraft != null) 1 else 0)
        if (total > 0) {
            listState.animateScrollToItem(total - 1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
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
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f).padding(horizontal = 6.dp)
            ) {
                Text(
                    text = "Xpend Chat",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = xc.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Always drafts & confirms",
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
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onOpenVoice)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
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
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { onSendPrompt(sample) }
                ) {
                    Text(
                        text = sample,
                        fontSize = 11.sp,
                        color = xc.textSecondary,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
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
                                        text = msg.errorTitle ?: "Assistant Notice",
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
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable(enabled = !isThinking) { onRetryPrompt(retryPrompt) }
                                                .testTag("ai_error_retry_button")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(Icons.Rounded.Refresh, contentDescription = null, tint = xc.cyan, modifier = Modifier.size(14.dp))
                                                Text("Retry Cloud", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = xc.cyan)
                                            }
                                        }
                                        if (msg.canParseOffline) {
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = xc.mint.copy(alpha = 0.16f),
                                                border = BorderStroke(1.dp, xc.mint.copy(alpha = 0.6f)),
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .clickable(enabled = !isThinking) { onParseOffline(retryPrompt) }
                                                    .testTag("ai_error_offline_button")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, tint = xc.mint, modifier = Modifier.size(14.dp))
                                                    Text("Parse Offline", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = xc.mint)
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
                            Text("Parsing transaction structure...", fontSize = 12.sp, color = xc.textSecondary)
                        }
                    }
                }
            }

            if (pendingDraft != null) {
                item {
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
                .padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text("Describe expense, income, or transfer...", fontSize = 12.sp, color = xc.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                maxLines = 3,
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
                color = xc.purple,
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(enabled = inputText.isNotBlank() && !isThinking) {
                        val payload = inputText.trim()
                        inputText = ""
                        keyboardController?.hide()
                        onSendPrompt(payload)
                    }
                    .testTag("ai_chat_send_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send prompt", tint = Color.White)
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
    var amtInput by remember(draft.amount) {
        mutableStateOf(
            AuditEngine.convertFromPkr(draft.amount, currency.code)
                .toBigDecimal()
                .stripTrailingZeros()
                .toPlainString()
        )
    }
    var accExpanded by remember { mutableStateOf(false) }
    var catExpanded by remember { mutableStateOf(false) }

    val accountName = accounts.firstOrNull { it.id == draft.accountId }?.name ?: "Primary Account"
    val catNames = remember(categories) {
        categories.map { it.name }.ifEmpty { listOf("Food & Dining", "Travel", "Transport", "Shopping", "Salary", "Bills & Utilities") }
    }

    HeroBalanceCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("REVIEW STRUCTURED DRAFT", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = xc.mint)
            Text(draft.confidenceLabel, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = xc.cyan)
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
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { onUpdateDraft { it.copy(type = t) } }
                ) {
                    Text(
                        text = t.label,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) Color.White else xc.textSecondary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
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
                    amtInput = raw.filter { it.isDigit() || it == '.' }
                    amtInput.toDoubleOrNull()?.let { valDisplay ->
                        onUpdateDraft { it.copy(amount = AuditEngine.convertToPkr(valDisplay, currency.code)) }
                    }
                },
                label = { Text("Amount (${currency.code})") },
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
                    modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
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
                label = { Text("Account") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = accExpanded) },
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = xc.textPrimary, unfocusedTextColor = xc.textPrimary),
                modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
            )
            ExposedDropdownMenu(expanded = accExpanded, onDismissRequest = { accExpanded = false }) {
                accounts.forEach { acc ->
                    DropdownMenuItem(
                        text = { Text(acc.name) },
                        onClick = {
                            onUpdateDraft { it.copy(accountId = acc.id, paymentMethodLabel = acc.type.label) }
                            accExpanded = false
                        }
                    )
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
                text = "✓ Confirm & Post",
                onClick = onConfirm,
                enabled = draft.amount > 0.0,
                modifier = Modifier.weight(1.5f).testTag("ai_draft_confirm_button")
            )
        }
    }
}

@Composable
fun AiVoiceScreen(
    onTranscriptReadyForAi: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val xc = LocalXpendColors.current

    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }
    var isListening by remember { mutableStateOf(false) }
    var transcript by remember { mutableStateOf("") }
    var voiceStatus by remember { mutableStateOf("Tap the microphone to dictate a natural transaction.") }

    val speechRecognizer = remember(context) {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else {
            null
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
                voiceStatus = "Captured audio. Review & parse below."
            }
            override fun onError(error: Int) {
                isListening = false
                voiceStatus = "Microphone unavailable or speech timed out (code $error). You can type or edit below."
            }
            override fun onResults(results: Bundle?) {
                isListening = false
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val first = matches?.firstOrNull().orEmpty()
                if (first.isNotBlank()) {
                    transcript = first
                    voiceStatus = "Transcribed! Ready to parse."
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (!partial.isNullOrBlank()) transcript = partial
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        onDispose {
            speechRecognizer?.destroy()
        }
    }

    val startRecognition = {
        if (speechRecognizer == null) {
            voiceStatus = "On-device speech service unavailable on this emulator; edit transcript below."
        } else {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }
            speechRecognizer.startListening(intent)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasAudioPermission = granted
        if (granted) {
            startRecognition()
        } else {
            voiceStatus = "Microphone permission denied. You can still type or test sample voice phrases below."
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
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
                modifier = Modifier.clip(RoundedCornerShape(12.dp)).clickable(onClick = onBack)
            ) {
                Text("← Back", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = xc.textPrimary, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
            }
            Text("Voice Transaction Capture", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = xc.textPrimary)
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
                            if (isListening) {
                                speechRecognizer?.stopListening()
                                isListening = false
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
                            tint = Color.White,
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
                placeholder = { Text("e.g. Spent Rs. 1500 on groceries using bank card", color = xc.textMuted) },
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
                modifier = Modifier.fillMaxWidth().testTag("voice_transcript_input")
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "Spent 950 on coffee and burger at Gloria Jeans",
                    "Paid 4850 StormFiber internet bill from SadaPay"
                ).forEach { sample ->
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = xc.glassSubtle,
                        modifier = Modifier.clip(RoundedCornerShape(999.dp)).clickable { transcript = sample }
                    ) {
                        Text(sample, fontSize = 10.5.sp, color = xc.cyan, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                    }
                }
            }
        }

        CtaGradientButton(
            text = "Parse into Confirmation Card →",
            onClick = { onTranscriptReadyForAi(transcript) },
            enabled = transcript.trim().isNotEmpty(),
            modifier = Modifier.fillMaxWidth().testTag("voice_parse_button")
        )
    }
}
