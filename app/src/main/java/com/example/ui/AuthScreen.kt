package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.auth.AuthValidator
import com.example.auth.LocalSession
import com.example.data.local.RoomFinanceDataSource
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalFinControlColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuthScreen(
    roomDataSource: RoomFinanceDataSource,
    onLocalAuthSuccess: (LocalSession) -> Unit
) {
    val scope = rememberCoroutineScope()
    val strings = LocalAppStrings.current
    val finColors = LocalFinControlColors.current

    var isCreateAccount by rememberSaveable { mutableStateOf(true) }
    var displayName by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    var nameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var confirmPasswordError by remember { mutableStateOf<String?>(null) }
    var formError by remember { mutableStateOf<String?>(null) }
    var isDuplicateEmail by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    val passwordChecks = remember(password) { AuthValidator.inspectPassword(password) }

    // Live debounced duplicate-email check while creating a new account
    LaunchedEffect(email, isCreateAccount) {
        if (!isCreateAccount) {
            isDuplicateEmail = false
            return@LaunchedEffect
        }
        val clean = AuthValidator.normalizeEmail(email)
        if (AuthValidator.validateEmail(clean) != null) {
            isDuplicateEmail = false
            return@LaunchedEffect
        }
        delay(220)
        val exists = roomDataSource.isEmailRegistered(clean)
        isDuplicateEmail = exists
        if (exists) {
            emailError = "An account with this email already exists. Please sign in instead."
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 440.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Visibility,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "EYE FOR INCOME",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = if (isCreateAccount) "Create your account" else "Welcome back",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = strings.welcomeHeadline,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = isCreateAccount,
                            onClick = {
                                isCreateAccount = true
                                nameError = null
                                emailError = null
                                passwordError = null
                                confirmPasswordError = null
                                formError = null
                            },
                            shape = SegmentedButtonDefaults.itemShape(0, 2),
                            modifier = Modifier.testTag("local_auth_tab_register")
                        ) {
                            Text("Create Account")
                        }
                        SegmentedButton(
                            selected = !isCreateAccount,
                            onClick = {
                                isCreateAccount = false
                                isDuplicateEmail = false
                                nameError = null
                                emailError = null
                                passwordError = null
                                confirmPasswordError = null
                                formError = null
                            },
                            shape = SegmentedButtonDefaults.itemShape(1, 2),
                            modifier = Modifier.testTag("local_auth_tab_signin")
                        ) {
                            Text("Sign In")
                        }
                    }

                    if (formError != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = formError ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    if (isCreateAccount) {
                        OutlinedTextField(
                            value = displayName,
                            onValueChange = {
                                displayName = it.take(50)
                                nameError = null
                                formError = null
                            },
                            label = { Text(strings.displayNameLabel) },
                            singleLine = true,
                            isError = nameError != null,
                            supportingText = nameError?.let { err -> { Text(err) } },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("local_auth_name_input")
                        )
                    }

                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it.take(AuthValidator.MAX_EMAIL_LENGTH)
                            emailError = null
                            isDuplicateEmail = false
                            formError = null
                        },
                        label = { Text("Email") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        isError = emailError != null,
                        supportingText = emailError?.let { err -> { Text(err) } },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("local_auth_email_input")
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it.take(AuthValidator.MAX_PASSWORD_LENGTH)
                            passwordError = null
                            formError = null
                        },
                        label = {
                            Text(if (isCreateAccount) "Password (8+ chars, strong)" else "Password")
                        },
                        visualTransformation = if (showPassword) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = if (showPassword) "Hide password" else "Show password"
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true,
                        isError = passwordError != null,
                        supportingText = passwordError?.let { err -> { Text(err) } },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("local_auth_password_input")
                    )

                    if (isCreateAccount) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PasswordRuleBadge("8+ chars", passwordChecks.minLength, finColors.healthy)
                            PasswordRuleBadge("Uppercase", passwordChecks.hasUppercase, finColors.healthy)
                            PasswordRuleBadge("Lowercase", passwordChecks.hasLowercase, finColors.healthy)
                            PasswordRuleBadge("Number", passwordChecks.hasDigit, finColors.healthy)
                            PasswordRuleBadge("Symbol", passwordChecks.hasSpecialChar, finColors.healthy)
                            PasswordRuleBadge("No spaces", passwordChecks.noWhitespace, finColors.healthy)
                        }

                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = {
                                confirmPassword = it.take(AuthValidator.MAX_PASSWORD_LENGTH)
                                confirmPasswordError = null
                                formError = null
                            },
                            label = { Text("Confirm Password") },
                            visualTransformation = if (showPassword) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            singleLine = true,
                            isError = confirmPasswordError != null,
                            supportingText = confirmPasswordError?.let { err -> { Text(err) } },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("local_auth_confirm_password_input")
                        )
                    }

                    Button(
                        onClick = {
                            formError = null
                            val nameErr = if (isCreateAccount) AuthValidator.validateDisplayName(displayName) else null
                            val emailErr = AuthValidator.validateEmail(email)
                            val passErr = if (isCreateAccount) {
                                AuthValidator.validateNewPassword(password)
                            } else if (password.isEmpty()) {
                                "Please enter your password."
                            } else {
                                null
                            }
                            val confErr = if (isCreateAccount) {
                                AuthValidator.validateConfirmPassword(password, confirmPassword)
                            } else {
                                null
                            }

                            nameError = nameErr
                            emailError = when {
                                emailErr != null -> emailErr
                                isCreateAccount && isDuplicateEmail -> "An account with this email already exists. Please sign in instead."
                                else -> null
                            }
                            passwordError = passErr
                            confirmPasswordError = confErr

                            if (nameError == null && emailError == null && passwordError == null && confirmPasswordError == null) {
                                isLoading = true
                                scope.launch {
                                    val cleanEmail = AuthValidator.normalizeEmail(email)
                                    val res = if (isCreateAccount) {
                                        roomDataSource.registerLocalAccount(cleanEmail, password, displayName)
                                    } else {
                                        roomDataSource.signInLocalAccount(cleanEmail, password)
                                    }
                                    isLoading = false
                                    res.onSuccess { session ->
                                        onLocalAuthSuccess(session)
                                    }.onFailure { err ->
                                        val msg = err.localizedMessage ?: "Authentication failed"
                                        if (msg.contains("exists", ignoreCase = true)) {
                                            emailError = msg
                                        } else {
                                            formError = msg
                                        }
                                    }
                                }
                            }
                        },
                        enabled = !isLoading,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("local_auth_submit_button")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(if (isCreateAccount) "Create Account" else "Sign In")
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Private device login · Optional cloud backup in Profile Settings",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PasswordRuleBadge(
    label: String,
    satisfied: Boolean,
    okColor: androidx.compose.ui.graphics.Color
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (satisfied) {
            okColor.copy(alpha = 0.14f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (satisfied) okColor.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = if (satisfied) Icons.Rounded.Check else Icons.Rounded.Close,
                contentDescription = null,
                tint = if (satisfied) okColor else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (satisfied) okColor else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
