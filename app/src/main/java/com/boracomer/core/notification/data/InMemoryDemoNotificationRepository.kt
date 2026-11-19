package com.boracomer.core.notification.data

import com.boracomer.core.demo.DemoClock
import com.boracomer.core.notification.domain.DemoNotification
import com.boracomer.core.notification.domain.DemoNotificationId
import com.boracomer.core.notification.domain.DemoNotificationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.concurrent.atomic.AtomicLong
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InMemoryDemoNotificationRepository @Inject constructor(
    private val clock: DemoClock,
) : DemoNotificationRepository {

    private val notificationsState = MutableStateFlow<List<DemoNotification>>(emptyList())
    private val sequence = AtomicLong(0)

    override fun observeNotifications(): Flow<List<DemoNotification>> =
        notificationsState.asStateFlow()

    override suspend fun publish(title: String, body: String): DemoNotification {
        val notification = DemoNotification(
            id = DemoNotificationId("ntf_${sequence.incrementAndGet()}"),
            title = title.trim(),
            body = body.trim(),
            createdAtEpochMillis = clock.nowEpochMillis(),
        )
        notificationsState.update { current ->
            (listOf(notification) + current).take(MAX_NOTIFICATIONS)
        }
        return notification
    }

    override suspend fun clear() {
        notificationsState.value = emptyList()
    }

    override suspend fun dismiss(id: DemoNotificationId) {
        notificationsState.update { current -> current.filterNot { it.id == id } }
    }

    companion object {
        const val MAX_NOTIFICATIONS = 20
    }
}
