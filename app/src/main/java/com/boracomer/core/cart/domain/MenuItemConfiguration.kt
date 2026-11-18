package com.boracomer.core.cart.domain

import com.boracomer.core.catalog.domain.MenuItem
import com.boracomer.core.catalog.domain.ModifierGroupId
import com.boracomer.core.catalog.domain.ModifierOptionId
import com.boracomer.core.money.Money

fun MenuItem.validateSelections(
    selections: Map<ModifierGroupId, Set<ModifierOptionId>>,
): CartError? {
    if (!available) return CartError.ItemUnavailable
    modifierGroups.forEach { group ->
        val selected = selections[group.id].orEmpty()
        if (selected.size < group.minSelections || selected.size > group.maxSelections) {
            return CartError.InvalidModifiers(
                "Group ${group.name} requires ${group.minSelections}..${group.maxSelections} selections",
            )
        }
        val allowed = group.options.map { it.id }.toSet()
        if (!allowed.containsAll(selected)) {
            return CartError.InvalidModifiers("Invalid option for group ${group.name}")
        }
    }
    return null
}

fun MenuItem.unitPriceFor(
    selections: Map<ModifierGroupId, Set<ModifierOptionId>>,
): Money {
    val deltas = modifierGroups.sumOf { group ->
        val selected = selections[group.id].orEmpty()
        group.options
            .filter { it.id in selected }
            .sumOf { it.priceDelta.amountMinor }
    }
    return Money(
        amountMinor = basePrice.amountMinor + deltas,
        currencyCode = basePrice.currencyCode,
    )
}

fun MenuItem.selectedModifiers(
    selections: Map<ModifierGroupId, Set<ModifierOptionId>>,
): List<SelectedModifier> =
    modifierGroups.flatMap { group ->
        val selected = selections[group.id].orEmpty()
        group.options
            .filter { it.id in selected }
            .map { option ->
                SelectedModifier(
                    groupId = group.id,
                    groupName = group.name,
                    optionId = option.id,
                    optionName = option.name,
                    priceDelta = option.priceDelta,
                )
            }
    }
