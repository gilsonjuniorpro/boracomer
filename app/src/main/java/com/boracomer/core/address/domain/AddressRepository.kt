package com.boracomer.core.address.domain

import kotlinx.coroutines.flow.Flow

interface AddressRepository {
    val savedAddresses: Flow<List<DeliveryAddress>>

    val selectedAddress: Flow<DeliveryAddress?>

    suspend fun saveAddress(address: DeliveryAddress): Result<DeliveryAddress>

    suspend fun selectAddress(addressId: AddressId): Result<DeliveryAddress>

    suspend fun clearSelectedAddress()

    suspend fun checkCoverage(address: DeliveryAddress): Result<CoverageStatus>
}
