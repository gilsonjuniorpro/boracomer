package com.boracomer.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navDeepLink
import androidx.navigation.toRoute
import com.boracomer.core.demo.DemoSessionViewModel
import com.boracomer.core.demo.domain.DemoProfile
import com.boracomer.core.order.domain.OrderTrackingDeepLink
import com.boracomer.feature.courier.CourierHubRoute
import com.boracomer.feature.customer.CustomerHubRoute
import com.boracomer.feature.customer.cart.CartRoute
import com.boracomer.feature.customer.checkout.CheckoutRoute
import com.boracomer.feature.customer.menu.MenuItemConfiguratorRoute
import com.boracomer.feature.customer.menu.RestaurantMenuRoute
import com.boracomer.feature.customer.history.OrderHistoryRoute
import com.boracomer.feature.customer.order.OrderConfirmationRoute
import com.boracomer.feature.customer.tracking.OrderTrackingRoute
import com.boracomer.feature.operations.OperationsHubRoute
import com.boracomer.feature.profileselection.ProfileSelectionRoute
import com.boracomer.feature.restaurant.RestaurantHubRoute

@Composable
fun BoraComerNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    sessionViewModel: DemoSessionViewModel = hiltViewModel(),
) {
    val sessionState by sessionViewModel.uiState.collectAsStateWithLifecycle()
    var didRestoreNavigation by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(sessionState.isLoading, sessionState.activeProfile, didRestoreNavigation) {
        if (sessionState.isLoading || didRestoreNavigation) return@LaunchedEffect
        val profile = sessionState.activeProfile ?: return@LaunchedEffect
        navController.navigateToProfileHub(profile)
        didRestoreNavigation = true
    }

    fun navigateToProfile(profile: DemoProfile) {
        didRestoreNavigation = true
        navController.navigateToProfileHub(profile)
    }

    fun switchProfile() {
        sessionViewModel.clearProfile()
        didRestoreNavigation = true
        navController.navigate(ProfileSelectionRoute) {
            popUpTo(ProfileSelectionRoute) {
                inclusive = true
            }
            launchSingleTop = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = ProfileSelectionRoute,
        modifier = modifier,
    ) {
        composable<ProfileSelectionRoute> {
            ProfileSelectionRoute(onProfileChosen = ::navigateToProfile)
        }
        composable<CustomerHubRoute> {
            CustomerHubRoute(
                onSwitchProfile = ::switchProfile,
                onRestaurantClick = { restaurantId ->
                    navController.navigate(RestaurantMenuRoute(restaurantId = restaurantId.value))
                },
                onOpenOrderHistory = { navController.navigate(OrderHistoryRoute) },
            )
        }
        composable<OrderHistoryRoute> {
            OrderHistoryRoute(
                onBack = { navController.popBackStack() },
                onOrderClick = { orderId ->
                    navController.navigate(OrderTrackingRoute(orderId = orderId))
                },
                onOpenCart = { navController.navigate(CartRoute) },
            )
        }
        composable<RestaurantMenuRoute> { entry ->
            val route = entry.toRoute<RestaurantMenuRoute>()
            RestaurantMenuRoute(
                onBack = { navController.popBackStack() },
                onOpenCart = { navController.navigate(CartRoute) },
                onMenuItemClick = { menuItemId ->
                    navController.navigate(
                        MenuItemConfiguratorRoute(
                            restaurantId = route.restaurantId,
                            menuItemId = menuItemId.value,
                        ),
                    )
                },
            )
        }
        composable<MenuItemConfiguratorRoute> {
            MenuItemConfiguratorRoute(
                onBack = { navController.popBackStack() },
                onAdded = {
                    navController.navigate(CartRoute) {
                        popUpTo(CustomerHubRoute)
                    }
                },
            )
        }
        composable<CartRoute> {
            CartRoute(
                onBack = { navController.popBackStack() },
                onCheckout = { navController.navigate(CheckoutRoute) },
            )
        }
        composable<CheckoutRoute> {
            CheckoutRoute(
                onBack = { navController.popBackStack() },
                onOrderPlaced = { orderId ->
                    navController.navigate(OrderConfirmationRoute(orderId = orderId)) {
                        popUpTo(CustomerHubRoute)
                    }
                },
            )
        }
        composable<OrderConfirmationRoute> {
            OrderConfirmationRoute(
                onDone = {
                    navController.navigate(CustomerHubRoute) {
                        popUpTo(CustomerHubRoute) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onTrackOrder = { orderId ->
                    navController.navigate(OrderTrackingRoute(orderId = orderId))
                },
            )
        }
        composable<OrderTrackingRoute>(
            deepLinks = listOf(
                navDeepLink { uriPattern = OrderTrackingDeepLink.URI_PATTERN },
            ),
        ) {
            OrderTrackingRoute(
                onBack = { navController.popBackStack() },
                onDone = {
                    navController.navigate(CustomerHubRoute) {
                        popUpTo(CustomerHubRoute) { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }
        composable<RestaurantHubRoute> {
            RestaurantHubRoute(onSwitchProfile = ::switchProfile)
        }
        composable<CourierHubRoute> {
            CourierHubRoute(onSwitchProfile = ::switchProfile)
        }
        composable<OperationsHubRoute> {
            OperationsHubRoute(onSwitchProfile = ::switchProfile)
        }
    }
}
