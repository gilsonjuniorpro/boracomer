package com.boracomer.feature.profileselection

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.boracomer.core.demo.domain.DemoProfile
import com.boracomer.ui.theme.BoraComerTheme
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProfileSelectionScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<androidx.activity.ComponentActivity>()

    @Test
    fun readyState_showsAllDemoProfiles() {
        composeRule.setContent {
            BoraComerTheme {
                ProfileSelectionScreen(
                    uiState = ProfileSelectionUiState(isLoading = false),
                    onProfileClick = {},
                    onResetDemo = {},
                )
            }
        }

        composeRule.onNodeWithText("Escolha o perfil de demonstração").assertIsDisplayed()
        composeRule.onNodeWithText("Cliente").assertIsDisplayed()
        composeRule.onNodeWithText("Restaurante").assertIsDisplayed()
        composeRule.onNodeWithText("Entregador").assertIsDisplayed()
        composeRule.onNodeWithText("Operação").assertIsDisplayed()
    }

    @Test
    fun profileClick_invokesCallback() {
        var selected: DemoProfile? = null
        composeRule.setContent {
            BoraComerTheme {
                ProfileSelectionScreen(
                    uiState = ProfileSelectionUiState(isLoading = false),
                    onProfileClick = { selected = it },
                    onResetDemo = {},
                )
            }
        }

        composeRule.onNodeWithText("Cliente").performClick()
        assertThat(selected).isEqualTo(DemoProfile.CUSTOMER)
    }

    @Test
    fun resetButton_invokesCallback() {
        var resetClicked = false
        composeRule.setContent {
            BoraComerTheme {
                ProfileSelectionScreen(
                    uiState = ProfileSelectionUiState(isLoading = false),
                    onProfileClick = {},
                    onResetDemo = { resetClicked = true },
                )
            }
        }

        composeRule.onNodeWithText("Resetar demonstração").performClick()
        assertThat(resetClicked).isTrue()
    }

}
