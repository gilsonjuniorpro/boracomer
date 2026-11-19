package com.boracomer.core.support.data

import com.boracomer.core.demo.DemoClock
import com.boracomer.core.demo.DemoNetworkSimulator
import com.boracomer.core.order.domain.OrderId
import com.boracomer.core.support.domain.OpenSupportTicketError
import com.boracomer.core.support.domain.ResolveSupportTicketError
import com.boracomer.core.support.domain.SupportIssueType
import com.boracomer.core.support.domain.SupportTicketId
import com.boracomer.core.support.domain.SupportTicketStatus
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test

class InMemorySupportRepositoryTest {

    private val clock = DemoClock { 1_700_000_000_900L }
    private val network = DemoNetworkSimulator().apply { latencyMillis = 0 }

    @Test
    fun openTicket_persistsOpenTicketForOrder() = runTest {
        val repository = InMemorySupportRepository(clock, network)
        val orderId = OrderId("ord_1")

        val ticket = repository.openTicket(orderId, SupportIssueType.DELAY).getOrThrow()

        assertThat(ticket.status).isEqualTo(SupportTicketStatus.OPEN)
        assertThat(ticket.issueType).isEqualTo(SupportIssueType.DELAY)
        assertThat(repository.observeTicketsForOrder(orderId).first()).containsExactly(ticket)
        assertThat(repository.observeTickets().first()).containsExactly(ticket)
    }

    @Test
    fun openTicket_rejectsSecondOpenTicketForSameOrder() = runTest {
        val repository = InMemorySupportRepository(clock, network)
        val orderId = OrderId("ord_1")
        repository.openTicket(orderId, SupportIssueType.DELAY).getOrThrow()

        val result = repository.openTicket(orderId, SupportIssueType.MISSING_ITEM)

        assertThat(result.exceptionOrNull()).isEqualTo(OpenSupportTicketError.AlreadyOpen)
    }

    @Test
    fun resolveTicket_marksOpenTicketResolved() = runTest {
        val repository = InMemorySupportRepository(clock, network)
        val ticket = repository.openTicket(OrderId("ord_1"), SupportIssueType.DELAY).getOrThrow()

        val resolved = repository.resolveTicket(ticket.id).getOrThrow()

        assertThat(resolved.status).isEqualTo(SupportTicketStatus.RESOLVED)
        assertThat(repository.observeTickets().first().single().status)
            .isEqualTo(SupportTicketStatus.RESOLVED)
    }

    @Test
    fun resolveTicket_rejectsUnknownAndAlreadyResolved() = runTest {
        val repository = InMemorySupportRepository(clock, network)
        val ticket = repository.openTicket(OrderId("ord_1"), SupportIssueType.DELAY).getOrThrow()
        repository.resolveTicket(ticket.id).getOrThrow()

        assertThat(repository.resolveTicket(SupportTicketId("sup_missing")).exceptionOrNull())
            .isEqualTo(ResolveSupportTicketError.NotFound)
        assertThat(repository.resolveTicket(ticket.id).exceptionOrNull())
            .isEqualTo(ResolveSupportTicketError.AlreadyResolved)
    }

    @Test
    fun clearAll_wipesTickets() = runTest {
        val repository = InMemorySupportRepository(clock, network)
        repository.openTicket(OrderId("ord_1"), SupportIssueType.DELAY).getOrThrow()

        repository.clearAll()

        assertThat(repository.observeTickets().first()).isEmpty()
    }

}
