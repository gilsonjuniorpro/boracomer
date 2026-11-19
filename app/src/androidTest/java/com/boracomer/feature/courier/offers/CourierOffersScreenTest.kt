package com.boracomer.feature.courier.offers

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
class CourierOffersScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun readyOnline_showsOfferAndOnlineChip() {
        composeRule.setContent {
            BoraComerTheme {
                CourierOffersScreen(
                    uiState = CourierOffersUiState.Ready(
                        isOnline = true,
                        offers = listOf(samplePlacedOrder(status = OrderStatus.READY_FOR_PICKUP)),
                        activeDelivery = null,
                    ),
                    onSwitchProfile = {},
                    onToggleOnline = {},
                    onAcceptOffer = {},
                    onOpenMaps = {},
                    onMarkCollected = {},
                    onPinDraftChange = {},
                    onConfirmDelivery = {},
                )
            }
        }

        composeRule.onNodeWithText("Entregas disponíveis").assertIsDisplayed()
        composeRule.onNodeWithText("Online").assertIsDisplayed()
        composeRule.onNodeWithText("Ofertas").assertIsDisplayed()
        composeRule.onNodeWithText("Boteco Demo", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("Aceitar entrega").assertIsDisplayed()
    }

    @Test
    fun offlineChip_invokesCallback() {
        var online: Boolean? = null
        composeRule.setContent {
            BoraComerTheme {
                CourierOffersScreen(
                    uiState = CourierOffersUiState.Ready(
                        isOnline = true,
                        offers = emptyList(),
                        activeDelivery = null,
                    ),
                    onSwitchProfile = {},
                    onToggleOnline = { online = it },
                    onAcceptOffer = {},
                    onOpenMaps = {},
                    onMarkCollected = {},
                    onPinDraftChange = {},
                    onConfirmDelivery = {},
                )
            }
        }

        composeRule.onNodeWithText("Offline").performClick()
        assertThat(online).isFalse()
    }

    @Test
    fun acceptOffer_invokesCallback() {
        var accepted: OrderId? = null
        composeRule.setContent {
            BoraComerTheme {
                CourierOffersScreen(
                    uiState = CourierOffersUiState.Ready(
                        isOnline = true,
                        offers = listOf(samplePlacedOrder(status = OrderStatus.READY_FOR_PICKUP)),
                        activeDelivery = null,
                    ),
                    onSwitchProfile = {},
                    onToggleOnline = {},
                    onAcceptOffer = { accepted = it },
                    onOpenMaps = {},
                    onMarkCollected = {},
                    onPinDraftChange = {},
                    onConfirmDelivery = {},
                )
            }
        }

        composeRule.onNodeWithText("Aceitar entrega").performClick()
        assertThat(accepted).isEqualTo(OrderId("ord_demo"))
    }

    @Test
    fun activeDelivery_collect_invokesCallback() {
        var collected: OrderId? = null
        composeRule.setContent {
            BoraComerTheme {
                CourierOffersScreen(
                    uiState = CourierOffersUiState.Ready(
                        isOnline = true,
                        offers = emptyList(),
                        activeDelivery = samplePlacedOrder(status = OrderStatus.OUT_FOR_DELIVERY)
                            .copy(collectedFromRestaurant = false),
                    ),
                    onSwitchProfile = {},
                    onToggleOnline = {},
                    onAcceptOffer = {},
                    onOpenMaps = {},
                    onMarkCollected = { collected = it },
                    onPinDraftChange = {},
                    onConfirmDelivery = {},
                )
            }
        }

        composeRule.onNodeWithText("Registrar coleta no restaurante").performClick()
        assertThat(collected).isEqualTo(OrderId("ord_demo"))
    }
}
