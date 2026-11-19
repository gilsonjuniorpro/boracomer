package com.boracomer.feature.customer.cart

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.boracomer.core.cart.domain.Cart
import com.boracomer.core.cart.domain.CartLine
import com.boracomer.core.cart.domain.CartLineId
import com.boracomer.core.catalog.domain.MenuItemId
import com.boracomer.core.catalog.domain.RestaurantId
import com.boracomer.core.money.Money
import com.boracomer.ui.theme.BoraComerTheme
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CartScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun emptyCart_showsEmptyMessage() {
        composeRule.setContent {
            BoraComerTheme {
                CartScreen(
                    uiState = CartUiState.Content(
                        cart = Cart(restaurantId = null, restaurantName = null, lines = emptyList()),
                    ),
                    onBack = {},
                    onCheckout = {},
                    onIncreaseQuantity = {},
                    onDecreaseQuantity = {},
                    onNotesChange = { _, _ -> },
                    onRemoveLine = {},
                    onClearCart = {},
                )
            }
        }

        composeRule.onNodeWithText("Seu carrinho").assertIsDisplayed()
        composeRule.onNodeWithText("Seu carrinho está vazio.").assertIsDisplayed()
    }

    @Test
    fun filledCart_checkoutClick_invokesCallback() {
        var checkout = false
        composeRule.setContent {
            BoraComerTheme {
                CartScreen(
                    uiState = CartUiState.Content(cart = sampleCart()),
                    onBack = {},
                    onCheckout = { checkout = true },
                    onIncreaseQuantity = {},
                    onDecreaseQuantity = {},
                    onNotesChange = { _, _ -> },
                    onRemoveLine = {},
                    onClearCart = {},
                )
            }
        }

        composeRule.onNodeWithText("Bolinho").assertIsDisplayed()
        composeRule.onNodeWithText("Ir para o checkout").performClick()
        assertThat(checkout).isTrue()
    }

    @Test
    fun clearCart_invokesCallback() {
        var cleared = false
        composeRule.setContent {
            BoraComerTheme {
                CartScreen(
                    uiState = CartUiState.Content(cart = sampleCart()),
                    onBack = {},
                    onCheckout = {},
                    onIncreaseQuantity = {},
                    onDecreaseQuantity = {},
                    onNotesChange = { _, _ -> },
                    onRemoveLine = {},
                    onClearCart = { cleared = true },
                )
            }
        }

        composeRule.onNodeWithText("Limpar carrinho").performClick()
        assertThat(cleared).isTrue()
    }

    @Test
    fun increaseQuantity_invokesCallback() {
        var increased: CartLineId? = null
        composeRule.setContent {
            BoraComerTheme {
                CartScreen(
                    uiState = CartUiState.Content(cart = sampleCart()),
                    onBack = {},
                    onCheckout = {},
                    onIncreaseQuantity = { increased = it },
                    onDecreaseQuantity = {},
                    onNotesChange = { _, _ -> },
                    onRemoveLine = {},
                    onClearCart = {},
                )
            }
        }

        composeRule.onNodeWithText("+").performClick()
        assertThat(increased).isEqualTo(CartLineId("line_1"))
    }

    @Test
    fun removeLine_invokesCallback() {
        var removed: CartLineId? = null
        composeRule.setContent {
            BoraComerTheme {
                CartScreen(
                    uiState = CartUiState.Content(cart = sampleCart()),
                    onBack = {},
                    onCheckout = {},
                    onIncreaseQuantity = {},
                    onDecreaseQuantity = {},
                    onNotesChange = { _, _ -> },
                    onRemoveLine = { removed = it },
                    onClearCart = {},
                )
            }
        }

        composeRule.onNodeWithText("Remover").performClick()
        assertThat(removed).isEqualTo(CartLineId("line_1"))
    }


    @Test
    fun emptyCart_showsPresentationSupportingCopy() {
        composeRule.setContent {
            BoraComerTheme {
                CartScreen(
                    uiState = CartUiState.Content(
                        cart = Cart(restaurantId = null, restaurantName = null, lines = emptyList()),
                    ),
                    onBack = {},
                    onCheckout = {},
                    onIncreaseQuantity = {},
                    onDecreaseQuantity = {},
                    onNotesChange = { _, _ -> },
                    onRemoveLine = {},
                    onClearCart = {},
                )
            }
        }

        composeRule.onNodeWithText("Volte ao catálogo", substring = true).assertIsDisplayed()
    }

    private fun sampleCart() = Cart(
        restaurantId = RestaurantId("rst_demo"),
        restaurantName = "Boteco Demo",
        lines = listOf(
            CartLine(
                id = CartLineId("line_1"),
                menuItemId = MenuItemId("itm_1"),
                name = "Bolinho",
                unitPrice = Money.brl(2_000),
                quantity = 1,
                notes = "",
                selectedModifiers = emptyList(),
            ),
        ),
    )
}
