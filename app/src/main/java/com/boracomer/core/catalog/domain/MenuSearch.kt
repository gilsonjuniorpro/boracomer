package com.boracomer.core.catalog.domain

fun RestaurantMenu.filterByQuery(query: String): RestaurantMenu {
    val normalized = query.trim().lowercase()
    if (normalized.isEmpty()) return this
    val filteredCategories = categories.mapNotNull { category ->
        val items = category.items.filter { item ->
            item.name.lowercase().contains(normalized) ||
                item.description.lowercase().contains(normalized)
        }
        if (items.isEmpty()) null else category.copy(items = items)
    }
    return copy(categories = filteredCategories)
}
