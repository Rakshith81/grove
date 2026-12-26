package com.rakshith.mypersonalos.ui.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.rakshith.mypersonalos.ThemeMode
import com.rakshith.mypersonalos.backup.GroveBackup
import com.rakshith.mypersonalos.ui.common.GroveTextField
import com.rakshith.mypersonalos.ui.theme.Room
import com.rakshith.mypersonalos.ui.theme.RoomGlyphBadge
import com.rakshith.mypersonalos.ui.theme.RoomGlyphs
import com.rakshith.mypersonalos.ui.theme.RoomHero
import com.rakshith.mypersonalos.ui.theme.RoomSectionHeader
import com.rakshith.mypersonalos.ui.theme.RoomTopBarTitle
import com.rakshith.mypersonalos.ui.theme.roomPalette
import com.rakshith.mypersonalos.ui.theme.roomSettle
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    displayName: String,
    themeMode: ThemeMode,
    onDisplayNameChange: (String) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onBackClick: () -> Unit,
    transactionCount: Int,
    investmentCount: Int,
    taskCount: Int,
    habitCount: Int,
    noteCount: Int,
    exerciseCount: Int,
    mealCount: Int,
    onDataRestored: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val versionName = remember {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull().orEmpty().ifBlank { "1.3.0" }
    }
    var pendingRestoreUri by remember { mutableStateOf<Uri?>(null) }
    var backupStatus by remember { mutableStateOf<String?>(null) }
    var backupFailed by remember { mutableStateOf(false) }
    val workshop = roomPalette(Room.WORKSHOP)
    val listState = rememberLazyListState()

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            backupFailed = false
            backupStatus = "Preparing backup…"
            runCatching {
                val json = GroveBackup.export(context)
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { stream ->
                        stream.write(json.toByteArray(Charsets.UTF_8))
                    } ?: error("Could not write the selected file.")
                }
            }.onSuccess {
                backupStatus = "Backup saved. Keep the file somewhere private."
            }.onFailure { error ->
                backupFailed = true
                backupStatus = error.message ?: "Could not save the backup."
            }
        }
    }

    val restoreLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) pendingRestoreUri = uri
    }

    fun restore(uri: Uri) {
        scope.launch {
            backupFailed = false
            backupStatus = "Restoring backup…"
            runCatching {
                val json = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                        ?: error("Could not read the selected file.")
                }
                GroveBackup.restore(context, json)
            }.onSuccess { summary ->
                onDataRestored()
                backupStatus = "Restored ${summary.transactions} transactions, " +
                    "${summary.tasks} tasks, ${summary.exercises} exercises, " +
                    "${summary.meals} meals and ${summary.gymSessions} gym sessions."
            }.onFailure { error ->
                backupFailed = true
                backupStatus = error.message ?: "Could not restore the backup."
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    RoomTopBarTitle(
                        room = Room.WORKSHOP,
                        title = "Settings",
                        eyebrowSuffix = "make it yours"
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().padding(paddingValues),
            contentPadding = PaddingValues(start = 18.dp, top = 8.dp, end = 18.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item("hero") {
                RoomHero(
                    room = Room.WORKSHOP,
                    settleModifier = Modifier.roomSettle(listState)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                "YOUR WORKSHOP",
                                style = MaterialTheme.typography.labelSmall,
                                color = workshop.accent,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Make it yours, keep it private",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                "Your records stay on this phone. Tune, back up and check how Aranya works.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        RoomGlyphBadge(
                            glyph = RoomGlyphs.home,
                            size = 42.dp,
                            tintOverride = workshop.accent
                        )
                    }
                }
            }

            item { ProfileCard(displayName = displayName, onDisplayNameChange = onDisplayNameChange) }

            item { RoomSectionHeader(title = "Appearance", room = Room.WORKSHOP) }
            item { ThemeCard(themeMode = themeMode, onThemeModeChange = onThemeModeChange) }

            item { RoomSectionHeader(title = "Your data on this device", room = Room.WORKSHOP) }
            item {
                DataCard(
                    transactionCount = transactionCount,
                    investmentCount = investmentCount,
                    taskCount = taskCount,
                    habitCount = habitCount,
                    noteCount = noteCount,
                    exerciseCount = exerciseCount,
                    mealCount = mealCount
                )
            }

            item { RoomSectionHeader(title = "Backup", room = Room.WORKSHOP) }
            item {
                BackupCard(
                    status = backupStatus,
                    failed = backupFailed,
                    onExport = {
                        exportLauncher.launch("aranya-backup-${LocalDate.now()}.json")
                    },
                    onRestore = {
                        restoreLauncher.launch(
                            arrayOf("application/json", "text/plain", "application/octet-stream")
                        )
                    }
                )
            }

            item { RoomSectionHeader(title = "How this app works", room = Room.WORKSHOP) }
            item {
                SettingsCard(
                    icon = Icons.Default.CloudOff,
                    title = "Manual tracking only",
                    body = "Money is entered by you. The app never connects to UPI, banks, SMS, email, market prices or live transaction feeds."
                )
            }
            item {
                SettingsCard(
                    icon = Icons.Default.Alarm,
                    title = "Reminders and widgets",
                    body = "Timed tasks use Android notifications once permission is allowed. The Today Tasks and Monthly Money widgets read the same local app data."
                )
            }
            item {
                SettingsCard(
                    icon = Icons.Default.FitnessCenter,
                    title = "Fitness and diet",
                    body = "The seven-day workout checklist, exercise list, protein target and meal plan live only on this phone. Protein values and food costs are estimates you can edit; they are not medical or financial advice."
                )
            }
            item {
                SettingsCard(
                    icon = Icons.Default.AutoStories,
                    title = "Read & Listen",
                    body = "News and podcast feeds you choose are fetched directly from publishers over HTTPS. Headlines are cached on this phone, articles open in your browser, and recommendations are ranked locally. No account, no analytics and no tracking."
                )
            }
            item {
                SettingsCard(
                    icon = Icons.Default.EmojiEvents,
                    title = "Arena",
                    body = "Cricket scores and Formula 1 results, standings and news are fetched directly from public ESPNcricinfo, Formula1.com and Jolpica feeds when you open Arena or pull to refresh. The last response stays cached on this phone for offline viewing. No account, no API key, no analytics."
                )
            }
            item {
                SettingsCard(
                    icon = Icons.Default.Lock,
                    title = "Protection",
                    body = "Android app backup is disabled. This build does not add a separate biometric lock or database encryption layer, so protecting your phone lock still matters."
                )
            }
            item {
                SettingsCard(
                    icon = Icons.Default.Widgets,
                    title = "Add home-screen widgets",
                    body = "Long-press your home screen, choose Widgets, find Aranya, then add Aranya · Today, Aranya · Money or Aranya · Read & Listen."
                )
            }

            item { RoomSectionHeader(title = "Privacy", room = Room.WORKSHOP) }
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = workshop.soft),
                    border = BorderStroke(1.dp, workshop.line.copy(alpha = 0.75f))
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(shape = MaterialTheme.shapes.medium, color = workshop.accent.copy(alpha = .14f)) {
                            Icon(
                                Icons.Default.Security,
                                contentDescription = null,
                                tint = workshop.accent,
                                modifier = Modifier.padding(10.dp).size(24.dp)
                            )
                        }
                        Column(Modifier.padding(start = 12.dp).weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                "Private by design",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                "Your finance, task and fitness records stay in private Room databases inside this app and are never uploaded. Read & Listen and Arena only fetch public feeds you choose; finance data never touches any network.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = workshop.accent,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "Aranya $versionName · offline by design",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    pendingRestoreUri?.let { uri ->
        AlertDialog(
            onDismissRequest = { pendingRestoreUri = null },
            title = { Text("Restore backup?") },
            text = {
                Text(
                    "This replaces every record on this phone — money, tasks, habits, notes, " +
                        "workouts, meals and settings — with the contents of the backup file. " +
                        "It cannot be undone."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingRestoreUri = null
                        restore(uri)
                    }
                ) { Text("Restore") }
            },
            dismissButton = {
                TextButton(onClick = { pendingRestoreUri = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ProfileCard(displayName: String, onDisplayNameChange: (String) -> Unit) {
    var draft by remember(displayName) { mutableStateOf(displayName) }
    val focusManager = LocalFocusManager.current
    val trimmed = draft.trim()
    val changed = trimmed.isNotEmpty() && trimmed != displayName
    fun commit() {
        if (changed) onDisplayNameChange(trimmed)
        focusManager.clearFocus()
    }
    val workshop = roomPalette(Room.WORKSHOP)

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, workshop.line.copy(alpha = 0.75f))
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = CircleShape, color = workshop.soft) {
                    Text(
                        trimmed.firstOrNull()?.uppercaseChar()?.toString() ?: "M",
                        modifier = Modifier.padding(horizontal = 15.dp, vertical = 11.dp),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = workshop.accent
                    )
                }
                Column(Modifier.padding(start = 12.dp).weight(1f)) {
                    Text("Your profile", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Used for the greeting on your Home screen.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(Icons.Default.Person, contentDescription = null, tint = workshop.accent)
            }
            GroveTextField(
                value = draft,
                onValueChange = { if (it.length <= 30) draft = it },
                label = "Display name",
                supportingText = if (changed) "Press the tick or Done to save." else null,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { commit() }),
                trailingIcon = {
                    if (changed) {
                        IconButton(onClick = { commit() }) {
                            Icon(Icons.Default.Check, contentDescription = "Save name")
                        }
                    }
                }
            )
        }
    }
}

@Composable
private fun ThemeCard(themeMode: ThemeMode, onThemeModeChange: (ThemeMode) -> Unit) {
    val workshop = roomPalette(Room.WORKSHOP)
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, workshop.line.copy(alpha = 0.75f))
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                "Choose how the app looks. System follows your phone's light or dark setting.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemeMode.entries.forEach { mode ->
                    val icon = when (mode) {
                        ThemeMode.SYSTEM -> Icons.Default.BrightnessAuto
                        ThemeMode.LIGHT -> Icons.Default.LightMode
                        ThemeMode.DARK -> Icons.Default.DarkMode
                    }
                    FilterChip(
                        selected = themeMode == mode,
                        onClick = { onThemeModeChange(mode) },
                        modifier = Modifier.weight(1f),
                        label = { Text(mode.label, maxLines = 1) },
                        leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(17.dp)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = workshop.soft,
                            selectedLabelColor = workshop.accent,
                            selectedLeadingIconColor = workshop.accent
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun DataCard(
    transactionCount: Int,
    investmentCount: Int,
    taskCount: Int,
    habitCount: Int,
    noteCount: Int,
    exerciseCount: Int,
    mealCount: Int
) {
    val workshop = roomPalette(Room.WORKSHOP)
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, workshop.line.copy(alpha = 0.75f))
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DataStat(Icons.Default.AccountBalanceWallet, transactionCount, "Transactions", Modifier.weight(1f))
                DataStat(Icons.Default.TrendingUp, investmentCount, "Investments", Modifier.weight(1f))
                DataStat(Icons.Default.Checklist, taskCount, "Tasks", Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DataStat(Icons.Default.Repeat, habitCount, "Habits", Modifier.weight(1f))
                DataStat(Icons.Default.Notes, noteCount, "Notes", Modifier.weight(1f))
                Spacer(Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DataStat(Icons.Default.FitnessCenter, exerciseCount, "Exercises", Modifier.weight(1f))
                DataStat(Icons.Default.Restaurant, mealCount, "Meals", Modifier.weight(1f))
                Spacer(Modifier.weight(1f))
            }
            Text(
                "Saved in private Room databases on this phone. Deleting the app removes them, so export a backup first.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DataStat(icon: ImageVector, count: Int, label: String, modifier: Modifier = Modifier) {
    val workshop = roomPalette(Room.WORKSHOP)
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = workshop.soft
    ) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = workshop.accent, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    count.toString(),
                    style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun BackupCard(
    status: String?,
    failed: Boolean,
    onExport: () -> Unit,
    onRestore: () -> Unit
) {
    val workshop = roomPalette(Room.WORKSHOP)
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, workshop.line.copy(alpha = 0.75f))
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Surface(shape = MaterialTheme.shapes.medium, color = workshop.soft) {
                    Icon(
                        Icons.Default.Backup,
                        contentDescription = null,
                        tint = workshop.accent,
                        modifier = Modifier.padding(10.dp).size(22.dp)
                    )
                }
                Column(Modifier.padding(start = 12.dp).weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        "Backup and restore",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Save every record — money, tasks, habits, notes, workouts, meals and settings — " +
                            "as one JSON file. Keep it somewhere private: the file is not encrypted.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onExport,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = workshop.accent,
                        contentColor = workshop.onAccent
                    )
                ) {
                    Text("Export")
                }
                OutlinedButton(
                    onClick = onRestore,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = workshop.accent),
                    border = BorderStroke(1.dp, workshop.accent.copy(alpha = 0.55f))
                ) {
                    Text("Restore")
                }
            }
            status?.let { message ->
                Text(
                    message,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (failed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SettingsCard(icon: ImageVector, title: String, body: String) {
    val workshop = roomPalette(Room.WORKSHOP)
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, workshop.line.copy(alpha = 0.75f))
    ) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.Top) {
            Surface(shape = MaterialTheme.shapes.medium, color = workshop.soft) {
                Icon(icon, contentDescription = null, tint = workshop.accent, modifier = Modifier.padding(10.dp).size(22.dp))
            }
            Column(Modifier.padding(start = 12.dp).weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
