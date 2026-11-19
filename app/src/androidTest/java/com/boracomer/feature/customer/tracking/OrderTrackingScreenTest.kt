package com.boracomer.feature.customer.tracking

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.boracomer.androidtest.samplePlacedOrder
import com.boracomer.core.order.domain.OrderStatus
import com.boracomer.core.order.domain.OrderStatusTimeline
import com.boracomer.ui.theme.BoraComerTheme
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OrderTrackingScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun readyState_showsTimelineAndCurrentStep() {
        composeRule.setContent {
            BoraComerTheme {
                OrderTrackingScreen(
                    uiState = OrderTrackingUiState.Ready(
                        order = samplePlacedOrder(status = OrderStatus.PREPARING),
                        steps = OrderStatusTimeline.customerVisibleSteps,
                        currentStepIndex = OrderStatusTimeline.indexOf(OrderStatus.PREPARING),
                    ),
                    onBack = {},
                    onDone = {},
                    onRateOrder = {},
                    onSelectSupportIssue = {},
                    onOpenSupportTicket = {},
                )
            }
        }

        composeRule.onNodeWithText("Acompanhar pedido").assertIsDisplayed()
        composeRule.onNodeWithText("Boteco Demo", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("→ Em preparo", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("Ajuda com o pedido").assertIsDisplayed()
    }

    @Test
    fun notFound_showsDoneAction() {
        var done = false
        composeRule.setContent {
            BoraComerTheme {
                OrderTrackingScreen(
                    uiState = OrderTrackingUiState.NotFound,
                    onBack = {},
                    onDone = { done = true },
                    onRateOrder = {},
                    onSelectSupportIssue = {},
                    onOpenSupportTicket = {},
                )
            }
        }

        composeRule.onNodeWithText("Não encontramos este pedido para acompanhar.").assertIsDisplayed()
        composeRule.onNodeWithText("Voltar ao início").performClick()
        assertThat(done).isTrue()
    }

    @Test
    fun delivered_ratingChip_invokesCallback() {
        var rating: Int? = null
        composeRule.setContent {
            BoraComerTheme {
                OrderTrackingScreen(
                    uiState = OrderTrackingUiState.Ready(
                        order = samplePlacedOrder(status = OrderStatus.DELIVERED),
                        steps = OrderStatusTimeline.customerVisibleSteps,
                        currentStepIndex = OrderStatusTimeline.indexOf(OrderStatus.DELIVERED),
                    ),
                    onBack = {},
                    onDone = {},
                    onRateOrder = { rating = it },
                    onSelectSupportIssue = {},
                    onOpenSupportTicket = {},
                )
            }
        }

        composeRule.onNodeWithText("Avaliar pedido").assertIsDisplayed()
        composeRule.onNodeWithText("5").performClick()
        assertThat(rating).isEqualTo(5)
    }
}
