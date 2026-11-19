package com.boracomer.feature.customer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boracomer.core.address.domain.AddressRepository
import com.boracomer.core.address.domain.CoverageStatus
import com.boracomer.core.address.domain.DeliveryAddress
import com.boracomer.core.notification.domain.DemoNotification
import com.boracomer.core.notification.domain.DemoNotificationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CustomerHomeUiState(
    val selectedAddress: DeliveryAddress? = null,
    val coverageStatus: CoverageStatus? = null,
    val latestNotification: DemoNotification? = null,
    val isLoading: Boolean = true,
)

@HiltViewModel
class CustomerHomeViewModel @Inject constructor(
    private val addressRepository: AddressRepository,
    private val notificationRepository: DemoNotificationRepository,
) : ViewModel() {

    private val coverage = kotlinx.coroutines.flow.MutableStateFlow<CoverageStatus?>(null)

    val uiState: StateFlow<CustomerHomeUiState> = combine(
        addressRepository.selectedAddress,
        coverage,
        notificationRepository.observeNotifications(),
    ) { selected, coverageStatus, notifications ->
        CustomerHomeUiState(
            selectedAddress = selected,
            coverageStatus = coverageStatus,
            latestNotification = notifications.firstOrNull(),
            isLoading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CustomerHomeUiState(),
    )

    init {
        viewModelScope.launch {
            addressRepository.selectedAddress
                .distinctUntilChangedBy { it?.id?.value }
                .collect { selected ->
                    if (selected == null) {
                        coverage.value = null
                    } else {
                        coverage.value = addressRepository.checkCoverage(selected).getOrNull()
                    }
                }
        }
    }

    fun onClearNotifications() {
        viewModelScope.launch {
            notificationRepository.clear()
        }
    }
}
