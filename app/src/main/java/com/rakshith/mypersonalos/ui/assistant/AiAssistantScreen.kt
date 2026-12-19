package com.rakshith.mypersonalos.ui.assistant

import android.Manifest
import android.content.Intent
import android.speech.RecognizerIntent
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.rakshith.mypersonalos.R
import com.rakshith.mypersonalos.ui.common.GroveTextField
import com.rakshith.mypersonalos.ui.money.MoneyViewModel
import com.rakshith.mypersonalos.ui.tasks.TaskViewModel
import com.rakshith.mypersonalos.ui.tasks.data.AiChatMessageEntity
import com.rakshith.mypersonalos.ui.theme.Room
import com.rakshith.mypersonalos.ui.theme.RoomEmptyState
import com.rakshith.mypersonalos.ui.theme.RoomGlyphBadge
import com.rakshith.mypersonalos.ui.theme.RoomGlyphs
import com.rakshith.mypersonalos.ui.theme.RoomHero
import com.rakshith.mypersonalos.ui.theme.RoomTopBarTitle
import com.rakshith.mypersonalos.ui.theme.roomPalette
import com.rakshith.mypersonalos.ui.theme.roomSettle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiAssistantScreen(
    viewModel: AiAssistantViewModel,
    taskViewModel: TaskViewModel,
    moneyViewModel: MoneyViewModel,
    onOpenMenu: (() -> Unit)? = null,
    onBackClick: (() -> Unit)? = null
) {
    val desk = roomPalette(Room.DESK)
    val accent = desk.accent
    var draft by remember { mutableStateOf("") }
    var voiceError by remember { mutableStateOf<String?>(null) }
    val messages by viewModel.messages.collectAsState(initial = emptyList())
    val listState = rememberLazyListState()
    LaunchedEffect(messages.size) {
        // Items 0 and 1 are the hero and suggestion shelf, messages start at 2.
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size + 1)
    }
    val speechLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        if (!spoken.isNullOrBlank()) { draft = spoken; voiceError = null }
        else if (result.resultCode == android.app.Activity.RESULT_OK) voiceError = "I didn’t catch that. Try again or type your message."
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) launchSpeech(speechLauncher) else voiceError = "Microphone permission is needed for voice input. Typing still works."
    }
    fun send(text: String = draft) {
        if (text.isNotBlank()) { viewModel.send(text, taskViewModel, moneyViewModel); draft = ""; voiceError = null }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    RoomTopBarTitle(
                        room = Room.DESK,
                        title = "AI Assistant",
                        eyebrowSuffix = "on-device chat"
                    )
                },
                navigationIcon = {
                    when {
                        onOpenMenu != null -> IconButton(onClick = onOpenMenu) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to home")
                        }
                        onBackClick != null -> IconButton(onClick = onBackClick) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                actions = { IconButton(onClick = viewModel::clear) { Icon(Icons.Default.Refresh, contentDescription = "Clear conversation") } },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        bottomBar = {
            Column(
                Modifier
                    .fillMaxWidth()
                    .imePadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                voiceError?.let {
                    Text(
                        it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    GroveTextField(
                        value = draft,
                        onValueChange = { draft = it; if (voiceError != null) voiceError = null },
                        label = null,
                        modifier = Modifier.weight(1f),
                        placeholder = "Ask or give a command…",
                        shape = RoundedCornerShape(22.dp),
                        singleLine = false,
                        minLines = 1,
                        maxLines = 4,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { send() })
                    )
                    IconButton(onClick = { permissionLauncher.launch(Manifest.permission.RECORD_AUDIO) }) {
                        Icon(Icons.Default.Mic, contentDescription = "Speak")
                    }
                    IconButton(onClick = { send() }, enabled = draft.isNotBlank() && !viewModel.isBusy) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = accent)
                    }
                }
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item("hero") {
                    RoomHero(
                        room = Room.DESK,
                        settleModifier = Modifier.roomSettle(listState)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    "YOUR WRITING DESK",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = desk.accent,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "A private, on-device helper",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    "Chat works offline. Voice uses Android speech; no online model is required.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            RoomGlyphBadge(
                                glyph = RoomGlyphs.note,
                                size = 42.dp,
                                tintOverride = desk.accent
                            )
                        }
                    }
                }
                item("suggestions") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, desk.line.copy(alpha = 0.75f))
                    ) {
                        Column(Modifier.padding(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            val chipColors = AssistChipDefaults.assistChipColors(
                                containerColor = desk.soft,
                                labelColor = MaterialTheme.colorScheme.onSurface
                            )
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                RoomGlyphBadge(
                                    glyph = RoomGlyphs.note,
                                    size = 28.dp,
                                    tintOverride = desk.accent
                                )
                                Text(
                                    "I can help with",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = desk.accent
                                )
                            }
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 14.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                item { AssistChip(onClick = { send("show my money summary") }, label = { Text("Money summary") }, colors = chipColors) }
                                item { AssistChip(onClick = { send("how am I doing this month") }, label = { Text("Month reading") }, colors = chipColors) }
                                item { AssistChip(onClick = { send("what are my tasks today") }, label = { Text("Today’s tasks") }, colors = chipColors) }
                                item { AssistChip(onClick = { draft = "add task " }, label = { Text("Add a task") }, colors = chipColors) }
                                item { AssistChip(onClick = { draft = "polish: " }, label = { Text("Polish") }, colors = chipColors) }
                                item { AssistChip(onClick = { draft = "formal: " }, label = { Text("Formal") }, colors = chipColors) }
                                item { AssistChip(onClick = { draft = "shorten: " }, label = { Text("Shorten") }, colors = chipColors) }
                            }
                        }
                    }
                }
                if (messages.isEmpty()) {
                    item("empty") {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, desk.line.copy(alpha = 0.75f))
                        ) {
                            RoomEmptyState(
                                artRes = R.drawable.empty_desk,
                                title = "A quiet desk",
                                message = "Your conversation is stored on this phone. This assistant uses built-in commands and does not require an online model."
                            )
                        }
                    }
                }
                items(messages, key = { it.id }) { message -> MessageBubble(message) }
                item { Spacer(Modifier.height(4.dp)) }
            }
        }
    }
}

@Composable
private fun MessageBubble(message: AiChatMessageEntity) {
    val desk = roomPalette(Room.DESK)
    val mine = message.sender == "user"
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start) {
        Card(
            modifier = Modifier.fillMaxWidth(.88f),
            shape = RoundedCornerShape(if (mine) 20.dp else 6.dp, 20.dp, 20.dp, 20.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (mine) desk.accent else MaterialTheme.colorScheme.surface
            ),
            border = if (mine) null else BorderStroke(1.dp, desk.line.copy(alpha = 0.75f))
        ) {
            Text(message.text, modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                color = if (mine) desk.onAccent else MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodyMedium)
        }
    }
}

private fun launchSpeech(launcher: androidx.activity.result.ActivityResultLauncher<Intent>) {
    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to your assistant")
    }
    runCatching { launcher.launch(intent) }
}
