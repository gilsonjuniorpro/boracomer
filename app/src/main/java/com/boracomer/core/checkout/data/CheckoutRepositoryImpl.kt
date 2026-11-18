package com.boracomer.core.checkout.data

import com.boracomer.core.address.domain.AddressRepository
import com.boracomer.core.address.domain.CoverageFeesRepository
import com.boracomer.core.cart.domain.CartRepository
import com.boracomer.core.checkout.domain.CheckoutQuote
import com.boracomer.core.checkout.domain.CheckoutRepository
import com.boracomer.core.demo.DemoNetworkSimulator
import com.boracomer.core.order.domain.OrderFulfillment
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CheckoutRepositoryImpl @Inject constructor(
    private val cartRepository: CartRepository,
    private val addressRepository: AddressRepository,
    private val coverageFeesRepository: CoverageFeesRepository,
    private val networkSimulator: DemoNetworkSimulator,
) : CheckoutRepository {

    override suspend fun quote(
        fulfillment: OrderFulfillment,
    ): Result<CheckoutQuote> = networkSimulator.run {
        val cart = cartRepository.cart.first()
        val address = addressRepository.selectedAddress.first()
        val coverage = if (address == null) {
            null
        } else {
            addressRepository.checkCoverage(address).getOrNull()
        }
        val fees = coverageFeesRepository.fees.first()
        CheckoutQuoteCalculator.build(
            cart = cart,
            address = address,
            coverage = coverage,
            fulfillment = fulfillment,
            deliveryFeeMinor = fees.deliveryFeeMinor,
            serviceFeeMinor = fees.serviceFeeMinor,
        )
    }
}
