package com.boracomer.feature.customer.history

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.boracomer.androidtest.sampleOrderLine
import com.boracomer.androidtest.samplePlacedOrder
import com.boracomer.core.order.domain.OrderId
import com.boracomer.core.order.domain.OrderStatus
import com.boracomer.ui.theme.BoraComerTheme
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OrderHistoryScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun readyState_showsOrderRow() {
        composeRule.setContent {
            BoraComerTheme {
                OrderHistoryScreen(
                    uiState = OrderHistoryUiState.Ready(
                        orders = listOf(samplePlacedOrder(status = OrderStatus.DELIVERED)),
                    ),
                    onBack = {},
                    onOrderClick = {},
                    onReorder = {},
                )
            }
        }

        composeRule.onNodeWithText("Meus pedidos").assertIsDisplayed()
        composeRule.onNodeWithText("Boteco Demo", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("ord_demo", substring = true).assertIsDisplayed()
    }

    @Test
    fun emptyState_showsEmptyMessage() {
        composeRule.setContent {
            BoraComerTheme {
                OrderHistoryScreen(
                    uiState = OrderHistoryUiState.Ready(orders = emptyList()),
                    onBack = {},
                    onOrderClick = {},
                    onReorder = {},
                )
            }
        }

        composeRule.onNodeWithText("Você ainda não fez pedidos nesta demonstração.").assertIsDisplayed()
    }


    @Test
    fun emptyState_showsPresentationSupportingCopy() {
        composeRule.setContent {
            BoraComerTheme {
                OrderHistoryScreen(
                    uiState = OrderHistoryUiState.Ready(orders = emptyList()),
                    onBack = {},
                    onOrderClick = {},
                    onReorder = {},
                )
            }
        }

        composeRule.onNodeWithText("No roteiro", substring = true).assertIsDisplayed()
    }

    @Test
    fun reorder_invokesCallback() {
        var reordered: OrderId? = null
        composeRule.setContent {
            BoraComerTheme {
                OrderHistoryScreen(
                    uiState = OrderHistoryUiState.Ready(
                        orders = listOf(
                            samplePlacedOrder(
                                status = OrderStatus.DELIVERED,
                                lines = listOf(sampleOrderLine()),
                            ),
                        ),
                    ),
                    onBack = {},
                    onOrderClick = {},
                    onReorder = { reordered = it },
                )
            }
        }

        composeRule.onNodeWithText("Pedir de novo").performClick()
        assertThat(reordered).isEqualTo(OrderId("ord_demo"))
    }
}
