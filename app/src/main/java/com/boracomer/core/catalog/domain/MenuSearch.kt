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

fun RestaurantMenu.filterExcludingAllergens(excluded: Set<String>): RestaurantMenu {
    if (excluded.isEmpty()) return this
    val normalizedExcluded = excluded.map { it.trim().lowercase() }.filter { it.isNotEmpty() }.toSet()
    if (normalizedExcluded.isEmpty()) return this
    val filteredCategories = categories.mapNotNull { category ->
        val items = category.items.filter { item ->
            item.allergens.none { allergen -> allergen.trim().lowercase() in normalizedExcluded }
        }
        if (items.isEmpty()) null else category.copy(items = items)
    }
    return copy(categories = filteredCategories)
}

fun RestaurantMenu.availableAllergens(): List<String> =
    categories
        .flatMap { it.items }
        .flatMap { it.allergens }
        .map { it.trim() }
        .filter { it.isNotEmpty() && !it.equals("sem alérgenos declarados", ignoreCase = true) }
        .distinctBy { it.lowercase() }
        .sortedBy { it.lowercase() }
