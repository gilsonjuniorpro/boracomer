package com.boracomer.core.navigation

import androidx.navigation.NavController
import com.boracomer.core.demo.domain.DemoProfile
import kotlinx.serialization.Serializable

@Serializable
data object ProfileSelectionRoute

@Serializable
data object CustomerHubRoute

@Serializable
data object RestaurantHubRoute

@Serializable
data object CourierHubRoute

@Serializable
data object OperationsHubRoute

@Serializable
data class RestaurantMenuRoute(val restaurantId: String)

@Serializable
data class MenuItemConfiguratorRoute(
    val restaurantId: String,
    val menuItemId: String,
)

@Serializable
data object CartRoute

@Serializable
data object CheckoutRoute

@Serializable
data class OrderConfirmationRoute(val orderId: String)

@Serializable
data class OrderTrackingRoute(val orderId: String)

@Serializable
data object OrderHistoryRoute

fun NavController.navigateToProfileHub(profile: DemoProfile) {
    when (profile) {
        DemoProfile.CUSTOMER -> navigate(CustomerHubRoute) { launchSingleTop = true }
        DemoProfile.RESTAURANT -> navigate(RestaurantHubRoute) { launchSingleTop = true }
        DemoProfile.COURIER -> navigate(CourierHubRoute) { launchSingleTop = true }
        DemoProfile.OPERATIONS -> navigate(OperationsHubRoute) { launchSingleTop = true }
    }
}
