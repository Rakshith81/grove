package com.rakshith.mypersonalos.ui.arena

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.browser.customtabs.CustomTabColorSchemeParams
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material.icons.filled.SportsMotorsports
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rakshith.mypersonalos.AppPreferences
import com.rakshith.mypersonalos.R
import com.rakshith.mypersonalos.ui.health.ForgeDisplay
import com.rakshith.mypersonalos.ui.health.ForgeIcons
import java.time.Instant
import kotlinx.coroutines.delay

/**
 * Arena palette: floodlit charcoal and steel with warm amber and racing coral.
 * Deliberately dark in both app themes, and it never uses green.
 */
object ArenaPalette {
    val Bg = Color(0xFF080A0D)
    val Panel = Color(0xFF10141A)
    val PanelHigh = Color(0xFF171C24)
    val Card = Color(0xFF12171E)
    val Line = Color(0x17FFFFFF)
    val LineStrong = Color(0x2EFFFFFF)
    val Text = Color(0xFFF4F6F9)
    val Body = Color(0xC2E6EAF0)
    val Muted = Color(0x99CBD2DC)
    val Dim = Color(0x66CBD2DC)
    val Flood = Color(0xFFFFD27A)
    val Cricket = Color(0xFFFFB454)
    val CricketHot = Color(0xFFFF8A3D)
    val F1 = Color(0xFFFF6B5A)
    val F1Soft = Color(0xFFFF9A8C)
    val Steel = Color(0xFF8FBDE8)
    val Blue = Color(0xFF7FB6F0)
    val Gold = Color(0xFFFFD37A)
    val Silver = Color(0xFFCBD5E1)
    val Bronze = Color(0xFFE0A06A)
}

enum class ArenaTab(val label: String, val accent: Color) {
    CRICKET("Cricket", ArenaPalette.Cricket),
    F1("Formula 1", ArenaPalette.F1)
}

/** Bundled real-photo roundel used by the Arena chrome for each sport. */
private fun ArenaTab.crestRes(): Int = when (this) {
    ArenaTab.CRICKET -> R.drawable.arena_cricket_crest
    ArenaTab.F1 -> R.drawable.arena_f1_crest
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArenaScreen(
    viewModel: ArenaViewModel,
    onOpenMenu: (() -> Unit)? = null
) {
    var tabName by rememberSaveable { mutableStateOf(ArenaTab.CRICKET.name) }
    val tab = runCatching { ArenaTab.valueOf(tabName) }.getOrDefault(ArenaTab.CRICKET)
    val state = viewModel.state
    val context = LocalContext.current
    val pullState = rememberPullToRefreshState()
    val preferences = remember(context) { AppPreferences(context) }
    var f1SoundEnabled by rememberSaveable { mutableStateOf(preferences.arenaF1SoundEnabled) }

    LaunchedEffect(Unit) { viewModel.onOpen() }
    BackHandler(enabled = tab == ArenaTab.F1) { tabName = ArenaTab.CRICKET.name }

    fun openLink(link: String) {
        // Public feeds are external input: launch only absolute http/https URLs.
        if (!isSafeFeedLink(link)) return
        val uri = runCatching { Uri.parse(link.trim()) }.getOrNull() ?: return
        val scheme = uri.scheme
        if (!scheme.equals("http", ignoreCase = true) && !scheme.equals("https", ignoreCase = true)) {
            return
        }
        runCatching {
            val intent = CustomTabsIntent.Builder()
                .setShowTitle(true)
                .setDefaultColorSchemeParams(
                    CustomTabColorSchemeParams.Builder()
                        .setToolbarColor(ArenaPalette.Bg.toArgb())
                        .build()
                )
                .build()
            intent.launchUrl(context, uri)
        }
    }

    // F1 engine audio exists only while the Formula 1 tab is selected; on
    // Cricket the composable is not composed, so its player is released.
    if (tab == ArenaTab.F1) {
        ArenaF1EngineSound(enabled = f1SoundEnabled)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ArenaPalette.Bg)
    ) {
        // Decorative backdrop: silent looping real footage (Formula 1 / cricket
        // clips supplied by the user, with poster frame and Compose fallback),
        // crossfaded across tab switches. Sits behind every control and card.
        Crossfade(
            targetState = tab,
            modifier = Modifier.fillMaxSize(),
            animationSpec = tween(180),
            label = "arenaBackdrop"
        ) { backdropTab ->
            ArenaVideoBackdrop(
                tab = backdropTab,
                modifier = Modifier.fillMaxSize()
            )
        }
        Column(Modifier.fillMaxSize()) {
            ArenaTopBar(
                refreshing = state.refreshing,
                onBack = onOpenMenu,
                onRefresh = { viewModel.refresh() },
                artRes = tab.crestRes(),
                accent = tab.accent
            )
            ArenaTabSwitcher(
                selected = tab,
                onSelect = { tabName = it.name }
            )
            val savedError = if (tab == ArenaTab.CRICKET) state.cricketError else state.f1Error
            val hasSavedContent = if (tab == ArenaTab.CRICKET) {
                state.cricket.isNotEmpty()
            } else {
                state.f1?.isEmpty == false
            }
            val showingSavedCopy = if (tab == ArenaTab.CRICKET) {
                state.cricketFromCache
            } else {
                state.f1FromCache
            }
            // Saved-copy banner only when the displayed data really includes cached
            // feed bodies; partial fresh failures use a small inline note instead.
            if (savedError != null && hasSavedContent && showingSavedCopy) {
                ArenaSavedCopyBanner(
                    accent = tab.accent,
                    offline = isOfflineMessage(savedError),
                    title = if (tab == ArenaTab.CRICKET) {
                        "Last saved scorecard"
                    } else {
                        "Last saved F1 briefing"
                    },
                    savedAt = if (tab == ArenaTab.CRICKET) {
                        state.cricketFetchedAt
                    } else {
                        state.f1FetchedAt
                    },
                    onRetry = { viewModel.refresh() },
                    artRes = tab.crestRes(),
                    modifier = Modifier.padding(start = 15.dp, end = 15.dp, top = 9.dp)
                )
            }
            PullToRefreshBox(
                isRefreshing = state.refreshing,
                onRefresh = { viewModel.refresh() },
                state = pullState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                indicator = {
                    PullToRefreshDefaults.Indicator(
                        state = pullState,
                        isRefreshing = state.refreshing,
                        modifier = Modifier.align(Alignment.TopCenter),
                        containerColor = ArenaPalette.PanelHigh,
                        color = tab.accent
                    )
                }
            ) {
                Crossfade(
                    targetState = tab,
                    modifier = Modifier.fillMaxSize(),
                    animationSpec = tween(180),
                    label = "arenaTabContent"
                ) { contentTab ->
                    when (contentTab) {
                        ArenaTab.CRICKET -> CricketTab(
                            state = state,
                            onOpenLink = ::openLink,
                            onRefresh = { viewModel.refresh() }
                        )
                        ArenaTab.F1 -> F1Tab(
                            state = state,
                            onOpenLink = ::openLink,
                            onRefresh = { viewModel.refresh() },
                            soundEnabled = f1SoundEnabled,
                            onToggleSound = {
                                val next = !f1SoundEnabled
                                f1SoundEnabled = next
                                preferences.arenaF1SoundEnabled = next
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ArenaTopBar(
    refreshing: Boolean,
    onBack: (() -> Unit)?,
    onRefresh: () -> Unit,
    artRes: Int,
    accent: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 15.dp, end = 15.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val circle = CircleShape
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(circle)
                .background(Color(0x0AFFFFFF))
                .border(1.dp, Color(0x1AFFFFFF), circle)
                .clickable(enabled = onBack != null, role = Role.Button) { onBack?.invoke() }
                .semantics { contentDescription = "Back to home" },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = ForgeIcons.Back,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = Color(0xFFEDE9E2)
            )
        }
        Spacer(Modifier.width(10.dp))
        ArenaPhotoTile(
            artRes = artRes,
            accent = accent,
            size = 42.dp,
            corner = 12.dp
        )
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = "THE ARENA · FLOODLIT",
                fontSize = 8.5.sp,
                letterSpacing = 1.6.sp,
                fontWeight = FontWeight.Bold,
                color = ArenaPalette.Flood,
                maxLines = 1
            )
            Text(
                text = "ARENA",
                fontFamily = ForgeDisplay,
                fontWeight = FontWeight.Bold,
                fontSize = 29.sp,
                lineHeight = 30.sp,
                letterSpacing = 0.6.sp,
                color = ArenaPalette.Text,
                maxLines = 1
            )
        }
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(circle)
                .background(Color(0x0EFFFFFF))
                .border(1.dp, Color(0x22FFFFFF), circle)
                .clickable(enabled = !refreshing, role = Role.Button, onClick = onRefresh)
                .semantics {
                    contentDescription = "Refresh Arena"
                    if (refreshing) stateDescription = "Refreshing"
                },
            contentAlignment = Alignment.Center
        ) {
            if (refreshing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(17.dp),
                    color = ArenaPalette.Flood,
                    strokeWidth = 2.dp
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = Color(0xE6EDE9E2)
                )
            }
        }
    }
}

@Composable
private fun ArenaTabSwitcher(
    selected: ArenaTab,
    onSelect: (ArenaTab) -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 15.dp, vertical = 2.dp)
            .clip(shape)
            .background(ArenaPalette.Panel)
            .border(1.dp, ArenaPalette.Line, shape)
            .padding(4.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        ArenaTab.entries.forEach { item ->
            val active = item == selected
            val itemShape = RoundedCornerShape(10.dp)
            Row(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 42.dp)
                    .clip(itemShape)
                    .background(
                        if (active) item.accent.copy(alpha = 0.16f) else Color.Transparent
                    )
                    .border(
                        1.dp,
                        if (active) item.accent.copy(alpha = 0.55f) else Color.Transparent,
                        itemShape
                    )
                    .selectable(
                        selected = active,
                        role = Role.Tab,
                        onClick = { onSelect(item) }
                    )
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                ArenaPhotoTile(
                    artRes = item.crestRes(),
                    accent = if (active) item.accent else Color(0x40FFFFFF),
                    size = 24.dp,
                    corner = 7.dp,
                    dim = if (active) 1f else 0.62f
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = item.label,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.3.sp,
                    color = if (active) item.accent else ArenaPalette.Muted,
                    maxLines = 1
                )
            }
        }
    }
}

/* ------------------------------------------------------------------ cricket */

@Composable
private fun CricketTab(
    state: ArenaUiState,
    onOpenLink: (String) -> Unit,
    onRefresh: () -> Unit
) {
    val matches = state.cricket
    val hasContent = matches.isNotEmpty()
    val error = state.cricketError
    val offline = isOfflineMessage(error)
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 15.dp, end = 15.dp, top = 10.dp, bottom = 30.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!hasContent && (state.refreshing || !state.loaded)) {
            item(key = "cricket-loading") {
                ArenaLoadingState(
                    tab = ArenaTab.CRICKET,
                    overline = "CONNECTING · ESPNCRICINFO",
                    message = "Fetching live cricket scores…"
                )
            }
        } else if (!hasContent) {
            item(key = "cricket-state") {
                when {
                    error != null && offline -> ArenaStateCard(
                        icon = Icons.Default.CloudOff,
                        artRes = R.drawable.arena_cricket_state,
                        accent = ArenaTab.CRICKET.accent,
                        overline = "OFFLINE · NO SAVED COPY",
                        title = "Stadium is dark",
                        message = "There's no saved scorecard on this phone yet. Reconnect to light up live cricket from ESPNcricinfo — after that, your last scores stay here offline.",
                        primaryLabel = "Reconnect & refresh",
                        onPrimary = onRefresh,
                        footnote = "Cricket feed · ESPNcricinfo"
                    )
                    error != null -> ArenaStateCard(
                        icon = Icons.Default.SportsCricket,
                        artRes = R.drawable.arena_cricket_state,
                        accent = ArenaTab.CRICKET.accent,
                        overline = "FEED ISSUE · NO SAVED COPY",
                        title = "Scoreboard unreachable",
                        message = "The cricket feed didn't respond in a readable way. Give it a moment and try again.",
                        primaryLabel = "Try again",
                        onPrimary = onRefresh,
                        footnote = "Cricket feed · ESPNcricinfo"
                    )
                    else -> ArenaStateCard(
                        icon = Icons.Default.SportsCricket,
                        artRes = R.drawable.arena_cricket_state,
                        accent = ArenaTab.CRICKET.accent,
                        overline = "STANDBY · LIVE FEED READY",
                        title = "No live matches right now",
                        message = "When a match starts, the live scorecard appears here. Pull down anytime to check again.",
                        primaryLabel = "Refresh scores",
                        onPrimary = onRefresh,
                        footnote = "Cricket feed · ESPNcricinfo"
                    )
                }
            }
        } else {
            if (error != null && !state.cricketFromCache) {
                item(key = "cricket-inline-note") {
                    ArenaInlineNotice(text = error, accent = ArenaTab.CRICKET.accent)
                }
            }
            item(key = "cricket-header") {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    ArenaSectionHeader(
                        title = "Live scores",
                        meta = when {
                            matches.any { it.isIndia } -> "India pinned"
                            matches.size == 1 -> "1 match"
                            else -> "${matches.size} matches"
                        },
                        artRes = R.drawable.arena_cricket_crest
                    )
                    Text(
                        text = "Tap any card to open the full scorecard on ESPNcricinfo.",
                        fontSize = 10.sp,
                        lineHeight = 14.sp,
                        color = ArenaPalette.Muted
                    )
                }
            }
            items(items = matches, key = { it.id }) { match ->
                CricketMatchCard(match = match, onClick = { onOpenLink(match.link) })
            }
        }
        item(key = "cricket-source") {
            ArenaSourceNote(
                "ESPNcricinfo public live scores feed · fetched only when you open Arena or pull down"
            )
        }
        item(key = "cricket-credits") {
            ArenaPhotoCredits(
                accent = ArenaTab.CRICKET.accent,
                entries = CRICKET_PHOTO_CREDITS
            )
        }
    }
}

/** Photo attribution shown in the expandable Cricket credits footer. */
private val CRICKET_PHOTO_CREDITS = listOf(
    "Real photographs from Wikimedia Commons, cropped, resized and colour-graded for the dark Arena (arena_cricket_banner, arena_cricket_state, arena_cricket_crest, arena_room_cricket)",
    "Banner: Shaheed Veer Narayan Singh International Stadium Raipur — VishuN, CC BY-SA 4.0 · State: Trent Bridge at Night — PaddyBriggs, public domain · Room: Eden Gardens during IPL match 04 — Tarunsamanta, CC BY-SA 4.0 · Crest: Cricketer bowled — Lemonlolly, CC BY-SA 3.0",
    "Animated stadium backdrop — real aerial cricket-stadium footage from a user-supplied clip, bundled as a silent looping video (arena_bg_cricket.mp4) with a still poster and a Compose-drawn fallback",
    "Real grounds, players, kits and sponsor boards appear in these photos; no endorsement is implied — full sources and licences in ARENA_PHOTO_CREDITS.md"
)

@Composable
private fun CricketMatchCard(
    match: CricketMatch,
    onClick: () -> Unit
) {
    val accent = if (match.isIndia) ArenaPalette.Cricket else ArenaPalette.Steel
    val topTint = if (match.isIndia) Color(0xFF231A10) else Color(0xFF172130)
    val baseBg = if (match.isIndia) Color(0xFF0E1116) else Color(0xFF0C1015)
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(baseBg)
            .border(
                width = 1.dp,
                color = if (match.isIndia) accent.copy(alpha = 0.50f) else ArenaPalette.Line,
                shape = shape
            )
            .clickable(
                role = Role.Button,
                onClickLabel = "Open ${match.rawTitle} on ESPNcricinfo",
                onClick = onClick
            )
            .drawBehind {
                // Thin floodlit edge on the leading side of each card.
                drawRect(
                    color = accent.copy(alpha = if (match.isIndia) 0.85f else 0.42f),
                    topLeft = Offset(0f, 14.dp.toPx()),
                    size = Size(3.dp.toPx(), size.height - 28.dp.toPx())
                )
            }
    ) {
        // Bundled real photo of a floodlit cricket match under the stadium lights.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(94.dp)
                .background(Brush.verticalGradient(listOf(topTint, baseBg)))
        ) {
            Image(
                painter = painterResource(R.drawable.arena_cricket_banner),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        // Darkens the stands behind the chip and fades into the card.
                        drawRect(
                            Brush.horizontalGradient(
                                colorStops = arrayOf(
                                    0f to baseBg.copy(alpha = 0.80f),
                                    0.34f to baseBg.copy(alpha = 0.30f),
                                    0.68f to Color.Transparent
                                ),
                                startX = 0f,
                                endX = size.width
                            )
                        )
                        drawRect(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0f to Color(0x4D05070A),
                                    0.36f to Color(0x1205070A),
                                    0.60f to Color.Transparent,
                                    1f to baseBg
                                ),
                                startY = 0f,
                                endY = size.height
                            )
                        )
                    }
            )
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .padding(start = 13.dp, end = 11.dp, top = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xCC0A0D12))
                        .border(1.dp, accent.copy(alpha = 0.55f), CircleShape)
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(5.dp).clip(CircleShape).background(accent))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (match.isIndia) "INDIA · PINNED" else "LIVE SCORE",
                        fontSize = 8.sp,
                        letterSpacing = 1.3.sp,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        maxLines = 1
                    )
                }
                Spacer(Modifier.weight(1f))
                if (match.link.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(Color(0xB30A0D12))
                            .border(1.dp, Color(0x24FFFFFF), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = ArenaPalette.Body
                        )
                    }
                }
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 15.dp, end = 13.dp, top = 1.dp, bottom = 12.dp)
        ) {
            if (match.sideA != null) {
                CricketSideRow(side = match.sideA, accent = accent)
                if (match.sideB != null) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 7.dp)
                            .height(1.dp)
                            .background(Color(0x14FFFFFF))
                    )
                    CricketSideRow(side = match.sideB, accent = accent)
                }
            } else {
                Text(
                    text = match.rawTitle,
                    modifier = Modifier.padding(top = 4.dp),
                    fontSize = 14.sp,
                    lineHeight = 19.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ArenaPalette.Text,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (match.isIndia) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Tap for ball-by-ball and the full scorecard on ESPNcricinfo",
                    fontSize = 9.sp,
                    lineHeight = 12.5.sp,
                    color = ArenaPalette.Muted
                )
            }
        }
    }
}

@Composable
private fun CricketSideRow(
    side: CricketSide,
    accent: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = side.name,
                fontSize = 14.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = ArenaPalette.Text,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (side.batting) {
                Text(
                    text = "BATTING NOW",
                    modifier = Modifier.padding(top = 2.dp),
                    fontSize = 7.5.sp,
                    letterSpacing = 1.1.sp,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        if (side.score != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (side.batting) {
                    Text(
                        text = "*",
                        modifier = Modifier.padding(end = 2.dp, bottom = 5.dp),
                        fontFamily = ForgeDisplay,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = accent
                    )
                }
                Text(
                    text = side.score,
                    fontFamily = ForgeDisplay,
                    fontWeight = FontWeight.Bold,
                    fontSize = 23.sp,
                    lineHeight = 24.sp,
                    color = if (side.batting) accent else ArenaPalette.Text,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                    maxLines = 1
                )
            }
        } else {
            Text(
                text = "Yet to bat",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = ArenaPalette.Muted,
                maxLines = 1
            )
        }
    }
}

/* ---------------------------------------------------------------- formula 1 */

@Composable
private fun F1Tab(
    state: ArenaUiState,
    onOpenLink: (String) -> Unit,
    onRefresh: () -> Unit,
    soundEnabled: Boolean = true,
    onToggleSound: () -> Unit = {}
) {
    val f1 = state.f1
    val hasContent = f1 != null && !f1.isEmpty
    val error = state.f1Error
    val offline = isOfflineMessage(error)
    // Topics are resolved once per feed snapshot (keyword topic or stable id hash),
    // with adjacent fallback cards stepped apart so neighbors never share art.
    val newsArts = remember(f1?.news) { f1NewsArtList(f1?.news.orEmpty()) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 15.dp, end = 15.dp, top = 10.dp, bottom = 30.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        item(key = "f1-engine-sound") {
            F1EngineSoundPill(enabled = soundEnabled, onToggle = onToggleSound)
        }
        if (!hasContent && (state.refreshing || !state.loaded)) {
            item(key = "f1-loading") {
                ArenaLoadingState(
                    tab = ArenaTab.F1,
                    overline = "CONNECTING · FORMULA 1",
                    message = "Fetching the F1 briefing…"
                )
            }
        } else if (!hasContent) {
            item(key = "f1-state") {
                when {
                    error != null && offline -> ArenaStateCard(
                        icon = Icons.Default.CloudOff,
                        artRes = R.drawable.arena_f1_state,
                        accent = ArenaTab.F1.accent,
                        overline = "OFFLINE · NO SAVED COPY",
                        title = "Paddock is quiet",
                        message = "There's no saved F1 briefing on this phone yet. Reconnect to load the next grand prix, last podium, standings and paddock headlines — then they stay here offline.",
                        primaryLabel = "Reconnect & refresh",
                        onPrimary = onRefresh,
                        footnote = "F1 feeds · Jolpica & Formula1.com"
                    )
                    error != null -> ArenaStateCard(
                        icon = Icons.Default.SportsMotorsports,
                        artRes = R.drawable.arena_f1_state,
                        accent = ArenaTab.F1.accent,
                        overline = "FEED ISSUE · NO SAVED COPY",
                        title = "Race control unreachable",
                        message = "The Formula 1 feed didn't respond in a readable way. Give it a moment and try again.",
                        primaryLabel = "Try again",
                        onPrimary = onRefresh,
                        footnote = "F1 feeds · Jolpica & Formula1.com"
                    )
                    else -> ArenaStateCard(
                        icon = Icons.Default.SportsMotorsports,
                        artRes = R.drawable.arena_f1_state,
                        accent = ArenaTab.F1.accent,
                        overline = "STANDBY · FEED READY",
                        title = "No F1 updates yet",
                        message = "The next grand prix, last podium, standings and paddock headlines appear here once season data is available.",
                        primaryLabel = "Refresh F1",
                        onPrimary = onRefresh,
                        footnote = "F1 feeds · Jolpica & Formula1.com"
                    )
                }
            }
        } else {
            if (error != null && !state.f1FromCache) {
                item(key = "f1-inline-note") {
                    ArenaInlineNotice(text = error, accent = ArenaTab.F1.accent)
                }
            }
            item(key = "f1-next") { F1NextRaceCard(snapshot = f1!!) }
            f1?.lastRace?.let { last ->
                if (last.podium.isNotEmpty()) {
                    item(key = "f1-last") { F1PodiumCard(last) }
                }
            }
            if (f1 != null && (f1.drivers.isNotEmpty() || f1.constructors.isNotEmpty())) {
                item(key = "f1-standings") { F1StandingsCard(snapshot = f1) }
            }
            if (f1 != null && f1.news.isNotEmpty()) {
                item(key = "f1-news-header") {
                    ArenaSectionHeader(
                        title = "Paddock wire",
                        meta = "Formula1.com",
                        artRes = R.drawable.arena_f1_crest
                    )
                }
                itemsIndexed(
                    items = f1.news,
                    key = { _, article -> "f1-news-${article.id}" }
                ) { index, article ->
                    val art = newsArts.getOrNull(index) ?: f1NewsArt(article)
                    val newsArtRes = f1NewsArtRes(art)
                    F1NewsCard(
                        article = article,
                        artRes = newsArtRes,
                        onClick = { onOpenLink(article.link) }
                    )
                }
            }
        }
        item(key = "f1-source") {
            ArenaSourceNote(
                "Jolpica F1 API & Formula1.com · fetched only when you open Arena or pull down"
            )
        }
        item(key = "f1-credits") {
            ArenaPhotoCredits(
                accent = ArenaTab.F1.accent,
                entries = F1_PHOTO_CREDITS
            )
        }
    }
}

/** Photo attribution shown in the expandable Formula 1 credits footer. */
private val F1_PHOTO_CREDITS = listOf(
    "Real photographs from Wikimedia Commons, cropped, resized and colour-graded for the dark Arena (arena_f1_banner, arena_f1_state, arena_f1_finale, arena_f1_podium, arena_f1_standings, arena_f1_crest, arena_room_f1)",
    "Banner: 2024 British GP, Verstappen — Jen Ross, CC BY 2.0 · Pit lane 2014 Singapore GP — Morio, CC BY-SA 4.0 · Firework Abu Dhabi GP 2015 — Willo2173, CC BY 2.0 · 2019 Hungarian GP podium — Michał Obrochta, CC BY-SA 4.0 · 2010 Malaysian GP opening lap — Morio, CC BY-SA 3.0 · Red Bull RB16B at F1 Exhibition — Hullian111, CC BY-SA 4.0 · The Race begins 26th Sept 2008 — William Cho, CC BY-SA 2.0",
    "Paddock wire thumbnails a–f, matched to each story's topic: 2010 Canadian GP race start — Mark McArdle, CC BY-SA 2.0 · Max Verstappen 2024 Dutch GP — Steffen Prößdorf, CC BY-SA 4.0 · Super Aguri pit stop Sepang 2008 — Mohd Nor Azmil Abdul Rahman, CC BY 2.0 · 2012 Singapore GP, Maldonado — Dhonsky357, CC BY 2.0 · Singapore F1 night race 2012 skyline — chensiyuan, CC BY-SA 4.0 · 2013 Constructors' Championship Trophy — Ank Kumar, CC BY-SA 4.0",
    "Animated race backdrop — real Formula 1 street-circuit footage from a user-supplied clip, bundled as a silent looping video (arena_bg_f1.mp4) with a still poster and a Compose-drawn fallback",
    "F1 engine sound — Williams-Renault FW18 (1996) leaving Goodwood, recorded by Edvvc, CC BY-SA 3.0, via Wikimedia Commons; cut and cross-faded into a short loop (arena_f1_engine.m4a) with a mute toggle in the Formula 1 tab",
    "Real drivers, teams, liveries, sponsor marks and trophies appear in these photos; no endorsement is implied — full sources and licences in ARENA_PHOTO_CREDITS.md"
)

@Composable
private fun F1EngineSoundPill(enabled: Boolean, onToggle: () -> Unit) {
    val accent = ArenaTab.F1.accent
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color(0xB30E1218))
            .border(1.dp, ArenaPalette.Line, shape)
            .clickable(role = Role.Switch, onClick = onToggle)
            .semantics {
                contentDescription = if (enabled) "Mute F1 engine sound" else "Play F1 engine sound"
            }
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = if (enabled) 0.16f else 0.07f))
                .border(1.dp, accent.copy(alpha = if (enabled) 0.38f else 0.18f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (enabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                contentDescription = null,
                tint = if (enabled) accent else ArenaPalette.Muted,
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(Modifier.width(9.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = "F1 ENGINE SOUND",
                fontSize = 8.5.sp,
                letterSpacing = 1.3.sp,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 1
            )
            Text(
                text = if (enabled) "Real V10 pass-by on loop · tap to mute" else "Muted · tap to play engine sound",
                fontSize = 10.5.sp,
                color = if (enabled) ArenaPalette.Body else ArenaPalette.Muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .width(34.dp)
                .height(20.dp)
                .clip(CircleShape)
                .background(if (enabled) accent.copy(alpha = 0.30f) else Color(0x1FFFFFFF))
                .border(1.dp, if (enabled) accent.copy(alpha = 0.62f) else ArenaPalette.Line, CircleShape)
                .padding(2.dp),
            contentAlignment = if (enabled) Alignment.CenterEnd else Alignment.CenterStart
        ) {
            Box(
                Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(if (enabled) accent else ArenaPalette.Muted)
            )
        }
    }
}

@Composable
private fun F1NextRaceCard(snapshot: F1Snapshot) {
    val next = snapshot.nextRace
    val last = snapshot.lastRace
    val shape = RoundedCornerShape(18.dp)
    val baseBg = Color(0xFF0D1015)
    val topTint = if (next != null) Color(0xFF2B1D12) else Color(0xFF241813)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(baseBg)
            .border(1.dp, Color(0x4DFFD27A), shape)
    ) {
        // Bundled real F1 photos: a race car for the next grand prix, fireworks for the finale.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(134.dp)
                .background(Brush.verticalGradient(listOf(topTint, baseBg)))
        ) {
            Image(
                painter = painterResource(
                    if (next != null) R.drawable.arena_f1_banner else R.drawable.arena_f1_finale
                ),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        drawRect(
                            Brush.horizontalGradient(
                                colorStops = arrayOf(
                                    0f to baseBg.copy(alpha = 0.74f),
                                    0.28f to baseBg.copy(alpha = 0.22f),
                                    0.58f to Color.Transparent
                                ),
                                startX = 0f,
                                endX = size.width
                            )
                        )
                        drawRect(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0f to Color(0x70000000),
                                    0.32f to Color(0x14000000),
                                    0.55f to Color.Transparent,
                                    1f to baseBg
                                ),
                                startY = 0f,
                                endY = size.height
                            )
                        )
                    }
            )
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .padding(start = 13.dp, end = 12.dp, top = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xCC0A0D12))
                        .border(1.dp, ArenaPalette.Flood.copy(alpha = 0.5f), CircleShape)
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(5.dp).clip(CircleShape).background(ArenaPalette.F1))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (next != null) {
                            "NEXT GRAND PRIX · ROUND ${next.round}"
                        } else {
                            "FORMULA 1 · SEASON STATUS"
                        },
                        fontSize = 8.sp,
                        letterSpacing = 1.3.sp,
                        fontWeight = FontWeight.Bold,
                        color = ArenaPalette.Flood,
                        maxLines = 1
                    )
                }
                val season = next?.season?.takeIf { it.isNotBlank() }
                    ?: snapshot.season?.takeIf { it.isNotBlank() }
                if (season != null) {
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = "$season SEASON",
                        modifier = Modifier
                            .padding(start = 6.dp)
                            .clip(CircleShape)
                            .background(Color(0xB30A0D12))
                            .border(1.dp, Color(0x24FFFFFF), CircleShape)
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                        fontSize = 7.8.sp,
                        letterSpacing = 1.1.sp,
                        fontWeight = FontWeight.Bold,
                        color = ArenaPalette.Body,
                        maxLines = 1
                    )
                }
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 16.dp)
        ) {
            if (next != null) {
                Text(
                    text = next.raceName.uppercase(),
                    fontFamily = ForgeDisplay,
                    fontWeight = FontWeight.Bold,
                    fontSize = 30.sp,
                    lineHeight = 31.sp,
                    letterSpacing = 0.4.sp,
                    color = ArenaPalette.Text,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = listOf(next.circuitName, next.place)
                        .filter { it.isNotBlank() }
                        .joinToString(" · "),
                    modifier = Modifier.padding(top = 5.dp),
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    color = ArenaPalette.Body,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = formatRaceDate(next),
                    modifier = Modifier.padding(top = 3.dp),
                    fontSize = 10.sp,
                    color = ArenaPalette.Muted,
                    maxLines = 1
                )
                val startsAt = next.startsAtOrNull
                if (startsAt != null && next.hasTime) {
                    Spacer(Modifier.height(12.dp))
                    RaceCountdown(startsAt)
                    Text(
                        text = "Lights out shown in your local time zone.",
                        modifier = Modifier.padding(top = 8.dp),
                        fontSize = 9.sp,
                        color = ArenaPalette.Dim
                    )
                } else {
                    // Date-only race (time still TBA): show the calendar date, a small
                    // "Time TBC" line and a neutral note — never a fake local time or countdown.
                    Text(
                        text = "Time TBC",
                        modifier = Modifier.padding(top = 3.dp),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                        color = ArenaPalette.Flood,
                        maxLines = 1
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0x14FFD27A))
                            .border(1.dp, Color(0x40FFD27A), CircleShape)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(ArenaPalette.Flood)
                        )
                        Spacer(Modifier.width(7.dp))
                        Text(
                            text = "Start time not announced yet · no countdown",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ArenaPalette.Body,
                            maxLines = 2
                        )
                    }
                    Text(
                        text = "The countdown starts once the F1 feed confirms a start time.",
                        modifier = Modifier.padding(top = 8.dp),
                        fontSize = 9.sp,
                        lineHeight = 12.sp,
                        color = ArenaPalette.Dim
                    )
                }
            } else {
                Text(
                    text = "SEASON COMPLETE",
                    fontFamily = ForgeDisplay,
                    fontWeight = FontWeight.Bold,
                    fontSize = 29.sp,
                    lineHeight = 31.sp,
                    letterSpacing = 0.4.sp,
                    color = ArenaPalette.Text,
                    maxLines = 1
                )
                Text(
                    text = if (last != null) {
                        val season = last.season ?: snapshot.season.orEmpty()
                        val roundText = last.round?.let { "Round $it at " }.orEmpty()
                        "${roundText}${last.raceName} closed the ${season.ifBlank { "current" }} season. The next race appears here once the calendar is published."
                    } else {
                        "The next race appears here once the calendar is published."
                    },
                    modifier = Modifier.padding(top = 5.dp),
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    color = ArenaPalette.Body
                )
                if (last != null) {
                    Spacer(Modifier.height(10.dp))
                    val chipShape = CircleShape
                    Row(
                        modifier = Modifier
                            .clip(chipShape)
                            .background(Color(0x1AFFFFFF))
                            .border(1.dp, ArenaPalette.Line, chipShape)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = null,
                            modifier = Modifier.size(13.dp),
                            tint = ArenaPalette.Gold
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${last.season ?: "Season"} finale · ${last.raceName}",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ArenaPalette.Body,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RaceCountdown(target: Instant) {
    val remainingMillis by produceState(
        initialValue = target.toEpochMilli() - System.currentTimeMillis(),
        key1 = target
    ) {
        while (true) {
            val left = target.toEpochMilli() - System.currentTimeMillis()
            value = left
            if (left <= 0L) break
            delay(1000L)
        }
    }
    if (remainingMillis <= 0L) {
        val pill = CircleShape
        Row(
            modifier = Modifier
                .clip(pill)
                .background(ArenaPalette.F1.copy(alpha = 0.16f))
                .border(1.dp, ArenaPalette.F1.copy(alpha = 0.55f), pill)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(ArenaPalette.F1)
            )
            Spacer(Modifier.width(7.dp))
            Text(
                text = "Lights out · race under way",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = ArenaPalette.F1Soft
            )
        }
        return
    }
    val totalSeconds = remainingMillis / 1000L
    val days = totalSeconds / 86400L
    val hours = (totalSeconds % 86400L) / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        CountdownCell(days, "DAYS", Modifier.weight(1f))
        CountdownCell(hours, "HRS", Modifier.weight(1f))
        CountdownCell(minutes, "MIN", Modifier.weight(1f))
        CountdownCell(seconds, "SEC", Modifier.weight(1f))
    }
}

@Composable
private fun CountdownCell(
    value: Long,
    label: String,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(11.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(Color(0xCC0B0E13))
            .border(1.dp, Color(0x2EFFD27A), shape)
            .padding(vertical = 8.dp, horizontal = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value.toString().padStart(2, '0'),
            fontFamily = ForgeDisplay,
            fontWeight = FontWeight.Bold,
            fontSize = 23.sp,
            lineHeight = 24.sp,
            color = ArenaPalette.Text,
            style = TextStyle(fontFeatureSettings = "tnum"),
            maxLines = 1
        )
        Text(
            text = label,
            modifier = Modifier.padding(top = 2.dp),
            fontSize = 7.5.sp,
            letterSpacing = 1.1.sp,
            fontWeight = FontWeight.Bold,
            color = ArenaPalette.Muted,
            maxLines = 1
        )
    }
}

@Composable
private fun F1PodiumCard(last: F1LastRace) {
    val shape = RoundedCornerShape(16.dp)
    val baseBg = ArenaPalette.Panel
    val topTint = Color(0xFF221813)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(baseBg)
            .border(1.dp, ArenaPalette.Line, shape)
    ) {
        // Bundled real podium photo, muted into the dark Arena palette.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp)
                .background(Brush.verticalGradient(listOf(topTint, baseBg)))
        ) {
            Image(
                painter = painterResource(R.drawable.arena_f1_podium),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        drawRect(Color(0x5C0A0D12))
                        drawRect(
                            Brush.horizontalGradient(
                                colorStops = arrayOf(
                                    0f to baseBg.copy(alpha = 0.76f),
                                    0.27f to baseBg.copy(alpha = 0.20f),
                                    0.56f to Color.Transparent
                                ),
                                startX = 0f,
                                endX = size.width
                            )
                        )
                        drawRect(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0f to Color(0x73000000),
                                    0.34f to Color(0x1A000000),
                                    0.58f to Color.Transparent,
                                    1f to baseBg
                                ),
                                startY = 0f,
                                endY = size.height
                            )
                        )
                    }
            )
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 13.dp, top = 10.dp)
                    .clip(CircleShape)
                    .background(Color(0xCC0A0D12))
                    .border(1.dp, ArenaPalette.F1.copy(alpha = 0.5f), CircleShape)
                    .padding(horizontal = 9.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(5.dp).clip(CircleShape).background(ArenaPalette.F1))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "LAST RACE · PODIUM",
                    fontSize = 8.sp,
                    letterSpacing = 1.3.sp,
                    fontWeight = FontWeight.Bold,
                    color = ArenaPalette.F1Soft,
                    maxLines = 1
                )
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 14.dp, top = 0.dp, bottom = 12.dp)
        ) {
            Text(
                text = last.raceName,
                fontFamily = ForgeDisplay,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                lineHeight = 22.sp,
                letterSpacing = 0.3.sp,
                color = ArenaPalette.Text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = listOf(
                    last.circuitName,
                    last.place,
                    formatShortDate(last.date)
                ).filter { it.isNotBlank() }.joinToString(" · "),
                modifier = Modifier.padding(top = 2.dp),
                fontSize = 9.5.sp,
                lineHeight = 13.sp,
                color = ArenaPalette.Muted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(5.dp))
            last.podium.forEachIndexed { index, entry ->
                if (index > 0) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Color(0x12FFFFFF))
                    )
                }
                PodiumRow(entry)
            }
        }
    }
}

@Composable
private fun PodiumRow(entry: F1PodiumEntry) {
    val medal = when (entry.position) {
        1 -> ArenaPalette.Gold
        2 -> ArenaPalette.Silver
        else -> ArenaPalette.Bronze
    }
    val badgeShape = RoundedCornerShape(9.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(badgeShape)
                .background(medal.copy(alpha = 0.15f))
                .border(1.dp, medal.copy(alpha = 0.55f), badgeShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "P${entry.position}",
                fontFamily = ForgeDisplay,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = medal,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = entry.driverName,
                fontSize = 13.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = ArenaPalette.Text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = listOf(entry.constructorName, entry.code)
                    .filter { it.isNotBlank() }
                    .joinToString(" · "),
                modifier = Modifier.padding(top = 1.dp),
                fontSize = 9.5.sp,
                color = ArenaPalette.Muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "${entry.points} PTS",
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = ArenaPalette.Text,
                style = TextStyle(fontFeatureSettings = "tnum"),
                maxLines = 1
            )
            if (entry.timeOrStatus.isNotBlank()) {
                Text(
                    text = entry.timeOrStatus,
                    modifier = Modifier
                        .padding(top = 1.dp)
                        .widthIn(max = 108.dp),
                    fontSize = 8.5.sp,
                    color = ArenaPalette.Muted,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun F1StandingsCard(snapshot: F1Snapshot) {
    var showConstructors by rememberSaveable { mutableStateOf(false) }
    var showAllDrivers by rememberSaveable { mutableStateOf(false) }
    var showAllConstructors by rememberSaveable { mutableStateOf(false) }
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(ArenaPalette.Panel)
            .border(1.dp, ArenaPalette.Line, shape)
    ) {
        // Bundled real race-pack photo under floodlights and grandstand light.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .background(Brush.verticalGradient(listOf(Color(0xFF1A1520), ArenaPalette.Panel)))
        ) {
            Image(
                painter = painterResource(R.drawable.arena_f1_standings),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        drawRect(Color(0x2606080C))
                        drawRect(
                            Brush.horizontalGradient(
                                colorStops = arrayOf(
                                    0f to ArenaPalette.Panel.copy(alpha = 0.78f),
                                    0.28f to ArenaPalette.Panel.copy(alpha = 0.22f),
                                    0.56f to Color.Transparent
                                ),
                                startX = 0f,
                                endX = size.width
                            )
                        )
                        drawRect(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0f to Color(0x70000000),
                                    0.32f to Color(0x14000000),
                                    0.56f to Color.Transparent,
                                    1f to ArenaPalette.Panel
                                ),
                                startY = 0f,
                                endY = size.height
                            )
                        )
                    }
            )
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .padding(start = 13.dp, end = 12.dp, top = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xCC0A0D12))
                        .border(1.dp, ArenaPalette.F1.copy(alpha = 0.5f), CircleShape)
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(5.dp).clip(CircleShape).background(ArenaPalette.F1))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "STANDINGS",
                        fontSize = 8.sp,
                        letterSpacing = 1.3.sp,
                        fontWeight = FontWeight.Bold,
                        color = ArenaPalette.F1Soft,
                        maxLines = 1
                    )
                }
                Spacer(Modifier.weight(1f))
                Text(
                    text = "TOP 10",
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xB30A0D12))
                        .border(1.dp, Color(0x24FFFFFF), CircleShape)
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    fontSize = 7.8.sp,
                    letterSpacing = 1.1.sp,
                    fontWeight = FontWeight.Bold,
                    color = ArenaPalette.Body,
                    maxLines = 1
                )
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 14.dp, top = 5.dp, bottom = 14.dp)
        ) {
            Text(
                text = snapshot.season?.takeIf { it.isNotBlank() }
                    ?.let { "$it season" }
                    ?: "Current season",
                fontFamily = ForgeDisplay,
                fontWeight = FontWeight.Bold,
                fontSize = 21.sp,
                lineHeight = 22.sp,
                letterSpacing = 0.3.sp,
                color = ArenaPalette.Text,
                maxLines = 1
            )
            Spacer(Modifier.height(7.dp))
            Row(
                modifier = Modifier.fillMaxWidth().selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StandingsPill(
                    text = "Drivers",
                    selected = !showConstructors,
                    onClick = { showConstructors = false },
                    modifier = Modifier.weight(1f)
                )
                StandingsPill(
                    text = "Constructors",
                    selected = showConstructors,
                    onClick = { showConstructors = true },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(7.dp))
            if (!showConstructors) {
            if (snapshot.drivers.isEmpty()) {
                Text(
                    text = "Driver standings will appear here after the first round.",
                    modifier = Modifier.padding(vertical = 10.dp),
                    fontSize = 10.5.sp,
                    lineHeight = 15.sp,
                    color = ArenaPalette.Muted
                )
            } else {
                val shown = if (showAllDrivers) snapshot.drivers else snapshot.drivers.take(10)
                shown.forEachIndexed { index, row ->
                    if (index > 0) StandingsDivider()
                    DriverStandingRow(row)
                }
                if (snapshot.drivers.size > 10) {
                    ArenaTextLink(
                        text = if (showAllDrivers) {
                            "Show top 10"
                        } else {
                            "Show all ${snapshot.drivers.size} drivers"
                        },
                        onClick = { showAllDrivers = !showAllDrivers }
                    )
                }
            }
        } else {
            if (snapshot.constructors.isEmpty()) {
                Text(
                    text = "Constructor standings will appear here after the first round.",
                    modifier = Modifier.padding(vertical = 10.dp),
                    fontSize = 10.5.sp,
                    lineHeight = 15.sp,
                    color = ArenaPalette.Muted
                )
            } else {
                val shown = if (showAllConstructors) {
                    snapshot.constructors
                } else {
                    snapshot.constructors.take(10)
                }
                shown.forEachIndexed { index, row ->
                    if (index > 0) StandingsDivider()
                    ConstructorStandingRow(row)
                }
                if (snapshot.constructors.size > 10) {
                    ArenaTextLink(
                        text = if (showAllConstructors) {
                            "Show top 10"
                        } else {
                            "Show all ${snapshot.constructors.size} teams"
                        },
                        onClick = { showAllConstructors = !showAllConstructors }
                    )
                }
            }
        }
        }
    }
}

@Composable
private fun StandingsDivider() {
    Box(
        Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Color(0x10FFFFFF))
    )
}

@Composable
private fun StandingsPill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = modifier
            .heightIn(min = 36.dp)
            .clip(shape)
            .background(
                if (selected) ArenaPalette.F1.copy(alpha = 0.16f) else Color(0x0AFFFFFF)
            )
            .border(
                1.dp,
                if (selected) ArenaPalette.F1.copy(alpha = 0.6f) else ArenaPalette.Line,
                shape
            )
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) ArenaPalette.F1Soft else ArenaPalette.Muted,
            maxLines = 1
        )
    }
}

@Composable
private fun DriverStandingRow(row: F1DriverStanding) {
    StandingsRowLayout(
        position = row.position,
        title = row.driverName,
        badge = row.code,
        subtitle = listOf(
            row.constructorName,
            "${row.wins} ${if (row.wins == 1) "win" else "wins"}"
        ).filter { it.isNotBlank() }.joinToString(" · "),
        points = row.points
    )
}

@Composable
private fun ConstructorStandingRow(row: F1ConstructorStanding) {
    StandingsRowLayout(
        position = row.position,
        title = row.name,
        badge = null,
        subtitle = listOf(
            row.nationality,
            "${row.wins} ${if (row.wins == 1) "win" else "wins"}"
        ).filter { it.isNotBlank() }.joinToString(" · "),
        points = row.points
    )
}

@Composable
private fun StandingsRowLayout(
    position: Int,
    title: String,
    badge: String?,
    subtitle: String,
    points: String
) {
    val leader = position == 1
    val badgeShape = RoundedCornerShape(8.dp)
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(27.dp)
                .clip(badgeShape)
                .background(
                    if (leader) ArenaPalette.Flood.copy(alpha = 0.16f) else Color(0x0AFFFFFF)
                )
                .border(
                    1.dp,
                    if (leader) ArenaPalette.Flood.copy(alpha = 0.55f) else ArenaPalette.Line,
                    badgeShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = position.toString(),
                fontFamily = ForgeDisplay,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = if (leader) ArenaPalette.Gold else ArenaPalette.Body,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
        }
        Spacer(Modifier.width(9.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    fontSize = 12.sp,
                    lineHeight = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ArenaPalette.Text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (!badge.isNullOrBlank()) {
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = badge,
                        fontSize = 8.sp,
                        letterSpacing = 0.9.sp,
                        fontWeight = FontWeight.Bold,
                        color = ArenaPalette.Dim,
                        maxLines = 1
                    )
                }
            }
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    modifier = Modifier.padding(top = 1.dp),
                    fontSize = 9.sp,
                    lineHeight = 12.sp,
                    color = ArenaPalette.Muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = points,
                fontFamily = ForgeDisplay,
                fontWeight = FontWeight.Bold,
                fontSize = 19.sp,
                lineHeight = 20.sp,
                color = ArenaPalette.Text,
                style = TextStyle(fontFeatureSettings = "tnum"),
                maxLines = 1
            )
            Text(
                text = "PTS",
                fontSize = 7.5.sp,
                letterSpacing = 1.1.sp,
                fontWeight = FontWeight.Bold,
                color = ArenaPalette.Dim,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun F1NewsCard(
    article: F1NewsItem,
    artRes: Int,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    val thumbShape = RoundedCornerShape(10.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(ArenaPalette.Panel)
            .border(1.dp, ArenaPalette.Line, shape)
            .clickable(
                role = Role.Button,
                onClickLabel = "Open ${article.title} on Formula1.com",
                onClick = onClick
            )
            .padding(10.dp)
    ) {
        // Bundled real F1 photograph thumbnail for each paddock story.
        Box(
            modifier = Modifier
                .size(90.dp)
                .clip(thumbShape)
                .background(Color(0xFF0A0D12))
        ) {
            Image(
                painter = painterResource(artRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        drawRect(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0f to Color(0x26000000),
                                    0.48f to Color(0x14000000),
                                    1f to Color(0xC2080A0D)
                                ),
                                startY = 0f,
                                endY = size.height
                            )
                        )
                    }
            )
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 7.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(4.dp).clip(CircleShape).background(ArenaPalette.F1))
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "F1",
                    fontSize = 7.5.sp,
                    letterSpacing = 1.1.sp,
                    fontWeight = FontWeight.Bold,
                    color = ArenaPalette.F1Soft,
                    maxLines = 1
                )
            }
            Box(
                Modifier
                    .fillMaxSize()
                    .border(1.dp, ArenaPalette.F1.copy(alpha = 0.34f), thumbShape)
            )
        }
        Spacer(Modifier.width(11.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 90.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        text = article.title,
                        modifier = Modifier.weight(1f),
                        fontSize = 12.5.sp,
                        lineHeight = 16.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ArenaPalette.Text,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Default.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.padding(top = 1.dp).size(14.dp),
                        tint = ArenaPalette.Muted
                    )
                }
                val summary = article.summary.trim()
                if (summary.isNotEmpty() && !summary.equals(article.title.trim(), ignoreCase = true)) {
                    Text(
                        text = summary,
                        modifier = Modifier.padding(top = 4.dp),
                        fontSize = 10.sp,
                        lineHeight = 14.sp,
                        color = ArenaPalette.Body,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Row(
                modifier = Modifier.padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "FORMULA1.COM",
                    fontSize = 7.8.sp,
                    letterSpacing = 1.2.sp,
                    fontWeight = FontWeight.Bold,
                    color = ArenaPalette.F1Soft,
                    maxLines = 1
                )
                if (article.publishedAtMillis > 0L) {
                    Text(
                        text = " · ${formatNewsDate(article.publishedAtMillis)}",
                        fontSize = 8.3.sp,
                        color = ArenaPalette.Muted,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/* -------------------------------------------------------------- shared bits */

@Composable
private fun ArenaPhotoTile(
    artRes: Int,
    accent: Color,
    size: Dp,
    corner: Dp,
    dim: Float = 1f,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(corner)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(Color(0xFF0B0E13))
            .alpha(dim)
    ) {
        Image(
            painter = painterResource(artRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0x0D000000), Color(0x59000000))
                    )
                )
        )
        Box(
            Modifier
                .fillMaxSize()
                .border(1.dp, accent.copy(alpha = 0.55f), shape)
        )
    }
}

@Composable
private fun ArenaSectionHeader(
    title: String,
    meta: String,
    artRes: Int? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (artRes != null) {
            ArenaPhotoTile(
                artRes = artRes,
                accent = ArenaPalette.Flood,
                size = 26.dp,
                corner = 8.dp
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = title.uppercase(),
            fontFamily = ForgeDisplay,
            fontWeight = FontWeight.Bold,
            fontSize = 19.sp,
            lineHeight = 21.sp,
            letterSpacing = 1.sp,
            color = ArenaPalette.Text,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = meta.uppercase(),
            fontSize = 8.5.sp,
            letterSpacing = 1.sp,
            fontWeight = FontWeight.Bold,
            color = ArenaPalette.Muted,
            maxLines = 1
        )
    }
}

/**
 * Subtle inline notice inside a populated tab (e.g. some Formula 1 sub-feeds
 * failed while fresh data from the others is on screen). Never a saved-copy banner.
 */
@Composable
private fun ArenaInlineNotice(
    text: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color(0x12FFFFFF))
            .border(1.dp, accent.copy(alpha = 0.30f), shape)
            .padding(horizontal = 11.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(5.dp)
                .clip(CircleShape)
                .background(accent)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = text,
            fontSize = 10.sp,
            lineHeight = 14.sp,
            fontWeight = FontWeight.Medium,
            color = ArenaPalette.Body,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun isOfflineMessage(message: String?): Boolean =
    message != null && (
        message.contains("offline", ignoreCase = true) ||
            message.contains("connection", ignoreCase = true)
    )

/**
 * Cached-content notice: a floodlit glass strip that keeps the last saved
 * scores or F1 briefing on screen while making the offline state obvious.
 */
@Composable
private fun ArenaSavedCopyBanner(
    accent: Color,
    offline: Boolean,
    title: String,
    savedAt: Long?,
    onRetry: () -> Unit,
    artRes: Int,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .drawBehind {
                drawRect(
                    Brush.linearGradient(
                        colors = listOf(
                            accent.copy(alpha = 0.24f),
                            Color(0xFF10141B),
                            Color(0xFF090C11)
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(size.width, size.height)
                    )
                )
                drawRect(
                    Brush.radialGradient(
                        colors = listOf(accent.copy(alpha = 0.20f), Color.Transparent),
                        center = Offset(0f, 0f),
                        radius = size.width * 0.8f
                    )
                )
                // Faint floodlight shafts across the panel.
                val step = 20.dp.toPx()
                var x = -size.height * 0.5f
                while (x < size.width) {
                    drawLine(
                        color = Color(0x08FFFFFF),
                        start = Offset(x, size.height),
                        end = Offset(x + size.height * 0.5f, 0f),
                        strokeWidth = 1.dp.toPx()
                    )
                    x += step
                }
            }
            .border(1.dp, accent.copy(alpha = 0.42f), shape)
            .padding(start = 12.dp, end = 10.dp, top = 11.dp, bottom = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF0A0D12))
        ) {
            Image(
                painter = painterResource(artRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(accent.copy(alpha = 0.16f), Color(0xB806080B))
                        )
                    )
            )
            Icon(
                imageVector = Icons.Default.CloudOff,
                contentDescription = null,
                modifier = Modifier.align(Alignment.Center).size(18.dp),
                tint = accent
            )
            Box(
                Modifier
                    .fillMaxSize()
                    .border(1.dp, accent.copy(alpha = 0.58f), RoundedCornerShape(12.dp))
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = if (offline) {
                        "OFFLINE · SAVED ON THIS PHONE"
                    } else {
                        "FEED ISSUE · SAVED ON THIS PHONE"
                    },
                    fontSize = 7.8.sp,
                    letterSpacing = 1.1.sp,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = title,
                modifier = Modifier.padding(top = 3.dp),
                fontSize = 12.sp,
                lineHeight = 15.sp,
                fontWeight = FontWeight.Bold,
                color = ArenaPalette.Text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = savedAt?.let { "Last synced ${formatSavedAt(it)}" }
                    ?: "Saved privately on this phone",
                modifier = Modifier.padding(top = 1.dp),
                fontSize = 8.8.sp,
                color = ArenaPalette.Muted,
                style = TextStyle(fontFeatureSettings = "tnum"),
                maxLines = 1
            )
        }
        Spacer(Modifier.width(7.dp))
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.14f))
                .border(1.dp, accent.copy(alpha = 0.58f), CircleShape)
                .clickable(
                    role = Role.Button,
                    onClickLabel = "Retry loading feed",
                    onClick = onRetry
                )
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = null,
                modifier = Modifier.size(12.dp),
                tint = accent
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "Retry",
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ArenaLoadingState(
    tab: ArenaTab,
    overline: String,
    message: String
) {
    val accent = tab.accent
    val artRes = when (tab) {
        ArenaTab.CRICKET -> R.drawable.arena_cricket_state
        ArenaTab.F1 -> R.drawable.arena_f1_state
    }
    val shape = RoundedCornerShape(20.dp)
    val baseBg = Color(0xFF0B0F15)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(baseBg)
            .border(1.dp, accent.copy(alpha = 0.30f), shape)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(112.dp)
        ) {
            Image(
                painter = painterResource(artRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        drawRect(
                            Brush.horizontalGradient(
                                colorStops = arrayOf(
                                    0f to Color(0xC20A0D12),
                                    0.40f to Color(0x4D0A0D12),
                                    0.72f to Color(0x140A0D12)
                                ),
                                startX = 0f,
                                endX = size.width
                            )
                        )
                        drawRect(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0f to Color(0x40000000),
                                    0.46f to Color(0x26000000),
                                    0.80f to Color(0xE60B0F15),
                                    1f to baseBg
                                ),
                                startY = 0f,
                                endY = size.height
                            )
                        )
                    }
            )
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 14.dp, bottom = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color(0xC70A0D12))
                        .border(1.dp, accent.copy(alpha = 0.55f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(17.dp),
                        color = accent,
                        strokeWidth = 2.dp
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = overline,
                        fontSize = 8.sp,
                        letterSpacing = 1.4.sp,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        maxLines = 1
                    )
                    Text(
                        text = message,
                        modifier = Modifier.padding(top = 3.dp),
                        fontSize = 13.sp,
                        lineHeight = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ArenaPalette.Text,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 15.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LoadingSkeletonBar(fraction = 0.43f, height = 12.dp, accent = accent)
            LoadingSkeletonBar(fraction = 0.88f, height = 9.dp, accent = Color(0x14FFFFFF))
            LoadingSkeletonBar(fraction = 0.64f, height = 9.dp, accent = Color(0x12FFFFFF))
            LoadingSkeletonBar(fraction = 0.76f, height = 9.dp, accent = Color(0x10FFFFFF))
            Text(
                text = "Public feed · no account or API key · saved locally after the first load",
                modifier = Modifier.padding(top = 3.dp),
                fontSize = 8.5.sp,
                lineHeight = 12.sp,
                color = ArenaPalette.Dim
            )
        }
    }
}

@Composable
private fun LoadingSkeletonBar(
    fraction: Float,
    height: Dp,
    accent: Color
) {
    Box(
        modifier = Modifier
            .fillMaxWidth(fraction)
            .height(height)
            .clip(RoundedCornerShape(5.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        accent.copy(alpha = if (accent.alpha < 0.5f) 1f else 0.24f),
                        Color(0x10FFFFFF),
                        Color(0x08FFFFFF)
                    )
                )
            )
    )
}

/**
 * Full-card standby/offline treatment. Uses a bundled floodlit cricket or F1
 * photograph so an empty Arena still feels like part of the Arena, not a blank
 * error page.
 */
@Composable
private fun ArenaStateCard(
    icon: ImageVector,
    artRes: Int,
    accent: Color,
    overline: String,
    title: String,
    message: String,
    primaryLabel: String,
    onPrimary: () -> Unit,
    footnote: String
) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color(0xFF0E1218))
            .border(1.dp, accent.copy(alpha = 0.30f), shape)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(154.dp)
        ) {
            Image(
                painter = painterResource(artRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        drawRect(
                            Brush.radialGradient(
                                colors = listOf(accent.copy(alpha = 0.20f), Color.Transparent),
                                center = Offset(size.width * 0.5f, 0f),
                                radius = size.width * 0.72f
                            )
                        )
                        drawRect(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0x2E000000),
                                    Color(0x47000000),
                                    Color(0xFF0E1218)
                                ),
                                startY = 0f,
                                endY = size.height
                            )
                        )
                    }
            )
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .clip(CircleShape)
                    .background(Color(0xD1080A0D))
                    .border(1.dp, accent.copy(alpha = 0.55f), CircleShape)
                    .padding(horizontal = 9.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(12.dp),
                    tint = accent
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = overline,
                    fontSize = 7.2.sp,
                    letterSpacing = 1.1.sp,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                    maxLines = 1
                )
            }
        }
        Column(
            modifier = Modifier.padding(start = 18.dp, end = 18.dp, bottom = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title.uppercase(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 1.dp),
                fontFamily = ForgeDisplay,
                fontWeight = FontWeight.Bold,
                fontSize = 25.sp,
                lineHeight = 27.sp,
                letterSpacing = 0.5.sp,
                color = ArenaPalette.Text,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = message,
                modifier = Modifier.padding(top = 8.dp),
                fontSize = 11.3.sp,
                lineHeight = 16.5.sp,
                color = ArenaPalette.Body,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(15.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 46.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(
                            listOf(accent, accent.copy(alpha = 0.86f))
                        )
                    )
                    .clickable(role = Role.Button, onClick = onPrimary)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = ArenaPalette.Bg
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    text = primaryLabel,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.3.sp,
                    color = ArenaPalette.Bg,
                    maxLines = 1
                )
            }
            Text(
                text = footnote.uppercase(),
                modifier = Modifier.padding(top = 10.dp),
                fontSize = 8.sp,
                letterSpacing = 1.1.sp,
                fontWeight = FontWeight.Bold,
                color = ArenaPalette.Dim,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ArenaTextLink(
    text: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 38.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            color = ArenaPalette.Flood,
            maxLines = 1
        )
    }
}

@Composable
private fun ArenaPhotoCredits(
    accent: Color,
    entries: List<String>
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color(0x730A0D12))
            .border(1.dp, ArenaPalette.Line, shape)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 40.dp)
                .clickable(
                    role = Role.Button,
                    onClickLabel = if (expanded) "Hide photo credits" else "Show photo credits"
                ) { expanded = !expanded }
                .semantics { contentDescription = "Arena photo credits" }
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
            Spacer(Modifier.width(7.dp))
            Text(
                text = "PHOTO CREDITS · REAL PHOTOS & FOOTAGE",
                modifier = Modifier.weight(1f),
                fontSize = 8.sp,
                letterSpacing = 1.1.sp,
                fontWeight = FontWeight.Bold,
                color = ArenaPalette.Muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Icon(
                imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = accent
            )
        }
        if (expanded) {
            Column(
                modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(ArenaPalette.Line)
                )
                entries.forEach { entry ->
                    Text(
                        text = entry,
                        fontSize = 9.5.sp,
                        lineHeight = 13.5.sp,
                        color = ArenaPalette.Body
                    )
                }
                Text(
                    text = "Real photographs from Wikimedia Commons and user-supplied looping footage, cropped and colour-graded for the dark Arena. " +
                        "Full sources and licences in ARENA_PHOTO_CREDITS.md.",
                    fontSize = 8.5.sp,
                    lineHeight = 12.sp,
                    color = ArenaPalette.Dim
                )
            }
        }
    }
}

@Composable
private fun ArenaSourceNote(text: String) {
    Text(
        text = text,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
        fontSize = 9.sp,
        lineHeight = 13.sp,
        color = ArenaPalette.Dim,
        textAlign = TextAlign.Center
    )
}

/* ------------------------------------------------------------------ formats */
// Date, news and saved-time formatting helpers live in ArenaFormatting.kt.
