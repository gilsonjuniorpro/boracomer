package com.boracomer.core.support.domain

import com.boracomer.core.order.domain.OrderId

data class SupportTicketId(val value: String) {
    init {
        require(value.isNotBlank())
    }
}

enum class SupportIssueType {
    DELAY,
    MISSING_ITEM,
    WRONG_ORDER,
    DELIVERY_PROBLEM,
}

enum class SupportTicketStatus {
    OPEN,
    RESOLVED,
}

data class SupportTicket(
    val id: SupportTicketId,
    val orderId: OrderId,
    val issueType: SupportIssueType,
    val status: SupportTicketStatus,
    val createdAtEpochMillis: Long,
) {
    init {
        require(createdAtEpochMillis > 0)
    }
}

sealed class OpenSupportTicketError : Exception() {
    data object BlankIssue : OpenSupportTicketError() {
        private fun readResolve(): Any = BlankIssue
    }

    data object AlreadyOpen : OpenSupportTicketError() {
        private fun readResolve(): Any = AlreadyOpen
    }
}

sealed class ResolveSupportTicketError : Exception() {
    data object NotFound : ResolveSupportTicketError() {
        private fun readResolve(): Any = NotFound
    }

    data object AlreadyResolved : ResolveSupportTicketError() {
        private fun readResolve(): Any = AlreadyResolved
    }
}

object SupportIssueTypes {
    val presets: List<SupportIssueType> = SupportIssueType.entries
}
