package com.boracomer.feature.restaurant.orders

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
class RestaurantOrdersScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun readyState_showsIncomingOrderAndOpenChip() {
        composeRule.setContent {
            BoraComerTheme {
                RestaurantOrdersScreen(
                    uiState = RestaurantOrdersUiState.Ready(
                        storePaused = false,
                        managedRestaurantId = com.boracomer.core.catalog.domain.RestaurantId("rst_boteco_do_centro"),
                        managedRestaurantName = "Boteco do Centro",
                        incoming = listOf(samplePlacedOrder(status = OrderStatus.PLACED)),
                        active = emptyList(),
                    ),
                    onSwitchProfile = {},
                    onAdvanceOrder = {},
                    onRejectOrder = { _, _ -> },
                    onBumpEta = { _, _ -> },
                    onConfirmCourierHandoff = {},
                    onToggleStorePaused = {},
                    onToggleMenuItemSoldOut = { _, _ -> },
                )
            }
        }

        composeRule.onNodeWithText("Pedidos do restaurante").assertIsDisplayed()
        composeRule.onNodeWithText("Aberta").assertIsDisplayed()
        composeRule.onNodeWithText("Novos").assertIsDisplayed()
        composeRule.onNodeWithText("Boteco Demo", substring = true).assertIsDisplayed()
    }

    @Test
    fun pauseChip_invokesCallback() {
        var paused: Boolean? = null
        composeRule.setContent {
            BoraComerTheme {
                RestaurantOrdersScreen(
                    uiState = RestaurantOrdersUiState.Ready(
                        storePaused = false,
                        managedRestaurantId = com.boracomer.core.catalog.domain.RestaurantId("rst_boteco_do_centro"),
                        managedRestaurantName = "Boteco do Centro",
                        incoming = emptyList(),
                        active = emptyList(),
                    ),
                    onSwitchProfile = {},
                    onAdvanceOrder = {},
                    onRejectOrder = { _, _ -> },
                    onBumpEta = { _, _ -> },
                    onConfirmCourierHandoff = {},
                    onToggleStorePaused = { paused = it },
                    onToggleMenuItemSoldOut = { _, _ -> },
                )
            }
        }

        composeRule.onNodeWithText("Pausada").performClick()
        assertThat(paused).isTrue()
    }

    @Test
    fun acceptIncoming_invokesAdvanceCallback() {
        var advanced: OrderId? = null
        composeRule.setContent {
            BoraComerTheme {
                RestaurantOrdersScreen(
                    uiState = RestaurantOrdersUiState.Ready(
                        storePaused = false,
                        managedRestaurantId = com.boracomer.core.catalog.domain.RestaurantId("rst_boteco_do_centro"),
                        managedRestaurantName = "Boteco do Centro",
                        incoming = listOf(samplePlacedOrder(status = OrderStatus.PLACED)),
                        active = emptyList(),
                    ),
                    onSwitchProfile = {},
                    onAdvanceOrder = { advanced = it },
                    onRejectOrder = { _, _ -> },
                    onBumpEta = { _, _ -> },
                    onConfirmCourierHandoff = {},
                    onToggleStorePaused = {},
                    onToggleMenuItemSoldOut = { _, _ -> },
                )
            }
        }

        composeRule.onNodeWithText("Aceitar pedido").performClick()
        assertThat(advanced).isEqualTo(OrderId("ord_demo"))
    }

    @Test
    fun rejectIncoming_invokesCallbackWithReason() {
        var rejectedId: OrderId? = null
        var rejectedReason: String? = null
        composeRule.setContent {
            BoraComerTheme {
                RestaurantOrdersScreen(
                    uiState = RestaurantOrdersUiState.Ready(
                        storePaused = false,
                        managedRestaurantId = com.boracomer.core.catalog.domain.RestaurantId("rst_boteco_do_centro"),
                        managedRestaurantName = "Boteco do Centro",
                        incoming = listOf(samplePlacedOrder(status = OrderStatus.PLACED)),
                        active = emptyList(),
                    ),
                    onSwitchProfile = {},
                    onAdvanceOrder = {},
                    onRejectOrder = { id, reason ->
                        rejectedId = id
                        rejectedReason = reason
                    },
                    onBumpEta = { _, _ -> },
                    onConfirmCourierHandoff = {},
                    onToggleStorePaused = {},
                    onToggleMenuItemSoldOut = { _, _ -> },
                )
            }
        }

        composeRule.onNodeWithText("Sem ingredientes").performClick()
        composeRule.onNodeWithText("Recusar pedido").performClick()
        assertThat(rejectedId).isEqualTo(OrderId("ord_demo"))
        assertThat(rejectedReason).isEqualTo("Sem ingredientes")
    }
}
