package com.boracomer.core.notification.data

import com.boracomer.core.demo.DemoClock
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test

class InMemoryDemoNotificationRepositoryTest {

    private val clock = DemoClock { 1_700_000_002_000L }

    @Test
    fun publish_prependsAndClearEmptiesFeed() = runTest {
        val repository = InMemoryDemoNotificationRepository(clock)

        val first = repository.publish(title = "Pedido confirmado", body = "ord_1")
        val second = repository.publish(title = "Status atualizado", body = "PREPARING")

        assertThat(repository.observeNotifications().first().map { it.id })
            .containsExactly(second.id, first.id)
            .inOrder()

        repository.clear()
        assertThat(repository.observeNotifications().first()).isEmpty()
    }

    @Test
    fun publish_keepsOnlyMaxNotifications() = runTest {
        val repository = InMemoryDemoNotificationRepository(clock)
        repeat(InMemoryDemoNotificationRepository.MAX_NOTIFICATIONS + 5) { index ->
            repository.publish(title = "n$index", body = "body")
        }

        assertThat(repository.observeNotifications().first()).hasSize(
            InMemoryDemoNotificationRepository.MAX_NOTIFICATIONS,
        )
    }
}
