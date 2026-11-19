package com.boracomer.core.cart.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.boracomer.core.cart.domain.Cart
import com.boracomer.core.cart.domain.CartLine
import com.boracomer.core.cart.domain.CartLineId
import com.boracomer.core.cart.domain.SelectedModifier
import com.boracomer.core.catalog.domain.MenuItemId
import com.boracomer.core.catalog.domain.ModifierGroupId
import com.boracomer.core.catalog.domain.ModifierOptionId
import com.boracomer.core.catalog.domain.RestaurantId
import com.boracomer.core.money.Money
import kotlinx.coroutines.flow.first
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class CartPreferencesDataSource @Inject constructor(
    @param:Named(CART_DATA_STORE) private val dataStore: DataStore<Preferences>,
    private val json: Json,
) : CartSnapshotStore {
    override suspend fun read(): Cart? {
        val raw = dataStore.data.first()[Keys.CART_JSON] ?: return null
        return runCatching { json.decodeFromString<CartDto>(raw).toDomain() }.getOrNull()
    }

    override suspend fun write(cart: Cart) {
        dataStore.edit { preferences ->
            if (cart.isEmpty) {
                preferences.remove(Keys.CART_JSON)
            } else {
                preferences[Keys.CART_JSON] = json.encodeToString(cart.toDto())
            }
        }
    }

    private object Keys {
        val CART_JSON = stringPreferencesKey("cart_json")
    }

    companion object {
        const val CART_DATA_STORE = "demo_cart"
    }
}

@Serializable
internal data class CartDto(
    val restaurantId: String? = null,
    val restaurantName: String? = null,
    val lines: List<CartLineDto> = emptyList(),
)

@Serializable
internal data class CartLineDto(
    val id: String,
    val menuItemId: String,
    val name: String,
    val unitPriceMinor: Long,
    val currencyCode: String = Money.DEFAULT_CURRENCY_CODE,
    val quantity: Int,
    val notes: String = "",
    val selectedModifiers: List<SelectedModifierDto> = emptyList(),
)

@Serializable
internal data class SelectedModifierDto(
    val groupId: String,
    val groupName: String,
    val optionId: String,
    val optionName: String,
    val priceDeltaMinor: Long,
    val currencyCode: String = Money.DEFAULT_CURRENCY_CODE,
)

internal fun Cart.toDto() = CartDto(
    restaurantId = restaurantId?.value,
    restaurantName = restaurantName,
    lines = lines.map { it.toDto() },
)

private fun CartLine.toDto() = CartLineDto(
    id = id.value,
    menuItemId = menuItemId.value,
    name = name,
    unitPriceMinor = unitPrice.amountMinor,
    currencyCode = unitPrice.currencyCode,
    quantity = quantity,
    notes = notes,
    selectedModifiers = selectedModifiers.map { it.toDto() },
)

private fun SelectedModifier.toDto() = SelectedModifierDto(
    groupId = groupId.value,
    groupName = groupName,
    optionId = optionId.value,
    optionName = optionName,
    priceDeltaMinor = priceDelta.amountMinor,
    currencyCode = priceDelta.currencyCode,
)

internal fun CartDto.toDomain() = Cart(
    restaurantId = restaurantId?.let(::RestaurantId),
    restaurantName = restaurantName,
    lines = lines.map { it.toDomain() },
)

private fun CartLineDto.toDomain() = CartLine(
    id = CartLineId(id),
    menuItemId = MenuItemId(menuItemId),
    name = name,
    unitPrice = Money(amountMinor = unitPriceMinor, currencyCode = currencyCode),
    quantity = quantity,
    notes = notes,
    selectedModifiers = selectedModifiers.map { it.toDomain() },
)

private fun SelectedModifierDto.toDomain() = SelectedModifier(
    groupId = ModifierGroupId(groupId),
    groupName = groupName,
    optionId = ModifierOptionId(optionId),
    optionName = optionName,
    priceDelta = Money(amountMinor = priceDeltaMinor, currencyCode = currencyCode),
)
