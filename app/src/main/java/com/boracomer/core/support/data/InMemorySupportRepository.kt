package com.boracomer.core.support.data

import com.boracomer.core.demo.DemoClock
import com.boracomer.core.demo.DemoNetworkSimulator
import com.boracomer.core.order.domain.OrderId
import com.boracomer.core.support.domain.OpenSupportTicketError
import com.boracomer.core.support.domain.ResolveSupportTicketError
import com.boracomer.core.support.domain.SupportIssueType
import com.boracomer.core.support.domain.SupportRepository
import com.boracomer.core.support.domain.SupportTicket
import com.boracomer.core.support.domain.SupportTicketId
import com.boracomer.core.support.domain.SupportTicketStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.util.concurrent.atomic.AtomicLong
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InMemorySupportRepository @Inject constructor(
    private val clock: DemoClock,
    private val networkSimulator: DemoNetworkSimulator,
) : SupportRepository {

    private val ticketsState = MutableStateFlow<Map<String, SupportTicket>>(emptyMap())
    private val sequence = AtomicLong(0)

    override suspend fun openTicket(
        orderId: OrderId,
        issueType: SupportIssueType,
    ): Result<SupportTicket> = networkSimulator.run {
        val hasOpen = ticketsState.value.values.any {
            it.orderId == orderId && it.status == SupportTicketStatus.OPEN
        }
        if (hasOpen) {
            return@run Result.failure(OpenSupportTicketError.AlreadyOpen)
        }
        val ticket = SupportTicket(
            id = SupportTicketId("sup_${sequence.incrementAndGet()}"),
            orderId = orderId,
            issueType = issueType,
            status = SupportTicketStatus.OPEN,
            createdAtEpochMillis = clock.nowEpochMillis(),
        )
        ticketsState.update { it + (ticket.id.value to ticket) }
        Result.success(ticket)
    }

    override suspend fun resolveTicket(ticketId: SupportTicketId): Result<SupportTicket> =
        networkSimulator.run {
            val current = ticketsState.value[ticketId.value]
                ?: return@run Result.failure(ResolveSupportTicketError.NotFound)
            if (current.status == SupportTicketStatus.RESOLVED) {
                return@run Result.failure(ResolveSupportTicketError.AlreadyResolved)
            }
            val resolved = current.copy(status = SupportTicketStatus.RESOLVED)
            ticketsState.update { it + (resolved.id.value to resolved) }
            Result.success(resolved)
        }

    override fun observeTicketsForOrder(orderId: OrderId): Flow<List<SupportTicket>> =
        ticketsState.asStateFlow().map { tickets ->
            tickets.values
                .filter { it.orderId == orderId }
                .sortedByDescending { it.createdAtEpochMillis }
        }

    override fun observeTickets(): Flow<List<SupportTicket>> =
        ticketsState.asStateFlow().map { tickets ->
            tickets.values.sortedByDescending { it.createdAtEpochMillis }
        }

    override suspend fun clearAll() {
        ticketsState.value = emptyMap()
        sequence.set(0)
    }
}
