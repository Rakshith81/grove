package com.rakshith.mypersonalos.ui.arena

import android.content.Context
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.coroutines.coroutineContext
import kotlinx.coroutines.isActive

/**
 * Decorative Arena backdrop hand-drawn in Compose. Used as the fallback if the
 * primary bundled real-footage video ([ArenaVideoBackdrop]) fails to decode.
 *
 * The shared floodlit base is always drawn; the F1 flyby / cricket six only run
 * while the screen is RESUMED and system animations are enabled, and they are
 * skipped entirely (static base only) when "Remove animations" is on.
 *
 * All animated values are read inside the draw lambda, so frames invalidate
 * only the draw phase and never recompose the list/content above it.
 */
@Composable
fun ArenaBackdrop(
    tab: ArenaTab,
    modifier: Modifier = Modifier,
    allowMotion: Boolean = true
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var resumed by remember(lifecycleOwner) {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, _ ->
            val nowResumed = lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
            if (resumed != nowResumed) resumed = nowResumed
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var animatorEnabled by remember { mutableStateOf(readAnimatorEnabled(context)) }
    DisposableEffect(context) {
        val resolver = context.contentResolver
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                animatorEnabled = readAnimatorEnabled(context)
            }
        }
        runCatching {
            resolver.registerContentObserver(
                Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE),
                false,
                observer
            )
        }
        onDispose { runCatching { resolver.unregisterContentObserver(observer) } }
    }

    val animating = allowMotion && resumed && animatorEnabled
    val elapsedMs = remember { mutableLongStateOf(0L) }
    // Read only inside the draw lambda: when Compose's MotionDurationScale is 0
    // (e.g. test/app overrides) the animated scene is suppressed without recomposing.
    val motionAllowed = remember { mutableStateOf(true) }

    LaunchedEffect(animating) {
        if (!animating) return@LaunchedEffect
        val motionScale = coroutineContext[MotionDurationScale]
        elapsedMs.longValue = 0L
        motionAllowed.value = true
        var originNanos = 0L
        while (isActive) {
            withFrameNanosCompat { now ->
                val allowed = (motionScale == null || motionScale.scaleFactor > 0f) &&
                    runCatching { android.animation.ValueAnimator.areAnimatorsEnabled() }.getOrDefault(true)
                if (allowed) {
                    if (originNanos == 0L) originNanos = now
                    elapsedMs.longValue = (now - originNanos) / 1_000_000L
                    if (!motionAllowed.value) motionAllowed.value = true
                } else {
                    originNanos = 0L
                    if (motionAllowed.value) motionAllowed.value = false
                }
            }
        }
    }

    Spacer(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val dp = 1.dp.toPx()
                val w = size.width
                val h = size.height
                val bandH = 58f * dp
                val cache = buildBackdropCache(w, h, bandH, dp)
                onDrawBehind {
                    drawBackdropBase(cache, tab)
                    if (animating && motionAllowed.value) {
                        val t = elapsedMs.longValue
                        when (tab) {
                            ArenaTab.CRICKET -> drawCricketMotion(cache, t)
                            ArenaTab.F1 -> drawF1Motion(cache, t)
                        }
                    }
                    // Soft dark scrim across the header band so the title, crest
                    // and buttons stay AA-legible even while the car or ball passes.
                    drawRect(
                        brush = cache.topScrim,
                        topLeft = Offset(0f, 0f),
                        size = Size(w, bandH + 16f * dp)
                    )
                    drawRect(
                        brush = cache.titleScrim,
                        topLeft = Offset(0f, 0f),
                        size = Size(w, bandH)
                    )
                }
            }
    )
}

/** Dark scrim overlay placed above the video backdrop so title and buttons stay legible. */
@Composable
internal fun ArenaBackdropScrim(modifier: Modifier = Modifier) {
    Spacer(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val dp = 1.dp.toPx()
                val w = size.width
                val h = size.height
                val bandH = 58f * dp
                val cache = buildBackdropCache(w, h, bandH, dp)
                // Full-page dim so bright daytime footage feels nocturnal and calm.
                val pageScrim = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.00f to Color(0xB8080A0D),
                        0.16f to Color(0x9E080A0D),
                        0.55f to Color(0x7A080A0D),
                        1.00f to Color(0xA6080A0D)
                    ),
                    startY = 0f,
                    endY = h
                )
                onDrawBehind {
                    drawRect(brush = pageScrim, size = Size(w, h))
                    drawRect(
                        brush = cache.topScrim,
                        topLeft = Offset(0f, 0f),
                        size = Size(w, bandH + 16f * dp)
                    )
                    drawRect(
                        brush = cache.titleScrim,
                        topLeft = Offset(0f, 0f),
                        size = Size(w, bandH)
                    )
                }
            }
    )
}

private suspend fun withFrameNanosCompat(onFrame: (Long) -> Unit) {
    androidx.compose.runtime.withFrameNanos { onFrame(it) }
}

private fun readAnimatorEnabled(context: Context): Boolean = runCatching {
    Settings.Global.getFloat(
        context.contentResolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1f
    ) > 0f
}.getOrDefault(true)

private class BackdropCache(
    val w: Float,
    val h: Float,
    val bandH: Float,
    val dp: Float,
    val base: Brush,
    val amberGlow: Brush,
    val coralGlow: Brush,
    val topScrim: Brush,
    val titleScrim: Brush,
    val beamAmber: Brush,
    val beamCoral: Brush,
    val tintCricket: Brush,
    val tintF1: Brush,
    val haze: Brush,
    val shaftColor: Color,
    val hairline: Color,
    val roundStroke: Stroke,
    val seamStroke: Stroke,
    val beamPath: Path,
    val carBody: Path,
    val carAccent: Path,
    val carWing: Path,
    val carHalo: Path,
    val seamPath: Path,
    val speckX: FloatArray,
    val speckY: FloatArray,
    val speckR: FloatArray,
    val streakY: FloatArray,
    val streakLen: FloatArray,
    val streakAlpha: FloatArray
)

private fun buildBackdropCache(w: Float, h: Float, bandH: Float, dp: Float): BackdropCache {
    val roundStroke = Stroke(width = 1.4f * dp, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val seamStroke = Stroke(width = 1.05f * dp, cap = StrokeCap.Round)
    val speckX = floatArrayOf(0.08f, 0.17f, 0.26f, 0.35f, 0.44f, 0.55f, 0.63f, 0.70f, 0.77f, 0.86f, 0.93f, 0.22f, 0.49f, 0.82f)
    val speckY = floatArrayOf(0.22f, 0.62f, 0.38f, 0.78f, 0.18f, 0.52f, 0.84f, 0.30f, 0.66f, 0.44f, 0.74f, 0.88f, 0.12f, 0.10f)
    val speckR = floatArrayOf(0.9f, 1.3f, 0.8f, 1.1f, 1.4f, 0.9f, 1.0f, 1.2f, 0.8f, 1.1f, 0.9f, 1.0f, 1.2f, 0.8f)
    val streakY = floatArrayOf(0.24f, 0.42f, 0.58f, 0.70f, 0.34f, 0.80f, 0.50f, 0.66f)
    val streakLen = floatArrayOf(34f, 52f, 26f, 68f, 44f, 30f, 58f, 40f)
    val streakAlpha = floatArrayOf(0.30f, 0.20f, 0.34f, 0.16f, 0.26f, 0.30f, 0.18f, 0.24f)
    return BackdropCache(
        w = w,
        h = h,
        bandH = bandH,
        dp = dp,
        base = Brush.linearGradient(
            colors = listOf(Color(0xFF0C1016), ArenaPalette.Bg, Color(0xFF05070A)),
            start = Offset(0f, 0f),
            end = Offset(w, h)
        ),
        amberGlow = Brush.radialGradient(
            colors = listOf(Color(0x36FFD27A), Color.Transparent),
            center = Offset(w * 0.12f, 0f),
            radius = w * 1.1f
        ),
        coralGlow = Brush.radialGradient(
            colors = listOf(Color(0x26FF6B5A), Color.Transparent),
            center = Offset(w * 0.94f, 0f),
            radius = w * 0.95f
        ),
        topScrim = Brush.verticalGradient(
            colorStops = arrayOf(
                0f to Color(0x66080A0D),
                0.72f to Color(0x4D080A0D),
                1f to Color.Transparent
            ),
            startY = 0f,
            endY = bandH + 16f * dp
        ),
        titleScrim = Brush.horizontalGradient(
            colorStops = arrayOf(
                0f to Color(0x26080A0D),
                0.26f to Color(0x40080A0D),
                0.50f to Color(0x52080A0D),
                0.78f to Color(0x30080A0D),
                1f to Color(0x26080A0D)
            ),
            startX = 0f,
            endX = w
        ),
        beamAmber = Brush.verticalGradient(
            colors = listOf(Color(0x40FFD27A), Color(0x14FF8A3D), Color.Transparent),
            startY = 0f,
            endY = bandH * 1.45f
        ),
        beamCoral = Brush.verticalGradient(
            colors = listOf(Color(0x3AFF8A70), Color(0x12FF6B5A), Color.Transparent),
            startY = 0f,
            endY = bandH * 1.45f
        ),
        tintCricket = Brush.verticalGradient(
            colors = listOf(Color(0x1AFFB454), Color.Transparent),
            startY = 0f,
            endY = bandH * 1.6f
        ),
        tintF1 = Brush.verticalGradient(
            colors = listOf(Color(0x14FF6B5A), Color.Transparent),
            startY = 0f,
            endY = bandH * 1.6f
        ),
        haze = Brush.verticalGradient(
            colorStops = arrayOf(
                0f to Color.Transparent,
                0.46f to Color(0x55FFD27A),
                1f to Color.Transparent
            ),
            startY = bandH - 13f * dp,
            endY = bandH + 9f * dp
        ),
        shaftColor = Color(0x09FFFFFF),
        hairline = Color(0x14FFFFFF),
        roundStroke = roundStroke,
        seamStroke = seamStroke,
        beamPath = Path(),
        carBody = Path(),
        carAccent = Path(),
        carWing = Path(),
        carHalo = Path(),
        seamPath = Path(),
        speckX = speckX,
        speckY = speckY,
        speckR = speckR,
        streakY = streakY,
        streakLen = streakLen,
        streakAlpha = streakAlpha
    )
}

private fun DrawScope.drawBackdropBase(cache: BackdropCache, tab: ArenaTab) {
    val w = cache.w
    val h = cache.h
    drawRect(brush = cache.base, size = Size(w, h))
    drawRect(brush = cache.amberGlow, size = Size(w, h))
    drawRect(brush = cache.coralGlow, size = Size(w, h))
    // Faint floodlight glass shafts across the top of the page.
    val step = 26f * cache.dp
    var x = -w * 0.3f
    while (x < w * 1.2f) {
        drawLine(
            color = cache.shaftColor,
            start = Offset(x, 0f),
            end = Offset(x + h * 0.34f, h * 0.34f),
            strokeWidth = cache.dp
        )
        x += step
    }
    // Tab-tinted wash: warm amber for cricket, coral-steel for Formula 1.
    drawRect(
        brush = if (tab == ArenaTab.CRICKET) cache.tintCricket else cache.tintF1,
        topLeft = Offset(0f, 0f),
        size = Size(w, cache.bandH * 1.6f)
    )
    drawLine(
        color = cache.hairline,
        start = Offset(0f, cache.dp),
        end = Offset(w, cache.dp),
        strokeWidth = cache.dp
    )
}

/* ------------------------------------------------------------------ F1 flyby */

private fun DrawScope.drawF1Motion(cache: BackdropCache, elapsedMs: Long) {
    val dp = cache.dp
    val w = cache.w
    val bandH = cache.bandH
    val t = (elapsedMs % 9_000L) / 1000f

    // Slow drifting dust specks in the floodlight haze (always calm).
    for (i in cache.speckX.indices) {
        val dir = if (i % 2 == 0) 1f else -0.6f
        val raw = cache.speckX[i] * w + t * dir * 3.2f * dp
        val span = w + 20f * dp
        val sx = ((raw % span) + span) % span - 10f * dp
        val sy = cache.speckY[i] * bandH + sin(t * 0.7f + i * 1.3f) * 2f * dp
        val alpha = 0.14f + 0.10f * sin(t * 0.5f + i)
        drawCircle(
            color = if (i % 3 == 0) Color(0xFFFFD27A) else Color(0xFF8FBDE8),
            radius = cache.speckR[i] * dp,
            center = Offset(sx, sy),
            alpha = alpha.coerceAtLeast(0.04f)
        )
    }

    // F1 start-light gantry in the right-hand margin: during the calm tail of
    // each 9 s loop the five red lamps illuminate one-by-one, hold, then snap
    // off as the car launches at t = 0. Every lamp changes once per loop, so
    // the sequence stays far under 2 pulses/s while reading as a real start.
    val lightOn = when {
        t >= 7.00f -> (((t - 7.00f) / 0.34f).toInt() + 1).coerceIn(0, 5)
        else -> 0
    }
    val lightHold = if (t >= 8.70f) 0.88f + 0.12f * sin((t - 8.70f) * 9f) else 1f
    for (i in 0 until 5) {
        val ly = 12.5f * dp + i * 8.4f * dp
        val lx = w - 7f * dp
        if (i < lightOn) {
            drawCircle(Color(0x40FF6B5A), radius = 7.6f * dp, center = Offset(lx, ly), alpha = lightHold)
            drawCircle(Color(0xFFFF6B5A), radius = 2.6f * dp, center = Offset(lx, ly), alpha = lightHold)
            drawCircle(Color(0xFFFFD0C8), radius = 0.9f * dp, center = Offset(lx, ly), alpha = lightHold * 0.9f)
        } else {
            drawCircle(Color(0xFF2A1512), radius = 2.4f * dp, center = Offset(lx, ly), alpha = 0.92f)
            drawCircle(
                Color(0xFFFF6B5A),
                radius = 2.4f * dp,
                center = Offset(lx, ly),
                alpha = 0.26f,
                style = Stroke(width = 0.7f * dp)
            )
        }
    }

    // Flyby: 0.0 - 1.8 s, ease-in across the header lane; 1.8 - 9.0 s calm.
    if (t >= 1.8f) return
    val p = (t / 1.8f).coerceIn(0f, 1f)
    val carW = 104f * dp
    val laneBase = bandH * 0.82f
    val fade = if (p > 0.90f) ((1f - p) / 0.10f).coerceIn(0f, 1f) else 1f
    val alpha = 0.55f * fade
    fun xAt(progress: Float): Float {
        val e = progress.coerceIn(0f, 1f)
        return -carW * 0.78f + (w + carW * 1.56f) * (e * e)
    }
    val centerX = xAt(p)

    // Straight speed streaks trailing the car through the band.
    for (i in cache.streakY.indices) {
        val len = cache.streakLen[i] * dp
        val sx = centerX - carW * 0.32f - i * 12f * dp - ((t * 240f * dp) % (72f * dp))
        val sy = laneBase - 6f * dp - cache.streakY[i] * bandH * 0.62f
        drawLine(
            color = when (i % 3) {
                0 -> Color(0xFFFFD27A)
                1 -> Color(0xFFFF6B5A)
                else -> Color(0xFF8FBDE8)
            },
            start = Offset(sx - len, sy),
            end = Offset(sx, sy),
            strokeWidth = 1.5f * dp,
            alpha = cache.streakAlpha[i] * fade * 0.8f,
            cap = StrokeCap.Round
        )
    }

    // Soft amber road glow under the car.
    drawOval(
        color = Color(0x33FFD27A),
        topLeft = Offset(centerX - carW * 0.44f, laneBase - 3f * dp),
        size = Size(carW * 0.88f, 9f * dp),
        alpha = alpha * 0.42f
    )

    val wheelAngle = (centerX / (dp * 0.94f)) / 13f
    val lift = sin(p * PI).toFloat() * 1.8f * dp
    // Two fading motion ghosts trail the car for a genuine speed streak.
    for (g in 2 downTo 1) {
        val ghostP = p - 0.055f * g
        if (ghostP > 0f) {
            val ghostX = xAt(ghostP)
            drawF1Car(
                cache, ghostX, laneBase,
                (ghostX / (dp * 0.94f)) / 13f,
                alpha * (0.20f / g),
                lift = lift
            )
        }
    }
    drawF1Car(cache, centerX, laneBase, wheelAngle, alpha, lift = lift)

    // Sparks spitting from the rear floor.
    for (k in 0 until 5) {
        val jitter = ((k * 37) % 11) / 11f
        val sx = centerX - carW * 0.34f - k * 5.5f * dp
        val sy = laneBase + (1.2f + jitter * 3.4f) * dp * 0.4f
        drawCircle(
            color = if (k % 2 == 0) Color(0xFFFFC46B) else Color(0xFFFF8A70),
            radius = (0.9f + jitter) * dp,
            center = Offset(sx, sy),
            alpha = alpha * 0.85f
        )
    }
}

private fun DrawScope.drawF1Car(
    cache: BackdropCache,
    centerX: Float,
    baselineY: Float,
    wheelAngle: Float,
    alpha: Float,
    lift: Float = 0f
) {
    val s = cache.dp * 0.94f
    withTransform({
        translate(left = centerX, top = baselineY - lift)
        scale(scaleX = s, scaleY = s, pivot = Offset.Zero)
    }) {
        // Main chassis
        val body = cache.carBody
        body.rewind()
        body.moveTo(-34f, -8f)
        body.lineTo(-39f, -18f)
        body.cubicTo(-36f, -22f, -28f, -25.5f, -15f, -27.5f)
        body.lineTo(-5f, -29f)
        body.cubicTo(0f, -24f, 8f, -20f, 20f, -16.5f)
        body.lineTo(38f, -11.5f)
        body.lineTo(56f, -7f)
        body.lineTo(58f, -5f)
        body.lineTo(52f, -4f)
        body.lineTo(30f, -6f)
        body.lineTo(-20f, -6.2f)
        body.lineTo(-34f, -7f)
        body.close()
        drawPath(body, Color(0xFF1A2029), alpha = alpha)
        drawPath(body, Color(0xFF2A323E), alpha = alpha * 0.5f, style = Stroke(width = 0.6f))

        // Amber rim light along the spine.
        body.rewind()
        body.moveTo(-39f, -18f)
        body.cubicTo(-36f, -22f, -28f, -25.5f, -15f, -27.5f)
        body.lineTo(-5f, -29f)
        body.cubicTo(0f, -24f, 8f, -20f, 20f, -16.5f)
        body.lineTo(38f, -11.5f)
        body.lineTo(56f, -7f)
        drawPath(body, Color(0xFFFFD27A), alpha = alpha * 0.62f, style = Stroke(width = 0.9f))

        // Coral side stripe
        val accent = cache.carAccent
        accent.rewind()
        accent.moveTo(-24f, -18.5f)
        accent.lineTo(8f, -15.5f)
        accent.lineTo(22f, -11.2f)
        accent.lineTo(14f, -9.4f)
        accent.lineTo(-16f, -10.6f)
        accent.close()
        drawPath(accent, Color(0xFFFF6B5A), alpha = alpha * 0.72f)
        drawLine(
            Color(0xFFFFD27A),
            Offset(-34f, -9.5f),
            Offset(28f, -8.2f),
            strokeWidth = 0.7f,
            alpha = alpha * 0.5f
        )

        // Floor / plank
        drawLine(
            Color(0xFF0B0E13),
            Offset(-36f, -5.2f),
            Offset(44f, -3.8f),
            strokeWidth = 1.6f,
            alpha = alpha
        )

        // Halo and helmet
        val halo = cache.carHalo
        halo.rewind()
        halo.moveTo(-11f, -21f)
        halo.cubicTo(-9f, -27f, -2f, -29.5f, 5f, -27f)
        halo.lineTo(10.5f, -20f)
        drawPath(halo, Color(0xFF3A4350), alpha = alpha, style = Stroke(width = 1.7f, cap = StrokeCap.Round))
        drawPath(halo, Color(0xFFFFD27A), alpha = alpha * 0.42f, style = Stroke(width = 0.55f))
        drawCircle(Color(0xFFB8742A), radius = 3.1f, center = Offset(-1.5f, -22.8f), alpha = alpha)
        drawCircle(Color(0xFF1B1F26), radius = 2.4f, center = Offset(0.5f, -23.2f), alpha = alpha)
        drawLine(
            Color(0xFFFFD27A),
            Offset(-0.4f, -23.6f),
            Offset(2.4f, -23.6f),
            strokeWidth = 0.9f,
            alpha = alpha * 0.85f
        )

        // Engine cover fin
        drawLine(
            Color(0xFF2A313C),
            Offset(-7f, -27.5f),
            Offset(-30f, -23f),
            strokeWidth = 1.3f,
            alpha = alpha
        )

        // Rear wing
        val wing = cache.carWing
        wing.rewind()
        wing.moveTo(-49f, -35f)
        wing.lineTo(-43f, -35.5f)
        wing.lineTo(-43f, -14f)
        wing.lineTo(-49f, -13f)
        wing.close()
        drawPath(wing, Color(0xFF11151C), alpha = alpha)
        drawLine(Color(0xFFFFD27A), Offset(-49f, -35f), Offset(-43f, -35.5f), strokeWidth = 1.1f, alpha = alpha * 0.7f)
        drawLine(Color(0xFFFF6B5A), Offset(-47f, -32.5f), Offset(-34f, -28.8f), strokeWidth = 2.1f, alpha = alpha * 0.85f)
        drawLine(Color(0xFF1C222B), Offset(-46f, -27f), Offset(-32f, -23.3f), strokeWidth = 1.8f, alpha = alpha)
        drawLine(Color(0xFFFFD27A), Offset(-46f, -27f), Offset(-32f, -23.3f), strokeWidth = 0.6f, alpha = alpha * 0.55f)
        drawLine(Color(0xFF262D38), Offset(-42f, -18f), Offset(-35f, -12f), strokeWidth = 2.2f, alpha = alpha)

        // Front wing
        wing.rewind()
        wing.moveTo(32f, -4.2f)
        wing.lineTo(61f, -1.8f)
        wing.lineTo(61f, 0.4f)
        wing.lineTo(31f, -1.6f)
        wing.close()
        drawPath(wing, Color(0xFF12161D), alpha = alpha)
        drawLine(Color(0xFFFFD27A), Offset(33f, -4.2f), Offset(61f, -1.8f), strokeWidth = 0.8f, alpha = alpha * 0.7f)
        drawLine(Color(0xFFFF6B5A), Offset(58f, -2.2f), Offset(58f, 0.6f), strokeWidth = 1.3f, alpha = alpha * 0.8f)
        drawLine(Color(0xFF2A313C), Offset(43f, -4.6f), Offset(57f, -4.0f), strokeWidth = 1.5f, alpha = alpha)

        // Coral rear light
        drawCircle(Color(0xFFFF6B5A), radius = 4.8f, center = Offset(-49.5f, -20.5f), alpha = alpha * 0.28f)
        drawCircle(Color(0xFFFF8A70), radius = 1.7f, center = Offset(-49.5f, -20.5f), alpha = alpha)

        // Suspension links
        drawLine(Color(0xFF2E3742), Offset(-27f, -13f), Offset(-18f, -12f), strokeWidth = 1.0f, alpha = alpha)
        drawLine(Color(0xFF2E3742), Offset(30f, -13f), Offset(22f, -12f), strokeWidth = 1.0f, alpha = alpha)

        // Open slick wheels with rotating spokes
        drawSlickWheel(-27f, -13f, 13f, wheelAngle, alpha)
        drawSlickWheel(30f, -13f, 13f, wheelAngle, alpha)
    }
}

private fun DrawScope.drawSlickWheel(
    cx: Float,
    cy: Float,
    r: Float,
    angle: Float,
    alpha: Float
) {
    drawCircle(Color(0xFF000000), radius = r * 1.04f, center = Offset(cx + 0.7f, cy + 1.1f), alpha = alpha * 0.45f)
    drawCircle(Color(0xFF07090C), radius = r, center = Offset(cx, cy), alpha = alpha)
    drawCircle(Color(0xFF1B222C), radius = r * 0.90f, center = Offset(cx, cy), alpha = alpha)
    drawCircle(Color(0xFFFFD27A), radius = r * 0.86f, center = Offset(cx, cy), alpha = alpha * 0.40f, style = Stroke(width = 0.9f))
    drawCircle(Color(0xFFFF6B5A), radius = r * 0.66f, center = Offset(cx, cy), alpha = alpha * 0.42f, style = Stroke(width = 1.0f))
    drawCircle(Color(0xFF232B36), radius = r * 0.60f, center = Offset(cx, cy), alpha = alpha)
    for (k in 0 until 5) {
        val a = angle + k * (2f * PI.toFloat() / 5f)
        val dx = cos(a)
        val dy = sin(a)
        drawLine(
            Color(0xFFFFD27A),
            Offset(cx + dx * r * 0.16f, cy + dy * r * 0.16f),
            Offset(cx + dx * r * 0.60f, cy + dy * r * 0.60f),
            strokeWidth = 1.4f,
            alpha = alpha * 0.75f,
            cap = StrokeCap.Round
        )
        drawCircle(
            Color(0xFFFFD27A),
            radius = 1.05f,
            center = Offset(cx + dx * r * 0.60f, cy + dy * r * 0.60f),
            alpha = alpha * 0.85f
        )
    }
    drawCircle(Color(0xFF8FBDE8), radius = r * 0.16f, center = Offset(cx, cy), alpha = alpha * 0.8f)
    drawCircle(Color(0xFFFFD27A), radius = r * 0.07f, center = Offset(cx, cy), alpha = alpha)
}

/* ------------------------------------------------------------ cricket six arc */

private fun DrawScope.drawCricketMotion(cache: BackdropCache, elapsedMs: Long) {
    val dp = cache.dp
    val w = cache.w
    val bandH = cache.bandH
    val t = (elapsedMs % 10_000L) / 1000f
    val twoPi = (2.0 * PI).toFloat()
    val sweep = sin(t * twoPi / 10f)
    val pulse = 0.5f + 0.5f * sweep

    // Slow stadium floodlight cones sweeping from the top corners.
    val leftBaseCx = w * 0.17f + sweep * 16f * dp
    val leftApexX = w * 0.06f
    val coneY = bandH * 1.45f
    val beam = cache.beamPath
    beam.rewind()
    beam.moveTo(leftApexX, -4f * dp)
    beam.lineTo(leftBaseCx - w * 0.22f, coneY)
    beam.lineTo(leftBaseCx + w * 0.32f, coneY)
    beam.close()
    drawPath(beam, brush = cache.beamAmber, alpha = 0.78f + 0.22f * pulse)

    val rightBaseCx = w * 0.83f - sweep * 14f * dp
    val rightApexX = w * 0.94f
    beam.rewind()
    beam.moveTo(rightApexX, -4f * dp)
    beam.lineTo(rightBaseCx - w * 0.30f, coneY)
    beam.lineTo(rightBaseCx + w * 0.22f, coneY)
    beam.close()
    drawPath(beam, brush = cache.beamCoral, alpha = 0.72f + 0.22f * pulse)

    // Floodlight lamps at the top corners.
    val lampAlpha = 0.55f + 0.35f * pulse
    drawCircle(Color(0x33FFD27A), radius = 26f * dp, center = Offset(leftApexX, 0f), alpha = lampAlpha)
    drawCircle(Color(0x55FFD27A), radius = 10f * dp, center = Offset(leftApexX, 0f), alpha = lampAlpha)
    drawCircle(Color(0xFFFFF1D2), radius = 3.4f * dp, center = Offset(leftApexX, 0f), alpha = lampAlpha)
    drawCircle(Color(0x2EFF8A70), radius = 24f * dp, center = Offset(rightApexX, 0f), alpha = lampAlpha)
    drawCircle(Color(0x4DFF8A70), radius = 9f * dp, center = Offset(rightApexX, 0f), alpha = lampAlpha)
    drawCircle(Color(0xFFFFE9DC), radius = 3.0f * dp, center = Offset(rightApexX, 0f), alpha = lampAlpha)

    // Soft golden boundary-rope haze settles after the ball leaves (1.6 - 4.0 s) and lingers.
    val haze = when {
        t < 1.5f -> 0f
        t < 2.8f -> (t - 1.5f) / 1.3f
        t < 4.5f -> 1f - 0.55f * ((t - 2.8f) / 1.7f)
        else -> 0.45f * (1f - 0.62f * ((t - 4.5f) / 5.5f))
    }.coerceIn(0f, 1f)
    if (haze > 0.01f) {
        drawRect(
            brush = cache.haze,
            topLeft = Offset(0f, bandH - 13f * dp),
            size = Size(w, 22f * dp),
            alpha = haze
        )
        drawLine(
            color = Color(0xFFFFD27A),
            start = Offset(0f, bandH - 5f * dp),
            end = Offset(w, bandH - 5f * dp),
            strokeWidth = 1.1f * dp,
            alpha = 0.35f * haze
        )
    }

    // Small stumps and bails silhouette between the title and refresh button.
    val stumpCx = w - 64f * dp
    val stumpBaseY = bandH - 2f * dp
    val stumpTopY = stumpBaseY - 16f * dp
    for (k in -1..1) {
        val x = stumpCx + k * 4.6f * dp
        drawLine(
            Color(0xFF120D09),
            Offset(x + 1.2f * dp, stumpTopY + 1.4f * dp),
            Offset(x + 1.2f * dp, stumpBaseY + 1.4f * dp),
            strokeWidth = 3.2f * dp,
            alpha = 0.55f,
            cap = StrokeCap.Round
        )
        drawLine(
            Color(0xFFB98A55),
            Offset(x, stumpTopY),
            Offset(x, stumpBaseY),
            strokeWidth = 2.1f * dp,
            alpha = 0.86f,
            cap = StrokeCap.Round
        )
        drawLine(
            Color(0xFFFFD27A),
            Offset(x - 0.5f * dp, stumpTopY + 1.6f * dp),
            Offset(x - 0.5f * dp, stumpBaseY - 4f * dp),
            strokeWidth = 0.7f * dp,
            alpha = 0.58f,
            cap = StrokeCap.Round
        )
    }
    drawLine(
        Color(0xFFFFD27A),
        Offset(stumpCx - 7.2f * dp, stumpTopY - 1.3f * dp),
        Offset(stumpCx + 0.4f * dp, stumpTopY - 1.5f * dp),
        strokeWidth = 1.5f * dp,
        alpha = 0.82f,
        cap = StrokeCap.Round
    )
    drawLine(
        Color(0xFFE0A86A),
        Offset(stumpCx + 0.4f * dp, stumpTopY - 1.5f * dp),
        Offset(stumpCx + 7.2f * dp, stumpTopY - 1.3f * dp),
        strokeWidth = 1.5f * dp,
        alpha = 0.82f,
        cap = StrokeCap.Round
    )

    // Bat swing that launches the ball: real rotating silhouette in the lower
    // left corner during the first half second of each loop.
    if (t < 0.55f) {
        val swing = (t / 0.36f).coerceIn(0f, 1f)
        val easedSwing = 1f - (1f - swing) * (1f - swing)
        val batAngle = -62f + 118f * easedSwing
        val batAlpha = 0.46f * (1f - ((t - 0.42f) / 0.13f).coerceIn(0f, 1f))
        val pivotX = w * 0.03f + 10f * dp
        val pivotY = bandH - 4f * dp
        withTransform({ rotate(degrees = batAngle, pivot = Offset(pivotX, pivotY)) }) {
            drawLine(
                Color(0xFF17120E),
                Offset(pivotX, pivotY),
                Offset(pivotX, pivotY - 13f * dp),
                strokeWidth = 2.6f * dp,
                alpha = batAlpha,
                cap = StrokeCap.Round
            )
            drawLine(
                Color(0xFFE8C794),
                Offset(pivotX, pivotY - 12f * dp),
                Offset(pivotX, pivotY - 38f * dp),
                strokeWidth = 5.4f * dp,
                alpha = batAlpha,
                cap = StrokeCap.Round
            )
            drawLine(
                Color(0xFFFFE9C4),
                Offset(pivotX - 1.1f * dp, pivotY - 15f * dp),
                Offset(pivotX - 1.1f * dp, pivotY - 34f * dp),
                strokeWidth = 1.0f * dp,
                alpha = batAlpha * 0.8f,
                cap = StrokeCap.Round
            )
        }
    }

    // Six arc: lower-left header band, rising across and off the top-right over ~1.6 s.
    if (t >= 1.6f) return
    val u = (t / 1.6f).coerceIn(0f, 1f)
    val p0x = w * 0.03f
    val p0y = bandH - 3f * dp
    val p1x = w * 0.38f
    val p1y = 42f * dp
    val p2x = w * 0.96f
    val p2y = -24f * dp

    // Fading seam trail (alternating coral and pale dots along the earlier path).
    for (k in 1..16) {
        val uk = u - k * 0.025f
        if (uk < 0f) continue
        val inv = 1f - uk
        val tx = inv * inv * p0x + 2f * inv * uk * p1x + uk * uk * p2x
        val ty = inv * inv * p0y + 2f * inv * uk * p1y + uk * uk * p2y
        if (ty < -4f * dp) continue
        val fade = 1f - k / 19f
        drawCircle(
            color = if (k % 3 == 0) Color(0xFFFFE3C4) else Color(0xFFFF6B5A),
            radius = cache.speckR[k % cache.speckR.size] * cache.speckR[1] * 1.75f * dp * fade,
            center = Offset(tx, ty),
            alpha = 0.30f * fade
        )
    }

    val inv = 1f - u
    val bx = inv * inv * p0x + 2f * inv * u * p1x + u * u * p2x
    val by = inv * inv * p0y + 2f * inv * u * p1y + u * u * p2y
    if (by > -7f * dp) {
        val r = 3.9f * dp
        // Unmistakable red leather ball with coral/amber halo (still <= 10 dp across).
        drawCircle(Color(0x4DFF6B5A), radius = r * 2.6f, center = Offset(bx, by), alpha = 0.30f)
        drawCircle(Color(0x33FFD27A), radius = r * 3.7f, center = Offset(bx, by), alpha = 0.22f)
        drawCircle(Color(0xFFDD3F2B), radius = r, center = Offset(bx, by), alpha = 0.97f)
        drawCircle(Color(0xFFFF8A70), radius = r * 0.62f, center = Offset(bx - r * 0.22f, by - r * 0.28f), alpha = 0.45f)
        // Two pale stitched seams that visibly spin as the ball flies.
        val seam = cache.seamPath
        seam.rewind()
        seam.moveTo(bx - r * 0.82f, by + r * 0.30f)
        seam.quadraticTo(bx, by - r * 0.42f, bx + r * 0.82f, by - r * 0.18f)
        withTransform({ rotate(degrees = u * 900f, pivot = Offset(bx, by)) }) {
            drawPath(seam, Color(0xFFFFEFD9), alpha = 0.95f, style = cache.seamStroke)
        }
        seam.rewind()
        seam.moveTo(bx - r * 0.78f, by + r * 0.14f)
        seam.quadraticTo(bx, by + r * 0.40f, bx + r * 0.78f, by + r * 0.10f)
        withTransform({ rotate(degrees = u * 900f + 150f, pivot = Offset(bx, by)) }) {
            drawPath(seam, Color(0xFFFBDFC4), alpha = 0.58f, style = cache.seamStroke)
        }
        drawCircle(Color(0xFFFFF4E4), radius = r * 0.17f, center = Offset(bx - r * 0.36f, by - r * 0.38f), alpha = 0.9f)
    }
}
