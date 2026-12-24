package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.FinObThemePalette
import com.example.ui.theme.PlusJakartaSansFontFamily

@Composable
internal fun FinObStep1ProfileScreen(
    fullName: String,
    fullNameError: String?,
    countryName: String,
    currencyCode: String,
    dateOfBirth: String,
    palette: FinObThemePalette,
    onFullNameChange: (String) -> Unit,
    onCountrySelect: (FinObCountryOption) -> Unit,
    onCurrencySelect: (String) -> Unit,
    onDobChange: (String) -> Unit
) {
    val focusManager = LocalFocusManager.current
    val countryOptions = remember {
        FinObCatalog.countries.map { "${it.name}  (${it.currencyCode})" to it.name }
    }
    val currencyOptions = remember {
        FinObCatalog.currencies.map { it.label to it.code }
    }
    val selectedCurrencyLabel = remember(currencyCode) {
        FinObCatalog.currencies.firstOrNull { it.code == currencyCode }?.label ?: currencyCode
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                XpendVectorLogoMark(
                    cutoutColor = palette.cutout,
                    modifier = Modifier.size(width = 26.dp, height = 24.dp),
                    contentDescriptionText = stringResource(R.string.splash_logo_content_description)
                )
                Text(
                    text = stringResource(R.string.auth_brand_name),
                    color = palette.textPrimary,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 19.sp,
                    letterSpacing = (-0.6).sp
                )
            }
            Text(
                text = stringResource(R.string.fin_ob_s1_title),
                color = palette.textPrimary,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 23.sp,
                letterSpacing = (-0.6).sp,
                lineHeight = 28.sp
            )
            Text(
                text = stringResource(R.string.fin_ob_s1_subtitle),
                color = palette.textSecondary,
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 13.5.sp,
                lineHeight = 20.sp
            )
        }

        FinObTextField(
            label = stringResource(R.string.fin_ob_full_name),
            value = fullName,
            onValueChange = onFullNameChange,
            placeholder = stringResource(R.string.fin_ob_full_name_ph),
            palette = palette,
            errorMessage = fullNameError,
            imeAction = ImeAction.Done,
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
            inputTestTag = "fin_ob_full_name_input"
        )

        FinObPickerField(
            label = stringResource(R.string.fin_ob_country),
            selectedLabel = countryName,
            placeholder = stringResource(R.string.fin_ob_country),
            sheetTitle = stringResource(R.string.fin_ob_select_country_title),
            options = countryOptions,
            selectedKey = countryName,
            palette = palette,
            searchable = true,
            searchPlaceholder = stringResource(R.string.fin_ob_country_search_ph),
            testTag = "fin_ob_country_picker",
            onSelect = { selected ->
                val opt = FinObCatalog.countries.firstOrNull { it.name == selected }
                if (opt != null) onCountrySelect(opt)
            }
        )

        FinObPickerField(
            label = stringResource(R.string.fin_ob_currency),
            selectedLabel = selectedCurrencyLabel,
            placeholder = stringResource(R.string.fin_ob_currency),
            sheetTitle = stringResource(R.string.fin_ob_select_currency_title),
            options = currencyOptions,
            selectedKey = currencyCode,
            palette = palette,
            testTag = "fin_ob_currency_picker",
            onSelect = onCurrencySelect
        )

        FinObDateField(
            label = stringResource(R.string.fin_ob_dob),
            value = dateOfBirth,
            placeholder = stringResource(R.string.fin_ob_dob_ph),
            palette = palette,
            onDateSelected = onDobChange
        )

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
internal fun FinObStep2IncomeAccountsScreen(
    currencyCode: String,
    incomes: List<FinObIncomeDraft>,
    accounts: List<FinObAccountDraft>,
    showValidationErrors: Boolean,
    palette: FinObThemePalette,
    onAddIncome: () -> Unit,
    onUpdateIncome: (Int, (FinObIncomeDraft) -> FinObIncomeDraft) -> Unit,
    onRemoveIncome: (Int) -> Unit,
    onAddAccount: () -> Unit,
    onUpdateAccount: (Int, (FinObAccountDraft) -> FinObAccountDraft) -> Unit,
    onRemoveAccount: (Int) -> Unit
) {
    val invalidAmountMsg = stringResource(R.string.fin_ob_invalid_amount)
    val sourceOptions = remember { FinObCatalog.incomeSources.map { it to it } }
    val freqOptions = remember { FinObCatalog.incomeFrequencies.map { it to it } }
    val accountTypeOptions = remember { FinObCatalog.accountTypes.map { it to it } }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        FinObStepHeader(
            title = stringResource(R.string.fin_ob_s2_title),
            subtitle = stringResource(R.string.fin_ob_s2_subtitle),
            palette = palette
        )

        // Income Sources
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            FinObSectionTitleRow(
                title = stringResource(R.string.fin_ob_income_section),
                palette = palette
            )
            incomes.forEachIndexed { idx, item ->
                FinObItemCard(
                    title = stringResource(R.string.fin_ob_income_item_format, idx + 1),
                    palette = palette,
                    showRemove = incomes.size > 1,
                    onRemove = { onRemoveIncome(item.id) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FinObPickerField(
                            label = stringResource(R.string.fin_ob_income_source),
                            selectedLabel = item.source,
                            placeholder = stringResource(R.string.fin_ob_income_source),
                            sheetTitle = stringResource(R.string.fin_ob_income_source),
                            options = sourceOptions,
                            selectedKey = item.source,
                            palette = palette,
                            modifier = Modifier.weight(1f),
                            onSelect = { src -> onUpdateIncome(item.id) { it.copy(source = src) } }
                        )
                        FinObPickerField(
                            label = stringResource(R.string.fin_ob_income_freq),
                            selectedLabel = item.frequency,
                            placeholder = stringResource(R.string.fin_ob_income_freq),
                            sheetTitle = stringResource(R.string.fin_ob_income_freq),
                            options = freqOptions,
                            selectedKey = item.frequency,
                            palette = palette,
                            modifier = Modifier.weight(1f),
                            onSelect = { freq -> onUpdateIncome(item.id) { it.copy(frequency = freq) } }
                        )
                    }
                    FinObTextField(
                        label = stringResource(R.string.fin_ob_income_amount_format, currencyCode),
                        value = item.amount,
                        onValueChange = { raw -> onUpdateIncome(item.id) { it.copy(amount = raw.take(15)) } },
                        placeholder = stringResource(R.string.fin_ob_income_amount_ph),
                        palette = palette,
                        errorMessage = if (showValidationErrors && isInvalidFinObAmount(item.amount)) invalidAmountMsg else null,
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Next,
                        inputTestTag = "fin_ob_income_amount_$idx"
                    )
                }
            }
            FinObAddRowButton(
                label = stringResource(R.string.fin_ob_income_add),
                palette = palette,
                onClick = onAddIncome,
                testTag = "fin_ob_add_income_button"
            )
        }

        // Financial Accounts
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            FinObSectionTitleRow(
                title = stringResource(R.string.fin_ob_account_section),
                palette = palette
            )
            accounts.forEachIndexed { idx, item ->
                FinObItemCard(
                    title = stringResource(R.string.fin_ob_account_item_format, idx + 1),
                    palette = palette,
                    showRemove = accounts.size > 1,
                    onRemove = { onRemoveAccount(item.id) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FinObTextField(
                            label = stringResource(R.string.fin_ob_account_name),
                            value = item.name,
                            onValueChange = { raw -> onUpdateAccount(item.id) { it.copy(name = raw.take(40)) } },
                            placeholder = stringResource(R.string.fin_ob_account_name_ph),
                            palette = palette,
                            modifier = Modifier.weight(1f),
                            inputTestTag = "fin_ob_account_name_$idx"
                        )
                        FinObPickerField(
                            label = stringResource(R.string.fin_ob_account_type),
                            selectedLabel = item.type,
                            placeholder = stringResource(R.string.fin_ob_account_type),
                            sheetTitle = stringResource(R.string.fin_ob_account_type),
                            options = accountTypeOptions,
                            selectedKey = item.type,
                            palette = palette,
                            modifier = Modifier.weight(1f),
                            onSelect = { type -> onUpdateAccount(item.id) { it.copy(type = type) } }
                        )
                    }
                    FinObTextField(
                        label = stringResource(R.string.fin_ob_account_balance_format, currencyCode),
                        value = item.balance,
                        onValueChange = { raw -> onUpdateAccount(item.id) { it.copy(balance = raw.take(15)) } },
                        placeholder = stringResource(R.string.fin_ob_account_balance_ph),
                        palette = palette,
                        errorMessage = if (showValidationErrors && isInvalidFinObAmount(item.balance)) invalidAmountMsg else null,
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Done,
                        inputTestTag = "fin_ob_account_balance_$idx"
                    )
                }
            }
            FinObAddRowButton(
                label = stringResource(R.string.fin_ob_account_add),
                palette = palette,
                onClick = onAddAccount,
                testTag = "fin_ob_add_account_button"
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
internal fun FinObStep3PositionScreen(
    expenses: List<FinObExpenseDraft>,
    savings: List<FinObSavingsDraft>,
    assets: List<FinObAssetDraft>,
    liabilities: List<FinObLiabilityDraft>,
    showValidationErrors: Boolean,
    palette: FinObThemePalette,
    onAddExpense: () -> Unit,
    onUpdateExpense: (Int, (FinObExpenseDraft) -> FinObExpenseDraft) -> Unit,
    onRemoveExpense: (Int) -> Unit,
    onAddSavings: () -> Unit,
    onUpdateSavings: (Int, (FinObSavingsDraft) -> FinObSavingsDraft) -> Unit,
    onRemoveSavings: (Int) -> Unit,
    onAddAsset: () -> Unit,
    onUpdateAsset: (Int, (FinObAssetDraft) -> FinObAssetDraft) -> Unit,
    onRemoveAsset: (Int) -> Unit,
    onAddLiability: () -> Unit,
    onUpdateLiability: (Int, (FinObLiabilityDraft) -> FinObLiabilityDraft) -> Unit,
    onRemoveLiability: (Int) -> Unit
) {
    var expandExpenses by remember { mutableStateOf(false) }
    var expandSavings by remember { mutableStateOf(false) }
    var expandAssets by remember { mutableStateOf(false) }
    var expandLiabilities by remember { mutableStateOf(false) }

    val invalidAmountMsg = stringResource(R.string.fin_ob_invalid_amount)
    val expOptions = remember { FinObCatalog.expenseCategories.map { it to it } }
    val savOptions = remember { FinObCatalog.savingsTypes.map { it to it } }
    val assetOptions = remember { FinObCatalog.assetTypes.map { it to it } }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        FinObStepHeader(
            title = stringResource(R.string.fin_ob_s3_title),
            subtitle = stringResource(R.string.fin_ob_s3_subtitle),
            palette = palette
        )

        FinObInfoBanner(text = stringResource(R.string.fin_ob_s3_note), palette = palette)

        // A. Monthly Expenses & Commitments
        FinObAccordionCard(
            title = stringResource(R.string.fin_ob_exp_title),
            description = stringResource(R.string.fin_ob_exp_desc),
            itemCount = expenses.size,
            expanded = expandExpenses,
            palette = palette,
            onToggle = { expandExpenses = !expandExpenses },
            testTag = "fin_ob_acc_expenses"
        ) {
            expenses.forEachIndexed { idx, item ->
                FinObItemCard(
                    title = stringResource(R.string.fin_ob_exp_item_format, idx + 1),
                    palette = palette,
                    showRemove = true,
                    onRemove = { onRemoveExpense(item.id) }
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FinObPickerField(
                            label = null,
                            selectedLabel = item.category,
                            placeholder = item.category,
                            sheetTitle = stringResource(R.string.fin_ob_exp_title),
                            options = expOptions,
                            selectedKey = item.category,
                            palette = palette,
                            modifier = Modifier.weight(1f),
                            onSelect = { cat -> onUpdateExpense(item.id) { it.copy(category = cat) } }
                        )
                        FinObTextField(
                            label = null,
                            value = item.amount,
                            onValueChange = { raw -> onUpdateExpense(item.id) { it.copy(amount = raw.take(15)) } },
                            placeholder = stringResource(R.string.fin_ob_exp_amount_ph),
                            palette = palette,
                            errorMessage = if (showValidationErrors && isInvalidFinObAmount(item.amount)) invalidAmountMsg else null,
                            keyboardType = KeyboardType.Decimal,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            FinObAddRowButton(
                label = stringResource(R.string.fin_ob_exp_add),
                palette = palette,
                onClick = onAddExpense,
                testTag = "fin_ob_add_expense_button"
            )
        }

        // B. Savings & Investments
        FinObAccordionCard(
            title = stringResource(R.string.fin_ob_sav_title),
            description = stringResource(R.string.fin_ob_sav_desc),
            itemCount = savings.size,
            expanded = expandSavings,
            palette = palette,
            onToggle = { expandSavings = !expandSavings },
            testTag = "fin_ob_acc_savings"
        ) {
            savings.forEachIndexed { idx, item ->
                FinObItemCard(
                    title = stringResource(R.string.fin_ob_sav_item_format, idx + 1),
                    palette = palette,
                    showRemove = true,
                    onRemove = { onRemoveSavings(item.id) }
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FinObPickerField(
                            label = null,
                            selectedLabel = item.type,
                            placeholder = item.type,
                            sheetTitle = stringResource(R.string.fin_ob_sav_title),
                            options = savOptions,
                            selectedKey = item.type,
                            palette = palette,
                            modifier = Modifier.weight(1f),
                            onSelect = { type -> onUpdateSavings(item.id) { it.copy(type = type) } }
                        )
                        FinObTextField(
                            label = null,
                            value = item.value,
                            onValueChange = { raw -> onUpdateSavings(item.id) { it.copy(value = raw.take(15)) } },
                            placeholder = stringResource(R.string.fin_ob_sav_value_ph),
                            palette = palette,
                            errorMessage = if (showValidationErrors && isInvalidFinObAmount(item.value)) invalidAmountMsg else null,
                            keyboardType = KeyboardType.Decimal,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            FinObAddRowButton(
                label = stringResource(R.string.fin_ob_sav_add),
                palette = palette,
                onClick = onAddSavings,
                testTag = "fin_ob_add_savings_button"
            )
        }

        // C. Assets
        FinObAccordionCard(
            title = stringResource(R.string.fin_ob_asset_title),
            description = stringResource(R.string.fin_ob_asset_desc),
            itemCount = assets.size,
            expanded = expandAssets,
            palette = palette,
            onToggle = { expandAssets = !expandAssets },
            testTag = "fin_ob_acc_assets"
        ) {
            assets.forEachIndexed { idx, item ->
                FinObItemCard(
                    title = stringResource(R.string.fin_ob_asset_item_format, idx + 1),
                    palette = palette,
                    showRemove = true,
                    onRemove = { onRemoveAsset(item.id) }
                ) {
                    FinObTextField(
                        label = null,
                        value = item.name,
                        onValueChange = { raw -> onUpdateAsset(item.id) { it.copy(name = raw.take(40)) } },
                        placeholder = stringResource(R.string.fin_ob_asset_name_ph),
                        palette = palette
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FinObPickerField(
                            label = null,
                            selectedLabel = item.type,
                            placeholder = item.type,
                            sheetTitle = stringResource(R.string.fin_ob_asset_title),
                            options = assetOptions,
                            selectedKey = item.type,
                            palette = palette,
                            modifier = Modifier.weight(1f),
                            onSelect = { type -> onUpdateAsset(item.id) { it.copy(type = type) } }
                        )
                        FinObTextField(
                            label = null,
                            value = item.value,
                            onValueChange = { raw -> onUpdateAsset(item.id) { it.copy(value = raw.take(15)) } },
                            placeholder = stringResource(R.string.fin_ob_asset_value_ph),
                            palette = palette,
                            errorMessage = if (showValidationErrors && isInvalidFinObAmount(item.value)) invalidAmountMsg else null,
                            keyboardType = KeyboardType.Decimal,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            FinObAddRowButton(
                label = stringResource(R.string.fin_ob_asset_add),
                palette = palette,
                onClick = onAddAsset,
                testTag = "fin_ob_add_asset_button"
            )
        }

        // D. Liabilities
        FinObAccordionCard(
            title = stringResource(R.string.fin_ob_liab_title),
            description = stringResource(R.string.fin_ob_liab_desc),
            itemCount = liabilities.size,
            expanded = expandLiabilities,
            palette = palette,
            onToggle = { expandLiabilities = !expandLiabilities },
            testTag = "fin_ob_acc_liabilities"
        ) {
            liabilities.forEachIndexed { idx, item ->
                FinObItemCard(
                    title = stringResource(R.string.fin_ob_liab_item_format, idx + 1),
                    palette = palette,
                    showRemove = true,
                    onRemove = { onRemoveLiability(item.id) }
                ) {
                    FinObTextField(
                        label = null,
                        value = item.name,
                        onValueChange = { raw -> onUpdateLiability(item.id) { it.copy(name = raw.take(40)) } },
                        placeholder = stringResource(R.string.fin_ob_liab_name_ph),
                        palette = palette
                    )
                    FinObTextField(
                        label = null,
                        value = item.amount,
                        onValueChange = { raw -> onUpdateLiability(item.id) { it.copy(amount = raw.take(15)) } },
                        placeholder = stringResource(R.string.fin_ob_liab_amount_ph),
                        palette = palette,
                        errorMessage = if (showValidationErrors && isInvalidFinObAmount(item.amount)) invalidAmountMsg else null,
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Done
                    )
                }
            }
            FinObAddRowButton(
                label = stringResource(R.string.fin_ob_liab_add),
                palette = palette,
                onClick = onAddLiability,
                testTag = "fin_ob_add_liability_button"
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
internal fun FinObStep4SnapshotScreen(
    fullName: String,
    countryName: String,
    currencyCode: String,
    snapshot: FinancialSnapshotSummary,
    palette: FinObThemePalette,
    onJumpToStep: (Int) -> Unit
) {
    val notProvided = stringResource(R.string.fin_ob_not_provided)
    val optionalTag = stringResource(R.string.fin_ob_optional)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        FinObStepHeader(
            title = stringResource(R.string.fin_ob_s4_title),
            subtitle = stringResource(R.string.fin_ob_s4_subtitle),
            palette = palette
        )

        if (snapshot.isPartial) {
            FinObInfoBanner(
                text = stringResource(R.string.fin_ob_partial_banner),
                palette = palette,
                isWarning = true
            )
        }

        // Compact Profile Review Strip with quick Edit
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(palette.surfaceCard)
                .border(1.dp, palette.border, RoundedCornerShape(14.dp))
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.fin_ob_review_profile_format, fullName.ifBlank { "—" }, countryName, currencyCode),
                color = palette.textPrimary,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button) { onJumpToStep(1) }
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.fin_ob_review_edit),
                    color = palette.linkBlue,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }

        // Estimated Net Worth Hero Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 14.dp,
                    shape = RoundedCornerShape(20.dp),
                    ambientColor = palette.accentStart.copy(alpha = 0.28f),
                    spotColor = palette.accentStart.copy(alpha = 0.28f)
                )
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(palette.btnStart, palette.accentMid, palette.accentEnd)
                    )
                )
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = stringResource(R.string.fin_ob_nw_label).uppercase(),
                color = Color.White.copy(alpha = 0.90f),
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                letterSpacing = 0.6.sp
            )
            Text(
                text = snapshot.estimatedNetWorth?.let { formatFinObMoney(currencyCode, it) }
                    ?: stringResource(R.string.fin_ob_nw_unavailable),
                color = Color.White,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = if (snapshot.estimatedNetWorth != null) 27.sp else 20.sp,
                letterSpacing = (-0.8).sp,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
            Text(
                text = stringResource(R.string.fin_ob_nw_formula),
                color = Color.White.copy(alpha = 0.88f),
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 11.5.sp
            )
        }

        // 2-Column Snapshot Metrics Grid (Never displays fake zero values)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            SnapshotMetricCard(
                label = stringResource(R.string.fin_ob_metric_income),
                value = snapshot.monthlyIncome,
                currencyCode = currencyCode,
                tag = stringResource(R.string.fin_ob_tag_entered_est),
                notProvided = notProvided,
                optionalTag = optionalTag,
                palette = palette,
                modifier = Modifier.weight(1f),
                onClick = { onJumpToStep(2) }
            )
            SnapshotMetricCard(
                label = stringResource(R.string.fin_ob_metric_expenses),
                value = snapshot.monthlyExpenses,
                currencyCode = currencyCode,
                tag = stringResource(R.string.fin_ob_tag_estimated),
                notProvided = notProvided,
                optionalTag = optionalTag,
                palette = palette,
                modifier = Modifier.weight(1f),
                onClick = { onJumpToStep(3) }
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            SnapshotMetricCard(
                label = stringResource(R.string.fin_ob_metric_accounts),
                value = snapshot.accountBalances,
                currencyCode = currencyCode,
                tag = stringResource(R.string.fin_ob_tag_actual),
                notProvided = notProvided,
                optionalTag = optionalTag,
                palette = palette,
                modifier = Modifier.weight(1f),
                onClick = { onJumpToStep(2) }
            )
            SnapshotMetricCard(
                label = stringResource(R.string.fin_ob_metric_savings),
                value = snapshot.savingsAndInvestments,
                currencyCode = currencyCode,
                tag = stringResource(R.string.fin_ob_tag_actual),
                notProvided = notProvided,
                optionalTag = optionalTag,
                palette = palette,
                modifier = Modifier.weight(1f),
                onClick = { onJumpToStep(3) }
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            SnapshotMetricCard(
                label = stringResource(R.string.fin_ob_metric_assets),
                value = snapshot.totalAssets,
                currencyCode = currencyCode,
                tag = stringResource(R.string.fin_ob_tag_est_val),
                notProvided = notProvided,
                optionalTag = optionalTag,
                palette = palette,
                modifier = Modifier.weight(1f),
                onClick = { onJumpToStep(3) }
            )
            SnapshotMetricCard(
                label = stringResource(R.string.fin_ob_metric_liabilities),
                value = snapshot.outstandingLiabilities,
                currencyCode = currencyCode,
                tag = stringResource(R.string.fin_ob_tag_outstanding),
                notProvided = notProvided,
                optionalTag = optionalTag,
                palette = palette,
                modifier = Modifier.weight(1f),
                onClick = { onJumpToStep(3) }
            )
        }

        // Monthly Cash Flow Comparison Chart (only when income or expenses exist)
        if (snapshot.monthlyIncome != null || snapshot.monthlyExpenses != null) {
            val maxFlow = maxOf(snapshot.monthlyIncome ?: 0.0, snapshot.monthlyExpenses ?: 0.0, 1.0)
            val incomeRatio by animateFloatAsState(
                targetValue = ((snapshot.monthlyIncome ?: 0.0) / maxFlow).toFloat().coerceIn(0f, 1f),
                animationSpec = tween(520, easing = FinObEaseOut),
                label = "cf_income"
            )
            val expenseRatio by animateFloatAsState(
                targetValue = ((snapshot.monthlyExpenses ?: 0.0) / maxFlow).toFloat().coerceIn(0f, 1f),
                animationSpec = tween(520, easing = FinObEaseOut),
                label = "cf_expense"
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.surfaceCard)
                    .border(1.dp, palette.border, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.fin_ob_chart_title),
                    color = palette.textPrimary,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp
                )
                CashFlowBarRow(
                    label = stringResource(R.string.fin_ob_chart_income),
                    valueLabel = snapshot.monthlyIncome?.let { formatFinObMoney(currencyCode, it) } ?: "—",
                    ratio = incomeRatio,
                    brush = Brush.linearGradient(listOf(palette.accentStart, palette.accentEnd)),
                    palette = palette
                )
                CashFlowBarRow(
                    label = stringResource(R.string.fin_ob_chart_expenses),
                    valueLabel = snapshot.monthlyExpenses?.let { formatFinObMoney(currencyCode, it) } ?: "—",
                    ratio = expenseRatio,
                    brush = Brush.linearGradient(listOf(palette.expenseAmber, palette.expenseAmber)),
                    palette = palette
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun FinObStepHeader(
    title: String,
    subtitle: String,
    palette: FinObThemePalette
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            color = palette.textPrimary,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 22.sp,
            letterSpacing = (-0.6).sp,
            lineHeight = 27.sp
        )
        Text(
            text = subtitle,
            color = palette.textSecondary,
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 13.sp,
            lineHeight = 19.sp
        )
    }
}

@Composable
private fun FinObSectionTitleRow(
    title: String,
    palette: FinObThemePalette
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(palette.accentStart, palette.accentEnd)))
            )
            Text(
                text = title,
                color = palette.textPrimary,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }
        Text(
            text = stringResource(R.string.fin_ob_optional),
            color = palette.textMuted,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun SnapshotMetricCard(
    label: String,
    value: Double?,
    currencyCode: String,
    tag: String,
    notProvided: String,
    optionalTag: String,
    palette: FinObThemePalette,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(palette.surfaceCard)
            .border(1.dp, palette.border, RoundedCornerShape(14.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            color = palette.textSecondary,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value?.let { formatFinObMoney(currencyCode, it) } ?: notProvided,
            color = if (value != null) palette.textPrimary else palette.textMuted,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = if (value != null) FontWeight.ExtraBold else FontWeight.SemiBold,
            fontSize = if (value != null) 14.5.sp else 12.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(fontFeatureSettings = "tnum")
        )
        Text(
            text = if (value != null) tag else optionalTag,
            color = palette.textMuted,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 10.sp
        )
    }
}

@Composable
private fun CashFlowBarRow(
    label: String,
    valueLabel: String,
    ratio: Float,
    brush: Brush,
    palette: FinObThemePalette
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                color = palette.textSecondary,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.5.sp
            )
            Text(
                text = valueLabel,
                color = palette.textPrimary,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.5.sp,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
                .background(palette.surface)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(ratio)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(brush)
            )
        }
    }
}
