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

class InMemoryCartRepositoryTest {

    private val clock = DemoClock { 1_700_000_000_000L }

    @Test
    fun addItem_storesLineForRestaurant() = runTest {
        val repository = InMemoryCartRepository(clock, NoOpCartSnapshotStore)

        val result = repository.addItem(sampleRequest(restaurantId = "rst_a", name = "Item A"))

        assertThat(result.isSuccess).isTrue()
        val cart = repository.cart.first()
        assertThat(cart.restaurantId).isEqualTo(RestaurantId("rst_a"))
        assertThat(cart.lines).hasSize(1)
        assertThat(cart.subtotal.amountMinor).isEqualTo(2000)
    }

    @Test
    fun addItem_fromOtherRestaurant_requiresReplaceFlag() = runTest {
        val repository = InMemoryCartRepository(clock, NoOpCartSnapshotStore)
        repository.addItem(sampleRequest(restaurantId = "rst_a", name = "A"))

        val blocked = repository.addItem(sampleRequest(restaurantId = "rst_b", name = "B"))
        assertThat(blocked.exceptionOrNull()).isEqualTo(CartError.RestaurantMismatch)

        val replaced = repository.addItem(
            sampleRequest(
                restaurantId = "rst_b",
                name = "B",
                replaceExistingRestaurant = true,
            ),
        )
        assertThat(replaced.isSuccess).isTrue()
        assertThat(repository.cart.first().restaurantId).isEqualTo(RestaurantId("rst_b"))
        assertThat(repository.cart.first().lines).hasSize(1)
    }

    @Test
    fun removeLine_andClear_updateCart() = runTest {
        val repository = InMemoryCartRepository(clock, NoOpCartSnapshotStore)
        repository.addItem(sampleRequest(restaurantId = "rst_a", name = "A"))
        val lineId = repository.cart.first().lines.single().id

        repository.removeLine(lineId)
        assertThat(repository.cart.first().isEmpty).isTrue()

        repository.addItem(sampleRequest(restaurantId = "rst_a", name = "A"))
        repository.clear()
        assertThat(repository.cart.first().isEmpty).isTrue()
    }

    @Test
    fun replaceWith_rejectsBlankRestaurantNameOrEmptyLines() = runTest {
        val repository = InMemoryCartRepository(clock, NoOpCartSnapshotStore)
        val line = sampleRequest(restaurantId = "rst_a", name = "A")

        val blankName = runCatching {
            repository.replaceWith(
                restaurantId = RestaurantId("rst_a"),
                restaurantName = " ",
                lines = listOf(line),
            )
        }.exceptionOrNull()
        assertThat(blankName).isInstanceOf(IllegalArgumentException::class.java)

        val emptyLines = runCatching {
            repository.replaceWith(
                restaurantId = RestaurantId("rst_a"),
                restaurantName = "Boteco",
                lines = emptyList(),
            )
        }.exceptionOrNull()
        assertThat(emptyLines).isInstanceOf(IllegalArgumentException::class.java)
    }

    private fun sampleRequest(
        restaurantId: String,
        name: String,
        replaceExistingRestaurant: Boolean = false,
    ) = AddCartItemRequest(
        restaurantId = RestaurantId(restaurantId),
        restaurantName = "Restaurant $restaurantId",
        menuItemId = MenuItemId("itm_$name"),
        name = name,
        unitPrice = Money.brl(2000),
        quantity = 1,
        notes = "",
        selectedModifiers = emptyList(),
        replaceExistingRestaurant = replaceExistingRestaurant,
    )
}
