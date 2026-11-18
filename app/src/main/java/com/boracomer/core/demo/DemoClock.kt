package com.boracomer.core.demo

fun interface DemoClock {
    fun nowEpochMillis(): Long
}

class SystemDemoClock : DemoClock {
    override fun nowEpochMillis(): Long = System.currentTimeMillis()
}
