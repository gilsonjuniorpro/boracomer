package com.boracomer.feature.courier.offers

import com.boracomer.core.order.domain.PlacedOrder

sealed interface CourierOffersUiState {
    data object Loading : CourierOffersUiState

    data class Ready(
        val isOnline: Boolean,
        val offers: List<PlacedOrder>,
        val activeDelivery: PlacedOrder?,
        val pinDraft: String = "",
        val pinError: Boolean = false,
    ) : CourierOffersUiState
}
