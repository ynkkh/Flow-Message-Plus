package com.flowmessage.ui.screens.home
class CombinedInboxTest {
    @org.junit.Test fun filtersAndPinOrder() {
        fun checkFilter(channel: ChannelFilter, expected: List<Int>, wa: List<Int> = listOf(2, 4)) {
            check(mergeInbox(channel, listOf(1,3), wa, { it == 1 }, { it.toLong() }) == expected)
        }
        checkFilter(ChannelFilter.ALL,listOf(1,4,3,2))
        checkFilter(ChannelFilter.WHATSAPP,listOf(4,2))
        checkFilter(ChannelFilter.SMS,listOf(1,3))
        checkFilter(ChannelFilter.ALL,listOf(1,3), emptyList())
        checkFilter(ChannelFilter.WHATSAPP,emptyList(), emptyList())
    }
}
