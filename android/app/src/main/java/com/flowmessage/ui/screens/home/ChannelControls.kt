package com.flowmessage.ui.screens.home

import android.content.Intent
import android.provider.Settings
import com.flowmessage.data.model.SwipeAction
import com.flowmessage.data.model.Conversation
import com.flowmessage.ui.components.ConversationRow
import com.flowmessage.util.DateFormatter
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
internal fun ChannelControls(filter: ChannelFilter, select: (ChannelFilter) -> Unit) {
    val context = LocalContext.current
    val connected by WhatsAppListener.connected.collectAsStateWithLifecycle()
    Column(Modifier.padding(horizontal = 16.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ChannelFilter.entries.forEach { channel ->
                FilterChip(selected = channel == filter, onClick = { select(channel) }, label = {
                    Text(when (channel) {
                        ChannelFilter.ALL -> "Alle"
                        ChannelFilter.SMS -> "SMS"
                        ChannelFilter.WHATSAPP -> "WhatsApp"
                    })
                })
            }
        }
        if (filter == ChannelFilter.WHATSAPP) {
            if (connected) {
                val diagnostics by WhatsAppListener.diagnostics.collectAsStateWithLifecycle()
                LaunchedEffect(Unit) { WhatsAppListener.refresh() }
                Text("Meldingsservice verbonden · test 2", style = MaterialTheme.typography.titleSmall)
                Text(diagnostics, style = MaterialTheme.typography.bodySmall)
                TextButton(onClick = { WhatsAppListener.refresh() }) { Text("Opnieuw uitlezen") }
            }
            Text(if (connected) "Alleen actieve meldingen. Gewiste meldingen verdwijnen hier ook."
                else "Android geeft toegang tot alle meldingen. Flow Plus filtert op WhatsApp en bewaart de inhoud alleen in het geheugen.")
            TextButton(onClick = {
                context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            }) { Text("Meldingstoegang beheren") }
        }
    }
}

@Composable
internal fun NoticeRow(notice: Notice, conversation: Conversation, use24Hour: Boolean) {
    val context = LocalContext.current
    var open by remember(notice) { mutableStateOf(false) }
    ConversationRow(
        conversation = conversation.copy(
            lastMessage = "WhatsApp · " + notice.body,
            timestamp = DateFormatter.formatTime(notice.time, use24Hour)
        ),
        showProfilePhotos = false,
        smartMessaging = false,
        use24HourTime = use24Hour,
        leftSwipeAction = SwipeAction.NONE,
        rightSwipeAction = SwipeAction.NONE,
        conversationSwipeEnabled = false,
        onClick = { open = true },
        onLongPress = { open = true },
        onExecuteSwipeAction = { _, _ -> }
    )
    if (open) {
        var draft by remember { mutableStateOf("") }
        var failed by remember { mutableStateOf(false) }
        AlertDialog(onDismissRequest = { open = false }, title = { Text(notice.title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(notice.body, maxLines = 8, overflow = TextOverflow.Ellipsis)
                    if (notice.reply != null) {
                        OutlinedTextField(draft, { draft = it }, label = { Text("Antwoord") }, maxLines = 4)
                    } else Text("WhatsApp biedt voor deze melding geen snel antwoord aan.")
                    if (failed) Text("Antwoord niet doorgegeven. Controleer WhatsApp.")
                }
            },
            confirmButton = {
                if (notice.reply != null) TextButton(enabled = draft.isNotBlank(), onClick = {
                    failed = !notice.respond(context, draft)
                    if (!failed) open = false
                }) { Text("Verstuur via WhatsApp") }
            },
            dismissButton = { TextButton(onClick = { open = false }) { Text("Sluiten") } })
    }
}
