package com.boracomer.core.demo

import com.boracomer.core.address.domain.AddressRepository
import com.boracomer.core.cart.domain.CartRepository
import com.boracomer.core.catalog.domain.FavoriteRestaurantsRepository
import com.boracomer.core.courier.domain.CourierAvailabilityRepository
import com.boracomer.core.demo.domain.DemoResetGateway
import com.boracomer.core.demo.domain.DemoSessionRepository
import com.boracomer.core.notification.domain.DemoNotificationRepository
import com.boracomer.core.order.domain.OrderRepository
import com.boracomer.core.restaurant.domain.RestaurantStoreRepository
import com.boracomer.core.support.domain.SupportRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Clears persisted demo session state so a live presentation can restart from a clean slate.
 */
@Singleton
class DemoResetInteractor @Inject constructor(
    private val cartRepository: CartRepository,
    private val favoriteRestaurantsRepository: FavoriteRestaurantsRepository,
    private val orderRepository: OrderRepository,
    private val notificationRepository: DemoNotificationRepository,
    private val addressRepository: AddressRepository,
    private val demoSessionRepository: DemoSessionRepository,
    private val courierAvailabilityRepository: CourierAvailabilityRepository,
    private val restaurantStoreRepository: RestaurantStoreRepository,
    private val supportRepository: SupportRepository,
) : DemoResetGateway {
    override suspend fun reset() {
        cartRepository.clear()
        favoriteRestaurantsRepository.clearFavorites()
        orderRepository.clearAll()
        notificationRepository.clear()
        supportRepository.clearAll()
        addressRepository.clearSelectedAddress()
        courierAvailabilityRepository.setOnline(false)
        restaurantStoreRepository.resetToDefaultManagedRestaurant()
        demoSessionRepository.clearProfile()
    }
}
