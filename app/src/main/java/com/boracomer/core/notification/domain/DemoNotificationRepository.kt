package com.boracomer.core.notification.domain

import kotlinx.coroutines.flow.Flow

interface DemoNotificationRepository {
    fun observeNotifications(): Flow<List<DemoNotification>>

    suspend fun publish(title: String, body: String): DemoNotification

    suspend fun clear()

    suspend fun dismiss(id: DemoNotificationId)
}
