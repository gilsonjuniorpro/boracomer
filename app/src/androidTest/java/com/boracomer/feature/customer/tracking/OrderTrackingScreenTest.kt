package com.boracomer.feature.customer.tracking

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.boracomer.androidtest.samplePlacedOrder
import com.boracomer.core.order.domain.OrderStatus
import com.boracomer.core.order.domain.OrderStatusTimeline
import com.boracomer.ui.theme.BoraComerTheme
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
}
