package com.boracomer.feature.customer.address

import com.boracomer.core.address.domain.CoverageStatus
import com.boracomer.core.address.domain.DeliveryAddress

sealed interface AddressSelectionUiState {
    data object Loading : AddressSelectionUiState

    data class Ready(
        val addresses: List<DeliveryAddress>,
        val selectedAddressId: String?,
        val coverageStatus: CoverageStatus?,
        val isCheckingCoverage: Boolean = false,
        val draftStreet: String = "",
        val draftNumber: String = "",
        val draftNeighborhood: String = "",
        val draftPostalCode: String = "",
        val errorMessage: String? = null,
    ) : AddressSelectionUiState
}
