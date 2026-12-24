package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.AuthThemePalette
import com.example.ui.theme.PlusJakartaSansFontFamily
import kotlinx.coroutines.delay
import java.util.Locale

internal const val DEMO_OTP_CODE = "1234"
private const val OTP_COUNTDOWN_SECONDS = 120

@Composable
internal fun AuthOtpVerificationContent(
    emailDisplay: String,
    palette: AuthThemePalette,
    isVerifying: Boolean,
    externalError: String?,
    onBack: () -> Unit,
    onVerifyOtp: (code: String, onOtpInvalid: (String) -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    val digits = remember { mutableStateListOf("", "", "", "") }
    val focusRequesters = remember { List(4) { FocusRequester() } }
    var focusedIndex by remember { mutableIntStateOf(-1) }
    var otpError by remember { mutableStateOf<String?>(null) }
    var secondsLeft by rememberSaveable { mutableIntStateOf(OTP_COUNTDOWN_SECONDS) }
    var resendCounter by rememberSaveable { mutableIntStateOf(0) }
    var toastMessage by remember { mutableStateOf<String?>(null) }

    val expiredMsg = stringResource(R.string.otp_expired_error)
    val resendToastText = stringResource(R.string.otp_resend_toast)
    val combinedError = externalError ?: otpError

    LaunchedEffect(Unit) {
        delay(300)
        runCatching { focusRequesters[0].requestFocus() }
    }

    LaunchedEffect(resendCounter) {
        secondsLeft = OTP_COUNTDOWN_SECONDS
        while (secondsLeft > 0) {
            delay(1000L)
            secondsLeft--
        }
    }

    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(2600L)
            toastMessage = null
        }
    }

    val enteredCode = digits.joinToString("")
    val mins = secondsLeft / 60
    val secs = secondsLeft % 60
    val formattedTimer = String.format(Locale.US, "%02d:%02d", mins, secs)
    val canVerify = enteredCode.length == 4 && !isVerifying

    fun submitCode() {
        if (enteredCode.length != 4) return
        if (secondsLeft <= 0) {
            otpError = expiredMsg
            return
        }
        otpError = null
        onVerifyOtp(enteredCode) { errMsg ->
            otpError = errMsg
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("otp_back_button")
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

            Spacer(modifier = Modifier.height(14.dp))

            Column(
                modifier = Modifier
                    .widthIn(max = 360.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Mail Badge
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(palette.otpBadgeBg)
                        .border(1.dp, palette.otpBadgeBorder, RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    OtpMailIcon(
                        tint = palette.linkBlue,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Text(
                    text = stringResource(R.string.otp_title),
                    color = palette.textPrimary,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp,
                    letterSpacing = (-0.6).sp,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = stringResource(R.string.otp_desc),
                    color = palette.textSecondary,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 13.5.sp,
                    lineHeight = 20.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.widthIn(max = 290.dp)
                )

                Surface(
                    shape = CircleShape,
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.border)
                ) {
                    Text(
                        text = emailDisplay,
                        color = palette.textPrimary,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // 4 Separate Numeric OTP Digit Boxes
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 288.dp)
                        .testTag("verify_otp_input"),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    digits.forEachIndexed { idx, digit ->
                        val isBoxFocused = focusedIndex == idx
                        val hasErr = combinedError != null
                        val boxBorder by animateColorAsState(
                            targetValue = when {
                                hasErr -> palette.error
                                isBoxFocused -> palette.borderFocus
                                else -> palette.borderStrong
                            },
                            animationSpec = tween(160),
                            label = "otp_box_border_$idx"
                        )
                        val boxBg by animateColorAsState(
                            targetValue = if (isBoxFocused) palette.surfaceInputFocus else palette.surfaceInput,
                            animationSpec = tween(160),
                            label = "otp_box_bg_$idx"
                        )
                        val digitCd = stringResource(R.string.otp_digit_cd, idx + 1)

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(60.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(boxBg)
                                .border(
                                    width = if (isBoxFocused || hasErr) 1.8.dp else 1.5.dp,
                                    color = boxBorder,
                                    shape = RoundedCornerShape(14.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            BasicTextField(
                                value = digit,
                                onValueChange = { raw ->
                                    val clean = raw.filter(Char::isDigit)
                                    otpError = null
                                    if (clean.length > 1) {
                                        val paste = clean.take(4)
                                        val start = if (paste.length >= 4) 0 else idx
                                        paste.forEachIndexed { offset, ch ->
                                            val targetIdx = start + offset
                                            if (targetIdx < 4) {
                                                digits[targetIdx] = ch.toString()
                                            }
                                        }
                                        val nextFocus = minOf(start + paste.length, 3)
                                        runCatching { focusRequesters[nextFocus].requestFocus() }
                                    } else {
                                        digits[idx] = clean
                                        if (clean.isNotEmpty() && idx < 3) {
                                            runCatching { focusRequesters[idx + 1].requestFocus() }
                                        }
                                    }
                                },
                                singleLine = true,
                                textStyle = TextStyle(
                                    color = palette.textPrimary,
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 24.sp,
                                    textAlign = TextAlign.Center
                                ),
                                cursorBrush = SolidColor(palette.borderFocus),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = if (idx == 3) ImeAction.Done else ImeAction.Next
                                ),
                                keyboardActions = KeyboardActions(
                                    onNext = {
                                        if (idx < 3) {
                                            runCatching { focusRequesters[idx + 1].requestFocus() }
                                        }
                                    },
                                    onDone = { submitCode() }
                                ),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .focusRequester(focusRequesters[idx])
                                    .onFocusChanged { if (it.isFocused) focusedIndex = idx else if (focusedIndex == idx) focusedIndex = -1 }
                                    .onPreviewKeyEvent { keyEvent ->
                                        if (keyEvent.type == KeyEventType.KeyDown &&
                                            keyEvent.key == Key.Backspace &&
                                            digits[idx].isEmpty() &&
                                            idx > 0
                                        ) {
                                            digits[idx - 1] = ""
                                            otpError = null
                                            runCatching { focusRequesters[idx - 1].requestFocus() }
                                            true
                                        } else {
                                            false
                                        }
                                    }
                                    .semantics { contentDescription = digitCd }
                                    .testTag("otp_digit_$idx"),
                                decorationBox = { innerTextField ->
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        innerTextField()
                                    }
                                }
                            )
                        }
                    }
                }

                AuthAlertBanner(
                    message = combinedError,
                    palette = palette,
                    isSuccess = false,
                    modifier = Modifier.widthIn(max = 296.dp)
                )

                // Countdown Timer / Resend Code CTA
                Box(
                    modifier = Modifier.heightIn(min = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (secondsLeft > 0) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.otp_resend_in),
                                color = palette.textSecondary,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 13.sp
                            )
                            Text(
                                text = formattedTimer,
                                color = palette.linkBlue,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                style = TextStyle(fontFeatureSettings = "tnum")
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(CircleShape)
                                .clickable(role = Role.Button) {
                                    for (i in 0..3) digits[i] = ""
                                    otpError = null
                                    resendCounter++
                                    toastMessage = resendToastText
                                    runCatching { focusRequesters[0].requestFocus() }
                                }
                                .padding(horizontal = 16.dp)
                                .testTag("resend_otp_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.otp_resend_code),
                                color = palette.linkBlue,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            )
                        }
                    }
                }

                AuthPrimaryButton(
                    text = stringResource(R.string.otp_verify_cta),
                    loadingText = stringResource(R.string.otp_verify_loading),
                    enabled = canVerify,
                    isLoading = isVerifying,
                    palette = palette,
                    testTag = "verify_otp_button",
                    onClick = { submitCode() }
                )

                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = palette.textMuted, fontWeight = FontWeight.Normal)) {
                            append(stringResource(R.string.otp_demo_hint_prefix))
                            append(" ")
                        }
                        withStyle(SpanStyle(color = palette.textPrimary, fontWeight = FontWeight.Bold)) {
                            append(stringResource(R.string.otp_demo_hint_code))
                        }
                    },
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 11.5.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Subtle confirmation toast for code resend
        AnimatedVisibility(
            visible = toastMessage != null,
            enter = fadeIn(tween(220)),
            exit = fadeOut(tween(180)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp, start = 20.dp, end = 20.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = palette.toastBg,
                modifier = Modifier.shadow(10.dp, CircleShape)
            ) {
                Text(
                    text = toastMessage.orEmpty(),
                    color = palette.toastText,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun OtpMailIcon(tint: Color, modifier: Modifier = Modifier) {
    val flap = remember {
        Path().apply {
            moveTo(22f, 7f)
            lineTo(12f, 13f)
            lineTo(2f, 7f)
        }
    }
    Canvas(modifier = modifier) {
        val sc = minOf(size.width / 24f, size.height / 24f)
        val stroke = Stroke(width = 1.9f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        withTransform({ scale(sc, sc, pivot = Offset.Zero) }) {
            drawRoundRect(
                color = tint,
                topLeft = Offset(2f, 4f),
                size = Size(20f, 16f),
                cornerRadius = CornerRadius(3f, 3f),
                style = stroke
            )
            drawPath(path = flap, color = tint, style = stroke)
        }
    }
}
