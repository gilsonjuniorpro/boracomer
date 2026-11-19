package com.boracomer.core.support.domain

import com.boracomer.core.order.domain.OrderId
import kotlinx.coroutines.flow.Flow

interface SupportRepository {
    suspend fun openTicket(orderId: OrderId, issueType: SupportIssueType): Result<SupportTicket>

    suspend fun resolveTicket(ticketId: SupportTicketId): Result<SupportTicket>

    fun observeTicketsForOrder(orderId: OrderId): Flow<List<SupportTicket>>

    fun observeTickets(): Flow<List<SupportTicket>>

    /** Wipes in-memory demo support tickets for a clean presentation restart. */
    suspend fun clearAll()
}
