package com.boracomer.feature.customer.address

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.boracomer.core.address.data.CoverageSeed
import com.boracomer.core.address.domain.CoverageStatus
import com.boracomer.ui.theme.BoraComerTheme
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AddressSelectionScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun readyState_showsSavedAddressesAndContinue() {
        val address = CoverageSeed.demoAddresses.first()
        composeRule.setContent {
            BoraComerTheme {
                AddressSelectionScreen(
                    uiState = AddressSelectionUiState.Ready(
                        addresses = listOf(address),
                        selectedAddressId = address.id.value,
                        coverageStatus = CoverageStatus.InCoverage(
                            areaName = "Centro",
                            etaMinutesMin = 25,
                            etaMinutesMax = 45,
                        ),
                    ),
                    onSelectAddress = {},
                    onDraftStreetChange = {},
                    onDraftNumberChange = {},
                    onDraftNeighborhoodChange = {},
                    onDraftPostalCodeChange = {},
                    onSaveManualAddress = {},
                    onContinue = {},
                )
            }
        }

        composeRule.onNodeWithText("Onde vamos entregar?").assertIsDisplayed()
        composeRule.onNodeWithText(address.label, substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("Ver restaurantes").assertIsDisplayed()
    }

    @Test
    fun continueClick_invokesCallback() {
        var continued = false
        val address = CoverageSeed.demoAddresses.first()
        composeRule.setContent {
            BoraComerTheme {
                AddressSelectionScreen(
                    uiState = AddressSelectionUiState.Ready(
                        addresses = listOf(address),
                        selectedAddressId = address.id.value,
                        coverageStatus = CoverageStatus.InCoverage(
                            areaName = "Centro",
                            etaMinutesMin = 25,
                            etaMinutesMax = 45,
                        ),
                    ),
                    onSelectAddress = {},
                    onDraftStreetChange = {},
                    onDraftNumberChange = {},
                    onDraftNeighborhoodChange = {},
                    onDraftPostalCodeChange = {},
                    onSaveManualAddress = {},
                    onContinue = { continued = true },
                )
            }
        }

        composeRule.onNodeWithText("Ver restaurantes").performClick()
        assertThat(continued).isTrue()
    }

    @Test
    fun outOfCoverage_showsMessage() {
        val address = CoverageSeed.demoAddresses.first()
        composeRule.setContent {
            BoraComerTheme {
                AddressSelectionScreen(
                    uiState = AddressSelectionUiState.Ready(
                        addresses = listOf(address),
                        selectedAddressId = address.id.value,
                        coverageStatus = CoverageStatus.OutOfCoverage,
                    ),
                    onSelectAddress = {},
                    onDraftStreetChange = {},
                    onDraftNumberChange = {},
                    onDraftNeighborhoodChange = {},
                    onDraftPostalCodeChange = {},
                    onSaveManualAddress = {},
                    onContinue = {},
                )
            }
        }

        composeRule.onNodeWithText("Este endereço está fora da área de atendimento da demonstração.").assertIsDisplayed()
    }
}
