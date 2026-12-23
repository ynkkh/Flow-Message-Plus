package com.flowmessage.ui.screens.home

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.clickable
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
            Text(if (connected) "Alleen actieve meldingen. Gewiste meldingen verdwijnen hier ook."
                else "Android geeft toegang tot alle meldingen. Flow Plus filtert op WhatsApp en bewaart de inhoud alleen in het geheugen.")
            TextButton(onClick = {
                context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            }) { Text("Meldingstoegang beheren") }
        }
    }
}

@Composable
internal fun NoticeRow(notice: Notice) {
    val context = LocalContext.current
    var open by remember(notice) { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().clickable { open = true }.padding(16.dp)) {
        Text("WhatsApp · " + android.text.format.DateFormat.getTimeFormat(context).format(java.util.Date(notice.time)),
            style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Text(notice.title, style = MaterialTheme.typography.titleMedium)
        Text(notice.body, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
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
