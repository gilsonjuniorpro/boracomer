package com.boracomer.feature.courier.offers

import com.boracomer.core.courier.domain.CourierEarningsCalculator
import com.boracomer.core.courier.domain.CourierEarningsSummary
import com.boracomer.core.order.domain.PlacedOrder

sealed interface CourierOffersUiState {
    data object Loading : CourierOffersUiState

    data class Ready(
        val isOnline: Boolean,
        val offers: List<PlacedOrder>,
        val activeDelivery: PlacedOrder?,
        val earnings: CourierEarningsSummary = CourierEarningsCalculator.summarize(emptyList()),
        val pinDraft: String = "",
        val pinError: Boolean = false,
    ) : CourierOffersUiState
}
