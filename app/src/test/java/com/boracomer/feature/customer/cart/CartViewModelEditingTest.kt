package com.boracomer.feature.customer.cart

import com.boracomer.core.cart.data.InMemoryCartRepository
import com.boracomer.core.cart.data.NoOpCartSnapshotStore
import com.boracomer.core.cart.domain.AddCartItemRequest
import com.boracomer.core.catalog.domain.MenuItemId
import com.boracomer.core.catalog.domain.RestaurantId
import com.boracomer.core.demo.DemoClock
import com.boracomer.core.money.Money
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CartViewModelEditingTest {

    private val dispatcher = StandardTestDispatcher()
    private val clock = DemoClock { 1_700_000_000_200L }

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun onIncreaseQuantity_updatesCartState() = runTest(dispatcher) {
        val repository = InMemoryCartRepository(clock, NoOpCartSnapshotStore)
        repository.addItem(sampleRequest())
        val viewModel = CartViewModel(repository)
        advanceUntilIdle()
        val lineId = repository.cart.first().lines.single().id

        viewModel.onIncreaseQuantity(lineId)
        advanceUntilIdle()

        val state = viewModel.uiState.first {
            it is CartUiState.Content && it.cart.lines.singleOrNull()?.quantity == 2
        } as CartUiState.Content
        assertThat(state.cart.subtotal.amountMinor).isEqualTo(4000)
    }

    @Test
    fun onDecreaseQuantity_toZero_clearsLine() = runTest(dispatcher) {
        val repository = InMemoryCartRepository(clock, NoOpCartSnapshotStore)
        repository.addItem(sampleRequest())
        val viewModel = CartViewModel(repository)
        advanceUntilIdle()
        val lineId = repository.cart.first().lines.single().id

        viewModel.onDecreaseQuantity(lineId)
        advanceUntilIdle()

        val state = viewModel.uiState.first {
            it is CartUiState.Content && it.cart.isEmpty
        } as CartUiState.Content
        assertThat(state.cart.isEmpty).isTrue()
    }

    @Test
    fun onNotesChange_updatesLineNotes() = runTest(dispatcher) {
        val repository = InMemoryCartRepository(clock, NoOpCartSnapshotStore)
        repository.addItem(sampleRequest())
        val viewModel = CartViewModel(repository)
        advanceUntilIdle()
        val lineId = repository.cart.first().lines.single().id

        viewModel.onNotesChange(lineId, "Bem passado")
        advanceUntilIdle()

        val state = viewModel.uiState.first {
            it is CartUiState.Content && it.cart.lines.singleOrNull()?.notes == "Bem passado"
        } as CartUiState.Content
        assertThat(state.cart.lines.single().notes).isEqualTo("Bem passado")
    }

    private fun sampleRequest() = AddCartItemRequest(
        restaurantId = RestaurantId("rst_a"),
        restaurantName = "Boteco",
        menuItemId = MenuItemId("itm_a"),
        name = "Bolinho",
        unitPrice = Money.brl(2000),
        quantity = 1,
        notes = "",
        selectedModifiers = emptyList(),
    )
}
