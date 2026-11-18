package com.boracomer.feature.customer.address

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boracomer.core.address.domain.AddressId
import com.boracomer.core.address.domain.AddressRepository
import com.boracomer.core.address.domain.CoverageStatus
import com.boracomer.core.address.domain.DeliveryAddress
import com.boracomer.core.demo.DemoClock
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddressSelectionViewModel @Inject constructor(
    private val addressRepository: AddressRepository,
    private val clock: DemoClock,
) : ViewModel() {

    private val draft = MutableStateFlow(DraftAddress())
    private val coverageStatus = MutableStateFlow<CoverageStatus?>(null)
    private val isCheckingCoverage = MutableStateFlow(false)
    private val errorMessage = MutableStateFlow<String?>(null)

    private val addressBlock = combine(
        addressRepository.savedAddresses,
        addressRepository.selectedAddress,
        draft,
    ) { addresses, selected, draftValue ->
        AddressBlock(addresses, selected, draftValue)
    }

    private val statusBlock = combine(
        coverageStatus,
        isCheckingCoverage,
        errorMessage,
    ) { coverage, checking, error ->
        StatusBlock(coverage, checking, error)
    }

    val uiState: StateFlow<AddressSelectionUiState> = combine(addressBlock, statusBlock) { address, status ->
        AddressSelectionUiState.Ready(
            addresses = address.addresses,
            selectedAddressId = address.selected?.id?.value,
            coverageStatus = status.coverage,
            isCheckingCoverage = status.checking,
            draftStreet = address.draft.street,
            draftNumber = address.draft.number,
            draftNeighborhood = address.draft.neighborhood,
            draftPostalCode = address.draft.postalCode,
            errorMessage = status.error,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AddressSelectionUiState.Loading,
    )

    init {
        viewModelScope.launch {
            addressRepository.selectedAddress
                .distinctUntilChangedBy { it?.id?.value }
                .collect { selected ->
                    if (selected == null) {
                        coverageStatus.value = null
                    } else {
                        refreshCoverage(selected)
                    }
                }
        }
    }

    fun onSelectAddress(addressId: String) {
        viewModelScope.launch {
            errorMessage.value = null
            addressRepository.selectAddress(AddressId(addressId))
                .onFailure { errorMessage.value = "Não foi possível selecionar o endereço." }
        }
    }

    fun onDraftStreetChange(value: String) = draft.update { it.copy(street = value) }
    fun onDraftNumberChange(value: String) = draft.update { it.copy(number = value) }
    fun onDraftNeighborhoodChange(value: String) = draft.update { it.copy(neighborhood = value) }
    fun onDraftPostalCodeChange(value: String) = draft.update { it.copy(postalCode = value) }

    fun onSaveManualAddress() {
        viewModelScope.launch {
            val current = draft.value
            if (current.street.isBlank() || current.number.isBlank() ||
                current.neighborhood.isBlank() || current.postalCode.isBlank()
            ) {
                errorMessage.value = "Preencha rua, número, bairro e CEP."
                return@launch
            }
            val address = DeliveryAddress(
                id = AddressId("addr_manual_${clock.nowEpochMillis()}"),
                label = "Manual — ${current.neighborhood}",
                street = current.street.trim(),
                number = current.number.trim(),
                neighborhood = current.neighborhood.trim(),
                city = "São Paulo",
                state = "SP",
                postalCode = current.postalCode.trim(),
                latitude = -23.55,
                longitude = -46.63,
            )
            addressRepository.saveAddress(address)
            addressRepository.selectAddress(address.id)
            draft.value = DraftAddress()
            errorMessage.value = null
        }
    }

    private suspend fun refreshCoverage(address: DeliveryAddress) {
        isCheckingCoverage.value = true
        coverageStatus.value = null
        addressRepository.checkCoverage(address)
            .onSuccess { coverageStatus.value = it }
            .onFailure { errorMessage.value = "Não foi possível verificar a cobertura." }
        isCheckingCoverage.value = false
    }

    private data class DraftAddress(
        val street: String = "",
        val number: String = "",
        val neighborhood: String = "",
        val postalCode: String = "",
    )

    private data class AddressBlock(
        val addresses: List<DeliveryAddress>,
        val selected: DeliveryAddress?,
        val draft: DraftAddress,
    )

    private data class StatusBlock(
        val coverage: CoverageStatus?,
        val checking: Boolean,
        val error: String?,
    )
}
