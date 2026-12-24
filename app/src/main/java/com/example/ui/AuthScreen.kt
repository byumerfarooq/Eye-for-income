package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.auth.AuthHelper
import com.example.auth.AuthValidator
import com.example.auth.LocalSession
import com.example.data.local.RoomFinanceDataSource
import com.example.ui.screens.XpendVectorLogoMark
import com.example.ui.theme.AuthDarkPalette
import com.example.ui.theme.AuthLightPalette
import com.example.ui.theme.AuthThemePalette
import com.example.ui.theme.LocalXpendColors
import com.example.ui.theme.PlusJakartaSansFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

private enum class AuthSubScreen {
    CREDENTIALS,
    VERIFY_EMAIL
}

private val AuthScreenEase = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

@Composable
fun AuthScreen(
    roomDataSource: RoomFinanceDataSource,
    initialSignupMode: Boolean = false,
    onBack: (() -> Unit)? = null,
    onGoogleAuthSuccess: () -> Unit,
    onLocalAuthSuccess: (session: LocalSession, isNewAccount: Boolean) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val isDark = LocalXpendColors.current.isDark
    val palette = if (isDark) AuthDarkPalette else AuthLightPalette

    var subScreen by rememberSaveable { mutableStateOf(AuthSubScreen.CREDENTIALS) }
    var isCreateAccount by rememberSaveable { mutableStateOf(initialSignupMode) }
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showLoginPassword by remember { mutableStateOf(false) }
    var showSignupPassword by remember { mutableStateOf(false) }
    var showConfirmPassword by remember { mutableStateOf(false) }

    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var confirmPasswordError by remember { mutableStateOf<String?>(null) }
    var formError by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var isGoogleLoading by remember { mutableStateOf(false) }
    var isVerifyingOtp by remember { mutableStateOf(false) }
    var otpExternalError by remember { mutableStateOf<String?>(null) }

    var showForgotSheet by rememberSaveable { mutableStateOf(false) }
    var activeLegalDoc by remember { mutableStateOf<AuthLegalDoc?>(null) }

    val invalidEmailMsg = stringResource(R.string.auth_err_email_invalid)
    val loginPasswordRequiredMsg = stringResource(R.string.auth_err_login_password_required)
    val duplicateEmailMsg = stringResource(R.string.auth_err_duplicate_email)
    val invalidCredentialsMsg = stringResource(R.string.auth_err_invalid_credentials)
    val passwordIncompleteMsg = stringResource(R.string.auth_err_password_incomplete)
    val incorrectOtpMsg = stringResource(R.string.otp_incorrect_error)

    val passwordStatus = remember(password) { AuthValidator.inspectPassword(password) }

    fun clearErrors() {
        emailError = null
        passwordError = null
        confirmPasswordError = null
        formError = null
        otpExternalError = null
    }

    // Live debounced duplicate email hint on Signup tab when syntax is valid
    LaunchedEffect(email, isCreateAccount, subScreen) {
        if (!isCreateAccount || subScreen != AuthSubScreen.CREDENTIALS) return@LaunchedEffect
        val clean = AuthValidator.normalizeEmail(email)
        if (clean.isEmpty() || AuthValidator.validateEmail(clean) != null) return@LaunchedEffect
        delay(450)
        val exists = roomDataSource.isEmailRegistered(clean)
        if (exists) {
            emailError = duplicateEmailMsg
        } else if (emailError == duplicateEmailMsg) {
            emailError = null
        }
    }

    fun submitLogin() {
        focusManager.clearFocus()
        clearErrors()
        val cleanEmail = AuthValidator.normalizeEmail(email)
        var hasError = false
        if (AuthValidator.validateEmail(cleanEmail) != null) {
            emailError = invalidEmailMsg
            hasError = true
        }
        if (password.isEmpty()) {
            passwordError = loginPasswordRequiredMsg
            hasError = true
        }
        if (hasError) return

        isLoading = true
        scope.launch {
            val result = roomDataSource.signInLocalAccount(cleanEmail, password)
            isLoading = false
            result.onSuccess { session ->
                onLocalAuthSuccess(session, false)
            }.onFailure { err ->
                val message = when (err) {
                    is IllegalArgumentException -> invalidCredentialsMsg
                    else -> err.message ?: invalidCredentialsMsg
                }
                formError = message
            }
        }
    }

    fun submitSignup() {
        focusManager.clearFocus()
        clearErrors()
        val cleanEmail = AuthValidator.normalizeEmail(email)
        var hasError = false
        if (AuthValidator.validateEmail(cleanEmail) != null) {
            emailError = invalidEmailMsg
            hasError = true
        }
        if (!passwordStatus.isAllSatisfied) {
            passwordError = passwordIncompleteMsg
            hasError = true
        }
        val confirmErr = AuthValidator.validateConfirmPassword(password, confirmPassword)
        if (confirmErr != null) {
            confirmPasswordError = confirmErr
            hasError = true
        }
        if (hasError) return

        isLoading = true
        scope.launch {
            val exists = roomDataSource.isEmailRegistered(cleanEmail)
            if (exists) {
                isLoading = false
                emailError = duplicateEmailMsg
                formError = duplicateEmailMsg
                return@launch
            }
            delay(420)
            isLoading = false
            otpExternalError = null
            subScreen = AuthSubScreen.VERIFY_EMAIL
        }
    }

    fun triggerGoogleSignIn() {
        if (isLoading || isGoogleLoading) return
        clearErrors()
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
            }
        )
    }

    BackHandler(enabled = subScreen == AuthSubScreen.VERIFY_EMAIL || onBack != null) {
        when (subScreen) {
            AuthSubScreen.VERIFY_EMAIL -> {
                otpExternalError = null
                subScreen = AuthSubScreen.CREDENTIALS
            }
            AuthSubScreen.CREDENTIALS -> onBack?.invoke()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AuthAmbientBackground(palette = palette)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .imePadding()
        ) {
            AnimatedContent(
                targetState = subScreen,
                transitionSpec = {
                    if (targetState == AuthSubScreen.VERIFY_EMAIL) {
                        (fadeIn(tween(280, easing = AuthScreenEase)) +
                            slideInHorizontally(tween(300, easing = AuthScreenEase)) { it / 8 })
                            .togetherWith(
                                fadeOut(tween(200, easing = AuthScreenEase)) +
                                    slideOutHorizontally(tween(260, easing = AuthScreenEase)) { -it / 10 }
                            )
                    } else {
                        (fadeIn(tween(280, easing = AuthScreenEase)) +
                            slideInHorizontally(tween(300, easing = AuthScreenEase)) { -it / 8 })
                            .togetherWith(
                                fadeOut(tween(200, easing = AuthScreenEase)) +
                                    slideOutHorizontally(tween(260, easing = AuthScreenEase)) { it / 10 }
                            )
                    }
                },
                label = "auth_sub_screen"
            ) { screen ->
                when (screen) {
                    AuthSubScreen.CREDENTIALS -> {
                        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                            val minContentHeight = maxHeight
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = minContentHeight)
                                    .verticalScroll(rememberScrollState()),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(
                                    modifier = Modifier
                                        .widthIn(max = 440.dp)
                                        .fillMaxWidth()
                                        .padding(horizontal = 24.dp)
                                        .padding(top = if (onBack != null) 8.dp else 28.dp, bottom = 20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    if (onBack != null) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.Start
                                        ) {
                                            IconButton(
                                                onClick = onBack,
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .testTag("auth_back_button")
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = palette.surface,
                                                    border = BorderStroke(1.dp, palette.border),
                                                    modifier = Modifier.size(38.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.ChevronLeft,
                                                            contentDescription = stringResource(R.string.auth_back_cd),
                                                            tint = palette.textPrimary,
                                                            modifier = Modifier.size(22.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                    }

                                    // Brand Header
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(9.dp)
                                        ) {
                                            XpendVectorLogoMark(
                                                cutoutColor = palette.cutout,
                                                modifier = Modifier.size(width = 30.dp, height = 27.dp),
                                                contentDescriptionText = stringResource(R.string.splash_logo_content_description)
                                            )
                                            Text(
                                                text = stringResource(R.string.auth_brand_name),
                                                color = palette.textPrimary,
                                                fontFamily = PlusJakartaSansFontFamily,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 26.sp,
                                                letterSpacing = (-0.8).sp
                                            )
                                        }
                                        Text(
                                            text = stringResource(R.string.auth_tagline),
                                            color = palette.textSecondary,
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 12.5.sp
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(26.dp))

                                    // Fixed Sliding Login / Signup Toggle Bar
                                    AuthSlidingToggleBar(
                                        isSignupSelected = isCreateAccount,
                                        palette = palette,
                                        onSelectLogin = {
                                            if (isCreateAccount && !isLoading) {
                                                isCreateAccount = false
                                                clearErrors()
                                            }
                                        },
                                        onSelectSignup = {
                                            if (!isCreateAccount && !isLoading) {
                                                isCreateAccount = true
                                                clearErrors()
                                            }
                                        }
                                    )

                                    Spacer(modifier = Modifier.height(22.dp))

                                    // Switching Forms below the pinned toggle bar
                                    AnimatedContent(
                                        targetState = isCreateAccount,
                                        transitionSpec = {
                                            val toSignup = targetState
                                            (fadeIn(tween(240, easing = AuthScreenEase)) +
                                                slideInHorizontally(tween(260, easing = AuthScreenEase)) {
                                                    if (toSignup) it / 14 else -it / 14
                                                })
                                                .togetherWith(
                                                    fadeOut(tween(170, easing = AuthScreenEase)) +
                                                        slideOutHorizontally(tween(220, easing = AuthScreenEase)) {
                                                            if (toSignup) -it / 16 else it / 16
                                                        }
                                                )
                                        },
                                        label = "auth_form_switch"
                                    ) { signupMode ->
                                        if (!signupMode) {
                                            Column(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalArrangement = Arrangement.spacedBy(14.dp)
                                            ) {
                                                AuthAlertBanner(message = formError, palette = palette)

                                                AuthLabeledField(
                                                    label = stringResource(R.string.auth_email_label),
                                                    value = email,
                                                    onValueChange = {
                                                        email = it.take(AuthValidator.MAX_EMAIL_LENGTH)
                                                        emailError = null
                                                        formError = null
                                                    },
                                                    placeholder = stringResource(R.string.auth_email_placeholder),
                                                    palette = palette,
                                                    errorMessage = emailError,
                                                    keyboardType = KeyboardType.Email,
                                                    imeAction = ImeAction.Next,
                                                    keyboardActions = KeyboardActions(
                                                        onNext = { focusManager.moveFocus(FocusDirection.Down) }
                                                    ),
                                                    inputTestTag = "local_auth_email_input"
                                                )

                                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                    AuthLabeledField(
                                                        label = stringResource(R.string.auth_password_label),
                                                        value = password,
                                                        onValueChange = {
                                                            password = it.take(AuthValidator.MAX_PASSWORD_LENGTH)
                                                            passwordError = null
                                                            formError = null
                                                        },
                                                        placeholder = stringResource(R.string.auth_login_password_placeholder),
                                                        palette = palette,
                                                        errorMessage = passwordError,
                                                        isPassword = true,
                                                        passwordVisible = showLoginPassword,
                                                        onTogglePasswordVisibility = { showLoginPassword = !showLoginPassword },
                                                        keyboardType = KeyboardType.Password,
                                                        imeAction = ImeAction.Done,
                                                        keyboardActions = KeyboardActions(onDone = { submitLogin() }),
                                                        inputTestTag = "local_auth_password_input"
                                                    )

                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.End
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .heightIn(min = 48.dp)
                                                                .clip(CircleShape)
                                                                .clickable(
                                                                    interactionSource = remember { MutableInteractionSource() },
                                                                    indication = ripple(color = palette.linkBlue.copy(alpha = 0.18f)),
                                                                    role = Role.Button,
                                                                    onClick = { showForgotSheet = true }
                                                                )
                                                                .padding(horizontal = 8.dp)
                                                                .testTag("forgot_password_button"),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Text(
                                                                text = stringResource(R.string.auth_forgot_password),
                                                                color = palette.linkBlue,
                                                                fontFamily = PlusJakartaSansFontFamily,
                                                                fontWeight = FontWeight.SemiBold,
                                                                fontSize = 12.5.sp
                                                            )
                                                        }
                                                    }
                                                }

                                                AuthPrimaryButton(
                                                    text = stringResource(R.string.auth_login_cta),
                                                    loadingText = stringResource(R.string.auth_login_loading),
                                                    palette = palette,
                                                    isLoading = isLoading,
                                                    enabled = !isGoogleLoading,
                                                    testTag = "local_auth_submit_button",
                                                    onClick = { submitLogin() }
                                                )

                                                AuthOrDivider(palette = palette)

                                                AuthGoogleButton(
                                                    text = stringResource(R.string.auth_google_cta),
                                                    palette = palette,
                                                    isLoading = isGoogleLoading,
                                                    enabled = !isLoading,
                                                    testTag = "google_sign_in_button",
                                                    onClick = { triggerGoogleSignIn() }
                                                )
                                            }
                                        } else {
                                            Column(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalArrangement = Arrangement.spacedBy(14.dp)
                                            ) {
                                                AuthAlertBanner(message = formError, palette = palette)

                                                AuthLabeledField(
                                                    label = stringResource(R.string.auth_email_label),
                                                    value = email,
                                                    onValueChange = {
                                                        email = it.take(AuthValidator.MAX_EMAIL_LENGTH)
                                                        emailError = null
                                                        formError = null
                                                    },
                                                    placeholder = stringResource(R.string.auth_email_placeholder),
                                                    palette = palette,
                                                    errorMessage = emailError,
                                                    keyboardType = KeyboardType.Email,
                                                    imeAction = ImeAction.Next,
                                                    keyboardActions = KeyboardActions(
                                                        onNext = { focusManager.moveFocus(FocusDirection.Down) }
                                                    ),
                                                    inputTestTag = "local_auth_email_input"
                                                )

                                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    AuthLabeledField(
                                                        label = stringResource(R.string.auth_password_label),
                                                        value = password,
                                                        onValueChange = {
                                                            password = it.take(AuthValidator.MAX_PASSWORD_LENGTH)
                                                            passwordError = null
                                                            formError = null
                                                        },
                                                        placeholder = stringResource(R.string.auth_signup_password_placeholder),
                                                        palette = palette,
                                                        errorMessage = passwordError,
                                                        isPassword = true,
                                                        passwordVisible = showSignupPassword,
                                                        onTogglePasswordVisibility = { showSignupPassword = !showSignupPassword },
                                                        keyboardType = KeyboardType.Password,
                                                        imeAction = ImeAction.Next,
                                                        keyboardActions = KeyboardActions(
                                                            onNext = { focusManager.moveFocus(FocusDirection.Down) }
                                                        ),
                                                        inputTestTag = "local_auth_password_input"
                                                    )

                                                    PasswordRequirementIndicators(
                                                        status = passwordStatus,
                                                        palette = palette
                                                    )
                                                }

                                                AuthLabeledField(
                                                    label = stringResource(R.string.auth_confirm_password_label),
                                                    value = confirmPassword,
                                                    onValueChange = {
                                                        confirmPassword = it.take(AuthValidator.MAX_PASSWORD_LENGTH)
                                                        confirmPasswordError = null
                                                        formError = null
                                                    },
                                                    placeholder = stringResource(R.string.auth_confirm_password_placeholder),
                                                    palette = palette,
                                                    errorMessage = confirmPasswordError,
                                                    isPassword = true,
                                                    passwordVisible = showConfirmPassword,
                                                    onTogglePasswordVisibility = { showConfirmPassword = !showConfirmPassword },
                                                    keyboardType = KeyboardType.Password,
                                                    imeAction = ImeAction.Done,
                                                    keyboardActions = KeyboardActions(onDone = { submitSignup() }),
                                                    inputTestTag = "local_auth_confirm_password_input"
                                                )

                                                Spacer(modifier = Modifier.height(2.dp))

                                                AuthPrimaryButton(
                                                    text = stringResource(R.string.auth_signup_cta),
                                                    loadingText = stringResource(R.string.auth_signup_loading),
                                                    palette = palette,
                                                    isLoading = isLoading,
                                                    enabled = !isGoogleLoading,
                                                    testTag = "local_auth_submit_button",
                                                    onClick = { submitSignup() }
                                                )

                                                AuthOrDivider(palette = palette)

                                                AuthGoogleButton(
                                                    text = stringResource(R.string.auth_google_cta),
                                                    palette = palette,
                                                    isLoading = isGoogleLoading,
                                                    enabled = !isLoading,
                                                    testTag = "google_sign_in_button",
                                                    onClick = { triggerGoogleSignIn() }
                                                )
                                            }
                                        }
                                    }
                                }

                                // Pinned Legal Footer
                                AuthLegalFooter(
                                    palette = palette,
                                    onOpenDoc = { activeLegalDoc = it }
                                )
                            }
                        }
                    }

                    AuthSubScreen.VERIFY_EMAIL -> {
                        val cleanEmail = AuthValidator.normalizeEmail(email)
                        AuthOtpVerificationContent(
                            emailDisplay = cleanEmail,
                            palette = palette,
                            isVerifying = isVerifyingOtp,
                            externalError = otpExternalError,
                            onBack = {
                                otpExternalError = null
                                subScreen = AuthSubScreen.CREDENTIALS
                            },
                            onVerifyOtp = { code, onOtpInvalid ->
                                otpExternalError = null
                                if (code != DEMO_OTP_CODE) {
                                    onOtpInvalid(incorrectOtpMsg)
                                    return@AuthOtpVerificationContent
                                }
                                isVerifyingOtp = true
                                scope.launch {
                                    val derivedName = deriveDisplayNameFromEmail(cleanEmail)
                                    val result = roomDataSource.registerLocalAccount(
                                        email = cleanEmail,
                                        password = password,
                                        displayName = derivedName
                                    )
                                    isVerifyingOtp = false
                                    result.onSuccess { session ->
                                        onLocalAuthSuccess(session, true)
                                    }.onFailure { err ->
                                        otpExternalError = err.message ?: duplicateEmailMsg
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    if (showForgotSheet) {
        AuthForgotPasswordSheet(
            initialEmail = AuthValidator.normalizeEmail(email),
            palette = palette,
            onDismiss = { showForgotSheet = false }
        )
    }

    val openDoc = activeLegalDoc
    if (openDoc != null) {
        AuthLegalModalSheet(
            doc = openDoc,
            palette = palette,
            onDismiss = { activeLegalDoc = null }
        )
    }
}

@Composable
private fun AuthLegalFooter(
    palette: AuthThemePalette,
    onOpenDoc: (AuthLegalDoc) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(palette.border)
        )
        Row(
            modifier = Modifier
                .widthIn(max = 440.dp)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegalFooterLink(
                label = stringResource(R.string.legal_terms),
                palette = palette,
                testTag = "legal_terms_link",
                onClick = { onOpenDoc(AuthLegalDoc.TERMS) }
            )
            Text("·", color = palette.textMuted, fontSize = 11.sp)
            LegalFooterLink(
                label = stringResource(R.string.legal_privacy),
                palette = palette,
                testTag = "legal_privacy_link",
                onClick = { onOpenDoc(AuthLegalDoc.PRIVACY) }
            )
            Text("·", color = palette.textMuted, fontSize = 11.sp)
            LegalFooterLink(
                label = stringResource(R.string.legal_subscriptions),
                palette = palette,
                testTag = "legal_subscriptions_link",
                onClick = { onOpenDoc(AuthLegalDoc.SUBSCRIPTIONS) }
            )
        }
    }
}

@Composable
private fun LegalFooterLink(
    label: String,
    palette: AuthThemePalette,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = palette.linkBlue.copy(alpha = 0.16f)),
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = 6.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = palette.textSecondary,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

private fun deriveDisplayNameFromEmail(email: String): String {
    val localPart = email.substringBefore('@')
    val cleaned = localPart
        .replace(Regex("[._+-]+"), " ")
        .replace(Regex("[^A-Za-z ]"), "")
        .trim()
    if (cleaned.length < 2) return "Xpend User"
    return cleaned
        .split(Regex("\\s+"))
        .filter { it.isNotEmpty() }
        .joinToString(" ") { word ->
            word.lowercase(Locale.US).replaceFirstChar { it.titlecase(Locale.US) }
        }
        .take(50)
}
