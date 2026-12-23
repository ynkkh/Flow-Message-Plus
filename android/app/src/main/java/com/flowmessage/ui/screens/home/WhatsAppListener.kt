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
    }

    override fun onListenerConnected() {
        online.value = true
        current.value = activeNotifications.orEmpty().mapNotNull { parse(it) }
    }

    override fun onListenerDisconnected() {
        current.value = emptyList()
        online.value = false
    }

    override fun onDestroy() {
        onListenerDisconnected()
        super.onDestroy()
    }

    private fun parse(s: StatusBarNotification): Notice? {
        if (s.packageName != "com.whatsapp" || s.user != android.os.Process.myUserHandle()) return null
        val n = s.notification
        if (n.category != Notification.CATEGORY_MESSAGE ||
            n.flags and Notification.FLAG_GROUP_SUMMARY != 0) return null
        val title = n.extras.getCharSequence(Notification.EXTRA_TITLE)?.toString() ?: return null
        val body = n.extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: return null
        val reply = n.actions?.firstOrNull { action ->
            action.actionIntent?.creatorPackage == s.packageName &&
                action.remoteInputs?.any { it.allowFreeFormInput } == true
        }
        return Notice(s.key, title, body, s.postTime, reply)
    }

    override fun onNotificationPosted(s: StatusBarNotification) {
        if (s.packageName != "com.whatsapp") return
        current.value = current.value.filterNot { it.key == s.key } + listOfNotNull(parse(s))
    }

    override fun onNotificationRemoved(s: StatusBarNotification) {
        if (s.packageName == "com.whatsapp") current.value = current.value.filterNot { it.key == s.key }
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
