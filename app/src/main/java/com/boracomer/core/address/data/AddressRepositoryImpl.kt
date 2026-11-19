package com.boracomer.core.address.data

import com.boracomer.core.address.domain.AddressId
import com.boracomer.core.address.domain.AddressRepository
import com.boracomer.core.address.domain.CoverageStatus
import com.boracomer.core.address.domain.DeliveryAddress
import com.boracomer.core.demo.DemoNetworkSimulator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AddressRepositoryImpl @Inject constructor(
    private val dataSource: AddressPreferencesDataSource,
    private val networkSimulator: DemoNetworkSimulator,
) : AddressRepository {
    override val savedAddresses: Flow<List<DeliveryAddress>> = dataSource.savedAddresses

    override val selectedAddress: Flow<DeliveryAddress?> =
        combine(dataSource.savedAddresses, dataSource.selectedAddressId) { addresses, selectedId ->
            addresses.firstOrNull { it.id.value == selectedId }
        }

    override suspend fun saveAddress(address: DeliveryAddress): Result<DeliveryAddress> =
        runCatching {
            val current = dataSource.savedAddresses.first().toMutableList()
            val index = current.indexOfFirst { it.id == address.id }
            if (index >= 0) {
                current[index] = address
            } else {
                current.add(address)
            }
            dataSource.setSavedAddresses(current)
            address
        }

    override suspend fun selectAddress(addressId: AddressId): Result<DeliveryAddress> =
        runCatching {
            val address = dataSource.savedAddresses.first()
                .firstOrNull { it.id == addressId }
                ?: error("Address not found")
            dataSource.setSelectedAddressId(addressId.value)
            address
        }

    override suspend fun clearSelectedAddress() =
        dataSource.setSelectedAddressId(addressId = null)

    override suspend fun checkCoverage(address: DeliveryAddress): Result<CoverageStatus> =
        runCatching {
            networkSimulator.run {
                CoverageSeed.coverageFor(address)
            }
        }
}
