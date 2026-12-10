package com.example.ui.sheets

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.SettingsBrightness
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.auth.AppThemeMode
import com.example.auth.StorageMode
import com.example.data.CurrencyOption
import com.example.data.UserProfile
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings

private val defaultProfileRoles = listOf("Personal", "Household", "Freelance", "Business")

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsSheet(
    userEmail: String?,
    storageMode: StorageMode,
    userProfile: UserProfile?,
    selectedMonthLabel: String,
    currentCurrency: CurrencyOption,
    currentMonthlyTarget: Double,
    themeMode: AppThemeMode,
    onChangeThemeMode: (AppThemeMode) -> Unit,
    onDismiss: () -> Unit,
    onSaveProfileAndPreferences: (
        displayName: String,
        profileRole: String,
        languageCode: String,
        currencyCode: String,
        monthlyTargetBudget: Double
    ) -> Unit,
    onOpenCategoryManager: () -> Unit,
    onShareMonthlySummary: () -> Unit,
    onResetMonth: (resetBudgets: Boolean) -> Unit,
    onClearAllEntries: (clearBudgets: Boolean) -> Unit,
    onBackupLocalToGoogleCloud: () -> Unit,
    onRestoreFromGoogleCloud: () -> Unit,
    onSwitchToGoogleCloud: () -> Unit,
    onSwitchToLocal: () -> Unit,
    onSignOut: () -> Unit
) {
    val strings = LocalAppStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val imeVisible = WindowInsets.isImeVisible

    var displayName by remember(userProfile) { mutableStateOf(userProfile?.displayName ?: "") }
    var profileRole by remember(userProfile) {
        mutableStateOf(userProfile?.profileRole?.ifBlank { "Personal" } ?: "Personal")
    }
    var selectedLanguage by remember(userProfile) {
        mutableStateOf(AppLanguage.fromCode(userProfile?.languageCode))
    }
    var selectedCurrency by remember(currentCurrency) { mutableStateOf(currentCurrency) }
    var targetText by remember(currentMonthlyTarget) {
        mutableStateOf(currentMonthlyTarget.toBigDecimal().stripTrailingZeros().toPlainString())
    }
    var errorText by remember { mutableStateOf<String?>(null) }

    var showResetMonthDialog by remember { mutableStateOf(false) }
    var showClearAllDialog by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        properties = ModalBottomSheetProperties(shouldDismissOnBackPress = false)
    ) {
        BackHandler(enabled = !showResetMonthDialog && !showClearAllDialog) {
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
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = strings.settingsTitle,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Account status pill
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (storageMode == StorageMode.LOCAL_DEVICE) {
                            Icons.Rounded.PhoneAndroid
                        } else {
                            Icons.Rounded.CloudDone
                        },
                        contentDescription = "Account storage mode",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (storageMode == StorageMode.LOCAL_DEVICE) {
                                strings.localStorageTitle
                            } else {
                                strings.googleCloudTitle
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = userEmail ?: if (storageMode == StorageMode.LOCAL_DEVICE) "Local Account" else "Google Account Sync",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Appearance (Light / Dark / System)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = strings.themeLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    val options = listOf(
                        Triple(AppThemeMode.SYSTEM, strings.themeSystem, Icons.Rounded.SettingsBrightness),
                        Triple(AppThemeMode.LIGHT, strings.themeLight, Icons.Rounded.LightMode),
                        Triple(AppThemeMode.DARK, strings.themeDark, Icons.Rounded.DarkMode)
                    )
                    options.forEachIndexed { idx, (mode, label, icon) ->
                        SegmentedButton(
                            selected = themeMode == mode,
                            onClick = { onChangeThemeMode(mode) },
                            shape = SegmentedButtonDefaults.itemShape(idx, options.size),
                            icon = {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            modifier = Modifier.testTag("theme_mode_${mode.name.lowercase()}")
                        ) {
                            Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            OutlinedTextField(
                value = displayName,
                onValueChange = { displayName = it.take(50) },
                label = { Text(strings.displayNameLabel) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_name_input")
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = strings.profileRoleLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    defaultProfileRoles.forEach { role ->
                        FilterChip(
                            selected = profileRole == role,
                            onClick = { profileRole = role },
                            label = { Text(role) },
                            modifier = Modifier.testTag("profile_role_chip_${role.lowercase()}")
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = strings.languageLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = selectedLanguage == lang,
                            onClick = { selectedLanguage = lang },
                            label = { Text(lang.nativeName) },
                            modifier = Modifier.testTag("settings_language_chip_${lang.code}")
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = strings.currencyLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CurrencyOption.entries.forEach { option ->
                        FilterChip(
                            selected = selectedCurrency == option,
                            onClick = { selectedCurrency = option },
                            label = { Text("${option.symbol} ${option.code}") }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = targetText,
                onValueChange = {
                    targetText = it
                    errorText = null
                },
                label = { Text("${strings.monthlyCapLabel} (${selectedCurrency.code})") },
                prefix = { Text(selectedCurrency.symbol) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                isError = errorText != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_target_input")
            )

            if (errorText != null) {
                Text(
                    text = errorText ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Button(
                onClick = {
                    val parsed = targetText.trim().ifEmpty { "0" }.toDoubleOrNull()
                    if (parsed == null || parsed < 0.0) {
                        errorText = "Enter a valid target cap (0 or higher)"
                    } else {
                        keyboardController?.hide()
                        focusManager.clearFocus()
                        onSaveProfileAndPreferences(
                            displayName,
                            profileRole,
                            selectedLanguage.code,
                            selectedCurrency.code,
                            parsed
                        )
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_settings_button")
            ) {
                Text(strings.savePreferences)
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Google Cloud Backup & Sync moved inside Profile Settings
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CloudSync,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.cloudBackupTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (storageMode == StorageMode.LOCAL_DEVICE) {
                                    strings.googleCloudDesc
                                } else {
                                    strings.localStorageDesc
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (storageMode == StorageMode.LOCAL_DEVICE) {
                        Button(
                            onClick = onBackupLocalToGoogleCloud,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("backup_to_cloud_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Backup,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.backupToCloudButton,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        OutlinedButton(
                            onClick = onRestoreFromGoogleCloud,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("restore_from_cloud_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudDownload,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.restoreFromCloudButton,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        TextButton(
                            onClick = onSwitchToGoogleCloud,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("switch_to_cloud_button")
                        ) {
                            Text(strings.googleCloudTitle)
                        }
                    } else {
                        OutlinedButton(
                            onClick = onSwitchToLocal,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("switch_to_local_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PhoneAndroid,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.switchToLocalButton)
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = onOpenCategoryManager,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("settings_manage_categories_button")
            ) {
                Icon(Icons.Rounded.Category, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.manageCategories)
            }

            OutlinedButton(
                onClick = onShareMonthlySummary,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("share_summary_button")
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.exportShareSummary)
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            OutlinedButton(
                onClick = { showResetMonthDialog = true },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("reset_month_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.RestartAlt,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${strings.resetMonthButton} ($selectedMonthLabel)",
                    color = MaterialTheme.colorScheme.error
                )
            }

            OutlinedButton(
                onClick = { showClearAllDialog = true },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("clear_all_entries_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteForever,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.clearAllEntriesButton,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.error
                )
            }

            OutlinedButton(
                onClick = onSignOut,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("sign_out_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.signOut, color = MaterialTheme.colorScheme.onSurface)
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    if (showResetMonthDialog) {
        ResetMonthConfirmDialog(
            monthLabel = selectedMonthLabel,
            onDismiss = { showResetMonthDialog = false },
            onConfirm = { resetBudgets ->
                showResetMonthDialog = false
                onResetMonth(resetBudgets)
            }
        )
    }

    if (showClearAllDialog) {
        var alsoClearBudgets by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { showClearAllDialog = false },
            title = { Text(strings.clearAllConfirmTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(strings.clearAllConfirmBody)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { alsoClearBudgets = !alsoClearBudgets },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = alsoClearBudgets,
                            onCheckedChange = { alsoClearBudgets = it }
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.alsoResetBudgets,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showClearAllDialog = false
                        onClearAllEntries(alsoClearBudgets)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier.testTag("confirm_clear_all_button")
                ) {
                    Text(strings.confirm)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearAllDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}

@Composable
fun ResetMonthConfirmDialog(
    monthLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (resetBudgets: Boolean) -> Unit
) {
    val strings = LocalAppStrings.current
    var alsoResetBudgets by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${strings.resetMonthConfirmTitle} ($monthLabel)") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(strings.resetMonthConfirmBody)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { alsoResetBudgets = !alsoResetBudgets },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = alsoResetBudgets,
                        onCheckedChange = { alsoResetBudgets = it }
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.alsoResetBudgets,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(alsoResetBudgets) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                modifier = Modifier.testTag("confirm_reset_month_button")
            ) {
                Text(strings.confirm)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel)
            }
        }
    )
}
