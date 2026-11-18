package com.boracomer.core.catalog.data.mapper

import com.boracomer.core.catalog.data.dto.MenuCategoryDto
import com.boracomer.core.catalog.data.dto.MenuItemDto
import com.boracomer.core.catalog.data.dto.ModifierGroupDto
import com.boracomer.core.catalog.data.dto.ModifierOptionDto
import com.boracomer.core.catalog.data.dto.RestaurantMenuResponseDto
import com.boracomer.core.catalog.domain.MenuCategory
import com.boracomer.core.catalog.domain.MenuItem
import com.boracomer.core.catalog.domain.MenuItemId
import com.boracomer.core.catalog.domain.ModifierGroup
import com.boracomer.core.catalog.domain.ModifierGroupId
import com.boracomer.core.catalog.domain.ModifierOption
import com.boracomer.core.catalog.domain.ModifierOptionId
import com.boracomer.core.catalog.domain.RestaurantId
import com.boracomer.core.catalog.domain.RestaurantMenu
import com.boracomer.core.money.Money

fun RestaurantMenuResponseDto.toDomain(): RestaurantMenu =
    RestaurantMenu(
        restaurantId = RestaurantId(restaurantId),
        categories = categories.map { it.toDomain() },
    )

fun MenuCategoryDto.toDomain(): MenuCategory =
    MenuCategory(
        id = id,
        name = name,
        items = items.map { it.toDomain() },
    )

fun MenuItemDto.toDomain(): MenuItem =
    MenuItem(
        id = MenuItemId(id),
        name = name,
        description = description,
        basePrice = Money(amountMinor = basePriceMinor, currencyCode = currencyCode),
        available = available,
        allergens = allergens,
        photoUrl = photoUrl,
        modifierGroups = modifierGroups.map { it.toDomain() },
    )

fun ModifierGroupDto.toDomain(): ModifierGroup =
    ModifierGroup(
        id = ModifierGroupId(id),
        name = name,
        required = required,
        minSelections = minSelections,
        maxSelections = maxSelections,
        options = options.map { it.toDomain() },
    )

fun ModifierOptionDto.toDomain(): ModifierOption =
    ModifierOption(
        id = ModifierOptionId(id),
        name = name,
        priceDelta = Money(amountMinor = priceDeltaMinor, currencyCode = currencyCode),
    )
