package com.boracomer.feature.customer.restaurants

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.boracomer.core.catalog.domain.FulfillmentMode
import com.boracomer.core.catalog.domain.RestaurantAvailability
import com.boracomer.core.catalog.domain.RestaurantId
import com.boracomer.core.catalog.domain.RestaurantSummary
import com.boracomer.core.money.Money
import com.boracomer.ui.theme.BoraComerTheme
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RestaurantListScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun successState_showsRestaurantName() {
        composeRule.setContent {
            BoraComerTheme {
                RestaurantListScreen(
                    uiState = RestaurantListUiState.Success(
                        restaurants = listOf(sampleRestaurant()),
                    ),
                    onRetry = {},
                    onSwitchProfile = {},
                    onRestaurantClick = {},
                    onChangeAddress = {},
                    onOpenOrderHistory = {},
                    selectedAddressLabel = "Rua Direita, 100 — Centro",
                    onQueryChange = {},
                    onCuisineSelected = {},
                    onMaxPriceTierSelected = {},
                    onMaxEtaMinutesSelected = {},
                    onClearFilters = {},
                    onFavoritesOnlyChanged = {},
                    onToggleFavorite = {},
                )
            }
        }

        composeRule.onNodeWithText("Restaurantes perto de você").assertIsDisplayed()
        composeRule.onNodeWithText("Boteco Demo").assertIsDisplayed()
    }

    @Test
    fun restaurantClick_invokesCallback() {
        var clicked: RestaurantId? = null
        composeRule.setContent {
            BoraComerTheme {
                RestaurantListScreen(
                    uiState = RestaurantListUiState.Success(
                        restaurants = listOf(sampleRestaurant()),
                    ),
                    onRetry = {},
                    onSwitchProfile = {},
                    onRestaurantClick = { clicked = it },
                    onChangeAddress = {},
                    onOpenOrderHistory = {},
                    selectedAddressLabel = null,
                    onQueryChange = {},
                    onCuisineSelected = {},
                    onMaxPriceTierSelected = {},
                    onMaxEtaMinutesSelected = {},
                    onClearFilters = {},
                    onFavoritesOnlyChanged = {},
                    onToggleFavorite = {},
                )
            }
        }

        composeRule.onNodeWithText("Boteco Demo").performClick()
        assertThat(clicked).isEqualTo(RestaurantId("rst_demo"))
    }

    @Test
    fun emptyState_showsEmptyMessage() {
        composeRule.setContent {
            BoraComerTheme {
                RestaurantListScreen(
                    uiState = RestaurantListUiState.Empty,
                    onRetry = {},
                    onSwitchProfile = {},
                    onRestaurantClick = {},
                    onChangeAddress = {},
                    onOpenOrderHistory = {},
                    selectedAddressLabel = null,
                    onQueryChange = {},
                    onCuisineSelected = {},
                    onMaxPriceTierSelected = {},
                    onMaxEtaMinutesSelected = {},
                    onClearFilters = {},
                    onFavoritesOnlyChanged = {},
                    onToggleFavorite = {},
                )
            }
        }

        composeRule.onNodeWithText("Nenhum restaurante disponível nesta área de demonstração.").assertIsDisplayed()
    }

    private fun sampleRestaurant() = RestaurantSummary(
        id = RestaurantId("rst_demo"),
        name = "Boteco Demo",
        cuisine = "Brasileira",
        availability = RestaurantAvailability.OPEN,
        fulfillmentMode = FulfillmentMode.DELIVERY,
        etaMinutesMin = 25,
        etaMinutesMax = 40,
        deliveryFee = Money.brl(799),
        priceTier = 2,
    )
}
