package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.auth.AuthValidator
import com.example.auth.PasswordRequirementStatus
import com.example.ui.theme.AuthThemePalette
import com.example.ui.theme.PlusJakartaSansFontFamily
import kotlinx.coroutines.delay

private val AuthEaseOut = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)

@Composable
internal fun AuthAmbientBackground(
    palette: AuthThemePalette,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(palette.bgTop, palette.bgBottom)
            )
        )
        val maxDim = maxOf(size.width, size.height)
        val tr = Offset(size.width * 0.85f, size.height * 0.06f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(palette.glowTopRight, Color.Transparent),
                center = tr,
                radius = maxDim * 0.45f
            ),
            radius = maxDim * 0.45f,
            center = tr
        )
        val bl = Offset(size.width * 0.10f, size.height * 0.92f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(palette.glowBottomLeft, Color.Transparent),
                center = bl,
                radius = maxDim * 0.45f
            ),
            radius = maxDim * 0.45f,
            center = bl
        )
    }
}

@Composable
internal fun AuthSlidingToggleBar(
    isSignupSelected: Boolean,
    palette: AuthThemePalette,
    onSelectLogin: () -> Unit,
    onSelectSignup: () -> Unit,
    modifier: Modifier = Modifier
) {
    val outerShape = RoundedCornerShape(14.dp)
    val pillShape = RoundedCornerShape(10.dp)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(outerShape)
            .background(palette.toggleBg)
            .border(1.dp, palette.border, outerShape)
            .padding(4.dp)
    ) {
        val tabWidth = maxWidth / 2f
        val indicatorOffset by animateDpAsState(
            targetValue = if (isSignupSelected) tabWidth else 0.dp,
            animationSpec = tween(durationMillis = 280, easing = AuthEaseOut),
            label = "auth_toggle_indicator"
        )

        Box(
            modifier = Modifier
                .offset(x = indicatorOffset)
                .width(tabWidth)
                .fillMaxHeight()
                .shadow(
                    elevation = 6.dp,
                    shape = pillShape,
                    ambientColor = palette.accentStart.copy(alpha = 0.28f),
                    spotColor = palette.accentStart.copy(alpha = 0.28f)
                )
                .clip(pillShape)
                .background(
                    Brush.linearGradient(colors = listOf(palette.accentStart, palette.accentEnd))
                )
        )

        Row(modifier = Modifier.fillMaxSize()) {
            val loginTextColor by animateColorAsState(
                targetValue = if (!isSignupSelected) Color.White else palette.textSecondary,
                animationSpec = tween(220),
                label = "login_tab_color"
            )
            val signupTextColor by animateColorAsState(
                targetValue = if (isSignupSelected) Color.White else palette.textSecondary,
                animationSpec = tween(220),
                label = "signup_tab_color"
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(pillShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = Color.White.copy(alpha = 0.2f)),
                        role = Role.Tab,
                        onClick = onSelectLogin
                    )
                    .testTag("local_auth_tab_signin"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.auth_tab_login),
                    color = loginTextColor,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(pillShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = Color.White.copy(alpha = 0.2f)),
                        role = Role.Tab,
                        onClick = onSelectSignup
                    )
                    .testTag("local_auth_tab_register"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.auth_tab_signup),
                    color = signupTextColor,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
internal fun AuthLabeledField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    palette: AuthThemePalette,
    modifier: Modifier = Modifier,
    errorMessage: String? = null,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onTogglePasswordVisibility: (() -> Unit)? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    inputTestTag: String? = null
) {
    var isFocused by remember { mutableStateOf(false) }
    val hasError = !errorMessage.isNullOrBlank()
    val shape = RoundedCornerShape(14.dp)

    val borderColor by animateColorAsState(
        targetValue = when {
            hasError -> palette.error
            isFocused -> palette.borderFocus
            else -> palette.border
        },
        animationSpec = tween(180),
        label = "field_border"
    )
    val bgColor by animateColorAsState(
        targetValue = if (isFocused) palette.surfaceInputFocus else palette.surfaceInput,
        animationSpec = tween(180),
        label = "field_bg"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            color = palette.textPrimary,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.5.sp
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(shape)
                .background(bgColor)
                .border(width = if (isFocused || hasError) 1.4.dp else 1.dp, color = borderColor, shape = shape)
                .padding(start = 14.dp, end = if (isPassword) 0.dp else 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val fieldModifier = if (inputTestTag != null) {
                Modifier
                    .weight(1f)
                    .testTag(inputTestTag)
            } else {
                Modifier.weight(1f)
            }

            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(
                    color = palette.textPrimary,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp
                ),
                cursorBrush = SolidColor(palette.borderFocus),
                visualTransformation = if (isPassword && !passwordVisible) {
                    PasswordVisualTransformation()
                } else {
                    VisualTransformation.None
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = keyboardType,
                    imeAction = imeAction
                ),
                keyboardActions = keyboardActions,
                decorationBox = { innerTextField ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (value.isEmpty()) {
                            Text(
                                text = placeholder,
                                color = palette.textMuted,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Normal,
                                fontSize = 14.sp
                            )
                        }
                        innerTextField()
                    }
                },
                modifier = fieldModifier.onFocusChanged { isFocused = it.isFocused }
            )

            if (isPassword && onTogglePasswordVisibility != null) {
                IconButton(
                    onClick = onTogglePasswordVisibility,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        contentDescription = stringResource(
                            if (passwordVisible) R.string.auth_hide_password else R.string.auth_show_password
                        ),
                        tint = if (isFocused) palette.textPrimary else palette.textMuted,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = hasError,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(140))
        ) {
            Text(
                text = errorMessage.orEmpty(),
                color = palette.error,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 11.5.sp,
                lineHeight = 15.sp
            )
        }
    }
}

@Composable
internal fun AuthAlertBanner(
    message: String?,
    palette: AuthThemePalette,
    isSuccess: Boolean = false,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = !message.isNullOrBlank(),
        enter = fadeIn(tween(200)),
        exit = fadeOut(tween(150)),
        modifier = modifier
    ) {
        val bg = if (isSuccess) palette.successBg else palette.errorBg
        val border = if (isSuccess) palette.successBorder else palette.errorBorder
        val tint = if (isSuccess) palette.success else palette.error

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(bg)
                .border(1.dp, border, RoundedCornerShape(10.dp))
                .padding(horizontal = 13.dp, vertical = 11.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Icon(
                imageVector = if (isSuccess) Icons.Rounded.Check else Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = tint,
                modifier = Modifier
                    .padding(top = 1.dp)
                    .size(16.dp)
            )
            Text(
                text = message.orEmpty(),
                color = tint,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.5.sp,
                lineHeight = 17.5.sp
            )
        }
    }
}

@Composable
internal fun AuthPrimaryButton(
    text: String,
    palette: AuthThemePalette,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    loadingText: String = text,
    testTag: String? = null
) {
    val shape = RoundedCornerShape(14.dp)
    val clickable = enabled && !isLoading
    val baseModifier = modifier
        .fillMaxWidth()
        .height(50.dp)
        .alpha(if (enabled || isLoading) 1f else 0.48f)
        .shadow(
            elevation = if (clickable) 10.dp else 0.dp,
            shape = shape,
            ambientColor = palette.accentStart.copy(alpha = 0.28f),
            spotColor = palette.accentStart.copy(alpha = 0.28f)
        )
        .clip(shape)
        .background(
            Brush.linearGradient(colors = listOf(palette.btnStart, palette.btnEnd))
        )
        .clickable(
            enabled = clickable,
            interactionSource = remember { MutableInteractionSource() },
            indication = ripple(color = Color.White.copy(alpha = 0.24f)),
            role = Role.Button,
            onClick = onClick
        )
    val finalModifier = if (testTag != null) baseModifier.testTag(testTag) else baseModifier

    Box(modifier = finalModifier, contentAlignment = Alignment.Center) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(17.dp),
                    strokeWidth = 2.2.dp,
                    color = Color.White
                )
            }
            Text(
                text = if (isLoading) loadingText else text,
                color = Color.White,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                letterSpacing = (-0.15).sp
            )
        }
    }
}

@Composable
internal fun AuthGoogleButton(
    text: String,
    palette: AuthThemePalette,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    loadingText: String = stringResource(R.string.auth_google_loading),
    testTag: String? = null
) {
    val shape = RoundedCornerShape(14.dp)
    val clickable = enabled && !isLoading
    val baseModifier = modifier
        .fillMaxWidth()
        .height(48.dp)
        .alpha(if (enabled || isLoading) 1f else 0.55f)
        .clip(shape)
        .background(palette.googleBg)
        .border(1.dp, palette.borderStrong, shape)
        .clickable(
            enabled = clickable,
            interactionSource = remember { MutableInteractionSource() },
            indication = ripple(color = palette.accentEnd.copy(alpha = 0.2f)),
            role = Role.Button,
            onClick = onClick
        )
    val finalModifier = if (testTag != null) baseModifier.testTag(testTag) else baseModifier

    Box(modifier = finalModifier, contentAlignment = Alignment.Center) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(17.dp),
                    strokeWidth = 2.2.dp,
                    color = palette.linkBlue
                )
            } else {
                GoogleLogoMark(modifier = Modifier.size(18.dp))
            }
            Text(
                text = if (isLoading) loadingText else text,
                color = palette.googleText,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
private fun GoogleLogoMark(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val strokeW = size.width * 0.20f
        val inset = strokeW / 2f + size.width * 0.04f
        val arcSize = androidx.compose.ui.geometry.Size(
            size.width - inset * 2f,
            size.height - inset * 2f
        )
        val tl = Offset(inset, inset)
        val stroke = Stroke(width = strokeW)

        // Official 4-segment brand G mark
        drawArc(Color(0xFFEA4335), startAngle = 215f, sweepAngle = 100f, useCenter = false, topLeft = tl, size = arcSize, style = stroke)
        drawArc(Color(0xFFFBBC05), startAngle = 140f, sweepAngle = 78f, useCenter = false, topLeft = tl, size = arcSize, style = stroke)
        drawArc(Color(0xFF34A853), startAngle = 42f, sweepAngle = 102f, useCenter = false, topLeft = tl, size = arcSize, style = stroke)
        drawArc(Color(0xFF4285F4), startAngle = -8f, sweepAngle = 54f, useCenter = false, topLeft = tl, size = arcSize, style = stroke)
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(size.width * 0.50f, size.height * 0.50f),
            end = Offset(size.width - inset + strokeW * 0.35f, size.height * 0.50f),
            strokeWidth = strokeW
        )
    }
}

@Composable
internal fun AuthOrDivider(palette: AuthThemePalette, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(palette.border)
        )
        Text(
            text = stringResource(R.string.auth_divider_or),
            color = palette.textMuted,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.5.sp
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(palette.border)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PasswordRequirementIndicators(
    status: PasswordRequirementStatus,
    palette: AuthThemePalette,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = stringResource(R.string.auth_pw_requirements),
            color = palette.textSecondary,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 11.5.sp,
            lineHeight = 16.sp
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PwRuleChip(stringResource(R.string.auth_pw_rule_len), status.minLength, palette)
            PwRuleChip(stringResource(R.string.auth_pw_rule_upper), status.hasUppercase, palette)
            PwRuleChip(stringResource(R.string.auth_pw_rule_lower), status.hasLowercase, palette)
            PwRuleChip(stringResource(R.string.auth_pw_rule_num), status.hasDigit, palette)
            PwRuleChip(stringResource(R.string.auth_pw_rule_sym), status.hasSpecialChar, palette)
        }
    }
}

@Composable
private fun PwRuleChip(
    label: String,
    met: Boolean,
    palette: AuthThemePalette
) {
    val bg by animateColorAsState(if (met) palette.successBg else palette.surface, tween(180), label = "pw_bg")
    val border by animateColorAsState(if (met) palette.successBorder else palette.border, tween(180), label = "pw_bd")
    val fg by animateColorAsState(if (met) palette.success else palette.textMuted, tween(180), label = "pw_fg")

    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(bg)
            .border(1.dp, border, CircleShape)
            .padding(horizontal = 8.dp, vertical = 3.5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = if (met) Icons.Rounded.Check else Icons.Rounded.Close,
            contentDescription = null,
            tint = fg,
            modifier = Modifier.size(11.dp)
        )
        Text(
            text = label,
            color = fg,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.5.sp
        )
    }
}

internal enum class AuthLegalDoc {
    TERMS,
    PRIVACY,
    SUBSCRIPTIONS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AuthForgotPasswordSheet(
    initialEmail: String,
    palette: AuthThemePalette,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var email by remember { mutableStateOf(initialEmail) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var isSending by remember { mutableStateOf(false) }
    var sentSuccess by remember { mutableStateOf(false) }
    var pendingSend by remember { mutableStateOf(false) }
    val invalidEmailMsg = stringResource(R.string.auth_err_email_invalid)

    LaunchedEffect(pendingSend) {
        if (pendingSend) {
            isSending = true
            delay(650)
            isSending = false
            sentSuccess = true
            pendingSend = false
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surfaceElevated,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 6.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(palette.borderStrong)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.forgot_title),
                    color = palette.textPrimary,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Surface(
                        shape = CircleShape,
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.auth_close_cd),
                                tint = palette.textSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Text(
                text = stringResource(R.string.forgot_desc),
                color = palette.textSecondary,
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 13.sp,
                lineHeight = 20.sp
            )

            AuthAlertBanner(
                message = if (sentSuccess) stringResource(R.string.forgot_success) else null,
                palette = palette,
                isSuccess = true
            )

            AuthLabeledField(
                label = stringResource(R.string.auth_email_label),
                value = email,
                onValueChange = {
                    email = it.take(AuthValidator.MAX_EMAIL_LENGTH)
                    emailError = null
                    sentSuccess = false
                },
                placeholder = stringResource(R.string.auth_email_placeholder),
                palette = palette,
                errorMessage = emailError,
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Done,
                inputTestTag = "forgot_email_input"
            )

            AuthPrimaryButton(
                text = stringResource(R.string.forgot_send_cta),
                loadingText = stringResource(R.string.forgot_sending),
                isLoading = isSending,
                palette = palette,
                testTag = "forgot_send_button",
                onClick = {
                    val err = AuthValidator.validateEmail(email)
                    if (err != null) {
                        emailError = invalidEmailMsg
                    } else {
                        emailError = null
                        pendingSend = true
                    }
                }
            )

            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .heightIn(min = 48.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onDismiss)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.forgot_back_to_login),
                    color = palette.linkBlue,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AuthLegalModalSheet(
    doc: AuthLegalDoc,
    palette: AuthThemePalette,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val titleRes = when (doc) {
        AuthLegalDoc.TERMS -> R.string.legal_terms
        AuthLegalDoc.PRIVACY -> R.string.legal_privacy
        AuthLegalDoc.SUBSCRIPTIONS -> R.string.legal_subscriptions
    }
    val p1Res = when (doc) {
        AuthLegalDoc.TERMS -> R.string.legal_terms_p1
        AuthLegalDoc.PRIVACY -> R.string.legal_privacy_p1
        AuthLegalDoc.SUBSCRIPTIONS -> R.string.legal_subscriptions_p1
    }
    val p2Res = when (doc) {
        AuthLegalDoc.TERMS -> R.string.legal_terms_p2
        AuthLegalDoc.PRIVACY -> R.string.legal_privacy_p2
        AuthLegalDoc.SUBSCRIPTIONS -> R.string.legal_subscriptions_p2
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surfaceElevated,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 6.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(palette.borderStrong)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(titleRes),
                    color = palette.textPrimary,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Surface(
                        shape = CircleShape,
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.auth_close_cd),
                                tint = palette.textSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Text(
                text = stringResource(p1Res),
                color = palette.textPrimary,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                lineHeight = 20.sp
            )
            Text(
                text = stringResource(p2Res),
                color = palette.textSecondary,
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 13.sp,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            AuthPrimaryButton(
                text = stringResource(R.string.legal_close),
                palette = palette,
                onClick = onDismiss,
                testTag = "legal_close_button"
            )
        }
    }
}
