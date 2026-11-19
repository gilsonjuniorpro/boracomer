package com.boracomer.core.cart.data

import com.boracomer.core.cart.data.NoOpCartSnapshotStore

import com.boracomer.core.cart.domain.AddCartItemRequest
import com.boracomer.core.cart.domain.CartError
import com.boracomer.core.catalog.domain.MenuItemId
import com.boracomer.core.catalog.domain.RestaurantId
import com.boracomer.core.demo.DemoClock
import com.boracomer.core.money.Money
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test

class InMemoryCartEditingTest {

    private val clock = DemoClock { 1_700_000_000_100L }

    @Test
    fun updateLineQuantity_changesSubtotal() = runTest {
        val repository = InMemoryCartRepository(clock, NoOpCartSnapshotStore)
        repository.addItem(sampleRequest())
        val lineId = repository.cart.first().lines.single().id

        repository.updateLineQuantity(lineId, 3)

        val cart = repository.cart.first()
        assertThat(cart.lines.single().quantity).isEqualTo(3)
        assertThat(cart.subtotal.amountMinor).isEqualTo(6000)
    }

    @Test
    fun updateLineQuantity_toZero_removesLine() = runTest {
        val repository = InMemoryCartRepository(clock, NoOpCartSnapshotStore)
        repository.addItem(sampleRequest())
        val lineId = repository.cart.first().lines.single().id

        repository.updateLineQuantity(lineId, 0)

        assertThat(repository.cart.first().isEmpty).isTrue()
    }

    @Test
    fun updateLineNotes_persistsObservation() = runTest {
        val repository = InMemoryCartRepository(clock, NoOpCartSnapshotStore)
        repository.addItem(sampleRequest())
        val lineId = repository.cart.first().lines.single().id

        repository.updateLineNotes(lineId, "Sem cebola")

        assertThat(repository.cart.first().lines.single().notes).isEqualTo("Sem cebola")
    }

    @Test
    fun updateMissingLine_returnsLineNotFound() = runTest {
        val repository = InMemoryCartRepository(clock, NoOpCartSnapshotStore)

        val result = repository.updateLineNotes(
            com.boracomer.core.cart.domain.CartLineId("missing"),
            "x",
        )

        assertThat(result.exceptionOrNull()).isEqualTo(CartError.LineNotFound)
    }

    @Test
    fun removeMissingLine_returnsLineNotFound() = runTest {
        val repository = InMemoryCartRepository(clock, NoOpCartSnapshotStore)

        val result = repository.removeLine(com.boracomer.core.cart.domain.CartLineId("missing"))

        assertThat(result.exceptionOrNull()).isEqualTo(CartError.LineNotFound)
    }

    @Test
    fun removeOneOfTwoLines_keepsRemainingLine() = runTest {
        val repository = InMemoryCartRepository(DemoClock { System.nanoTime() }, NoOpCartSnapshotStore)
        repository.addItem(sampleRequest(name = "A"))
        repository.addItem(sampleRequest(name = "B"))
        val firstId = repository.cart.first().lines.first().id

        repository.removeLine(firstId).getOrThrow()

        assertThat(repository.cart.first().lines).hasSize(1)
        assertThat(repository.cart.first().lines.single().name).isEqualTo("B")
    }

    @Test
    fun updateLineQuantity_missingLine_returnsLineNotFound() = runTest {
        val repository = InMemoryCartRepository(clock, NoOpCartSnapshotStore)

        val result = repository.updateLineQuantity(
            com.boracomer.core.cart.domain.CartLineId("missing"),
            2,
        )

        assertThat(result.exceptionOrNull()).isEqualTo(CartError.LineNotFound)
    }

    private fun sampleRequest(name: String = "Bolinho") = AddCartItemRequest(
        restaurantId = RestaurantId("rst_a"),
        restaurantName = "Boteco",
        menuItemId = MenuItemId("itm_a"),
        name = name,
        unitPrice = Money.brl(2000),
        quantity = 1,
        notes = "",
        selectedModifiers = emptyList(),
    )
}
