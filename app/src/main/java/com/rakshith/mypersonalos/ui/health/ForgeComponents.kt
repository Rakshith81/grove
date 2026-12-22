package com.rakshith.mypersonalos.ui.health

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** 48dp touch target around a 28dp glass tick, matching the approved preview. */
@Composable
internal fun ForgeCheck(
    checked: Boolean,
    accent: Color,
    glow: Color,
    onToggle: () -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    val bg by animateColorAsState(
        targetValue = if (checked) accent else Color(0x8007080A),
        animationSpec = tween(160),
        label = "checkBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (checked) accent else Color(0x4DFFFFFF),
        animationSpec = tween(160),
        label = "checkBorder"
    )
    val iconAlpha by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = tween(160),
        label = "checkIconAlpha"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (checked) 1f else 0.7f,
        animationSpec = tween(160),
        label = "checkIconScale"
    )
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = { onToggle() })
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .shadow(
                    elevation = if (checked) 7.dp else 2.dp,
                    shape = CircleShape,
                    ambientColor = if (checked) glow else Color.Black,
                    spotColor = if (checked) glow else Color.Black
                )
                .clip(CircleShape)
                .background(bg)
                .border(1.5.dp, borderColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = ForgeIcons.Check,
                contentDescription = null,
                modifier = Modifier
                    .size(15.dp)
                    .graphicsLayer {
                        alpha = iconAlpha
                        scaleX = iconScale
                        scaleY = iconScale
                    },
                tint = Forge.AmberInk
            )
        }
    }
}

@Composable
internal fun ForgeGlyphBox(
    glyph: ForgeGlyph,
    accent: Color,
    dimmed: Boolean = false,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(37.dp)
            .graphicsLayer { alpha = if (dimmed) 0.62f else 1f }
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0x9907080A))
            .border(1.dp, Color(0x17FFFFFF), RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = ForgeIcons.forGlyph(glyph),
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = accent
        )
    }
}

@Composable
internal fun ForgeMoreButton(
    optionsLabel: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var open by remember { mutableStateOf(false) }
    Box(modifier) {
        Box(
            modifier = Modifier
                .size(width = 40.dp, height = 48.dp)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClickLabel = optionsLabel) { open = true }
                .semantics { contentDescription = optionsLabel },
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color(0x8007080A))
                    .border(1.dp, Color(0x33FFFFFF), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = ForgeIcons.Dots,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = Color(0xB8F4F1EC)
                )
            }
        }
        DropdownMenu(
            expanded = open,
            onDismissRequest = { open = false },
            containerColor = Color(0xFF161A1F),
            tonalElevation = 0.dp,
            shadowElevation = 14.dp,
            shape = RoundedCornerShape(12.dp)
        ) {
            DropdownMenuItem(
                text = { Text("Edit", fontSize = 12.5.sp, color = Forge.MenuText) },
                leadingIcon = {
                    Icon(ForgeIcons.Edit, null, Modifier.size(17.dp), tint = Color(0xA8F4F1EC))
                },
                onClick = {
                    open = false
                    onEdit()
                }
            )
            DropdownMenuItem(
                text = { Text("Delete", fontSize = 12.5.sp, color = Forge.Danger) },
                leadingIcon = {
                    Icon(ForgeIcons.Trash, null, Modifier.size(17.dp), tint = Color(0xA8F4F1EC))
                },
                onClick = {
                    open = false
                    onDelete()
                }
            )
        }
    }
}

@Composable
internal fun ForgeAddRow(
    label: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(13.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .clip(shape)
            .background(Color(0x08FFFFFF))
            .drawBehind {
                drawRoundRect(
                    color = Color(0x2BFFFFFF),
                    topLeft = Offset(0.5.dp.toPx(), 0.5.dp.toPx()),
                    size = Size(size.width - 1.dp.toPx(), size.height - 1.dp.toPx()),
                    style = Stroke(
                        width = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(
                            floatArrayOf(4.dp.toPx(), 4.dp.toPx())
                        )
                    ),
                    cornerRadius = CornerRadius(13.dp.toPx())
                )
            }
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(ForgeIcons.Plus, null, Modifier.size(15.dp), tint = accent)
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            color = accent,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.2.sp
        )
    }
}

@Composable
internal fun ForgeEmptyBox(text: String, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color(0x05FFFFFF))
            .drawBehind {
                drawRoundRect(
                    color = Color(0x24FFFFFF),
                    topLeft = Offset(0.5.dp.toPx(), 0.5.dp.toPx()),
                    size = Size(size.width - 1.dp.toPx(), size.height - 1.dp.toPx()),
                    style = Stroke(
                        width = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(
                            floatArrayOf(4.dp.toPx(), 4.dp.toPx())
                        )
                    ),
                    cornerRadius = CornerRadius(16.dp.toPx())
                )
            }
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, fontSize = 11.sp, lineHeight = 16.sp, color = Forge.Muted, textAlign = TextAlign.Center)
    }
}

@Composable
internal fun ForgeSectionRow(
    title: String,
    count: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title.uppercase(),
            fontFamily = ForgeDisplay,
            fontWeight = FontWeight.Bold,
            fontSize = 19.sp,
            lineHeight = 20.sp,
            letterSpacing = 1.sp,
            color = Color(0xFFF5F1EA),
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = count.uppercase(),
            fontSize = 8.5.sp,
            letterSpacing = 1.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0x80F4F1EC),
            maxLines = 1
        )
    }
}

@Composable
internal fun ForgeChip(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(Color(0x17FFB547))
            .border(1.dp, Color(0x42FFB547), CircleShape)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            fontSize = 8.5.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.2.sp,
            color = Color(0xFFFFC98A),
            maxLines = 1
        )
    }
}

@Composable
internal fun ForgeRing(
    progress: Float,
    size: Dp,
    startAngle: Float,
    accentStart: Color,
    accentEnd: Color,
    modifier: Modifier = Modifier,
    track: Color = Color(0x1AFFFFFF),
    inner: Color = Color(0xFF0C0D0F),
    content: @Composable ColumnScope.() -> Unit
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(420),
        label = "ringProgress"
    )
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.matchParentSize()) {
            val stroke = 5.5.dp.toPx()
            val outer = this.size.minDimension / 2f
            val radius = outer - stroke / 2f
            drawCircle(color = inner, radius = outer - stroke)
            drawCircle(
                color = Color(0x12FFFFFF),
                radius = outer - stroke,
                style = Stroke(1.dp.toPx())
            )
            drawCircle(color = track, radius = radius, style = Stroke(stroke))
            if (animated > 0.001f) {
                val gradient = if (animated >= 0.999f) {
                    Brush.sweepGradient(listOf(accentStart, accentEnd, accentStart), center)
                } else {
                    Brush.sweepGradient(
                        colorStops = arrayOf(
                            0f to accentStart,
                            (animated * 0.85f).coerceAtLeast(0.01f) to accentEnd,
                            1f to accentEnd
                        ),
                        center = center
                    )
                }
                rotate(degrees = startAngle, pivot = center) {
                    drawArc(
                        brush = gradient,
                        startAngle = 0f,
                        sweepAngle = 360f * animated,
                        useCenter = false,
                        topLeft = Offset(stroke / 2f, stroke / 2f),
                        size = Size(this.size.width - stroke, this.size.height - stroke),
                        style = Stroke(width = stroke, cap = StrokeCap.Butt)
                    )
                }
            }
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            content = content
        )
    }
}

@Composable
internal fun ForgePrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val shape = CircleShape
    Box(
        modifier = modifier
            .heightIn(min = 40.dp)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    if (enabled) listOf(Color(0xFFFFBE4D), Color(0xFFF09A1E))
                    else listOf(Color(0xFF6B5A3A), Color(0xFF4A3F2A))
                ),
                shape
            )
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (enabled) Forge.AmberInk else Color(0x99F5F1EA),
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.3.sp
        )
    }
}

@Composable
internal fun ForgeGhostButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val shape = CircleShape
    Box(
        modifier = modifier
            .heightIn(min = 38.dp)
            .clip(shape)
            .background(Color(0x0AFFFFFF), shape)
            .border(1.dp, Color(0x21FFFFFF), shape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (enabled) Color(0xFFFFC15A) else Forge.Dim,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.2.sp
        )
    }
}

@Composable
internal fun ForgeDangerButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = CircleShape
    Box(
        modifier = modifier
            .heightIn(min = 40.dp)
            .clip(shape)
            .background(Color(0x1FF0B58A), shape)
            .border(1.dp, Color(0x4DF0B58A), shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Forge.Danger,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.3.sp
        )
    }
}

@Composable
internal fun ForgeLinkButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Box(
        modifier = modifier
            .heightIn(min = 40.dp)
            .clip(CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 8.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = text,
            color = if (enabled) Color(0xFFFFC15A) else Forge.Dim,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
internal fun ForgeTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    supportingText: String? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else 4,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    enabled: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        label = {
            Text(
                text = label.uppercase(),
                letterSpacing = 0.8.sp,
                fontWeight = FontWeight.Bold
            )
        },
        placeholder = placeholder?.let { hint -> { Text(hint) } },
        supportingText = supportingText?.let { hint ->
            { Text(hint, fontSize = 10.sp, lineHeight = 13.sp) }
        },
        singleLine = singleLine,
        minLines = minLines,
        maxLines = maxLines,
        keyboardOptions = keyboardOptions,
        shape = RoundedCornerShape(11.dp),
        textStyle = TextStyle(fontSize = 14.5.sp, color = Color(0xFFF5F1EA)),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color(0xFFF5F1EA),
            unfocusedTextColor = Color(0xFFF5F1EA),
            disabledTextColor = Forge.Dim,
            focusedContainerColor = Color(0x8C07080A),
            unfocusedContainerColor = Color(0x8C07080A),
            disabledContainerColor = Color(0x6607080A),
            cursorColor = Forge.Amber,
            focusedBorderColor = Color(0x99FFB547),
            unfocusedBorderColor = Color(0x24FFFFFF),
            disabledBorderColor = Color(0x14FFFFFF),
            focusedLabelColor = Forge.Amber,
            unfocusedLabelColor = Forge.Amber,
            disabledLabelColor = Forge.Dim,
            focusedPlaceholderColor = Color(0x57F4F1EC),
            unfocusedPlaceholderColor = Color(0x57F4F1EC),
            focusedSupportingTextColor = Forge.Muted,
            unfocusedSupportingTextColor = Forge.Muted
        )
    )
}

@Composable
internal fun ForgeAlertDialog(
    title: String,
    onDismiss: () -> Unit,
    confirmButton: @Composable () -> Unit,
    dismissButton: @Composable () -> Unit,
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Forge.Dialog,
        titleContentColor = Forge.Title,
        textContentColor = Forge.Text,
        tonalElevation = 0.dp,
        shape = RoundedCornerShape(20.dp),
        title = {
            Column {
                Text(
                    text = title.uppercase(),
                    fontFamily = ForgeDisplay,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    lineHeight = 28.sp,
                    letterSpacing = 0.8.sp,
                    color = Color(0xFFF7F3EC)
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle.uppercase(),
                        fontSize = 9.5.sp,
                        letterSpacing = 1.sp,
                        fontWeight = FontWeight.Bold,
                        color = Forge.Amber,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(9.dp),
                content = content
            )
        },
        confirmButton = confirmButton,
        dismissButton = dismissButton
    )
}

@Composable
internal fun ForgeDialogMessage(text: String) {
    Text(
        text = text,
        fontSize = 13.sp,
        lineHeight = 19.sp,
        color = Color(0xFFC9C6C0)
    )
}

/* ------------------------------------------------------------ text helpers */

internal fun setsLower(sets: String): Int {
    val head = sets.substringBefore("–").substringBefore("-").trim()
    return head.toIntOrNull() ?: 0
}

internal fun volumePlain(sets: String, reps: String, note: String): String = when {
    sets == "—" && reps == "—" -> note.takeIf { it.isNotBlank() && it != "—" }.orEmpty()
    sets == "1" -> reps
    else -> buildString {
        append(sets)
        append(" sets × ")
        append(reps)
        if (reps.lastOrNull()?.isDigit() == true) append(" reps")
    }
}

internal fun exerciseMeta(
    sets: String,
    reps: String,
    note: String,
    accent: Color
): AnnotatedString = buildAnnotatedString {
    val strong = SpanStyle(color = Forge.OnCardStrong, fontWeight = FontWeight.SemiBold)
    var noteText = note
    var hasVolume = false
    if (sets == "—" && reps == "—") {
        if (noteText.isNotBlank() && noteText != "—") {
            append(noteText)
            hasVolume = true
        }
        noteText = ""
    } else if (sets == "1") {
        withStyle(strong) { append(reps) }
        hasVolume = true
    } else {
        withStyle(strong) { append(sets) }
        append(" sets × ")
        withStyle(strong) { append(reps) }
        if (reps.lastOrNull()?.isDigit() == true) append(" reps")
        hasVolume = true
    }
    if (noteText.isNotBlank() && noteText != "—") {
        if (hasVolume) append("  ·  ")
        if (noteText in setOf("Abs", "Core", "Low intensity")) {
            withStyle(
                SpanStyle(color = accent, fontWeight = FontWeight.Bold, letterSpacing = 0.9.sp)
            ) {
                append(noteText.uppercase())
            }
        } else if (":" in noteText) {
            withStyle(SpanStyle(color = Forge.OnCardSoft)) { append("$noteText tempo") }
        } else {
            withStyle(SpanStyle(color = Forge.OnCardSoft)) { append(noteText) }
        }
    }
}

@Composable
internal fun ForgeCardTitle(
    text: String,
    done: Boolean,
    modifier: Modifier = Modifier,
    strikethrough: Boolean = true
) {
    Text(
        text = text,
        modifier = modifier,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 16.sp,
        letterSpacing = 0.06.sp,
        color = if (done && strikethrough) Forge.OnCardDone else Forge.OnCard,
        textDecoration = if (done && strikethrough) {
            androidx.compose.ui.text.style.TextDecoration.LineThrough
        } else {
            null
        },
        maxLines = 3,
        overflow = TextOverflow.Ellipsis,
        style = TextStyle(
            shadow = androidx.compose.ui.graphics.Shadow(
                color = Color(0xCC000000),
                offset = Offset(0f, 2f),
                blurRadius = 7f
            )
        )
    )
}
