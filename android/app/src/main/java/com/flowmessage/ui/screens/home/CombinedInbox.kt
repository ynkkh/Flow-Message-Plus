package com.flowmessage.ui.screens.home

internal enum class ChannelFilter { ALL, SMS, WHATSAPP }

internal fun <T> mergeInbox(
    filter: ChannelFilter,
    sms: List<T>,
    whatsapp: List<T>,
    pinned: (T) -> Boolean,
    time: (T) -> Long
): List<T> {
    if (filter == ChannelFilter.SMS || (filter == ChannelFilter.ALL && whatsapp.isEmpty())) return sms
    if (filter == ChannelFilter.WHATSAPP) return whatsapp.sortedByDescending(time)
    return (sms + whatsapp).sortedWith(compareByDescending(pinned).thenByDescending(time))
}
