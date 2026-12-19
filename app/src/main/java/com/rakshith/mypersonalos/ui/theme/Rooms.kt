package com.rakshith.mypersonalos.ui.theme

import android.provider.Settings
import androidx.annotation.DrawableRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rakshith.mypersonalos.R
import java.util.Locale

/**
 * Aranya 2.0 — "One house, seven rooms".
 *
 * Each space of the personal OS gets its own quiet paper-cut identity. The
 * themes below only tint accents, glyph badges, banners and illustrations;
 * they never replace the warm ivory canvas, espresso ink or AA text roles.
 * There is no green anywhere in the stack.
 */
enum class Room {
    HALLWAY, MONEY, LIBRARY, STUDIO, NOOK, DESK, WORKSHOP
}

val Room.eyebrow: String
    get() = when (this) {
        Room.HALLWAY -> "The Hallway"
        Room.MONEY -> "The Counting Room"
        Room.LIBRARY -> "The Library"
        Room.STUDIO -> "The Studio"
        Room.NOOK -> "The Nook"
        Room.DESK -> "The Writing Desk"
        Room.WORKSHOP -> "The Workshop"
    }

val Room.number: String
    get() = when (this) {
        Room.HALLWAY -> "01"
        Room.MONEY -> "02"
        Room.LIBRARY -> "03"
        Room.STUDIO -> "04"
        Room.NOOK -> "05"
        Room.DESK -> "06"
        Room.WORKSHOP -> "07"
    }

data class RoomPalette(
    val isDark: Boolean,
    val accent: Color,
    val onAccent: Color,
    val soft: Color,
    val line: Color,
    val altAccent: Color,
    val altOnAccent: Color,
    val altSoft: Color,
    @DrawableRes val bannerRes: Int?,
    @DrawableRes val bannerNightRes: Int?,
    @DrawableRes val miniRes: Int?,
    @DrawableRes val miniNightRes: Int?
)

@Composable
fun roomPalette(room: Room): RoomPalette {
    val dark = LocalAppDarkTheme.current
    return if (dark) darkRoomPalette(room) else lightRoomPalette(room)
}

private fun lightRoomPalette(room: Room): RoomPalette = when (room) {
    Room.HALLWAY -> RoomPalette(
        isDark = false,
        accent = Color(0xFFA95036), onAccent = Color(0xFFFFFFFF), soft = Color(0xFFF7E6DC), line = Color(0xFFE9D2C3),
        altAccent = Color(0xFF8A5E22), altOnAccent = Color(0xFFFFFFFF), altSoft = Color(0xFFF4E8D6),
        bannerRes = null, bannerNightRes = null, miniRes = null, miniNightRes = null
    )
    Room.MONEY -> RoomPalette(
        isDark = false,
        accent = Color(0xFFA95036), onAccent = Color(0xFFFFFFFF), soft = Color(0xFFF6E7DA), line = Color(0xFFEAD7C4),
        altAccent = Color(0xFF8A5E22), altOnAccent = Color(0xFFFFFFFF), altSoft = Color(0xFFF4E8D6),
        bannerRes = R.drawable.room_money, bannerNightRes = R.drawable.room_money_night,
        miniRes = R.drawable.mini_money, miniNightRes = R.drawable.mini_money
    )
    Room.LIBRARY -> RoomPalette(
        isDark = false,
        accent = Color(0xFF7E2F2A), onAccent = Color(0xFFFFFFFF), soft = Color(0xFFF4E8D6), line = Color(0xFFE6D2B8),
        altAccent = Color(0xFF8A5E22), altOnAccent = Color(0xFFFFFFFF), altSoft = Color(0xFFF3E3CC),
        bannerRes = R.drawable.room_library, bannerNightRes = R.drawable.room_library_night,
        miniRes = R.drawable.mini_tasks, miniNightRes = R.drawable.mini_tasks_night
    )
    Room.STUDIO -> RoomPalette(
        isDark = false,
        accent = Color(0xFF46688A), onAccent = Color(0xFFFFFFFF), soft = Color(0xFFE9EDF0), line = Color(0xFFCFD9E2),
        altAccent = Color(0xFF8B5A3C), altOnAccent = Color(0xFFFFFFFF), altSoft = Color(0xFFF3E3D7),
        bannerRes = R.drawable.room_studio, bannerNightRes = R.drawable.room_studio_night,
        miniRes = R.drawable.mini_fitness, miniNightRes = R.drawable.mini_fitness_night
    )
    Room.NOOK -> RoomPalette(
        isDark = false,
        accent = Color(0xFF6E4A5E), onAccent = Color(0xFFFFFFFF), soft = Color(0xFFF1E6E4), line = Color(0xFFE4D2D6),
        altAccent = Color(0xFF8A5E22), altOnAccent = Color(0xFFFFFFFF), altSoft = Color(0xFFF4E8D6),
        bannerRes = R.drawable.room_nook, bannerNightRes = R.drawable.room_nook_night,
        miniRes = null, miniNightRes = null
    )
    Room.DESK -> RoomPalette(
        isDark = false,
        accent = Color(0xFF5F4A6E), onAccent = Color(0xFFFFFFFF), soft = Color(0xFFEDE6F0), line = Color(0xFFDCD0E4),
        altAccent = Color(0xFF8A5E22), altOnAccent = Color(0xFFFFFFFF), altSoft = Color(0xFFF4E8D6),
        bannerRes = R.drawable.room_desk, bannerNightRes = R.drawable.room_desk_night,
        miniRes = R.drawable.mini_assistant, miniNightRes = R.drawable.mini_assistant_night
    )
    Room.WORKSHOP -> RoomPalette(
        isDark = false,
        accent = Color(0xFF8C3B2E), onAccent = Color(0xFFFFFFFF), soft = Color(0xFFF0E7DC), line = Color(0xFFE2D3C1),
        altAccent = Color(0xFF8A5E22), altOnAccent = Color(0xFFFFFFFF), altSoft = Color(0xFFF4E8D6),
        bannerRes = R.drawable.room_workshop, bannerNightRes = R.drawable.room_workshop_night,
        miniRes = R.drawable.mini_settings, miniNightRes = R.drawable.mini_settings_night
    )
}

private fun darkRoomPalette(room: Room): RoomPalette = when (room) {
    Room.HALLWAY -> RoomPalette(
        isDark = true,
        accent = Color(0xFFF0A68F), onAccent = Color(0xFF3A1A0E), soft = Color(0xFF352720), line = Color(0xFF4A3A30),
        altAccent = Color(0xFFE8B85C), altOnAccent = Color(0xFF2F1A10), altSoft = Color(0xFF33291F),
        bannerRes = null, bannerNightRes = null, miniRes = null, miniNightRes = null
    )
    Room.MONEY -> RoomPalette(
        isDark = true,
        accent = Color(0xFFF0A68F), onAccent = Color(0xFF3A1A0E), soft = Color(0xFF35271F), line = Color(0xFF4A3A30),
        altAccent = Color(0xFFE8B85C), altOnAccent = Color(0xFF2F1A10), altSoft = Color(0xFF33291F),
        bannerRes = R.drawable.room_money_night, bannerNightRes = R.drawable.room_money_night,
        miniRes = R.drawable.mini_money, miniNightRes = R.drawable.mini_money
    )
    Room.LIBRARY -> RoomPalette(
        isDark = true,
        accent = Color(0xFFE3A199), onAccent = Color(0xFF3A1A14), soft = Color(0xFF342422), line = Color(0xFF47342F),
        altAccent = Color(0xFFE8B85C), altOnAccent = Color(0xFF2F1A10), altSoft = Color(0xFF33291F),
        bannerRes = R.drawable.room_library_night, bannerNightRes = R.drawable.room_library_night,
        miniRes = R.drawable.mini_tasks_night, miniNightRes = R.drawable.mini_tasks_night
    )
    Room.STUDIO -> RoomPalette(
        isDark = true,
        accent = Color(0xFFA9BCCB), onAccent = Color(0xFF14232F), soft = Color(0xFF222B33), line = Color(0xFF34414D),
        altAccent = Color(0xFFE7C9BC), altOnAccent = Color(0xFF2F1D12), altSoft = Color(0xFF30251F),
        bannerRes = R.drawable.room_studio_night, bannerNightRes = R.drawable.room_studio_night,
        miniRes = R.drawable.mini_fitness_night, miniNightRes = R.drawable.mini_fitness_night
    )
    Room.NOOK -> RoomPalette(
        isDark = true,
        accent = Color(0xFFD0A3B8), onAccent = Color(0xFF2B1823), soft = Color(0xFF30242B), line = Color(0xFF46343D),
        altAccent = Color(0xFFE8B85C), altOnAccent = Color(0xFF2F1A10), altSoft = Color(0xFF33291F),
        bannerRes = R.drawable.room_nook_night, bannerNightRes = R.drawable.room_nook_night,
        miniRes = null, miniNightRes = null
    )
    Room.DESK -> RoomPalette(
        isDark = true,
        accent = Color(0xFFC7B2DC), onAccent = Color(0xFF251B32), soft = Color(0xFF2A2433), line = Color(0xFF3E354A),
        altAccent = Color(0xFFE8B85C), altOnAccent = Color(0xFF2F1A10), altSoft = Color(0xFF33291F),
        bannerRes = R.drawable.room_desk_night, bannerNightRes = R.drawable.room_desk_night,
        miniRes = R.drawable.mini_assistant_night, miniNightRes = R.drawable.mini_assistant_night
    )
    Room.WORKSHOP -> RoomPalette(
        isDark = true,
        accent = Color(0xFFE0B48C), onAccent = Color(0xFF2F1A10), soft = Color(0xFF312720), line = Color(0xFF45382F),
        altAccent = Color(0xFFE8B85C), altOnAccent = Color(0xFF2F1A10), altSoft = Color(0xFF33291F),
        bannerRes = R.drawable.room_workshop_night, bannerNightRes = R.drawable.room_workshop_night,
        miniRes = R.drawable.mini_settings_night, miniNightRes = R.drawable.mini_settings_night
    )
}

/** Eyebrow + title used inside a TopAppBar so every room names itself. */
@Composable
fun RoomTopBarTitle(
    room: Room,
    title: String,
    modifier: Modifier = Modifier,
    accent: Color = roomPalette(room).accent,
    eyebrowSuffix: String? = null
) {
    val eyebrow = buildString {
        append(room.eyebrow)
        if (!eyebrowSuffix.isNullOrBlank()) append(" · ").append(eyebrowSuffix)
    }.uppercase(Locale.getDefault())
    Column(modifier) {
        Text(
            text = eyebrow,
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.1.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Shared hero proportions: 16:9-ish banner with a card overlapping its bottom edge. */
val RoomBannerOverlap = 26.dp
private val RoomBannerMinHeight = 150.dp
private val RoomBannerMaxHeight = 210.dp

@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
        }.getOrDefault(1f) == 0f
    }
}

/**
 * Gentle 4dp settle for a room banner as its list starts scrolling. Motion is
 * subtle, one-shot and snaps in place when the system asks for reduced motion.
 */
@Composable
fun Modifier.roomSettle(listState: LazyListState, distance: Dp = 4.dp): Modifier {
    val reduced = rememberReducedMotion()
    val maxPx = with(LocalDensity.current) { distance.toPx() }
    val scrolled = listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0
    val settle = remember { Animatable(0f) }
    LaunchedEffect(scrolled, reduced) {
        val target = if (scrolled) maxPx else 0f
        if (reduced) settle.snapTo(target)
        else settle.animateTo(target, tween(durationMillis = 220, easing = FastOutSlowInEasing))
    }
    return this.graphicsLayer { translationY = settle.value }
}

/**
 * Paper-cut banner with a floating summary card overlapping its lower 26dp.
 * The banner is decorative (hidden from accessibility); all live numbers and
 * actions stay in the summary card below, in normal ink-on-paper text.
 */
@Composable
fun RoomHero(
    room: Room,
    modifier: Modifier = Modifier,
    settleModifier: Modifier = Modifier,
    summary: @Composable ColumnScope.() -> Unit
) {
    val palette = roomPalette(room)
    val drawable = (if (palette.isDark) palette.bannerNightRes else palette.bannerRes)
        ?: palette.bannerRes
        ?: return
    val reduced = rememberReducedMotion()
    Column(modifier = modifier.fillMaxWidth()) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val bannerHeight = (maxWidth * 9f / 16f).coerceIn(RoomBannerMinHeight, RoomBannerMaxHeight)
            // The banner keeps its own fixed height; the summary card below is free
            // to grow and extends the Box, overlapping the banner's lower edge.
            Box(
                modifier = settleModifier
                    .fillMaxWidth()
                    .height(bannerHeight)
                    .clip(RoundedCornerShape(24.dp))
            ) {
                Crossfade(
                    targetState = drawable,
                    animationSpec = if (reduced) snap() else tween(durationMillis = 420),
                    label = "room-banner-${room.name}",
                    modifier = Modifier.fillMaxSize()
                ) { res ->
                    Image(
                        painter = painterResource(res),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            Surface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(start = 10.dp, end = 10.dp, top = bannerHeight - RoomBannerOverlap)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f)),
                shadowElevation = 5.dp
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    content = summary
                )
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

/** A paper bookmark strip beside each room's section labels. */
@Composable
fun RoomSectionHeader(
    title: String,
    room: Room,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    val palette = roomPalette(room)
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            Modifier
                .width(4.dp)
                .height(18.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(palette.accent)
        )
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (actionLabel != null && onAction != null) {
            TextButton(
                onClick = onAction,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(actionLabel, style = MaterialTheme.typography.labelLarge, color = palette.accent)
            }
        }
    }
}

/* ----------------------------------------------------------------- glyphs */

enum class GlyphTone { CLAY, BRASS, BLUE, PLUM }

data class RoomGlyphSpec(
    @DrawableRes val iconRes: Int,
    val tone: GlyphTone
)

object RoomGlyphs {
    val food = RoomGlyphSpec(R.drawable.ic_glyph_food, GlyphTone.CLAY)
    val transport = RoomGlyphSpec(R.drawable.ic_glyph_transport, GlyphTone.BLUE)
    val home = RoomGlyphSpec(R.drawable.ic_glyph_home, GlyphTone.BRASS)
    val funIcon = RoomGlyphSpec(R.drawable.ic_glyph_fun, GlyphTone.PLUM)
    val books = RoomGlyphSpec(R.drawable.ic_glyph_books, GlyphTone.BRASS)
    val health = RoomGlyphSpec(R.drawable.ic_glyph_health, GlyphTone.CLAY)
    val task = RoomGlyphSpec(R.drawable.ic_glyph_task, GlyphTone.CLAY)
    val habit = RoomGlyphSpec(R.drawable.ic_glyph_habit, GlyphTone.BRASS)
    val note = RoomGlyphSpec(R.drawable.ic_glyph_note, GlyphTone.BLUE)
    val bookmark = RoomGlyphSpec(R.drawable.ic_glyph_bookmark, GlyphTone.PLUM)
}

@Composable
fun glyphToneColor(tone: GlyphTone): Color {
    val dark = LocalAppDarkTheme.current
    return when (tone) {
        GlyphTone.CLAY -> if (dark) Color(0xFFF0A68F) else Color(0xFFA95036)
        GlyphTone.BRASS -> if (dark) Color(0xFFE8B85C) else Color(0xFF8A5E22)
        GlyphTone.BLUE -> if (dark) Color(0xFFA9BCCB) else Color(0xFF46688A)
        GlyphTone.PLUM -> if (dark) Color(0xFFD0A3B8) else Color(0xFF6E4A5E)
    }
}

/**
 * Maps the free-text Money category to one of ten hand-drawn 40×40 glyphs and
 * its pigment group. Keyword matching mirrors the old icon mapping so existing
 * entries keep their meaning.
 */
fun categoryGlyph(category: String): RoomGlyphSpec {
    val value = category.lowercase(Locale.getDefault())
    return when {
        value.hasAny("food", "restaurant", "cafe", "coffee", "dining", "kitchen", "grocer", "market", "vegetable", "fruit") -> RoomGlyphs.food
        value.hasAny("transport", "fuel", "petrol", "cab", "taxi", "travel", "bus", "train", "metro", "auto", "flight", "parking") -> RoomGlyphs.transport
        value.hasAny("home", "house", "rent", "utility", "electric", "water", "gas", "internet", "bill") -> RoomGlyphs.home
        value.hasAny("book", "education", "course", "stationery", "study", "class", "school", "college") -> RoomGlyphs.books
        value.hasAny("health", "medical", "pharma", "doctor", "medicine", "fitness", "gym", "pet", "insurance") -> RoomGlyphs.health
        value.hasAny("task", "work", "office", "project", "errand", "admin") -> RoomGlyphs.task
        value.hasAny("habit", "repeat", "daily", "routine", "walk", "subscription") -> RoomGlyphs.habit
        value.hasAny("income", "salary", "freelance", "invoice", "business", "bonus", "refund") -> RoomGlyphs.note.copy(tone = GlyphTone.PLUM)
        value.hasAny("fun", "entertain", "movie", "party", "celebration", "gift", "donation", "shop", "shopping", "cloth", "fashion", "hobby") -> RoomGlyphs.funIcon
        value.hasAny("bookmark", "saved") -> RoomGlyphs.bookmark
        else -> RoomGlyphs.note
    }
}

private fun String.hasAny(vararg needles: String): Boolean = needles.any { contains(it) }

@Composable
fun RoomGlyphBadge(
    glyph: RoomGlyphSpec,
    modifier: Modifier = Modifier,
    size: Dp = 38.dp,
    tintOverride: Color? = null
) {
    val tint = tintOverride ?: glyphToneColor(glyph.tone)
    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(size * 0.32f),
        color = tint.copy(alpha = 0.13f)
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(glyph.iconRes),
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(size * 0.54f)
            )
        }
    }
}

@Composable
fun RoomGlyphIcon(
    glyph: RoomGlyphSpec,
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
    tint: Color = glyphToneColor(glyph.tone)
) {
    Icon(
        painter = painterResource(glyph.iconRes),
        contentDescription = null,
        tint = tint,
        modifier = modifier.size(size)
    )
}

/* ----------------------------------------------------------- empty states */

/**
 * One quiet paper-cut drawing with calm title and optional action. The art is
 * hidden from accessibility and sits above the text, never behind numbers.
 */
@Composable
fun RoomEmptyState(
    @DrawableRes artRes: Int,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Image(
            painter = painterResource(artRes),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.width(142.dp).height(89.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) { Text(actionLabel, fontWeight = FontWeight.SemiBold) }
        }
    }
}

/** A small decorative house-detail thumbnail used on Home's space tiles. */
@Composable
fun RoomMiniArt(
    room: Room,
    modifier: Modifier = Modifier,
    corner: Dp = 14.dp
) {
    val palette = roomPalette(room)
    val res = if (palette.isDark) palette.miniNightRes else palette.miniRes
    if (res != null) {
        Image(
            painter = painterResource(res),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier.clip(RoundedCornerShape(corner))
        )
    }
}
