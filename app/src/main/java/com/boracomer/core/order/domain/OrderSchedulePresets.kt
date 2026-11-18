package com.boracomer.core.order.domain

/**
 * Demo schedule offsets from "now". Zero means deliver/pickup as soon as possible.
 */
object OrderSchedulePresets {
    const val ASAP_MINUTES = 0
    val delayMinutes: List<Int> = listOf(ASAP_MINUTES, 30, 60)

    fun scheduledForEpochMillis(nowEpochMillis: Long, delayMinutes: Int): Long? {
        require(delayMinutes >= 0)
        if (delayMinutes == ASAP_MINUTES) return null
        return nowEpochMillis + delayMinutes * 60_000L
    }
}
