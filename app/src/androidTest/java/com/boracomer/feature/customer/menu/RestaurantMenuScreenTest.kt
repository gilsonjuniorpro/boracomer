package com.boracomer.feature.customer.menu

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.boracomer.core.catalog.domain.FulfillmentMode
import com.boracomer.core.catalog.domain.MenuCategory
import com.boracomer.core.catalog.domain.MenuItem
import com.boracomer.core.catalog.domain.MenuItemId
import com.boracomer.core.catalog.domain.RestaurantAvailability
import com.boracomer.core.catalog.domain.RestaurantId
import com.boracomer.core.catalog.domain.RestaurantMenu
import com.boracomer.core.catalog.domain.RestaurantSummary
import com.boracomer.core.money.Money
import com.boracomer.ui.theme.BoraComerTheme
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RestaurantMenuScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun successState_showsMenuItemAndCartAction() {
        composeRule.setContent {
            BoraComerTheme {
                RestaurantMenuScreen(
                    uiState = successState(),
                    onRetry = {},
                    onBack = {},
                    onOpenCart = {},
                    onMenuItemClick = {},
                    onQueryChange = {},
                    onToggleExcludedAllergen = {},
                )
            }
        }

        composeRule.onNodeWithText("Boteco Demo").assertIsDisplayed()
        composeRule.onNodeWithText("Bolinho").assertIsDisplayed()
        composeRule.onNodeWithText("Carrinho").assertIsDisplayed()
    }

    @Test
    fun menuItemClick_invokesCallback() {
        var clicked: MenuItemId? = null
        composeRule.setContent {
            BoraComerTheme {
                RestaurantMenuScreen(
                    uiState = successState(),
                    onRetry = {},
                    onBack = {},
                    onOpenCart = {},
                    onMenuItemClick = { clicked = it },
                    onQueryChange = {},
                    onToggleExcludedAllergen = {},
                )
            }
        }

        composeRule.onNodeWithText("Bolinho").performClick()
        assertThat(clicked).isEqualTo(MenuItemId("itm_bolinho"))
    }

    @Test
    fun errorState_showsMessageAndRetry() {
        var retried = false
        composeRule.setContent {
            BoraComerTheme {
                RestaurantMenuScreen(
                    uiState = RestaurantMenuUiState.Error(
                        reason = RestaurantMenuErrorReason.UNAVAILABLE,
                        canRetry = true,
                    ),
                    onRetry = { retried = true },
                    onBack = {},
                    onOpenCart = {},
                    onMenuItemClick = {},
                    onQueryChange = {},
                    onToggleExcludedAllergen = {},
                )
            }
        }

        composeRule.onNodeWithText("Cardápio indisponível no momento.").assertIsDisplayed()
        composeRule.onNodeWithText("Tentar de novo").performClick()
        assertThat(retried).isTrue()
    }

    private fun successState(): RestaurantMenuUiState.Success {
        val restaurant = RestaurantSummary(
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
        val menu = RestaurantMenu(
            restaurantId = restaurant.id,
            categories = listOf(
                MenuCategory(
                    id = "cat_petiscos",
                    name = "Petiscos",
                    items = listOf(
                        MenuItem(
                            id = MenuItemId("itm_bolinho"),
                            name = "Bolinho",
                            description = "Crocante",
                            basePrice = Money.brl(2_000),
                            available = true,
                            allergens = emptyList(),
                            photoUrl = null,
                            modifierGroups = emptyList(),
                        ),
                    ),
                ),
            ),
        )
        return RestaurantMenuUiState.Success(restaurant = restaurant, menu = menu)
    }
}
