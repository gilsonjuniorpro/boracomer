package com.boracomer.core.order.data

import com.boracomer.core.cart.domain.CartRepository
import com.boracomer.core.checkout.domain.CheckoutRepository
import com.boracomer.core.demo.DemoClock
import com.boracomer.core.demo.DemoNetworkSimulator
import com.boracomer.core.order.domain.OrderId
import com.boracomer.core.order.domain.OrderRepository
import com.boracomer.core.order.domain.OrderStatus
import com.boracomer.core.order.domain.PlaceOrderError
import com.boracomer.core.order.domain.PlacedOrder
import com.boracomer.core.payment.data.PaymentMethodSeed
import com.boracomer.core.payment.domain.PaymentMethodId
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InMemoryOrderRepository @Inject constructor(
    private val checkoutRepository: CheckoutRepository,
    private val cartRepository: CartRepository,
    private val clock: DemoClock,
    private val networkSimulator: DemoNetworkSimulator,
) : OrderRepository {

    private val orders = ConcurrentHashMap<String, PlacedOrder>()
    private val sequence = AtomicLong(0)

    override suspend fun placeOrder(paymentMethodId: PaymentMethodId): Result<PlacedOrder> =
        networkSimulator.run {
            val paymentMethod = PaymentMethodSeed.findById(paymentMethodId)
                ?: return@run Result.failure(PlaceOrderError.InvalidPaymentMethod)

            val quoteResult = checkoutRepository.quote()
            val quote = quoteResult.getOrElse { error ->
                return@run Result.failure(PlaceOrderError.QuoteUnavailable(error))
            }

            val order = PlacedOrder(
                id = OrderId("ord_${sequence.incrementAndGet()}"),
                restaurantId = quote.restaurantId,
                restaurantName = quote.restaurantName,
                addressShortLine = quote.address.shortLine,
                paymentMethodId = paymentMethod.id,
                paymentMethodTitle = paymentMethod.title,
                total = quote.total,
                etaMinutesMin = quote.etaMinutesMin,
                etaMinutesMax = quote.etaMinutesMax,
                placedAtEpochMillis = clock.nowEpochMillis(),
                status = OrderStatus.PLACED,
            )
            orders[order.id.value] = order
            cartRepository.clear()
            Result.success(order)
        }

    override suspend fun getOrder(orderId: OrderId): Result<PlacedOrder> = networkSimulator.run {
        val order = orders[orderId.value]
        if (order == null) {
            Result.failure(NoSuchElementException("Order not found: ${orderId.value}"))
        } else {
            Result.success(order)
        }
    }
}
