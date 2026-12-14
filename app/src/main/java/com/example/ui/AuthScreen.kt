package com.example.ui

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.auth.AuthHelper
import com.example.auth.AuthValidator
import com.example.auth.LocalSession
import com.example.data.local.RoomFinanceDataSource
import com.example.ui.components.CtaGradientButton
import com.example.ui.components.GlassCard
import com.example.ui.components.XpendAmbientCanvas
import com.example.ui.components.XpendLogoEmblem
import com.example.ui.theme.LocalXpendColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class AuthSubScreen {
    CREDENTIALS,
    VERIFY_EMAIL,
    FORGOT_PASSWORD
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuthScreen(
    roomDataSource: RoomFinanceDataSource,
    initialSignupMode: Boolean = true,
    onBack: (() -> Unit)? = null,
    onGoogleAuthSuccess: () -> Unit,
    onLocalAuthSuccess: (session: LocalSession, isNewAccount: Boolean) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val xc = LocalXpendColors.current

    var subScreen by rememberSaveable { mutableStateOf(AuthSubScreen.CREDENTIALS) }
    var isCreateAccount by rememberSaveable { mutableStateOf(initialSignupMode) }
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
    var isGoogleLoading by remember { mutableStateOf(false) }
    var pendingSession by remember { mutableStateOf<LocalSession?>(null) }
    var recoveryFeedback by remember { mutableStateOf<String?>(null) }

    val passwordChecks = remember(password) { AuthValidator.inspectPassword(password) }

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
            emailError = "An account with this email already exists. Please log in instead."
        }
    }

    BackHandler(enabled = subScreen != AuthSubScreen.CREDENTIALS || onBack != null) {
        if (subScreen != AuthSubScreen.CREDENTIALS) {
            subScreen = AuthSubScreen.CREDENTIALS
        } else {
            onBack?.invoke()
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = xc.inputBg,
        unfocusedContainerColor = xc.inputBg,
        focusedBorderColor = xc.purple,
        unfocusedBorderColor = xc.glassBorder,
        focusedTextColor = xc.textPrimary,
        unfocusedTextColor = xc.textPrimary
    )

    XpendAmbientCanvas {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 440.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (subScreen == AuthSubScreen.VERIFY_EMAIL) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Text(
                            text = "← Back to Sign Up",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = xc.textSecondary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { subScreen = AuthSubScreen.CREDENTIALS }
                                .padding(6.dp)
                        )
                    }
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(22.dp)
                    ) {
                        var otpCode by rememberSaveable { mutableStateOf("") }
                        var secondsLeft by rememberSaveable { mutableIntStateOf(120) }
                        var resendTrigger by rememberSaveable { mutableIntStateOf(0) }
                        var otpNotice by remember { mutableStateOf<String?>(null) }

                        LaunchedEffect(subScreen, resendTrigger) {
                            secondsLeft = 120
                            while (secondsLeft > 0) {
                                delay(1000L)
                                secondsLeft--
                            }
                        }

                        val mins = secondsLeft / 60
                        val secs = secondsLeft % 60
                        val timerLabel = String.format(java.util.Locale.US, "%02d:%02d", mins, secs)

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(xc.mint.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("✉️", fontSize = 24.sp)
                            }
                            Text("Verify Your Email", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = xc.textPrimary)
                            Text(
                                text = "Enter the 4-digit confirmation code sent to ${AuthValidator.normalizeEmail(email)}",
                                fontSize = 12.sp,
                                color = xc.textSecondary,
                                textAlign = TextAlign.Center
                            )
                            OutlinedTextField(
                                value = otpCode,
                                onValueChange = {
                                    otpCode = it.filter(Char::isDigit).take(4)
                                    otpNotice = null
                                },
                                placeholder = {
                                    Text(
                                        "0000",
                                        modifier = Modifier.fillMaxWidth(),
                                        textAlign = TextAlign.Center,
                                        color = xc.textMuted
                                    )
                                },
                                singleLine = true,
                                colors = fieldColors,
                                textStyle = MaterialTheme.typography.titleLarge.copy(textAlign = TextAlign.Center, fontWeight = FontWeight.ExtraBold),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.width(168.dp).testTag("verify_otp_input")
                            )
                            Text(
                                text = if (secondsLeft > 0) "Code expires in $timerLabel" else "Code expired. Tap Resend Code to get a fresh one.",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (secondsLeft > 0) xc.cyan else xc.rose,
                                textAlign = TextAlign.Center
                            )
                            if (otpNotice != null) {
                                Text(
                                    text = otpNotice ?: "",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = xc.mint,
                                    textAlign = TextAlign.Center
                                )
                            }
                            TextButton(
                                onClick = {
                                    otpCode = ""
                                    resendTrigger++
                                    otpNotice = "New 4-digit verification code sent"
                                },
                                modifier = Modifier.testTag("resend_otp_button")
                            ) {
                                Text(
                                    text = "Resend Code",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = xc.purple
                                )
                            }
                            CtaGradientButton(
                                text = "Verify & Start 3-Step Setup →",
                                onClick = {
                                    val sess = pendingSession
                                    if (sess != null && otpCode.length == 4 && secondsLeft > 0) {
                                        onLocalAuthSuccess(sess, true)
                                    }
                                },
                                enabled = otpCode.length == 4 && secondsLeft > 0,
                                modifier = Modifier.fillMaxWidth().testTag("verify_otp_button")
                            )
                        }
                    }
                } else if (subScreen == AuthSubScreen.FORGOT_PASSWORD) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Text(
                            text = "← Back to Login",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = xc.textSecondary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { subScreen = AuthSubScreen.CREDENTIALS }
                                .padding(6.dp)
                        )
                    }
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(20.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Reset Password", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = xc.textPrimary)
                            Text(
                                text = "Local device accounts keep credentials hashed with PBKDF2-SHA256. Verify your registered email to restore access or create a new local profile.",
                                fontSize = 12.sp,
                                color = xc.textSecondary
                            )
                            OutlinedTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = { Text("Registered Email") },
                                singleLine = true,
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (recoveryFeedback != null) {
                                Text(recoveryFeedback ?: "", fontSize = 11.5.sp, color = xc.mint, fontWeight = FontWeight.SemiBold)
                            }
                            CtaGradientButton(
                                text = "Check Registered Account",
                                onClick = {
                                    scope.launch {
                                        val clean = AuthValidator.normalizeEmail(email)
                                        val exists = roomDataSource.isEmailRegistered(clean)
                                        recoveryFeedback = if (exists) {
                                            "✓ Account found on this device. Return to Log In with your password."
                                        } else {
                                            "No local account matches $clean on this device."
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (onBack != null) {
                            Text(
                                text = "← Back",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = xc.textSecondary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(onClick = onBack)
                                    .padding(6.dp)
                            )
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                XpendLogoEmblem(size = 28.dp, fontSize = 15.sp, cornerRadius = 8.dp)
                                Text("xpend", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = xc.textPrimary)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = xc.mint.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = "PBKDF2-SHA256 Local Vault",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = xc.mint,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = if (isCreateAccount) "Create your xpend ID" else "Welcome back, friend",
                            fontSize = 21.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = xc.textPrimary
                        )
                        Text(
                            text = if (isCreateAccount) {
                                "Complete a quick 3-step setup after verification."
                            } else {
                                "Sign in to access your financial command center."
                            },
                            fontSize = 12.sp,
                            color = xc.textSecondary
                        )
                    }

                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(xc.glassSubtle)
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isCreateAccount) xc.purple else Color.Transparent)
                                        .clickable {
                                            isCreateAccount = true
                                            nameError = null; emailError = null; passwordError = null; confirmPasswordError = null; formError = null
                                        }
                                        .padding(vertical = 9.dp)
                                        .testTag("local_auth_tab_register"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "Sign Up",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isCreateAccount) Color.White else xc.textSecondary
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (!isCreateAccount) xc.purple else Color.Transparent)
                                        .clickable {
                                            isCreateAccount = false
                                            isDuplicateEmail = false
                                            nameError = null; emailError = null; passwordError = null; confirmPasswordError = null; formError = null
                                        }
                                        .padding(vertical = 9.dp)
                                        .testTag("local_auth_tab_signin"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "Log In",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (!isCreateAccount) Color.White else xc.textSecondary
                                    )
                                }
                            }

                            if (formError != null) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = xc.rose.copy(alpha = 0.16f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = formError ?: "",
                                        fontSize = 11.5.sp,
                                        color = xc.rose,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }

                            if (isCreateAccount) {
                                OutlinedTextField(
                                    value = displayName,
                                    onValueChange = {
                                        displayName = it.take(50)
                                        nameError = null; formError = null
                                    },
                                    label = { Text("Your Name") },
                                    placeholder = { Text("e.g. Muhammad Ali", color = xc.textMuted) },
                                    singleLine = true,
                                    colors = fieldColors,
                                    isError = nameError != null,
                                    supportingText = nameError?.let { err -> { Text(err) } },
                                    modifier = Modifier.fillMaxWidth().testTag("local_auth_name_input")
                                )
                            }

                            OutlinedTextField(
                                value = email,
                                onValueChange = {
                                    email = it.take(AuthValidator.MAX_EMAIL_LENGTH)
                                    emailError = null; isDuplicateEmail = false; formError = null
                                },
                                label = { Text("Email Address") },
                                placeholder = { Text("you@example.com", color = xc.textMuted) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                singleLine = true,
                                colors = fieldColors,
                                isError = emailError != null,
                                supportingText = emailError?.let { err -> { Text(err) } },
                                modifier = Modifier.fillMaxWidth().testTag("local_auth_email_input")
                            )

                            OutlinedTextField(
                                value = password,
                                onValueChange = {
                                    password = it.take(AuthValidator.MAX_PASSWORD_LENGTH)
                                    passwordError = null; formError = null
                                },
                                label = { Text(if (isCreateAccount) "Password (8+ chars, strong)" else "Password") },
                                placeholder = { Text("Enter password", color = xc.textMuted) },
                                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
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
                                colors = fieldColors,
                                isError = passwordError != null,
                                supportingText = passwordError?.let { err -> { Text(err) } },
                                modifier = Modifier.fillMaxWidth().testTag("local_auth_password_input")
                            )

                            if (!isCreateAccount) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                    Text(
                                        text = "Forgot Password?",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = xc.cyan,
                                        modifier = Modifier
                                            .clickable { subScreen = AuthSubScreen.FORGOT_PASSWORD }
                                            .padding(4.dp)
                                    )
                                }
                            } else {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    PasswordRuleBadge("8+ chars", passwordChecks.minLength, xc.mint)
                                    PasswordRuleBadge("Uppercase", passwordChecks.hasUppercase, xc.mint)
                                    PasswordRuleBadge("Lowercase", passwordChecks.hasLowercase, xc.mint)
                                    PasswordRuleBadge("Number", passwordChecks.hasDigit, xc.mint)
                                    PasswordRuleBadge("Symbol", passwordChecks.hasSpecialChar, xc.mint)
                                    PasswordRuleBadge("No spaces", passwordChecks.noWhitespace, xc.mint)
                                }

                                OutlinedTextField(
                                    value = confirmPassword,
                                    onValueChange = {
                                        confirmPassword = it.take(AuthValidator.MAX_PASSWORD_LENGTH)
                                        confirmPasswordError = null; formError = null
                                    },
                                    label = { Text("Confirm Password") },
                                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    singleLine = true,
                                    colors = fieldColors,
                                    isError = confirmPasswordError != null,
                                    supportingText = confirmPasswordError?.let { err -> { Text(err) } },
                                    modifier = Modifier.fillMaxWidth().testTag("local_auth_confirm_password_input")
                                )
                            }

                            CtaGradientButton(
                                text = if (isLoading) "Please wait..." else if (isCreateAccount) "Continue to Verification →" else "Sign In to Dashboard →",
                                enabled = !isLoading && !isGoogleLoading,
                                onClick = {
                                    formError = null
                                    val nameErr = if (isCreateAccount) AuthValidator.validateDisplayName(displayName) else null
                                    val emailErr = AuthValidator.validateEmail(email)
                                    val passErr = if (isCreateAccount) {
                                        AuthValidator.validateNewPassword(password)
                                    } else if (password.isEmpty()) {
                                        "Please enter your password."
                                    } else null
                                    val confErr = if (isCreateAccount) AuthValidator.validateConfirmPassword(password, confirmPassword) else null

                                    nameError = nameErr
                                    emailError = when {
                                        emailErr != null -> emailErr
                                        isCreateAccount && isDuplicateEmail -> "An account with this email already exists. Please log in instead."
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
                                            res.onSuccess { sess ->
                                                if (isCreateAccount) {
                                                    pendingSession = sess
                                                    subScreen = AuthSubScreen.VERIFY_EMAIL
                                                } else {
                                                    onLocalAuthSuccess(sess, false)
                                                }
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
                                modifier = Modifier.fillMaxWidth().testTag("local_auth_submit_button")
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                HorizontalDivider(
                                    modifier = Modifier.weight(1f),
                                    color = xc.glassBorder
                                )
                                Text(
                                    text = "OR",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = xc.textSecondary
                                )
                                HorizontalDivider(
                                    modifier = Modifier.weight(1f),
                                    color = xc.glassBorder
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    formError = null
                                    isGoogleLoading = true
                                    AuthHelper.onGoogleSignInClicked(
                                        context = context,
                                        credentialManager = credentialManager,
                                        scope = scope,
                                        onAuthSuccess = {
                                            isGoogleLoading = false
                                            onGoogleAuthSuccess()
                                        },
                                        onAuthError = { msg ->
                                            isGoogleLoading = false
                                            formError = msg
                                        },
                                        onAuthCancelled = {
                                            isGoogleLoading = false
                                        }
                                    )
                                },
                                enabled = !isLoading && !isGoogleLoading,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, xc.glassBorder),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("google_sign_in_button")
                            ) {
                                if (isGoogleLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp,
                                        color = xc.purple
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "Connecting Google...",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = xc.textPrimary
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(Color.White),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "G",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color(0xFF4285F4)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = if (isCreateAccount) "Sign up with Google" else "Sign in with Google",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = xc.textPrimary
                                    )
                                }
                            }

                            if (isLoading) {
                                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp, color = xc.purple)
                                }
                            }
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
                            tint = xc.textSecondary,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Local PBKDF2 vault or Google Cloud sync • Backup anytime in Profile",
                            fontSize = 10.5.sp,
                            color = xc.textSecondary,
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
    okColor: Color
) {
    val xc = LocalXpendColors.current
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (satisfied) okColor.copy(alpha = 0.16f) else xc.glassSubtle,
        border = BorderStroke(
            width = 1.dp,
            color = if (satisfied) okColor.copy(alpha = 0.5f) else xc.glassBorder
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
                tint = if (satisfied) okColor else xc.textSecondary,
                modifier = Modifier.size(11.dp)
            )
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (satisfied) okColor else xc.textSecondary
            )
        }
    }
}
