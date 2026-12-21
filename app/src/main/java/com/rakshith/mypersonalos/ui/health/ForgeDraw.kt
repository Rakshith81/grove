package com.rakshith.mypersonalos.ui.health

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/** Which checklist a Forge card belongs to; drives art size, shade and border. */
internal enum class ForgeCardKind { EXERCISE, MEAL, RECOVERY }

/**
 * The shared shell for every checklist card: layered gradient, material
 * pattern, the lift/food illustration on the right, a dark readability shade
 * and the content row on top. Art is decorative and never intercepts touches.
 */
@Composable
internal fun ForgeCardShell(
    family: ForgeFamily,
    variant: Int,
    artKeys: List<String>,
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
        ForgeArtLayer(family = family, keys = artKeys, done = done, kind = kind)
        Box(
            Modifier
                .matchParentSize()
                .drawBehind { drawRect(Brush.horizontalGradient(*shadeStops(kind))) }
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

private fun shadeStops(kind: ForgeCardKind): Array<Pair<Float, Color>> =
    if (kind == ForgeCardKind.MEAL) {
        arrayOf(
            0f to Color(0xE608090B),
            0.46f to Color(0xB308090B),
            0.66f to Color(0x1F08090B),
            0.80f to Color.Transparent
        )
    } else {
        arrayOf(
            0f to Color(0xE008090B),
            0.38f to Color(0xB808090B),
            0.56f to Color(0x4208090B),
            0.72f to Color.Transparent
        )
    }

@Composable
private fun BoxScope.ForgeArtLayer(
    family: ForgeFamily,
    keys: List<String>,
    done: Boolean,
    kind: ForgeCardKind
) {
    val resources = keys.mapNotNull { forgeArtRes(family, it) }
    if (resources.isEmpty()) return

    val fraction = when (kind) {
        ForgeCardKind.MEAL -> 0.56f
        ForgeCardKind.RECOVERY -> 0.50f
        ForgeCardKind.EXERCISE -> if (resources.size > 1) 0.68f else 0.64f
    }
    val alpha = when (kind) {
        ForgeCardKind.MEAL -> if (done) 0.40f else 0.90f
        ForgeCardKind.RECOVERY -> if (done) 0.40f else 0.72f
        ForgeCardKind.EXERCISE -> if (done) 0.40f else 0.94f
    }
    val maskMid = if (kind == ForgeCardKind.MEAL) 0.55f else 0.40f
    val saturation = if (done) 0.55f else 1f
    val colorFilter = remember(saturation) {
        if (saturation >= 1f) null
        else ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(saturation) })
    }

    Box(Modifier.matchParentSize()) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .fillMaxWidth(fraction)
                .graphicsLayer {
                    this.alpha = alpha
                    compositingStrategy = CompositingStrategy.Offscreen
                }
                .drawWithContent {
                    drawContent()
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colorStops = arrayOf(
                                0f to Color.Transparent,
                                0.30f to Color.Black.copy(alpha = maskMid),
                                0.64f to Color.Black,
                                1f to Color.Black
                            )
                        ),
                        blendMode = BlendMode.DstIn
                    )
                }
        ) {
            when {
                resources.size > 1 -> Row(
                    modifier = Modifier.fillMaxSize().padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(1.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    resources.forEach { res ->
                        Image(
                            painter = painterResource(res),
                            contentDescription = null,
                            modifier = Modifier.weight(1f).fillMaxHeight(0.94f),
                            contentScale = ContentScale.Fit,
                            colorFilter = colorFilter
                        )
                    }
                }
                kind == ForgeCardKind.MEAL -> Image(
                    painter = painterResource(resources[0]),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit,
                    alignment = Alignment.CenterEnd,
                    colorFilter = colorFilter
                )
                else -> Image(
                    painter = painterResource(resources[0]),
                    contentDescription = null,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxHeight()
                        .aspectRatio(360f / 220f),
                    contentScale = ContentScale.Fit,
                    alignment = Alignment.CenterEnd,
                    colorFilter = colorFilter
                )
            }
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
