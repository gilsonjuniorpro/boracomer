package com.boracomer.feature.customer.menu

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.boracomer.androidtest.sampleMenuItem
import com.boracomer.androidtest.sampleRestaurantSummary
import com.boracomer.core.catalog.domain.ModifierGroupId
import com.boracomer.core.catalog.domain.ModifierOptionId
import com.boracomer.core.money.Money
import com.boracomer.ui.theme.BoraComerTheme
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MenuItemConfiguratorScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun readyState_showsItemNameAndAddButton() {
        composeRule.setContent {
            BoraComerTheme {
                MenuItemConfiguratorScreen(
                    uiState = MenuItemConfiguratorUiState.Ready(
                        restaurant = sampleRestaurantSummary(),
                        item = sampleMenuItem(),
                        selections = emptyMap(),
                        quantity = 1,
                        notes = "",
                        unitPrice = Money.brl(2_000),
                    ),
                    onBack = {},
                    onRetry = {},
                    onOptionToggled = { _, _ -> },
                    onQuantityDecrease = {},
                    onQuantityIncrease = {},
                    onNotesChange = {},
                    onAddToCart = {},
                    onDismissMismatch = {},
                    onConfirmReplace = {},
                )
            }
        }

        composeRule.onNodeWithText("Bolinho").assertIsDisplayed()
        composeRule.onNodeWithText("Petisco da casa").assertIsDisplayed()
        composeRule.onNodeWithText("Adicionar ao carrinho").assertIsDisplayed()
        composeRule.onNodeWithText("Voltar").assertIsDisplayed()
    }

    @Test
    fun errorState_showsMessageAndRetry() {
        var retried = false
        composeRule.setContent {
            BoraComerTheme {
                MenuItemConfiguratorScreen(
                    uiState = MenuItemConfiguratorUiState.Error(
                        reason = MenuItemConfiguratorErrorReason.NOT_FOUND,
                        canRetry = true,
                    ),
                    onBack = {},
                    onRetry = { retried = true },
                    onOptionToggled = { _, _ -> },
                    onQuantityDecrease = {},
                    onQuantityIncrease = {},
                    onNotesChange = {},
                    onAddToCart = {},
                    onDismissMismatch = {},
                    onConfirmReplace = {},
                )
            }
        }

        composeRule.onNodeWithText("Restaurante ou cardápio não encontrado.").assertIsDisplayed()
        composeRule.onNodeWithText("Tentar de novo").performClick()
        assertThat(retried).isTrue()
    }

    @Test
    fun quantityAndAdd_invokeCallbacks() {
        var increased = false
        var added = false
        composeRule.setContent {
            BoraComerTheme {
                MenuItemConfiguratorScreen(
                    uiState = MenuItemConfiguratorUiState.Ready(
                        restaurant = sampleRestaurantSummary(),
                        item = sampleMenuItem(),
                        selections = emptyMap(),
                        quantity = 1,
                        notes = "",
                        unitPrice = Money.brl(2_000),
                    ),
                    onBack = {},
                    onRetry = {},
                    onOptionToggled = { _, _ -> },
                    onQuantityDecrease = {},
                    onQuantityIncrease = { increased = true },
                    onNotesChange = {},
                    onAddToCart = { added = true },
                    onDismissMismatch = {},
                    onConfirmReplace = {},
                )
            }
        }

        composeRule.onNodeWithText("+").performClick()
        composeRule.onNodeWithText("Adicionar ao carrinho").performClick()
        assertThat(increased).isTrue()
        assertThat(added).isTrue()
    }

    @Test
    fun restaurantMismatchDialog_confirmReplace_invokesCallback() {
        var confirmed = false
        composeRule.setContent {
            BoraComerTheme {
                MenuItemConfiguratorScreen(
                    uiState = MenuItemConfiguratorUiState.Ready(
                        restaurant = sampleRestaurantSummary(),
                        item = sampleMenuItem(),
                        selections = emptyMap(),
                        quantity = 1,
                        notes = "",
                        unitPrice = Money.brl(2_000),
                        showRestaurantMismatchDialog = true,
                    ),
                    onBack = {},
                    onRetry = {},
                    onOptionToggled = { _, _ -> },
                    onQuantityDecrease = {},
                    onQuantityIncrease = {},
                    onNotesChange = {},
                    onAddToCart = {},
                    onDismissMismatch = {},
                    onConfirmReplace = { confirmed = true },
                )
            }
        }

        composeRule.onNodeWithText("Trocar de restaurante?").assertIsDisplayed()
        composeRule.onNodeWithText("Limpar e adicionar").performClick()
        assertThat(confirmed).isTrue()
    }

    @Test
    fun modifierOption_toggle_invokesCallback() {
        var toggledGroup: ModifierGroupId? = null
        var toggledOption: ModifierOptionId? = null
        composeRule.setContent {
            BoraComerTheme {
                MenuItemConfiguratorScreen(
                    uiState = MenuItemConfiguratorUiState.Ready(
                        restaurant = sampleRestaurantSummary(),
                        item = sampleMenuItem(withModifiers = true),
                        selections = emptyMap(),
                        quantity = 1,
                        notes = "",
                        unitPrice = Money.brl(2_000),
                    ),
                    onBack = {},
                    onRetry = {},
                    onOptionToggled = { groupId, optionId ->
                        toggledGroup = groupId
                        toggledOption = optionId
                    },
                    onQuantityDecrease = {},
                    onQuantityIncrease = {},
                    onNotesChange = {},
                    onAddToCart = {},
                    onDismissMismatch = {},
                    onConfirmReplace = {},
                )
            }
        }

        composeRule.onNodeWithText("Aioli", substring = true).performClick()
        assertThat(toggledGroup).isEqualTo(ModifierGroupId("mod_sauce"))
        assertThat(toggledOption).isEqualTo(ModifierOptionId("opt_aioli"))
    }
}
