package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.auth.AppThemeMode
import com.example.auth.StorageMode
import com.example.data.AccountType
import com.example.data.AuditEngine
import com.example.data.CurrencyOption
import com.example.data.FinanceTransaction
import com.example.data.FinancialAccount
import com.example.data.KamaitiGroup
import com.example.data.UserProfile
import com.example.data.WealthAssetItem
import com.example.data.YearMonthKey
import com.example.ui.components.CtaGradientButton
import com.example.ui.components.GlassCard
import com.example.ui.components.HeroBalanceCard
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LedgerTypography
import com.example.ui.theme.LocalXpendColors
import java.util.UUID

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileWealthScreen(
    userEmail: String?,
    storageMode: StorageMode,
    themeMode: AppThemeMode,
    userProfile: UserProfile?,
    selectedMonth: YearMonthKey,
    netWorth: Double,
    totalLiquidBalance: Double,
    accounts: List<FinancialAccount>,
    allTransactions: List<FinanceTransaction>,
    kamaitiGroup: KamaitiGroup?,
    wealthAssets: List<WealthAssetItem>,
    currency: CurrencyOption,
    languageCode: String,
    monthlyTargetBudget: Double,
    onChangeThemeMode: (AppThemeMode) -> Unit,
    onSaveProfileAndPreferences: (name: String, role: String, langCode: String, currencyCode: String, targetPkr: Double) -> Unit,
    onSaveFinancialAccount: (FinancialAccount) -> Unit,
    onDeleteFinancialAccount: (String) -> Unit,
    onUpdateWealthAndDebt: (goldPkr: Double, loanPkr: Double, assets: List<WealthAssetItem>) -> Unit,
    onOpenTransferModal: () -> Unit,
    onOpenAudit: () -> Unit,
    onOpenPlanning: () -> Unit,
    onLoadSampleData: () -> Unit,
    onResetMonthClick: () -> Unit,
    onClearAllClick: () -> Unit,
    onRestartOnboarding: () -> Unit,
    onBackupLocalToGoogleCloud: () -> Unit,
    onRestoreFromGoogleCloud: () -> Unit,
    onSwitchToGoogleCloud: () -> Unit,
    onSwitchToLocal: () -> Unit,
    onSignOut: () -> Unit,
    topInset: Dp = 0.dp,
    bottomInset: Dp = 0.dp,
    modifier: Modifier = Modifier
) {
    val xc = LocalXpendColors.current
    val strings = LocalAppStrings.current

    var editingAccount by remember { mutableStateOf<FinancialAccount?>(null) }
    var pendingDeleteAccount by remember { mutableStateOf<FinancialAccount?>(null) }
    var showAddAccount by remember { mutableStateOf(false) }
    var showWealthDialog by remember { mutableStateOf(false) }
    var showAddAssetDialog by remember { mutableStateOf(false) }
    var editingAsset by remember { mutableStateOf<WealthAssetItem?>(null) }
    var showSignOutConfirm by remember { mutableStateOf(false) }

    var nameInput by remember(userProfile?.displayName) { mutableStateOf(userProfile?.displayName ?: "") }
    var roleInput by remember(userProfile?.profileRole) { mutableStateOf(userProfile?.profileRole ?: "") }
    var selectedLang by remember(languageCode) { mutableStateOf(languageCode) }
    var selectedCurrency by remember(currency) { mutableStateOf(currency.code) }
    var capInput by remember(monthlyTargetBudget, currency) {
        mutableStateOf(
            if (monthlyTargetBudget > 0.0) {
                AuditEngine.convertFromPkr(monthlyTargetBudget, currency.code)
                    .toBigDecimal().stripTrailingZeros().toPlainString()
            } else ""
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp + topInset, bottom = 110.dp + bottomInset),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text("Profile & Accounts", fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, color = xc.textPrimary)
                Text(
                    text = userEmail?.ifBlank { "Device Storage Account" } ?: "Device Storage Account",
                    fontSize = 11.5.sp,
                    color = xc.textSecondary
                )
            }
        }

        // Net Worth Hero Card
        item {
            val goldVal = userProfile?.goldValue ?: 0.0
            val extraAssetsVal = wealthAssets.sumOf { it.valuePkr }
            val kamVal = if (kamaitiGroup?.active == true) kamaitiGroup.accruedReceivable else 0.0
            val debtVal = userProfile?.loanRemaining ?: 0.0
            HeroBalanceCard(modifier = Modifier.fillMaxWidth()) {
                Text("NET WORTH", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = xc.mint)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = AuditEngine.formatMoney(netWorth, currency),
                    style = LedgerTypography.heroAmount,
                    color = if (netWorth >= 0.0) xc.mint else xc.expenseInk
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Available Cash: ${AuditEngine.formatMoney(totalLiquidBalance, currency)}", fontSize = 10.5.sp, color = xc.textSecondary)
                    Text("Assets: ${AuditEngine.formatMoney(goldVal + extraAssetsVal + kamVal, currency)}", fontSize = 10.5.sp, color = xc.mint)
                }
                Text("Loans Owed: -${AuditEngine.formatMoney(debtVal, currency)}", fontSize = 10.5.sp, color = xc.expenseInk)
            }
        }

        // Reports & Planning Card (Relocated Audit Suite inside Profile)
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Reports & Planning", fontSize = 14.5.sp, fontWeight = FontWeight.ExtraBold, color = xc.textPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "View monthly and yearly breakdowns, export CSV files, or manage savings goals.",
                    fontSize = 11.sp,
                    color = xc.textSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = xc.lime,
                        border = BorderStroke(1.dp, xc.glassBorderStrong),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onOpenAudit)
                            .testTag("profile_open_reports_button")
                    ) {
                        Text(
                            text = "Reports & Export",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = xc.onLime,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = xc.glassSubtle,
                        border = BorderStroke(1.dp, xc.glassBorderStrong),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onOpenPlanning)
                            .testTag("profile_open_goals_button")
                    ) {
                        Text(
                            text = "Goals & Kamaiti",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = xc.textPrimary,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp)
                        )
                    }
                }
            }
        }

        // Accounts & Liquid Balances Card
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Accounts & Wallets", fontSize = 14.5.sp, fontWeight = FontWeight.ExtraBold, color = xc.textPrimary)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = xc.cyan.copy(alpha = 0.16f),
                            modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable(onClick = onOpenTransferModal)
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.SwapHoriz, contentDescription = "Transfer", tint = xc.cyan, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("Transfer", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = xc.cyan)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = xc.purple.copy(alpha = 0.18f),
                            modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable { showAddAccount = true }
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Add, contentDescription = "Add account", tint = xc.purple, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("Add", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = xc.purple)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    accounts.forEach { acc ->
                        val bal = AuditEngine.computeAccountBalance(acc, allTransactions)
                        val dotColor = Color(acc.colorHex)
                        var menuOpen by remember(acc.id) { mutableStateOf(false) }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(xc.glassSubtle)
                                .clickable { editingAccount = acc }
                                .padding(start = 10.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                                Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(dotColor))
                                Column {
                                    Text(acc.name, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = xc.textPrimary)
                                    Text(acc.type.label, fontSize = 10.sp, color = xc.textSecondary)
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = AuditEngine.formatMoney(bal, currency),
                                    style = LedgerTypography.rowAmount.copy(fontSize = 12.5.sp),
                                    color = if (bal >= 0) xc.mint else xc.expenseInk
                                )
                                Box {
                                    IconButton(
                                        onClick = { menuOpen = true },
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.MoreVert,
                                            contentDescription = "Account actions",
                                            tint = xc.textSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    DropdownMenu(
                                        expanded = menuOpen,
                                        onDismissRequest = { menuOpen = false }
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text("Edit") },
                                            onClick = {
                                                menuOpen = false
                                                editingAccount = acc
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Delete", color = xc.rose) },
                                            onClick = {
                                                menuOpen = false
                                                pendingDeleteAccount = acc
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Assets & Liabilities Editable Card
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Assets & Liabilities", fontSize = 14.5.sp, fontWeight = FontWeight.ExtraBold, color = xc.textPrimary)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = xc.mint.copy(alpha = 0.16f),
                            modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable { showAddAssetDialog = true }
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Add, contentDescription = "Add asset", tint = xc.mint, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("Asset", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = xc.mint)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = xc.glassSubtle,
                            modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable { showWealthDialog = true }
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Edit, contentDescription = "Edit assets", tint = xc.cyan, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Edit", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = xc.cyan)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("24K Gold Holdings", fontSize = 12.sp, color = xc.textSecondary)
                    Text(AuditEngine.formatMoney(userProfile?.goldValue ?: 0.0, currency), style = LedgerTypography.rowAmount, color = xc.amber)
                }
                wealthAssets.forEach { asset ->
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(xc.glassSubtle)
                            .clickable { editingAsset = asset }
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(asset.name, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = xc.textPrimary)
                            Text(asset.category, fontSize = 10.sp, color = xc.textSecondary)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(AuditEngine.formatMoney(asset.valuePkr, currency), style = LedgerTypography.rowAmount, color = xc.mint)
                            IconButton(
                                onClick = {
                                    onUpdateWealthAndDebt(
                                        userProfile?.goldValue ?: 0.0,
                                        userProfile?.loanRemaining ?: 0.0,
                                        wealthAssets.filterNot { it.id == asset.id }
                                    )
                                },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove ${asset.name}", tint = xc.rose, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Personal Loan Remaining", fontSize = 12.sp, color = xc.textSecondary)
                    Text("-${AuditEngine.formatMoney(userProfile?.loanRemaining ?: 0.0, currency)}", style = LedgerTypography.rowAmount, color = xc.expenseInk)
                }
            }
        }

        // Theme, Language, Currency & Profile Preferences
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(strings.themeLabel, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = xc.textPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        AppThemeMode.DARK to strings.themeDark,
                        AppThemeMode.LIGHT to strings.themeLight,
                        AppThemeMode.SYSTEM to strings.themeSystem
                    ).forEach { (mode, label) ->
                        val active = themeMode == mode
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) xc.lime else xc.glassSubtle,
                            border = BorderStroke(1.dp, if (active) xc.glassBorderStrong else xc.glassBorder),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onChangeThemeMode(mode) }
                                .testTag("profile_theme_${mode.name.lowercase()}")
                        ) {
                            Text(
                                text = label,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) xc.onLime else xc.textSecondary,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text(strings.displayNameLabel) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = xc.inputBg,
                        unfocusedContainerColor = xc.inputBg,
                        focusedTextColor = xc.textPrimary,
                        unfocusedTextColor = xc.textPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = capInput,
                    onValueChange = { capInput = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("${strings.monthlyCapLabel} ($selectedCurrency)") },
                    placeholder = { Text("e.g. 100000", color = xc.textMuted) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = xc.inputBg,
                        unfocusedContainerColor = xc.inputBg,
                        focusedTextColor = xc.textPrimary,
                        unfocusedTextColor = xc.textPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))
                Text(strings.currencyLabel, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = xc.textSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    CurrencyOption.entries.forEach { opt ->
                        val active = selectedCurrency == opt.code
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) xc.mint.copy(alpha = 0.2f) else xc.glassSubtle,
                            border = BorderStroke(1.dp, if (active) xc.mint else xc.glassBorder),
                            modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable { selectedCurrency = opt.code }
                        ) {
                            Text(
                                text = opt.code,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) xc.mint else xc.textSecondary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(strings.languageLabel, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = xc.textSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    AppLanguage.entries.forEach { lang ->
                        val active = selectedLang == lang.code
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) xc.cyan.copy(alpha = 0.2f) else xc.glassSubtle,
                            border = BorderStroke(1.dp, if (active) xc.cyan else xc.glassBorder),
                            modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable { selectedLang = lang.code }
                        ) {
                            Text(
                                text = lang.nativeName,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) xc.cyan else xc.textSecondary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                CtaGradientButton(
                    text = strings.savePreferences,
                    onClick = {
                        val capPkr = AuditEngine.convertToPkr(capInput.toDoubleOrNull() ?: 0.0, selectedCurrency)
                        onSaveProfileAndPreferences(
                            nameInput.ifBlank { "xpend User" },
                            roleInput,
                            selectedLang,
                            selectedCurrency,
                            capPkr
                        )
                    },
                    modifier = Modifier.fillMaxWidth().testTag("save_preferences_button")
                )
            }
        }

        // Google Cloud Backup & Sync (Inside Profile Settings — optional!)
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.CloudDone, contentDescription = null, tint = xc.cyan)
                    Column {
                        Text(strings.cloudBackupTitle, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = xc.textPrimary)
                        Text(
                            text = if (storageMode == StorageMode.GOOGLE_CLOUD) "Active Mode: Google Cloud Sync" else "Active Mode: Private Local Vault",
                            fontSize = 11.sp,
                            color = xc.mint
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                if (storageMode == StorageMode.LOCAL_DEVICE) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = xc.glassSubtle,
                            border = BorderStroke(1.dp, xc.glassBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onBackupLocalToGoogleCloud)
                                .testTag("profile_backup_cloud_button")
                        ) {
                            Row(modifier = Modifier.padding(11.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.CloudUpload, contentDescription = null, tint = xc.cyan, modifier = Modifier.size(18.dp))
                                Text(strings.backupToCloudButton, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = xc.textPrimary)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = xc.glassSubtle,
                            border = BorderStroke(1.dp, xc.glassBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onRestoreFromGoogleCloud)
                        ) {
                            Text(strings.restoreFromCloudButton, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = xc.textPrimary, modifier = Modifier.padding(11.dp))
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = xc.purple.copy(alpha = 0.16f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onSwitchToGoogleCloud)
                        ) {
                            Text("Switch Live Workspace to Google Cloud", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = xc.purple, modifier = Modifier.padding(11.dp))
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = xc.glassSubtle,
                        border = BorderStroke(1.dp, xc.glassBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onSwitchToLocal)
                    ) {
                        Text(strings.switchToLocalButton, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = xc.textPrimary, modifier = Modifier.padding(11.dp))
                    }
                }
            }
        }

        // Workspace Shortcuts & Data Management
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Data & Workspace", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = xc.textPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ProfileActionButton("Load Sample Data", xc.mint, Modifier.weight(1f), onLoadSampleData)
                    ProfileActionButton("Restart Setup", xc.textPrimary, Modifier.weight(1f), onRestartOnboarding)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = xc.rose.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, xc.rose.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onResetMonthClick)
                            .testTag("profile_reset_month_button")
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, tint = xc.rose, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Reset ${selectedMonth.shortLabel()}", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = xc.rose, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = xc.rose.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, xc.rose.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onClearAllClick)
                            .testTag("profile_clear_history_button")
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                            Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = xc.rose, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(strings.clearAllEntriesButton, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = xc.rose, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = xc.glassSubtle,
                    border = BorderStroke(1.dp, xc.glassBorderStrong),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { showSignOutConfirm = true }
                        .testTag("sign_out_button")
                ) {
                    Text(
                        text = strings.signOut,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = xc.rose,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.padding(vertical = 11.dp)
                    )
                }
            }
        }
    }

    if (showAddAccount || editingAccount != null) {
        AccountEditorDialog(
            existing = editingAccount,
            currency = currency,
            onDismiss = {
                showAddAccount = false
                editingAccount = null
            },
            onSave = { acc ->
                onSaveFinancialAccount(acc)
                showAddAccount = false
                editingAccount = null
            }
        )
    }

    pendingDeleteAccount?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteAccount = null },
            containerColor = xc.glassElevated,
            title = { Text("Delete Account \"${target.name}\"?", color = xc.textPrimary) },
            text = { Text("This removes the account from your list. Existing transactions remain in your ledger history.", color = xc.textSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteFinancialAccount(target.id)
                        pendingDeleteAccount = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text(strings.deleteLabel) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteAccount = null }) { Text(strings.cancel) }
            }
        )
    }

    if (showWealthDialog) {
        WealthEditorDialog(
            initialGoldPkr = userProfile?.goldValue ?: 0.0,
            initialLoanPkr = userProfile?.loanRemaining ?: 0.0,
            currency = currency,
            onDismiss = { showWealthDialog = false },
            onSave = { gold, loan ->
                onUpdateWealthAndDebt(gold, loan, wealthAssets)
                showWealthDialog = false
            }
        )
    }

    if (showAddAssetDialog || editingAsset != null) {
        AssetItemEditorDialog(
            existing = editingAsset,
            currency = currency,
            onDismiss = {
                showAddAssetDialog = false
                editingAsset = null
            },
            onSave = { item ->
                val updated = if (editingAsset != null) {
                    wealthAssets.map { if (it.id == item.id) item else it }
                } else {
                    wealthAssets + item
                }
                onUpdateWealthAndDebt(
                    userProfile?.goldValue ?: 0.0,
                    userProfile?.loanRemaining ?: 0.0,
                    updated
                )
                showAddAssetDialog = false
                editingAsset = null
            }
        )
    }

    if (showSignOutConfirm) {
        AlertDialog(
            onDismissRequest = { showSignOutConfirm = false },
            containerColor = xc.glassElevated,
            title = { Text("${strings.signOut}?", color = xc.textPrimary) },
            text = { Text("Are you sure you want to sign out of xpend?", color = xc.textSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        showSignOutConfirm = false
                        onSignOut()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text(strings.signOut) }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutConfirm = false }) { Text(strings.cancel) }
            }
        )
    }
}

@Composable
private fun ProfileActionButton(
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val xc = LocalXpendColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = xc.glassSubtle,
        border = BorderStroke(1.dp, xc.glassBorder),
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = accent,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun AccountEditorDialog(
    existing: FinancialAccount?,
    currency: CurrencyOption,
    onDismiss: () -> Unit,
    onSave: (FinancialAccount) -> Unit
) {
    val xc = LocalXpendColors.current
    var name by remember(existing) { mutableStateOf(existing?.name ?: "") }
    var type by remember(existing) { mutableStateOf(existing?.type ?: AccountType.BANK) }
    var openBal by remember(existing) {
        mutableStateOf(
            if (existing != null && existing.openingBalance != 0.0) {
                AuditEngine.convertFromPkr(existing.openingBalance, currency.code)
                    .toBigDecimal().stripTrailingZeros().toPlainString()
            } else ""
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = xc.glassElevated,
        title = { Text(if (existing == null) "Add Financial Account" else "Edit Account", color = xc.textPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Account Name") },
                    placeholder = { Text("e.g. Bank Account, Cash", color = xc.textMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = xc.textPrimary, unfocusedTextColor = xc.textPrimary),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = openBal,
                    onValueChange = { openBal = it.filter { ch -> ch.isDigit() || ch == '.' || ch == '-' } },
                    label = { Text("Opening Balance (${currency.code})") },
                    placeholder = { Text("0", color = xc.textMuted) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = xc.textPrimary, unfocusedTextColor = xc.textPrimary),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AccountType.entries.forEach { t ->
                        val active = type == t
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (active) xc.purple else xc.glassSubtle,
                            modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { type = t }
                        ) {
                            Text(t.label, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = if (active) xc.onAccent else xc.textSecondary, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val pkr = AuditEngine.convertToPkr(openBal.toDoubleOrNull() ?: 0.0, currency.code)
                    onSave(
                        FinancialAccount(
                            id = existing?.id ?: "acc-${UUID.randomUUID().toString().take(6)}",
                            name = name.trim().ifBlank { "New Account" },
                            type = type,
                            openingBalance = pkr,
                            colorHex = existing?.colorHex ?: 0xFF38BDF8L,
                            enabled = true,
                            sortOrder = existing?.sortOrder ?: 10L
                        )
                    )
                }
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun WealthEditorDialog(
    initialGoldPkr: Double,
    initialLoanPkr: Double,
    currency: CurrencyOption,
    onDismiss: () -> Unit,
    onSave: (Double, Double) -> Unit
) {
    val xc = LocalXpendColors.current
    var gold by remember(initialGoldPkr) {
        mutableStateOf(
            if (initialGoldPkr > 0.0) {
                AuditEngine.convertFromPkr(initialGoldPkr, currency.code).toBigDecimal().stripTrailingZeros().toPlainString()
            } else ""
        )
    }
    var loan by remember(initialLoanPkr) {
        mutableStateOf(
            if (initialLoanPkr > 0.0) {
                AuditEngine.convertFromPkr(initialLoanPkr, currency.code).toBigDecimal().stripTrailingZeros().toPlainString()
            } else ""
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = xc.glassElevated,
        title = { Text("Update Assets & Debt", color = xc.textPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = gold,
                    onValueChange = { gold = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("24K Gold Value (${currency.code})") },
                    placeholder = { Text("0", color = xc.textMuted) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = xc.textPrimary, unfocusedTextColor = xc.textPrimary),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = loan,
                    onValueChange = { loan = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Personal Loan Remaining (${currency.code})") },
                    placeholder = { Text("0", color = xc.textMuted) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = xc.textPrimary, unfocusedTextColor = xc.textPrimary),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val gPkr = AuditEngine.convertToPkr(gold.toDoubleOrNull() ?: 0.0, currency.code)
                    val lPkr = AuditEngine.convertToPkr(loan.toDoubleOrNull() ?: 0.0, currency.code)
                    onSave(gPkr, lPkr)
                }
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun AssetItemEditorDialog(
    existing: WealthAssetItem?,
    currency: CurrencyOption,
    onDismiss: () -> Unit,
    onSave: (WealthAssetItem) -> Unit
) {
    val xc = LocalXpendColors.current
    var name by remember(existing) { mutableStateOf(existing?.name ?: "") }
    var category by remember(existing) { mutableStateOf(existing?.category ?: "24K Gold") }
    var valueText by remember(existing) {
        mutableStateOf(
            if (existing != null && existing.valuePkr > 0.0) {
                AuditEngine.convertFromPkr(existing.valuePkr, currency.code).toBigDecimal().stripTrailingZeros().toPlainString()
            } else ""
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = xc.glassElevated,
        title = { Text(if (existing == null) "Add Wealth Asset" else "Edit Asset", color = xc.textPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Asset Name") },
                    placeholder = { Text("e.g. Gold Bar, Stock Portfolio", color = xc.textMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = xc.textPrimary, unfocusedTextColor = xc.textPrimary),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = valueText,
                    onValueChange = { valueText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Value (${currency.code})") },
                    placeholder = { Text("0", color = xc.textMuted) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = xc.textPrimary, unfocusedTextColor = xc.textPrimary),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("24K Gold", "Crypto", "Stocks", "Property", "Other").forEach { cat ->
                        val active = category == cat
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (active) xc.mint.copy(alpha = 0.22f) else xc.glassSubtle,
                            modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { category = cat }
                        ) {
                            Text(
                                text = cat,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) xc.mint else xc.textSecondary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val pkrVal = AuditEngine.convertToPkr(valueText.toDoubleOrNull() ?: 0.0, currency.code)
                    onSave(
                        WealthAssetItem(
                            id = existing?.id ?: "ast-${UUID.randomUUID().toString().take(6)}",
                            name = name.trim().ifBlank { category },
                            category = category,
                            valuePkr = pkrVal
                        )
                    )
                }
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
