package com.boracomer.feature.operations.orders

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.boracomer.androidtest.samplePlacedOrder
import com.boracomer.core.order.domain.OrderId
import com.boracomer.core.order.domain.OrderStatus
import com.boracomer.ui.theme.BoraComerTheme
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OperationsOrdersScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun readyState_showsOrderAndStableNetworkChip() {
        composeRule.setContent {
            BoraComerTheme {
                OperationsOrdersScreen(
                    uiState = OperationsOrdersUiState.Ready(
                        orders = listOf(samplePlacedOrder(status = OrderStatus.PLACED)),
                        latencyMillis = 0L,
                        forceFailure = false,
                    ),
                    onSwitchProfile = {},
                    onCancelOrder = {},
                    onRefundOrder = {},
                    onRedistributeCourier = {},
                    onResolveSupportTicket = {},
                    onCoverageFeesSelected = {},
                    onLatencySelected = {},
                    onForceFailureChanged = {},
                )
            }
        }

        composeRule.onNodeWithText("Visão operacional de pedidos").assertIsDisplayed()
        composeRule.onNodeWithText("Estável").assertIsDisplayed()
        composeRule.onNodeWithText("Chamados de suporte").assertIsDisplayed()
        composeRule.onNodeWithText("Boteco Demo", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("Cancelar pedido").assertIsDisplayed()
    }

    @Test
    fun failingChip_invokesCallback() {
        var forceFailure: Boolean? = null
        composeRule.setContent {
            BoraComerTheme {
                OperationsOrdersScreen(
                    uiState = OperationsOrdersUiState.Ready(
                        orders = emptyList(),
                        latencyMillis = 0L,
                        forceFailure = false,
                    ),
                    onSwitchProfile = {},
                    onCancelOrder = {},
                    onRefundOrder = {},
                    onRedistributeCourier = {},
                    onResolveSupportTicket = {},
                    onCoverageFeesSelected = {},
                    onLatencySelected = {},
                    onForceFailureChanged = { forceFailure = it },
                )
            }
        }

        composeRule.onNodeWithText("Forçar falha").performClick()
        assertThat(forceFailure).isTrue()
    }

    @Test
    fun cancelOrder_invokesCallback() {
        var cancelled: OrderId? = null
        composeRule.setContent {
            BoraComerTheme {
                OperationsOrdersScreen(
                    uiState = OperationsOrdersUiState.Ready(
                        orders = listOf(samplePlacedOrder(status = OrderStatus.PLACED)),
                        latencyMillis = 0L,
                        forceFailure = false,
                    ),
                    onSwitchProfile = {},
                    onCancelOrder = { cancelled = it },
                    onRefundOrder = {},
                    onRedistributeCourier = {},
                    onResolveSupportTicket = {},
                    onCoverageFeesSelected = {},
                    onLatencySelected = {},
                    onForceFailureChanged = {},
                )
            }
        }

        composeRule.onNodeWithText("Cancelar pedido").performClick()
        assertThat(cancelled).isEqualTo(OrderId("ord_demo"))
    }

    @Test
    fun refundDelivered_invokesCallback() {
        var refunded: OrderId? = null
        composeRule.setContent {
            BoraComerTheme {
                OperationsOrdersScreen(
                    uiState = OperationsOrdersUiState.Ready(
                        orders = listOf(samplePlacedOrder(status = OrderStatus.DELIVERED)),
                        latencyMillis = 0L,
                        forceFailure = false,
                    ),
                    onSwitchProfile = {},
                    onCancelOrder = {},
                    onRefundOrder = { refunded = it },
                    onRedistributeCourier = {},
                    onResolveSupportTicket = {},
                    onCoverageFeesSelected = {},
                    onLatencySelected = {},
                    onForceFailureChanged = {},
                )
            }
        }

        composeRule.onNodeWithText("Marcar reembolso").performClick()
        assertThat(refunded).isEqualTo(OrderId("ord_demo"))
    }
}
