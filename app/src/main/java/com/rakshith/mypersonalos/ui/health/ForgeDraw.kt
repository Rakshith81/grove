package com.rakshith.mypersonalos.ui.health

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/** Which checklist a Forge card belongs to; drives art size, shade and border. */
internal enum class ForgeCardKind { EXERCISE, MEAL, RECOVERY }

/**
 * The shared shell for every checklist card: layered gradient and material
 * pattern behind the content row. Lift/food photos are drawn by
 * [ForgePhotoThumb] at the leading edge of the row, so controls and the title
 * never overlap the picture.
 */
@Composable
internal fun ForgeCardShell(
    family: ForgeFamily,
    variant: Int,
    done: Boolean,
    kind: ForgeCardKind,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    val shape = RoundedCornerShape(13.dp)
    val v = family.variants[Math.floorMod(variant, family.variants.size)]
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color(0xFF0B0B0C))
            .drawBehind {
                drawCardBackdrop(v)
                drawCardPattern(family)
                if (kind == ForgeCardKind.RECOVERY) {
                    drawRoundRect(
                        color = Color(0x24FFFFFF),
                        topLeft = Offset(0.5.dp.toPx(), 0.5.dp.toPx()),
                        size = Size(size.width - 1.dp.toPx(), size.height - 1.dp.toPx()),
                        style = Stroke(
                            width = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(
                                floatArrayOf(5.dp.toPx(), 4.dp.toPx())
                            )
                        ),
                        cornerRadius = CornerRadius(13.dp.toPx())
                    )
                }
            }
            .then(
                if (kind == ForgeCardKind.RECOVERY) Modifier
                else Modifier.border(1.dp, Forge.CardBorder, shape)
            )
    ) {
        // Soft readability wash behind the leading photo and text.
        Box(
            Modifier
                .matchParentSize()
                .drawBehind {
                    drawRect(
                        Brush.horizontalGradient(
                            0f to Color(0x6B07080A),
                            0.62f to Color(0x1407080A),
                            1f to Color.Transparent
                        )
                    )
                }
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = if (kind == ForgeCardKind.RECOVERY) 74.dp else 58.dp)
                .padding(
                    horizontal = 9.dp,
                    vertical = if (kind == ForgeCardKind.RECOVERY) 11.dp else 9.dp
                ),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

/**
 * Leading photo thumbnail for a lift, recovery item or meal. Single-photo rows
 * use a 60dp square tile; two-photo combination lifts use a compact diptych
 * that leaves room for the title on 360dp-wide phones. The small accent glyph
 * badge sits on the photo corner. Missing art falls back to a glyph tile.
 */
@Composable
internal fun ForgePhotoThumb(
    artKeys: List<String>,
    glyph: ForgeGlyph,
    accent: Color,
    dimmed: Boolean,
    modifier: Modifier = Modifier,
    singleWidth: Dp = 60.dp,
    comboWidth: Dp = 44.dp
) {
    val resources = remember(artKeys) { artKeys.mapNotNull { forgeArtRes(it) }.take(2) }
    val tileShape = RoundedCornerShape(9.dp)
    val alpha = if (dimmed) 0.40f else 0.96f
    val colorFilter = remember(dimmed) {
        if (!dimmed) null
        else ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.55f) })
    }
    val height = if (resources.size > 1) 52.dp else 60.dp
    Box(modifier = modifier.height(height)) {
        if (resources.isEmpty()) {
            Box(
                modifier = Modifier
                    .width(singleWidth)
                    .fillMaxHeight()
                    .clip(tileShape)
                    .background(Color(0x9907080A))
                    .border(1.dp, Color(0x24FFFFFF), tileShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = ForgeIcons.forGlyph(glyph),
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                    tint = accent.copy(alpha = if (dimmed) 0.5f else 1f)
                )
            }
        } else {
            Row(
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                resources.forEach { res ->
                    Image(
                        painter = painterResource(res),
                        contentDescription = null,
                        modifier = Modifier
                            .width(if (resources.size > 1) comboWidth else singleWidth)
                            .fillMaxHeight()
                            .clip(tileShape)
                            .border(1.dp, Color(0x2EFFFFFF), tileShape)
                            .alpha(alpha),
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.Center,
                        colorFilter = colorFilter
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 3.dp, bottom = 3.dp)
                .size(19.dp)
                .clip(CircleShape)
                .background(Color(0xE60A0C0F))
                .border(1.dp, accent.copy(alpha = 0.58f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = ForgeIcons.forGlyph(glyph),
                contentDescription = null,
                modifier = Modifier.size(11.dp),
                tint = accent
            )
        }
    }
}

private fun DrawScope.drawCardBackdrop(v: CardVariant) {
    drawAngledGradient(v.angle, arrayOf(0f to v.baseStart, 1f to v.baseEnd))
    drawRect(
        Brush.radialGradient(
            colorStops = arrayOf(0f to v.glow, 0.58f to Color.Transparent),
            center = Offset(size.width * v.gx, size.height * v.gy),
            radius = size.width * 1.25f
        )
    )
}

internal fun DrawScope.drawPhaseBackdrop(family: ForgeFamily) {
    val backdrop = family.phaseBackdrop
    drawAngledGradient(backdrop.angle, backdrop.base.toTypedArray())
    drawRect(
        Brush.radialGradient(
            colorStops = arrayOf(0f to backdrop.glowA, 0.58f to Color.Transparent),
            center = Offset(size.width * backdrop.ax, size.height * backdrop.ay),
            radius = size.width * 1.20f
        )
    )
    drawRect(
        Brush.radialGradient(
            colorStops = arrayOf(0f to backdrop.glowB, 0.62f to Color.Transparent),
            center = Offset(size.width * backdrop.bx, size.height * backdrop.by),
            radius = size.width * 0.90f
        )
    )
}

internal fun DrawScope.drawAngledGradient(angleDeg: Float, stops: Array<Pair<Float, Color>>) {
    val radians = Math.toRadians(angleDeg.toDouble())
    val dx = sin(radians).toFloat()
    val dy = -cos(radians).toFloat()
    val center = Offset(size.width / 2f, size.height / 2f)
    val half = (abs(dx) * size.width + abs(dy) * size.height) / 2f
    drawRect(
        Brush.linearGradient(
            *stops,
            start = Offset(center.x - dx * half, center.y - dy * half),
            end = Offset(center.x + dx * half, center.y + dy * half)
        )
    )
}

internal fun DrawScope.drawCardPattern(family: ForgeFamily) {
    clipRect(left = size.width * 0.40f, top = 0f, right = size.width, bottom = size.height) {
        when (family) {
            ForgeFamily.EMBER -> stripes(120f, 10.dp.toPx(), Color.White.copy(alpha = 0.05f))
            ForgeFamily.STEEL -> {
                verticalLines(9.dp.toPx(), Color(0xFFBED7F0).copy(alpha = 0.06f))
                horizontalLines(9.dp.toPx(), Color(0xFFBED7F0).copy(alpha = 0.035f))
            }
            ForgeFamily.BASALT -> stripes(150f, 13.dp.toPx(), Color(0xFFFFDCBE).copy(alpha = 0.05f))
            ForgeFamily.TITANIUM -> {
                verticalLines(8.dp.toPx(), Color(0xFFE6EEF6).copy(alpha = 0.05f))
                horizontalLines(8.dp.toPx(), Color(0xFFE6EEF6).copy(alpha = 0.05f))
            }
            ForgeFamily.GOLD -> rings(
                Offset(size.width, 0f),
                11.dp.toPx(),
                Color(0xFFFFE096).copy(alpha = 0.08f)
            )
            ForgeFamily.CARBON -> {
                stripes(45f, 6.dp.toPx(), Color.White.copy(alpha = 0.04f))
                stripes(-45f, 6.dp.toPx(), Color.White.copy(alpha = 0.04f))
            }
        }
    }
}

internal fun DrawScope.drawPhasePattern(family: ForgeFamily) {
    clipRect(left = 0f, top = 0f, right = size.width * 0.84f, bottom = size.height) {
        when (family) {
            ForgeFamily.EMBER -> stripes(118f, 15.dp.toPx(), Color.White.copy(alpha = 0.055f))
            ForgeFamily.STEEL -> {
                verticalLines(19.dp.toPx(), Color(0xFFD2E6FA).copy(alpha = 0.07f))
                horizontalLines(19.dp.toPx(), Color(0xFFD2E6FA).copy(alpha = 0.03f))
            }
            ForgeFamily.BASALT -> stripes(148f, 17.dp.toPx(), Color(0xFFFFE2C6).copy(alpha = 0.05f))
            ForgeFamily.TITANIUM -> {
                verticalLines(14.dp.toPx(), Color(0xFFE8F0F8).copy(alpha = 0.055f))
                horizontalLines(14.dp.toPx(), Color(0xFFE8F0F8).copy(alpha = 0.055f))
            }
            ForgeFamily.GOLD -> rings(
                Offset(size.width * 0.94f, size.height * 0.06f),
                16.dp.toPx(),
                Color(0xFFFFE096).copy(alpha = 0.09f)
            )
            ForgeFamily.CARBON -> {
                stripes(45f, 7.dp.toPx(), Color.White.copy(alpha = 0.04f))
                stripes(-45f, 7.dp.toPx(), Color.White.copy(alpha = 0.04f))
            }
        }
    }
}

internal fun DrawScope.stripes(angle: Float, spacing: Float, color: Color) {
    if (spacing <= 0f) return
    val cx = size.width / 2f
    val cy = size.height / 2f
    val diagonal = hypot(size.width, size.height)
    rotate(degrees = angle, pivot = Offset(cx, cy)) {
        var y = cy - diagonal / 2f
        val end = cy + diagonal / 2f
        while (y <= end) {
            drawLine(
                color = color,
                start = Offset(cx - diagonal / 2f, y),
                end = Offset(cx + diagonal / 2f, y),
                strokeWidth = 1f
            )
            y += spacing
        }
    }
}

private fun DrawScope.verticalLines(spacing: Float, color: Color) {
    if (spacing <= 0f) return
    var x = 0f
    while (x <= size.width) {
        drawLine(color, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
        x += spacing
    }
}

private fun DrawScope.horizontalLines(spacing: Float, color: Color) {
    if (spacing <= 0f) return
    var y = 0f
    while (y <= size.height) {
        drawLine(color, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
        y += spacing
    }
}

private fun DrawScope.rings(center: Offset, spacing: Float, color: Color) {
    if (spacing <= 0f) return
    val maxRadius = hypot(size.width, size.height)
    var radius = spacing
    while (radius <= maxRadius) {
        drawCircle(color = color, radius = radius, center = center, style = Stroke(width = 1f))
        radius += spacing
    }
}
