package com.boracomer.core.notification.domain

data class DemoNotificationId(val value: String) {
    init {
        require(value.isNotBlank())
    }
}

data class DemoNotification(
    val id: DemoNotificationId,
    val title: String,
    val body: String,
    val createdAtEpochMillis: Long,
) {
    init {
        require(title.isNotBlank())
        require(body.isNotBlank())
        require(createdAtEpochMillis > 0)
    }
}
