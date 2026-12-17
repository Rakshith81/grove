package com.rakshith.mypersonalos.ui.shell

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rakshith.mypersonalos.R
import com.rakshith.mypersonalos.ui.theme.LocalAppDarkTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

data class GroveDestination(
    val route: String,
    val label: String,
    val blurb: String,
    val icon: ImageVector,
    val number: String
)

val groveMainDestinations = listOf(
    GroveDestination(
        route = "home",
        label = "Home",
        blurb = "Today at a glance",
        icon = Icons.Default.Home,
        number = "01"
    ),
    GroveDestination(
        route = "readlisten",
        label = "Read & Listen",
        blurb = "English news & podcasts",
        icon = Icons.Default.AutoStories,
        number = "02"
    ),
    GroveDestination(
        route = "money",
        label = "Money",
        blurb = "Manual & completely private",
        icon = Icons.Default.AccountBalanceWallet,
        number = "03"
    ),
    GroveDestination(
        route = "tasks",
        label = "Tasks",
        blurb = "To-dos, habits & notes",
        icon = Icons.Default.Checklist,
        number = "04"
    ),
    GroveDestination(
        route = "fitness",
        label = "Fitness",
        blurb = "Body, meals & targets",
        icon = Icons.Default.FitnessCenter,
        number = "05"
    ),
    GroveDestination(
        route = "assistant",
        label = "Assistant",
        blurb = "Ask, reflect, plan",
        icon = Icons.Default.AutoAwesome,
        number = "06"
    )
)

/**
 * Aranya's full-screen navigation. Instead of a side drawer, the whole
 * display becomes an editorial index: the wordmark, a warm greeting,
 * calm tiles for every space, quick-add actions, settings and privacy.
 * One accent (terracotta) marks the current space; tiles stay neutral.
 * Swipe right anywhere (or use Back) to close; tap a tile to travel.
 */
@Composable
fun GroveIndexOverlay(
    currentRoute: String?,
    displayName: String,
    versionName: String,
    onNavigate: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val dark = LocalAppDarkTheme.current
    val background = MaterialTheme.colorScheme.background
    val accent = MaterialTheme.colorScheme.primary
    var swipeTotal by remember { mutableFloatStateOf(0f) }
    val dismissThreshold = 96.dp

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                val threshold = dismissThreshold.toPx()
                detectHorizontalDragGestures(
                    onDragStart = { swipeTotal = 0f },
                    onDragEnd = { swipeTotal = 0f },
                    onDragCancel = { swipeTotal = 0f },
                    onHorizontalDrag = { _, dragAmount ->
                        if (swipeTotal >= 0f) {
                            swipeTotal += dragAmount
                            if (swipeTotal >= threshold) {
                                swipeTotal = -1f
                                onDismiss()
                            }
                        }
                    }
                )
            },
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to if (dark) Color(0xFF2A1C33) else Color(0xFFFFE9E2),
                        0.4f to background,
                        1f to background
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(shape = CircleShape, color = Color(0xFFFFF4EC)) {
                        Image(
                            painter = painterResource(R.drawable.ic_launcher_foreground),
                            contentDescription = "Aranya",
                            modifier = Modifier.padding(4.dp).size(38.dp)
                        )
                    }
                    Spacer(Modifier.size(10.dp))
                    Column {
                        Text(
                            "ARANYA",
                            style = MaterialTheme.typography.labelMedium,
                            color = accent,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.8.sp
                        )
                        Text(
                            "Your personal OS",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surface) {
                        IconButton(onClick = onDismiss, modifier = Modifier.size(40.dp)) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Close navigation",
                                modifier = Modifier.size(20.dp),
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))
                Text(
                    "YOUR SPACE · ${todayLabel()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.4.sp
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Where to, ${displayName.removeSuffix(".").trim().ifBlank { "there" }}?",
                    style = MaterialTheme.typography.headlineLarge.copy(fontFamily = FontFamily.Serif),
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Every part of your day, one touch away.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(22.dp))

                groveMainDestinations.chunked(2).forEachIndexed { index, rowDestinations ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowDestinations.forEach { destination ->
                            IndexTile(
                                destination = destination,
                                selected = currentRoute == destination.route,
                                onClick = { onNavigate(destination.route) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (rowDestinations.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                    if (index < 2) Spacer(Modifier.height(12.dp))
                }

                Spacer(Modifier.height(22.dp))
                Text(
                    "QUICK ADD",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickAddPill(
                        label = "Add expense",
                        onClick = { onNavigate("money?add=expense") },
                        modifier = Modifier.weight(1f)
                    )
                    QuickAddPill(
                        label = "Add task",
                        onClick = { onNavigate("tasks?tab=0&add=1") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(18.dp))
                Surface(
                    onClick = { onNavigate("settings") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Icon(
                                Icons.Default.Settings,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(9.dp).size(20.dp)
                            )
                        }
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Settings",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                "Theme, backup, widgets & privacy",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.size(6.dp))
                    Text(
                        "Private by design · v$versionName",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(18.dp))
            }
        }
    }
}

@Composable
private fun IndexTile(
    destination: GroveDestination,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = MaterialTheme.colorScheme.primary
    Surface(
        onClick = onClick,
        modifier = modifier.height(138.dp),
        shape = RoundedCornerShape(24.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) accent.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant
        ),
        shadowElevation = if (selected) 0.dp else 1.dp
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(15.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) accent else accent.copy(alpha = 0.11f)
                ) {
                    Icon(
                        destination.icon,
                        contentDescription = null,
                        tint = if (selected) MaterialTheme.colorScheme.onPrimary else accent,
                        modifier = Modifier.padding(9.dp).size(21.dp)
                    )
                }
                Text(
                    destination.number,
                    style = MaterialTheme.typography.labelSmall,
                    color = accent.copy(alpha = 0.85f),
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
            Spacer(Modifier.weight(1f))
            Text(
                destination.label,
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = FontFamily.Serif),
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                destination.blurb,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuickAddPill(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = MaterialTheme.colorScheme.primary
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = accent.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.26f))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                Icons.Default.Add,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(17.dp)
            )
            Spacer(Modifier.size(5.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                color = accent,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

private fun todayLabel(): String =
    LocalDate.now().format(DateTimeFormatter.ofPattern("EEE, d MMM", Locale.getDefault())).uppercase(Locale.getDefault())
