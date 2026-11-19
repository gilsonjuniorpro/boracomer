package com.boracomer.feature.customer.order

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.boracomer.androidtest.samplePlacedOrder
import com.boracomer.ui.theme.BoraComerTheme
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OrderConfirmationScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun readyState_showsOrderSummaryAndActions() {
        composeRule.setContent {
            BoraComerTheme {
                OrderConfirmationScreen(
                    uiState = OrderConfirmationUiState.Ready(order = samplePlacedOrder()),
                    onDone = {},
                    onTrackOrder = {},
                    onRetry = {},
                )
            }
        }

        composeRule.onNodeWithText("Pedido confirmado").assertIsDisplayed()
        composeRule.onNodeWithText("Boteco Demo", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("Acompanhar pedido").assertIsDisplayed()
        composeRule.onNodeWithText("Voltar ao início").assertIsDisplayed()
    }

    @Test
    fun notFound_showsRetry() {
        var retried = false
        composeRule.setContent {
            BoraComerTheme {
                OrderConfirmationScreen(
                    uiState = OrderConfirmationUiState.NotFound,
                    onDone = {},
                    onTrackOrder = {},
                    onRetry = { retried = true },
                )
            }
        }

        composeRule.onNodeWithText("Não encontramos este pedido na demonstração.").assertIsDisplayed()
        composeRule.onNodeWithText("Tentar de novo").performClick()
        assertThat(retried).isTrue()
    }

    @Test
    fun trackOrder_invokesCallbackWithOrderId() {
        var trackedId: String? = null
        composeRule.setContent {
            BoraComerTheme {
                OrderConfirmationScreen(
                    uiState = OrderConfirmationUiState.Ready(order = samplePlacedOrder()),
                    onDone = {},
                    onTrackOrder = { trackedId = it },
                    onRetry = {},
                )
            }
        }

        composeRule.onNodeWithText("Acompanhar pedido").performClick()
        assertThat(trackedId).isEqualTo("ord_demo")
    }
}
