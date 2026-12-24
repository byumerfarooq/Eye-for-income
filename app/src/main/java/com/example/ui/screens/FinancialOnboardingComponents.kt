package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

internal val FinObEaseOut = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)

@Composable
internal fun FinObAmbientBackground(
    palette: FinObThemePalette,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(colors = listOf(palette.bgTop, palette.bgBottom))
        )
        val maxDim = maxOf(size.width, size.height)
        val tr = Offset(size.width * 0.88f, size.height * 0.06f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(palette.glowTopRight, Color.Transparent),
                center = tr,
                radius = maxDim * 0.45f
            ),
            radius = maxDim * 0.45f,
            center = tr
        )
        val bl = Offset(size.width * 0.08f, size.height * 0.92f)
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
internal fun FinObTopBar(
    step: Int,
    palette: FinObThemePalette,
    showBack: Boolean,
    showSkip: Boolean,
    onBack: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress by animateFloatAsState(
        targetValue = (step.coerceIn(1, 4)) / 4f,
        animationSpec = tween(durationMillis = 360, easing = FinObEaseOut),
        label = "fin_ob_progress"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.CenterStart) {
            if (showBack) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("fin_ob_back_button")
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.ChevronLeft,
                                contentDescription = stringResource(R.string.fin_ob_back_cd),
                                tint = palette.textPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = stringResource(R.string.fin_ob_step_format, step),
                color = palette.textSecondary,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.5.sp,
                letterSpacing = 0.2.sp
            )
            Box(
                modifier = Modifier
                    .widthIn(max = 156.dp)
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(palette.border)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(palette.accentStart, palette.accentEnd))
                        )
                )
            }
        }

        Box(modifier = Modifier.size(width = 52.dp, height = 48.dp), contentAlignment = Alignment.CenterEnd) {
            if (showSkip) {
                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(CircleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = palette.linkBlue.copy(alpha = 0.16f)),
                            role = Role.Button,
                            onClick = onSkip
                        )
                        .padding(horizontal = 8.dp)
                        .testTag("fin_ob_skip_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.fin_ob_skip),
                        color = palette.textSecondary,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.5.sp
                    )
                }
            }
        }
    }
}

@Composable
internal fun FinObStickyFooter(
    primaryLabel: String,
    loadingLabel: String,
    isLoading: Boolean,
    primaryEnabled: Boolean,
    palette: FinObThemePalette,
    showEditButton: Boolean,
    onPrimaryClick: () -> Unit,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(palette.footerBg)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(palette.border)
        )
        Column(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .align(Alignment.CenterHorizontally)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val shape = RoundedCornerShape(14.dp)
            val clickable = primaryEnabled && !isLoading
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .alpha(if (primaryEnabled || isLoading) 1f else 0.5f)
                    .shadow(
                        elevation = if (clickable) 10.dp else 0.dp,
                        shape = shape,
                        ambientColor = palette.accentStart.copy(alpha = 0.28f),
                        spotColor = palette.accentStart.copy(alpha = 0.28f)
                    )
                    .clip(shape)
                    .background(Brush.linearGradient(listOf(palette.btnStart, palette.btnEnd)))
                    .clickable(
                        enabled = clickable,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = Color.White.copy(alpha = 0.24f)),
                        role = Role.Button,
                        onClick = onPrimaryClick
                    )
                    .testTag("fin_ob_primary_cta"),
                contentAlignment = Alignment.Center
            ) {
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
                        text = if (isLoading) loadingLabel else primaryLabel,
                        color = Color.White,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp
                    )
                }
            }

            if (showEditButton) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(shape)
                        .background(palette.surface)
                        .border(1.dp, palette.borderStrong, shape)
                        .clickable(
                            enabled = !isLoading,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = palette.accentMid.copy(alpha = 0.16f)),
                            role = Role.Button,
                            onClick = onEditClick
                        )
                        .testTag("fin_ob_edit_info_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.fin_ob_edit_info),
                        color = palette.textPrimary,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp
                    )
                }
            }
        }
    }
}

@Composable
internal fun FinObTextField(
    label: String?,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    palette: FinObThemePalette,
    modifier: Modifier = Modifier,
    optionalTag: Boolean = false,
    errorMessage: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    inputTestTag: String? = null
) {
    var isFocused by remember { mutableStateOf(false) }
    val hasError = !errorMessage.isNullOrBlank()
    val shape = RoundedCornerShape(12.dp)
    val borderColor by animateColorAsState(
        targetValue = when {
            hasError -> palette.error
            isFocused -> palette.borderFocus
            else -> palette.border
        },
        animationSpec = tween(160),
        label = "fin_ob_border"
    )
    val bgColor by animateColorAsState(
        targetValue = if (isFocused) palette.surfaceInputFocus else palette.surfaceInput,
        animationSpec = tween(160),
        label = "fin_ob_bg"
    )

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        if (label != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    color = palette.textPrimary,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (optionalTag) {
                    Text(
                        text = stringResource(R.string.fin_ob_optional),
                        color = palette.textMuted,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 10.5.sp
                    )
                }
            }
        }

        val fieldMod = if (inputTestTag != null) {
            Modifier
                .fillMaxWidth()
                .testTag(inputTestTag)
        } else {
            Modifier.fillMaxWidth()
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 46.dp)
                .clip(shape)
                .background(bgColor)
                .border(if (isFocused || hasError) 1.3.dp else 1.dp, borderColor, shape)
                .padding(horizontal = 12.dp, vertical = 11.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(
                    color = palette.textPrimary,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.5.sp
                ),
                cursorBrush = SolidColor(palette.borderFocus),
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
                keyboardActions = keyboardActions,
                decorationBox = { inner ->
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            color = palette.textMuted,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 13.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    inner()
                },
                modifier = fieldMod.onFocusChanged { isFocused = it.isFocused }
            )
        }

        AnimatedVisibility(visible = hasError, enter = fadeIn(tween(160)), exit = fadeOut(tween(120))) {
            Text(
                text = errorMessage.orEmpty(),
                color = palette.error,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FinObPickerField(
    label: String?,
    selectedLabel: String,
    placeholder: String,
    sheetTitle: String,
    options: List<Pair<String, String>>,
    selectedKey: String,
    palette: FinObThemePalette,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    searchable: Boolean = false,
    searchPlaceholder: String = "",
    testTag: String? = null
) {
    var showSheet by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(12.dp)
    val baseMod = Modifier
        .fillMaxWidth()
        .heightIn(min = 48.dp)
        .clip(shape)
        .background(palette.surfaceInput)
        .border(1.dp, palette.border, shape)
        .clickable(role = Role.Button) { showSheet = true }
        .padding(horizontal = 12.dp)
    val rowMod = if (testTag != null) baseMod.testTag(testTag) else baseMod

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        if (label != null) {
            Text(
                text = label,
                color = palette.textPrimary,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(
            modifier = rowMod,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = selectedLabel.ifBlank { placeholder },
                color = if (selectedLabel.isBlank()) palette.textMuted else palette.textPrimary,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = palette.textMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }

    if (showSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var query by remember { mutableStateOf("") }
        val filtered = remember(options, query) {
            if (!searchable || query.isBlank()) {
                options
            } else {
                val q = query.trim().lowercase(Locale.US)
                options.filter { it.first.lowercase(Locale.US).contains(q) || it.second.lowercase(Locale.US).contains(q) }
            }
        }

        ModalBottomSheet(
            onDismissRequest = { showSheet = false },
            sheetState = sheetState,
            containerColor = palette.surfaceElevated,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = sheetTitle,
                        color = palette.textPrimary,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp
                    )
                    IconButton(onClick = { showSheet = false }, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.auth_close_cd),
                            tint = palette.textSecondary
                        )
                    }
                }

                if (searchable) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.surfaceInput)
                            .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = palette.textMuted,
                            modifier = Modifier.size(18.dp)
                        )
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            textStyle = TextStyle(
                                color = palette.textPrimary,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 13.5.sp
                            ),
                            cursorBrush = SolidColor(palette.borderFocus),
                            decorationBox = { inner ->
                                if (query.isEmpty()) {
                                    Text(
                                        text = searchPlaceholder,
                                        color = palette.textMuted,
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 13.5.sp
                                    )
                                }
                                inner()
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (filtered.isEmpty()) {
                    Text(
                        text = stringResource(R.string.fin_ob_no_match),
                        color = palette.textMuted,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 320.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(filtered) { (title, key) ->
                            val isSelected = key == selectedKey
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) palette.badgeBg else Color.Transparent)
                                    .clickable(role = Role.RadioButton) {
                                        onSelect(key)
                                        showSheet = false
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = title,
                                    color = if (isSelected) palette.linkBlue else palette.textPrimary,
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 13.5.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = palette.linkBlue,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FinObDateField(
    label: String,
    value: String,
    placeholder: String,
    palette: FinObThemePalette,
    onDateSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showDialog by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(12.dp)

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                color = palette.textPrimary,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp
            )
            Text(
                text = stringResource(R.string.fin_ob_optional),
                color = palette.textMuted,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 10.5.sp
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(shape)
                .background(palette.surfaceInput)
                .border(1.dp, palette.border, shape)
                .clickable(role = Role.Button) { showDialog = true }
                .padding(start = 12.dp, end = if (value.isNotEmpty()) 2.dp else 12.dp)
                .testTag("fin_ob_dob_field"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = value.ifBlank { placeholder },
                color = if (value.isBlank()) palette.textMuted else palette.textPrimary,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.5.sp,
                modifier = Modifier.weight(1f)
            )
            if (value.isNotEmpty()) {
                IconButton(onClick = { onDateSelected("") }, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.fin_ob_clear),
                        tint = palette.textMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            } else {
                Icon(
                    imageVector = Icons.Rounded.CalendarToday,
                    contentDescription = null,
                    tint = palette.textMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }

    if (showDialog) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    val millis = datePickerState.selectedDateMillis
                    if (millis != null) {
                        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.US).apply {
                            timeZone = TimeZone.getTimeZone("UTC")
                        }
                        onDateSelected(sdf.format(Date(millis)))
                    }
                    showDialog = false
                }) {
                    Text(stringResource(R.string.fin_ob_done))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text(stringResource(R.string.fin_ob_cancel))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
internal fun FinObAddRowButton(
    label: String,
    palette: FinObThemePalette,
    onClick: () -> Unit,
    testTag: String? = null
) {
    val dashColor = palette.borderStrong
    val baseMod = Modifier
        .fillMaxWidth()
        .heightIn(min = 48.dp)
        .clip(RoundedCornerShape(12.dp))
        .drawBehind {
            drawRoundRect(
                color = dashColor,
                style = Stroke(
                    width = 1.2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                ),
                cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
            )
        }
        .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = ripple(color = palette.accentMid.copy(alpha = 0.14f)),
            role = Role.Button,
            onClick = onClick
        )
    val finalMod = if (testTag != null) baseMod.testTag(testTag) else baseMod

    Box(modifier = finalMod, contentAlignment = Alignment.Center) {
        Text(
            text = label,
            color = palette.linkBlue,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.5.sp
        )
    }
}

@Composable
internal fun FinObItemCard(
    title: String,
    palette: FinObThemePalette,
    showRemove: Boolean,
    onRemove: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(palette.surfaceCard)
            .border(1.dp, palette.border, RoundedCornerShape(14.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                color = palette.textSecondary,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.5.sp
            )
            if (showRemove) {
                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(role = Role.Button, onClick = onRemove)
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.fin_ob_remove),
                        color = palette.error,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.5.sp
                    )
                }
            }
        }
        content()
    }
}

@Composable
internal fun FinObAccordionCard(
    title: String,
    description: String,
    itemCount: Int,
    expanded: Boolean,
    palette: FinObThemePalette,
    onToggle: () -> Unit,
    testTag: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    val borderColor by animateColorAsState(
        targetValue = if (expanded) palette.accentMid.copy(alpha = 0.42f) else palette.border,
        animationSpec = tween(200),
        label = "acc_border"
    )
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(220, easing = FinObEaseOut),
        label = "acc_chev"
    )
    val headerMod = Modifier
        .fillMaxWidth()
        .heightIn(min = 56.dp)
        .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = ripple(color = palette.accentMid.copy(alpha = 0.12f)),
            role = Role.Button,
            onClick = onToggle
        )
        .padding(14.dp)
    val finalHeaderMod = if (testTag != null) headerMod.testTag(testTag) else headerMod

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.surfaceCard)
            .border(1.dp, borderColor, shape)
    ) {
        Row(
            modifier = finalHeaderMod,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    color = palette.textPrimary,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp
                )
                Text(
                    text = description,
                    color = palette.textSecondary,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 11.5.sp,
                    lineHeight = 15.sp
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(shape = CircleShape, color = palette.badgeBg) {
                    Text(
                        text = itemCount.toString(),
                        color = palette.linkBlue,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = if (expanded) palette.linkBlue else palette.textMuted,
                    modifier = Modifier
                        .size(20.dp)
                        .rotate(chevronRotation)
                )
            }
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(tween(240, easing = FinObEaseOut)) + fadeIn(tween(180)),
            exit = shrinkVertically(tween(200, easing = FinObEaseOut)) + fadeOut(tween(140))
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(palette.border)
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    content = content
                )
            }
        }
    }
}

@Composable
internal fun FinObInfoBanner(
    text: String,
    palette: FinObThemePalette,
    isWarning: Boolean = false
) {
    val bg = if (isWarning) palette.warnBg else palette.infoBg
    val border = if (isWarning) palette.warnBorder else palette.infoBorder
    val tint = if (isWarning) palette.warn else palette.linkBlue
    val textColor = if (isWarning) palette.warn else palette.textSecondary

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = if (isWarning) Icons.Rounded.WarningAmber else Icons.Rounded.Info,
            contentDescription = null,
            tint = tint,
            modifier = Modifier
                .padding(top = 1.dp)
                .size(16.dp)
        )
        Text(
            text = text,
            color = textColor,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = if (isWarning) FontWeight.SemiBold else FontWeight.Normal,
            fontSize = 11.5.sp,
            lineHeight = 16.5.sp
        )
    }
}
