package com.flowmessage.ui.screens.home

import android.app.Notification
import android.app.RemoteInput
import android.content.Intent
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

internal data class Notice(val key: String, val title: String, val body: String,
                           val time: Long, val reply: Notification.Action?)

class WhatsAppListener : NotificationListenerService() {
    companion object {
        private val current = MutableStateFlow<List<Notice>>(emptyList())
        internal val notices = current.asStateFlow()
        private val online = MutableStateFlow(false)
        internal val connected = online.asStateFlow()
        private val status = MutableStateFlow("")
        internal val diagnostics = status.asStateFlow()
        private var listener: WhatsAppListener? = null
        internal fun refresh() { listener?.scan() }
    }

    private var received = 0
    private var removed = 0

    override fun onListenerConnected() {
        listener = this
        online.value = true
        scan()
    }

    override fun onListenerDisconnected() {
        if (listener !== this) return
        listener = null
        current.value = emptyList()
        status.value = ""
        online.value = false
    }

    override fun onDestroy() {
        onListenerDisconnected()
        super.onDestroy()
    }

    private fun scan() {
        val active = runCatching { activeNotifications }.getOrNull()
        if (active == null) {
            current.value = emptyList()
            status.value = "Android gaf geen lijst terug. Probeer opnieuw."
            return
        }
        val wa = active.filter { it.packageName == "com.whatsapp" }
        val local = wa.filter { it.user == android.os.Process.myUserHandle() }
        val rows = mutableListOf<Notice>()
        val summaries = mutableListOf<Pair<String, Notice>>()
        val groups = mutableSetOf<String>()
        var unreadable = 0
        for (s in local) {
            val row = runCatching { parse(s) }.getOrNull()
            if (row == null) {
                unreadable++
            } else if (s.notification.flags and Notification.FLAG_GROUP_SUMMARY != 0) {
                summaries.add(s.groupKey to row)
            } else {
                rows.add(row)
                groups.add(s.groupKey)
            }
        }
        for ((key, row) in summaries) if (key !in groups) rows.add(row)
        current.value = rows
        status.value = "WhatsApp · actief ${wa.size} · getoond ${rows.size}\n" +
            "Updates $received · verwijderd $removed\n" +
            "Samenvattingen ${summaries.size} · overgeslagen $unreadable · ander profiel ${wa.size - local.size}"
    }

    private fun parse(s: StatusBarNotification): Notice? {
        val n = s.notification
        val summary = n.flags and Notification.FLAG_GROUP_SUMMARY != 0
        val extras = n.extras
        fun field(key: String) = extras.getCharSequence(key)?.toString()?.takeIf { it.isNotBlank() }
        @Suppress("DEPRECATION")
        val message = extras.getParcelableArray(Notification.EXTRA_MESSAGES)
            ?.filterIsInstance<android.os.Bundle>()?.lastOrNull()
        val reply = if (summary) null else n.actions?.firstOrNull { action ->
            action.actionIntent?.creatorPackage == s.packageName &&
                action.remoteInputs?.any { it.allowFreeFormInput } == true
        }
        if (n.category == Notification.CATEGORY_CALL || n.category == Notification.CATEGORY_PROGRESS ||
            n.category == Notification.CATEGORY_SERVICE || n.flags and Notification.FLAG_ONGOING_EVENT != 0) return null
        val title = field(Notification.EXTRA_TITLE) ?: field(Notification.EXTRA_CONVERSATION_TITLE)
            ?: field(Notification.EXTRA_TITLE_BIG) ?: "WhatsApp"
        val body = message?.getCharSequence("text")?.toString()?.takeIf { it.isNotBlank() }
            ?: field(Notification.EXTRA_BIG_TEXT) ?: field(Notification.EXTRA_TEXT)
            ?: extras.getCharSequenceArray(Notification.EXTRA_TEXT_LINES)?.lastOrNull()?.toString()
            ?: if (message != null || reply != null || summary || n.category == Notification.CATEGORY_MESSAGE)
                "Geen berichttekst beschikbaar" else return null
        return Notice(s.key, if (summary) "Samenvatting · $title" else title, body, s.postTime, reply)
    }

    override fun onNotificationPosted(s: StatusBarNotification) {
        if (s.packageName != "com.whatsapp" || listener !== this) return
        received++
        scan()
    }

    override fun onNotificationRemoved(s: StatusBarNotification) {
        if (s.packageName != "com.whatsapp" || listener !== this) return
        removed++
        scan()
    }
}

internal fun Notice.respond(context: android.content.Context, text: String): Boolean {
    if (text.isBlank() || WhatsAppListener.notices.value.none { it === this }) return false
    val action = reply ?: return false
    val input = action.remoteInputs?.firstOrNull { it.allowFreeFormInput } ?: return false
    return runCatching {
        val intent = Intent()
        val result = android.os.Bundle().apply { putCharSequence(input.resultKey, text) }
        RemoteInput.addResultsToIntent(arrayOf(input), intent, result)
        requireNotNull(action.actionIntent).send(context, 0, intent)
    }.isSuccess
}
