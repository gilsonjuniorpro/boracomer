package com.boracomer.feature.customer.checkout

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.boracomer.core.address.data.CoverageSeed
import com.boracomer.core.cart.domain.CartLine
import com.boracomer.core.cart.domain.CartLineId
import com.boracomer.core.catalog.domain.MenuItemId
import com.boracomer.core.catalog.domain.RestaurantId
import com.boracomer.core.checkout.domain.CheckoutQuote
import com.boracomer.core.money.Money
import com.boracomer.core.order.domain.OrderFulfillment
import com.boracomer.core.payment.data.PaymentMethodSeed
import com.boracomer.ui.theme.BoraComerTheme
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CheckoutScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun blockedEmptyCart_showsMessage() {
        composeRule.setContent {
            BoraComerTheme {
                CheckoutScreen(
                    uiState = CheckoutUiState.Blocked(CheckoutBlockedReason.EMPTY_CART),
                    onBack = {},
                    onRetry = {},
                    onSelectFulfillment = {},
                    onSelectScheduleDelay = {},
                    onSelectPaymentMethod = {},
                    onDeliveryInstructionsChange = {},
                    onSelectTip = {},
                    onPromoDraftChange = {},
                    onApplyPromo = {},
                    onPlaceOrder = {},
                )
            }
        }

        composeRule.onNodeWithText("Resumo do pedido").assertIsDisplayed()
        composeRule.onNodeWithText("Adicione itens ao carrinho para ver a cotação.").assertIsDisplayed()
    }

    @Test
    fun readyState_placeOrderClick_invokesCallback() {
        var placed = false
        val payment = PaymentMethodSeed.defaultSelection()
        composeRule.setContent {
            BoraComerTheme {
                CheckoutScreen(
                    uiState = CheckoutUiState.Ready(
                        quote = sampleQuote(),
                        paymentMethods = PaymentMethodSeed.methods,
                        selectedPaymentMethodId = payment.id,
                    ),
                    onBack = {},
                    onRetry = {},
                    onSelectFulfillment = {},
                    onSelectScheduleDelay = {},
                    onSelectPaymentMethod = {},
                    onDeliveryInstructionsChange = {},
                    onSelectTip = {},
                    onPromoDraftChange = {},
                    onApplyPromo = {},
                    onPlaceOrder = { placed = true },
                )
            }
        }

        composeRule.onNodeWithText("Confirmar pedido").performClick()
        assertThat(placed).isTrue()
    }

    @Test
    fun failureState_retryInvokesCallback() {
        var retried = false
        composeRule.setContent {
            BoraComerTheme {
                CheckoutScreen(
                    uiState = CheckoutUiState.Failure,
                    onBack = {},
                    onRetry = { retried = true },
                    onSelectFulfillment = {},
                    onSelectScheduleDelay = {},
                    onSelectPaymentMethod = {},
                    onDeliveryInstructionsChange = {},
                    onSelectTip = {},
                    onPromoDraftChange = {},
                    onApplyPromo = {},
                    onPlaceOrder = {},
                )
            }
        }

        composeRule.onNodeWithText("Não foi possível calcular a cotação do pedido.").assertIsDisplayed()
        composeRule.onNodeWithText("Tentar de novo").performClick()
        assertThat(retried).isTrue()
    }

    @Test
    fun blockedMissingAddress_showsMessage() {
        composeRule.setContent {
            BoraComerTheme {
                CheckoutScreen(
                    uiState = CheckoutUiState.Blocked(CheckoutBlockedReason.MISSING_ADDRESS),
                    onBack = {},
                    onRetry = {},
                    onSelectFulfillment = {},
                    onSelectScheduleDelay = {},
                    onSelectPaymentMethod = {},
                    onDeliveryInstructionsChange = {},
                    onSelectTip = {},
                    onPromoDraftChange = {},
                    onApplyPromo = {},
                    onPlaceOrder = {},
                )
            }
        }

        composeRule.onNodeWithText("Escolha um endereço de entrega antes de continuar.").assertIsDisplayed()
    }

    @Test
    fun blockedOutOfCoverage_showsMessage() {
        composeRule.setContent {
            BoraComerTheme {
                CheckoutScreen(
                    uiState = CheckoutUiState.Blocked(CheckoutBlockedReason.OUT_OF_COVERAGE),
                    onBack = {},
                    onRetry = {},
                    onSelectFulfillment = {},
                    onSelectScheduleDelay = {},
                    onSelectPaymentMethod = {},
                    onDeliveryInstructionsChange = {},
                    onSelectTip = {},
                    onPromoDraftChange = {},
                    onApplyPromo = {},
                    onPlaceOrder = {},
                )
            }
        }

        composeRule.onNodeWithText("O endereço selecionado está fora da área de atendimento.").assertIsDisplayed()
    }

    private fun sampleQuote(): CheckoutQuote {
        val address = CoverageSeed.demoAddresses.first()
        val line = CartLine(
            id = CartLineId("line_1"),
            menuItemId = MenuItemId("itm_1"),
            name = "Bolinho",
            unitPrice = Money.brl(2_000),
            quantity = 1,
            notes = "",
            selectedModifiers = emptyList(),
        )
        return CheckoutQuote(
            restaurantId = RestaurantId("rst_demo"),
            restaurantName = "Boteco Demo",
            address = address,
            coverageAreaName = "Centro",
            etaMinutesMin = 25,
            etaMinutesMax = 45,
            lines = listOf(line),
            subtotal = Money.brl(2_000),
            deliveryFee = Money.brl(799),
            serviceFee = Money.brl(199),
            total = Money.brl(2_998),
            fulfillment = OrderFulfillment.DELIVERY,
        )
    }
}
