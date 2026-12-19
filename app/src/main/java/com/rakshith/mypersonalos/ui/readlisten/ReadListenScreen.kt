package com.rakshith.mypersonalos.ui.readlisten

import android.net.Uri
import androidx.browser.customtabs.CustomTabColorSchemeParams
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.rakshith.mypersonalos.R
import com.rakshith.mypersonalos.ui.readlisten.data.ReadingItemEntity
import com.rakshith.mypersonalos.ui.readlisten.data.ReadingRepository
import com.rakshith.mypersonalos.ui.readlisten.data.ReadingSourceEntity
import com.rakshith.mypersonalos.ui.readlisten.playback.PlaybackManager
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import com.rakshith.mypersonalos.ui.theme.OnImageMuted
import com.rakshith.mypersonalos.ui.theme.OnImageText
import com.rakshith.mypersonalos.ui.theme.Room
import com.rakshith.mypersonalos.ui.theme.RoomEmptyState
import com.rakshith.mypersonalos.ui.theme.RoomGlyphBadge
import com.rakshith.mypersonalos.ui.theme.RoomGlyphs
import com.rakshith.mypersonalos.ui.theme.RoomHero
import com.rakshith.mypersonalos.ui.theme.RoomSectionHeader
import com.rakshith.mypersonalos.ui.theme.RoomTopBarTitle
import com.rakshith.mypersonalos.ui.theme.heroBrush
import com.rakshith.mypersonalos.ui.theme.roomPalette
import com.rakshith.mypersonalos.ui.theme.roomSettle
import com.rakshith.mypersonalos.widget.ReadingWidgetProvider
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.launch

private const val STALE_AFTER_MILLIS = 30 * 60 * 1000L

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReadListenScreen(onOpenMenu: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repository = remember { ReadingRepository(context) }
    val sources by repository.observeSources().collectAsState(initial = emptyList())
    val items by repository.observeItems().collectAsState(initial = emptyList())
    var followedTopics by remember { mutableStateOf(repository.followedTopics()) }
    var filterName by rememberSaveable { mutableStateOf(ReadingFilter.FOR_YOU.name) }
    var topicFilter by rememberSaveable { mutableStateOf<String?>(null) }
    var refreshing by remember { mutableStateOf(false) }
    var refreshMessage by remember { mutableStateOf<String?>(null) }
    var showSources by remember { mutableStateOf(false) }
    var showTopics by remember { mutableStateOf(false) }
    val playback by PlaybackManager.state.collectAsState()
    val nook = roomPalette(Room.NOOK)
    val listState = rememberLazyListState()

    val filter = runCatching { ReadingFilter.valueOf(filterName) }.getOrDefault(ReadingFilter.FOR_YOU)
    val dailyBrief = remember(items, followedTopics) {
        ReadingRecommendations.dailyBrief(items, followedTopics)
    }
    val briefIds = remember(dailyBrief) {
        (dailyBrief.stories.map { it.id } + listOfNotNull(dailyBrief.podcast?.id)).toSet()
    }
    val forYou = remember(items, followedTopics) {
        ReadingRecommendations.forYou(items, followedTopics, limit = 8)
            .filterNot { it.item.id in briefIds }
            .take(5)
    }
    val latest = remember(items, topicFilter) {
        ReadingRecommendations.latest(items, limit = 120)
            .filter { topicFilter == null || topicFilter in it.topicKeys() }
            .take(60)
    }
    val podcasts = remember(items, topicFilter) {
        ReadingRecommendations.podcasts(items, limit = 120)
            .filter { topicFilter == null || topicFilter in it.topicKeys() }
            .take(60)
    }
    val saved = remember(items) {
        items.filter { it.isSaved }.sortedByDescending { it.publishedAtMillis }
    }

    fun refresh(force: Boolean = false) {
        if (refreshing) return
        scope.launch {
            refreshing = true
            refreshMessage = null
            runCatching {
                repository.ensureSeeded()
                repository.refreshAll()
            }.onSuccess { result ->
                refreshMessage = when {
                    result.attempted == 0 -> "Add a source to begin."
                    result.failed == 0 -> "Updated ${result.succeeded} ${if (result.succeeded == 1) "source" else "sources"}."
                    result.succeeded == 0 -> "Couldn't update feeds. Check your connection."
                    else -> "Updated ${result.succeeded}; ${result.failed} could not refresh."
                }
            }.onFailure { error ->
                refreshMessage = error.message ?: "Couldn't refresh feeds."
            }
            refreshing = false
            ReadingWidgetProvider.updateAll(context)
        }
    }

    LaunchedEffect(Unit) {
        repository.ensureSeeded()
        val last = repository.lastFetchedAtMillis()
        if (last == null || System.currentTimeMillis() - last > STALE_AFTER_MILLIS) {
            refresh()
        }
    }

    val toolbarColor = MaterialTheme.colorScheme.surface.toArgb()

    fun openArticle(item: ReadingItemEntity) {
        scope.launch { repository.markRead(item.id) }
        if (item.link.isBlank()) return
        runCatching {
            val intent = CustomTabsIntent.Builder()
                .setShowTitle(true)
                .setDefaultColorSchemeParams(
                    CustomTabColorSchemeParams.Builder()
                        .setToolbarColor(toolbarColor)
                        .build()
                )
                .build()
            intent.launchUrl(context, Uri.parse(item.link))
        }.onFailure {
            refreshMessage = "No browser could open this article."
        }
    }

    fun playPodcast(item: ReadingItemEntity) {
        if (playback.mediaId == item.id && playback.isPlaying) {
            PlaybackManager.pause()
        } else if (playback.mediaId == item.id) {
            PlaybackManager.togglePlayPause()
        } else {
            PlaybackManager.initialize(context)
            PlaybackManager.play(item)
            scope.launch { repository.setListenedPosition(item.id, 0L) }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    RoomTopBarTitle(
                        room = Room.NOOK,
                        title = "Read & Listen",
                        eyebrowSuffix = "fetched directly"
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onOpenMenu) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to home")
                    }
                },
                actions = {
                    IconButton(onClick = { showTopics = true }) {
                        Icon(Icons.Default.Tune, contentDescription = "Choose topics")
                    }
                    IconButton(onClick = { showSources = true }) {
                        Icon(Icons.Default.AutoStories, contentDescription = "Manage sources")
                    }
                    IconButton(onClick = { refresh() }, enabled = !refreshing) {
                        if (refreshing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(19.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Default.Refresh, contentDescription = "Refresh feeds")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item("hero") {
                RoomHero(
                    room = Room.NOOK,
                    modifier = Modifier.padding(horizontal = 16.dp),
                    settleModifier = Modifier.roomSettle(listState)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                "YOUR EDITION",
                                style = MaterialTheme.typography.labelSmall,
                                color = nook.accent,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "${items.size} stories · ${saved.size} saved",
                                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                "Fetched from your sources and ranked on this phone.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        RoomGlyphBadge(
                            glyph = RoomGlyphs.books,
                            size = 42.dp,
                            tintOverride = nook.accent
                        )
                    }
                }
            }

            if (refreshing) {
                item("refreshing") {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp)
                            .height(3.dp)
                            .clip(CircleShape),
                        color = nook.accent,
                        trackColor = nook.accent.copy(alpha = 0.12f)
                    )
                }
            }

            item("filters") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(ReadingFilter.entries.toList(), key = { it.name }) { option ->
                        FilterChip(
                            selected = filter == option,
                            onClick = { filterName = option.name },
                            label = { Text(option.label) },
                            shape = RoundedCornerShape(12.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = nook.soft,
                                selectedLabelColor = nook.accent,
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = filter == option,
                                borderColor = MaterialTheme.colorScheme.outlineVariant,
                                selectedBorderColor = Color.Transparent
                            )
                        )
                    }
                }
            }

            item("topics") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item("topic-all") {
                        TopicChip(
                            label = "All topics",
                            selected = topicFilter == null,
                            onClick = { topicFilter = null }
                        )
                    }
                    items(ReadingTopic.entries.toList(), key = { it.key }) { topic ->
                        TopicChip(
                            label = topic.label,
                            selected = topicFilter == topic.key,
                            onClick = {
                                topicFilter = if (topicFilter == topic.key) null else topic.key
                            }
                        )
                    }
                }
            }

            if (refreshMessage != null) {
                item("refresh-message") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp),
                        shape = MaterialTheme.shapes.medium,
                        color = nook.soft
                    ) {
                        Row(
                            Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                refreshMessage.orEmpty(),
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            TextButton(onClick = { refreshMessage = null }) { Text("Dismiss") }
                        }
                    }
                }
            }

            when (filter) {
                ReadingFilter.FOR_YOU -> {
                    if (dailyBrief.stories.isNotEmpty() || dailyBrief.podcast != null) {
                        item("brief-title") {
                            Column(Modifier.padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                RoomSectionHeader(
                                    title = "The daily brief",
                                    room = Room.NOOK
                                )
                                Text(
                                    dailyBrief.date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.ENGLISH)),
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    "Five stories and one podcast, chosen on this device.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        dailyBrief.stories.firstOrNull()?.let { lead ->
                            item("brief-lead") {
                                FeaturedStory(
                                    item = lead,
                                    onClick = { openArticle(lead) },
                                    onSave = { scope.launch { repository.setSaved(lead.id, !lead.isSaved) } }
                                )
                            }
                        }
                        items(
                            dailyBrief.stories.drop(1),
                            key = { "brief-${it.id}" }
                        ) { story ->
                            NewsRow(
                                item = story,
                                onClick = { openArticle(story) },
                                onToggleSaved = { scope.launch { repository.setSaved(story.id, !story.isSaved) } },
                                onHide = { scope.launch { repository.hide(story.id) } }
                            )
                        }
                        dailyBrief.podcast?.let { episode ->
                            item("brief-podcast") {
                                PodcastRow(
                                    item = episode,
                                    playing = playback.mediaId == episode.id && playback.isPlaying,
                                    onClick = { playPodcast(episode) },
                                    onSave = { scope.launch { repository.setSaved(episode.id, !episode.isSaved) } },
                                    onHide = { scope.launch { repository.hide(episode.id) } }
                                )
                            }
                        }
                    }

                    if (forYou.isNotEmpty()) {
                        item("foryou-title") {
                            RoomSectionHeader(
                                title = "For you",
                                room = Room.NOOK,
                                modifier = Modifier.padding(horizontal = 18.dp)
                            )
                        }
                        items(forYou, key = { "foryou-${it.item.id}" }) { recommendation ->
                            NewsRow(
                                item = recommendation.item,
                                reason = recommendation.reason,
                                onClick = { openArticle(recommendation.item) },
                                onToggleSaved = {
                                    scope.launch {
                                        repository.setSaved(recommendation.item.id, !recommendation.item.isSaved)
                                    }
                                },
                                onHide = { scope.launch { repository.hide(recommendation.item.id) } }
                            )
                        }
                    }
                }

                ReadingFilter.LATEST -> {
                    if (latest.isEmpty()) {
                        item("latest-empty") { ReadingEmptyState(onRefresh = { refresh() }) }
                    } else {
                        item("latest-title") {
                            RoomSectionHeader(
                                title = "Latest headlines",
                                room = Room.NOOK,
                                modifier = Modifier.padding(horizontal = 18.dp)
                            )
                        }
                        items(latest, key = { "latest-${it.id}" }) { story ->
                            NewsRow(
                                item = story,
                                onClick = { openArticle(story) },
                                onToggleSaved = { scope.launch { repository.setSaved(story.id, !story.isSaved) } },
                                onHide = { scope.launch { repository.hide(story.id) } }
                            )
                        }
                    }
                }

                ReadingFilter.PODCASTS -> {
                    if (podcasts.isEmpty()) {
                        item("podcasts-empty") { ReadingEmptyState(onRefresh = { refresh() }) }
                    } else {
                        item("podcasts-title") {
                            RoomSectionHeader(
                                title = "Podcasts",
                                room = Room.NOOK,
                                modifier = Modifier.padding(horizontal = 18.dp)
                            )
                        }
                        items(podcasts, key = { "podcast-${it.id}" }) { episode ->
                            PodcastRow(
                                item = episode,
                                playing = playback.mediaId == episode.id && playback.isPlaying,
                                onClick = { playPodcast(episode) },
                                onSave = { scope.launch { repository.setSaved(episode.id, !episode.isSaved) } },
                                onHide = { scope.launch { repository.hide(episode.id) } }
                            )
                        }
                    }
                }

                ReadingFilter.SAVED -> {
                    if (saved.isEmpty()) {
                        item("saved-empty") {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, nook.line.copy(alpha = 0.75f))
                            ) {
                                RoomEmptyState(
                                    artRes = R.drawable.empty_nook,
                                    title = "Nothing saved yet",
                                    message = "Tap the bookmark on a story or episode to keep it here. Saved items are never pruned."
                                )
                            }
                        }
                    } else {
                        item("saved-title") {
                            RoomSectionHeader(
                                title = "Saved",
                                room = Room.NOOK,
                                modifier = Modifier.padding(horizontal = 18.dp)
                            )
                        }
                        items(saved, key = { "saved-${it.id}" }) { item ->
                            if (item.isPodcast()) {
                                PodcastRow(
                                    item = item,
                                    playing = playback.mediaId == item.id && playback.isPlaying,
                                    onClick = { playPodcast(item) },
                                    onSave = { scope.launch { repository.setSaved(item.id, false) } },
                                    onHide = { scope.launch { repository.hide(item.id) } }
                                )
                            } else {
                                NewsRow(
                                    item = item,
                                    onClick = { openArticle(item) },
                                    onToggleSaved = { scope.launch { repository.setSaved(item.id, false) } },
                                    onHide = { scope.launch { repository.hide(item.id) } }
                                )
                            }
                        }
                    }
                }
            }

            item("privacy-footer") {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        "Headlines are fetched directly from the publishers you choose.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "No account · no tracking · recommendations stay on this phone",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    if (showSources) {
        SourcesSheet(
            sources = sources,
            refreshing = refreshing,
            onDismiss = { showSources = false },
            onRefresh = { refresh() },
            onToggle = { source, enabled ->
                scope.launch { repository.setSourceEnabled(source.id, enabled) }
            },
            onDelete = { source ->
                scope.launch {
                    repository.deleteSource(source)
                    refreshMessage = "Removed ${source.title}."
                }
            },
            onAdd = { url, title, kind ->
                scope.launch {
                    runCatching { repository.addSource(url, kind, title) }
                        .onSuccess { source ->
                            refreshMessage = "Added ${source.title}."
                            repository.refreshSource(source.id)
                            showSources = false
                        }
                        .onFailure { error ->
                            refreshMessage = error.message ?: "Couldn't add that feed."
                        }
                }
            }
        )
    }

    if (showTopics) {
        TopicsDialog(
            selected = followedTopics,
            onDismiss = { showTopics = false },
            onSave = { topics ->
                followedTopics = topics
                repository.saveFollowedTopics(topics)
                ReadingWidgetProvider.updateAll(context)
                showTopics = false
            }
        )
    }
}

@Composable
private fun TopicChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val nook = roomPalette(Room.NOOK)
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        shape = RoundedCornerShape(10.dp),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = nook.soft,
            selectedLabelColor = nook.accent,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = MaterialTheme.colorScheme.outlineVariant,
            selectedBorderColor = Color.Transparent
        )
    )
}

@Composable
private fun FeaturedStory(
    item: ReadingItemEntity,
    onClick: () -> Unit,
    onSave: () -> Unit
) {
    val nook = roomPalette(Room.NOOK)
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, nook.line.copy(alpha = 0.75f))
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(228.dp)
                .background(heroBrush())
        ) {
            if (!item.imageUrl.isNullOrBlank()) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(item.imageUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
            }
            Box(
                Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Transparent,
                            0.45f to Color(0x33000000),
                            1f to Color(0xE6000000)
                        )
                    )
            )
            IconButton(
                onClick = onSave,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
            ) {
                Icon(
                    if (item.isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                    contentDescription = if (item.isSaved) "Remove from saved" else "Save story",
                    tint = OnImageText
                )
            }
            Column(
                Modifier
                    .align(Alignment.BottomStart)
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Text(
                    "${item.sourceTitle.uppercase(Locale.ENGLISH)} · ${relativeTime(item.publishedAtMillis)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = OnImageMuted,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    item.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = OnImageText,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                item.topicLabels().firstOrNull()?.let { topic ->
                    Surface(
                        shape = RoundedCornerShape(7.dp),
                        color = Color(0x33FFFFFF)
                    ) {
                        Text(
                            topic,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = OnImageText
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NewsRow(
    item: ReadingItemEntity,
    onClick: () -> Unit,
    onToggleSaved: () -> Unit,
    onHide: () -> Unit,
    reason: String? = null
) {
    val nook = roomPalette(Room.NOOK)
    var menuOpen by remember { mutableStateOf(false) }
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, nook.line.copy(alpha = 0.75f))
    ) {
        Row(
            Modifier.padding(11.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ReadingThumbnail(
                imageUrl = item.imageUrl,
                isPodcast = false,
                modifier = Modifier.size(78.dp)
            )
            Column(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        item.sourceTitle.uppercase(Locale.ENGLISH),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.labelSmall,
                        color = nook.accent,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        relativeTime(item.publishedAtMillis),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    item.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                if (!reason.isNullOrBlank()) {
                    Text(
                        reason,
                        style = MaterialTheme.typography.labelSmall,
                        color = nook.altAccent
                    )
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(onClick = onToggleSaved, modifier = Modifier.size(34.dp)) {
                    Icon(
                        if (item.isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = if (item.isSaved) "Remove from saved" else "Save story",
                        tint = if (item.isSaved) nook.accent
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Box {
                    IconButton(onClick = { menuOpen = true }, modifier = Modifier.size(34.dp)) {
                        Icon(
                            Icons.Default.MoreVert,
                            contentDescription = "More actions",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(
                            text = { Text(if (item.isSaved) "Remove from saved" else "Save for later") },
                            onClick = { menuOpen = false; onToggleSaved() }
                        )
                        DropdownMenuItem(
                            text = { Text("Not interested") },
                            onClick = { menuOpen = false; onHide() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PodcastRow(
    item: ReadingItemEntity,
    playing: Boolean,
    onClick: () -> Unit,
    onSave: () -> Unit,
    onHide: () -> Unit
) {
    val nook = roomPalette(Room.NOOK)
    var menuOpen by remember { mutableStateOf(false) }
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, nook.line.copy(alpha = 0.75f))
    ) {
        Row(
            Modifier.padding(11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ReadingThumbnail(
                imageUrl = item.imageUrl,
                isPodcast = true,
                modifier = Modifier.size(72.dp)
            )
            Column(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    item.sourceTitle.uppercase(Locale.ENGLISH),
                    style = MaterialTheme.typography.labelSmall,
                    color = nook.accent,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    item.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        Icons.Default.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        listOfNotNull(
                            item.durationSeconds?.let(::formatDuration),
                            relativeTime(item.publishedAtMillis)
                        ).joinToString(" · "),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            FilledIconButton(
                onClick = onClick,
                modifier = Modifier.size(42.dp),
                colors = androidx.compose.material3.IconButtonDefaults.filledIconButtonColors(
                    containerColor = nook.accent,
                    contentColor = nook.onAccent
                )
            ) {
                Icon(
                    if (playing) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (playing) "Pause episode" else "Play episode",
                    modifier = Modifier.size(21.dp)
                )
            }
            Box {
                IconButton(onClick = { menuOpen = true }, modifier = Modifier.size(30.dp)) {
                    Icon(
                        Icons.Default.MoreVert,
                        contentDescription = "More actions",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text(if (item.isSaved) "Remove from saved" else "Save for later") },
                        onClick = { menuOpen = false; onSave() }
                    )
                    DropdownMenuItem(
                        text = { Text("Not interested") },
                        onClick = { menuOpen = false; onHide() }
                    )
                }
            }
        }
    }
}

@Composable
private fun ReadingThumbnail(
    imageUrl: String?,
    isPodcast: Boolean,
    modifier: Modifier = Modifier
) {
    val nook = roomPalette(Room.NOOK)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(13.dp))
            .background(nook.soft),
        contentAlignment = Alignment.Center
    ) {
        if (!imageUrl.isNullOrBlank()) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(imageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
        } else {
            Icon(
                if (isPodcast) Icons.Default.Headphones else Icons.Default.AutoStories,
                contentDescription = null,
                tint = nook.accent,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun ReadingEmptyState(onRefresh: () -> Unit) {
    val nook = roomPalette(Room.NOOK)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, nook.line.copy(alpha = 0.75f))
    ) {
        RoomEmptyState(
            artRes = R.drawable.empty_nook,
            title = "Your edition is still blank",
            message = "Pull fresh stories from your sources, or add a feed you already read.",
            actionLabel = "Refresh now",
            onAction = onRefresh
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun SourcesSheet(
    sources: List<ReadingSourceEntity>,
    refreshing: Boolean,
    onDismiss: () -> Unit,
    onRefresh: () -> Unit,
    onToggle: (ReadingSourceEntity, Boolean) -> Unit,
    onDelete: (ReadingSourceEntity) -> Unit,
    onAdd: (String, String, String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val nook = roomPalette(Room.NOOK)
    var adding by remember { mutableStateOf(false) }
    var url by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var kind by remember { mutableStateOf(READING_KIND_NEWS) }
    var error by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(horizontal = 20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "Sources",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "Public RSS feeds, fetched directly. No proxy, no account.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(onClick = onRefresh, enabled = !refreshing) {
                    Text(if (refreshing) "Refreshing…" else "Refresh")
                }
            }

            Spacer(Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 330.dp),
                contentPadding = PaddingValues(bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(sources, key = { it.id }) { source ->
                    SourceRow(
                        source = source,
                        onToggle = { enabled -> onToggle(source, enabled) },
                        onDelete = { onDelete(source) }
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            if (!adding) {
                TextButton(
                    onClick = { adding = true },
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Add your own feed")
                }
            } else {
                Column(
                    Modifier.padding(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = url,
                        onValueChange = { url = it; error = null },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Feed URL") },
                        placeholder = { Text("https://example.com/feed.xml") },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium
                    )
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Name (optional)") },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = kind == READING_KIND_NEWS,
                            onClick = { kind = READING_KIND_NEWS },
                            label = { Text("News") }
                        )
                        FilterChip(
                            selected = kind == READING_KIND_PODCAST,
                            onClick = { kind = READING_KIND_PODCAST },
                            label = { Text("Podcast") }
                        )
                    }
                    error?.let {
                        Text(
                            it,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { adding = false; error = null }) { Text("Cancel") }
                        Spacer(Modifier.width(6.dp))
                        Button(
                            onClick = {
                                runCatching {
                                    ReadingRepository.normalizeFeedUrl(url)
                                    require(url.isNotBlank()) { "Enter a feed URL." }
                                }.onSuccess {
                                    onAdd(url, title, kind)
                                }.onFailure {
                                    error = it.message ?: "Check the feed URL."
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = nook.accent,
                                contentColor = nook.onAccent
                            )
                        ) { Text("Add feed") }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
        }
    }
}

@Composable
private fun SourceRow(
    source: ReadingSourceEntity,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    val nook = roomPalette(Room.NOOK)
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    source.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    if (source.kind == READING_KIND_PODCAST) "Podcast" else "News",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                source.topicLabels().joinToString(" · ").ifBlank { "Custom feed" },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            source.lastError?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (!source.isBuiltIn) {
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.DeleteOutline,
                    contentDescription = "Remove ${source.title}",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
        Switch(
            checked = source.isEnabled,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = nook.onAccent,
                checkedTrackColor = nook.accent
            )
        )
    }
}

private fun ReadingSourceEntity.topicLabels(): List<String> =
    topics.split(',').mapNotNull { ReadingTopic.fromKey(it.trim().lowercase(Locale.ROOT))?.label }

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TopicsDialog(
    selected: Set<String>,
    onDismiss: () -> Unit,
    onSave: (Set<String>) -> Unit
) {
    val nook = roomPalette(Room.NOOK)
    var draft by remember { mutableStateOf(selected) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Topics you follow") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "These topics shape the Daily Brief and For you. Ranking happens on this phone.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ReadingTopic.entries.forEach { topic ->
                        FilterChip(
                            selected = topic.key in draft,
                            onClick = {
                                draft = if (topic.key in draft) draft - topic.key else draft + topic.key
                            },
                            label = { Text(topic.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = nook.soft,
                                selectedLabelColor = nook.accent
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(draft) }) {
                Text("Save", color = nook.accent, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

private fun relativeTime(publishedAtMillis: Long): String {
    if (publishedAtMillis <= 0L) return "Recently"
    val now = System.currentTimeMillis()
    val age = Duration.ofMillis((now - publishedAtMillis).coerceAtLeast(0L))
    return when {
        age.toMinutes() < 2 -> "Just now"
        age.toMinutes() < 60 -> "${age.toMinutes()}m ago"
        age.toHours() < 24 -> "${age.toHours()}h ago"
        age.toDays() == 1L -> "Yesterday"
        age.toDays() < 7 -> "${age.toDays()}d ago"
        else -> Instant.ofEpochMilli(publishedAtMillis)
            .atZone(ZoneId.systemDefault())
            .format(DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH))
    }
}

private fun formatDuration(seconds: Int): String {
    val minutes = seconds / 60
    return when {
        minutes >= 60 -> "${minutes / 60}h ${minutes % 60}m"
        else -> "${minutes.coerceAtLeast(1)} min"
    }
}
