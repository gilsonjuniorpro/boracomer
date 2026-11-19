package com.boracomer.core.cart.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.boracomer.core.cart.domain.Cart
import com.boracomer.core.cart.domain.CartLine
import com.boracomer.core.cart.domain.CartLineId
import com.boracomer.core.catalog.domain.MenuItemId
import com.boracomer.core.catalog.domain.RestaurantId
import com.boracomer.core.money.Money
import com.google.common.truth.Truth.assertThat
import java.io.File
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class CartPreferencesDataSourceTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun writeAndRead_roundTripsCart() = runTest {
        val file = File(temporaryFolder.root, "cart.preferences_pb")
        val dataStore = PreferenceDataStoreFactory.create(
            scope = backgroundScope,
            produceFile = { file },
        )
        val store = CartPreferencesDataSource(
            dataStore = dataStore,
            json = Json {
                ignoreUnknownKeys = true
                encodeDefaults = true
            },
        )
        val cart = Cart(
            restaurantId = RestaurantId("rst_demo"),
            restaurantName = "Boteco Demo",
            lines = listOf(
                CartLine(
                    id = CartLineId("line_1"),
                    menuItemId = MenuItemId("itm_1"),
                    name = "Bolinho",
                    unitPrice = Money.brl(2_000),
                    quantity = 2,
                    notes = "sem cebola",
                    selectedModifiers = emptyList(),
                ),
            ),
        )

        store.write(cart)
        assertThat(store.read()).isEqualTo(cart)

        store.write(Cart(restaurantId = null, restaurantName = null, lines = emptyList()))
        assertThat(store.read()).isNull()
    }
}
