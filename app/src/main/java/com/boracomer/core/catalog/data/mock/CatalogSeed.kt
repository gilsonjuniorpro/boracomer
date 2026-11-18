package com.boracomer.core.catalog.data.mock

import com.boracomer.core.catalog.data.dto.MenuCategoryDto
import com.boracomer.core.catalog.data.dto.MenuItemDto
import com.boracomer.core.catalog.data.dto.ModifierGroupDto
import com.boracomer.core.catalog.data.dto.ModifierOptionDto
import com.boracomer.core.catalog.data.dto.RestaurantMenuResponseDto
import com.boracomer.core.catalog.data.dto.RestaurantSummaryDto
import com.boracomer.core.money.Money

/**
 * Reproducible demo restaurants and menus shared by all profiles later.
 */
object CatalogSeed {
    val restaurants: List<RestaurantSummaryDto> = listOf(
        RestaurantSummaryDto(
            id = "rst_boteco_do_centro",
            name = "Boteco do Centro",
            cuisine = "Brasileira",
            availability = "OPEN",
            fulfillmentMode = "DELIVERY_AND_PICKUP",
            etaMinutesMin = 25,
            etaMinutesMax = 40,
            deliveryFeeMinor = 599,
            currencyCode = Money.DEFAULT_CURRENCY_CODE,
            priceTier = 2,
        ),
        RestaurantSummaryDto(
            id = "rst_napoli_forno",
            name = "Napoli Forno",
            cuisine = "Italiana",
            availability = "OPEN",
            fulfillmentMode = "DELIVERY",
            etaMinutesMin = 35,
            etaMinutesMax = 50,
            deliveryFeeMinor = 799,
            currencyCode = Money.DEFAULT_CURRENCY_CODE,
            priceTier = 3,
        ),
        RestaurantSummaryDto(
            id = "rst_temaki_house",
            name = "Temaki House",
            cuisine = "Japonesa",
            availability = "PAUSED",
            fulfillmentMode = "DELIVERY_AND_PICKUP",
            etaMinutesMin = 40,
            etaMinutesMax = 55,
            deliveryFeeMinor = 699,
            currencyCode = Money.DEFAULT_CURRENCY_CODE,
            priceTier = 3,
        ),
        RestaurantSummaryDto(
            id = "rst_green_bowl",
            name = "Green Bowl",
            cuisine = "Saudável",
            availability = "CLOSED",
            fulfillmentMode = "PICKUP",
            etaMinutesMin = 15,
            etaMinutesMax = 25,
            deliveryFeeMinor = 0,
            currencyCode = Money.DEFAULT_CURRENCY_CODE,
            priceTier = 2,
        ),
        RestaurantSummaryDto(
            id = "rst_burger_garage",
            name = "Burger Garage",
            cuisine = "Hambúrguer",
            availability = "OPEN",
            fulfillmentMode = "DELIVERY_AND_PICKUP",
            etaMinutesMin = 20,
            etaMinutesMax = 35,
            deliveryFeeMinor = 499,
            currencyCode = Money.DEFAULT_CURRENCY_CODE,
            priceTier = 2,
        ),
    )

    val menusByRestaurantId: Map<String, RestaurantMenuResponseDto> = mapOf(
        "rst_boteco_do_centro" to botecoMenu(),
        "rst_napoli_forno" to napoliMenu(),
        "rst_temaki_house" to temakiMenu(),
        "rst_green_bowl" to greenBowlMenu(),
        "rst_burger_garage" to burgerGarageMenu(),
    )

    fun restaurantById(id: String): RestaurantSummaryDto? =
        restaurants.firstOrNull { it.id == id }

    fun menuByRestaurantId(id: String): RestaurantMenuResponseDto? =
        menusByRestaurantId[id]

    fun availableCuisines(): List<String> =
        restaurants.map { it.cuisine }.distinct().sorted()

    fun restaurantIdsMatchingDishQuery(query: String): Set<String> {
        val normalized = query.trim().lowercase()
        if (normalized.isEmpty()) return emptySet()
        return menusByRestaurantId.filterValues { menu ->
            menu.categories.any { category ->
                category.items.any { item ->
                    item.name.lowercase().contains(normalized) ||
                        item.description.lowercase().contains(normalized)
                }
            }
        }.keys
    }

    private fun botecoMenu() = RestaurantMenuResponseDto(
        restaurantId = "rst_boteco_do_centro",
        categories = listOf(
            MenuCategoryDto(
                id = "cat_petiscos",
                name = "Petiscos",
                items = listOf(
                    MenuItemDto(
                        id = "itm_bolinho_bacalhau",
                        name = "Bolinho de bacalhau",
                        description = "Seis unidades crocantes com aioli de limão.",
                        basePriceMinor = 2890,
                        currencyCode = Money.DEFAULT_CURRENCY_CODE,
                        available = true,
                        allergens = listOf("peixe", "glúten", "ovo"),
                        photoUrl = "demo://boteco/bolinho",
                        modifierGroups = listOf(
                            ModifierGroupDto(
                                id = "mod_molho",
                                name = "Molho",
                                required = true,
                                minSelections = 1,
                                maxSelections = 1,
                                options = listOf(
                                    option("opt_aioli", "Aioli", 0),
                                    option("opt_pimenta", "Pimenta", 0),
                                ),
                            ),
                        ),
                    ),
                    MenuItemDto(
                        id = "itm_pastel_camarao",
                        name = "Pastel de camarão",
                        description = "Massa fina com recheio de camarão e catupiry.",
                        basePriceMinor = 2490,
                        currencyCode = Money.DEFAULT_CURRENCY_CODE,
                        available = false,
                        allergens = listOf("crustáceo", "glúten", "leite"),
                        photoUrl = "demo://boteco/pastel",
                    ),
                ),
            ),
            MenuCategoryDto(
                id = "cat_pratos",
                name = "Pratos",
                items = listOf(
                    MenuItemDto(
                        id = "itm_feijoada",
                        name = "Feijoada completa",
                        description = "Acompanha arroz, farofa, couve e laranja.",
                        basePriceMinor = 4590,
                        currencyCode = Money.DEFAULT_CURRENCY_CODE,
                        available = true,
                        allergens = listOf("sem alérgenos declarados"),
                        photoUrl = "demo://boteco/feijoada",
                        modifierGroups = listOf(
                            ModifierGroupDto(
                                id = "mod_adicionais_feijoada",
                                name = "Adicionais",
                                required = false,
                                minSelections = 0,
                                maxSelections = 2,
                                options = listOf(
                                    option("opt_torresmo", "Torresmo", 600),
                                    option("opt_banana", "Banana à milanesa", 700),
                                ),
                            ),
                        ),
                    ),
                ),
            ),
        ),
    )

    private fun napoliMenu() = RestaurantMenuResponseDto(
        restaurantId = "rst_napoli_forno",
        categories = listOf(
            MenuCategoryDto(
                id = "cat_pizzas",
                name = "Pizzas",
                items = listOf(
                    MenuItemDto(
                        id = "itm_margherita",
                        name = "Margherita",
                        description = "Molho de tomate, mussarela de búfala e manjericão.",
                        basePriceMinor = 5290,
                        currencyCode = Money.DEFAULT_CURRENCY_CODE,
                        available = true,
                        allergens = listOf("glúten", "leite"),
                        photoUrl = "demo://napoli/margherita",
                        modifierGroups = listOf(
                            ModifierGroupDto(
                                id = "mod_borda",
                                name = "Borda",
                                required = true,
                                minSelections = 1,
                                maxSelections = 1,
                                options = listOf(
                                    option("opt_borda_tradicional", "Tradicional", 0),
                                    option("opt_borda_catupiry", "Catupiry", 900),
                                ),
                            ),
                        ),
                    ),
                ),
            ),
        ),
    )

    private fun temakiMenu() = RestaurantMenuResponseDto(
        restaurantId = "rst_temaki_house",
        categories = listOf(
            MenuCategoryDto(
                id = "cat_temakis",
                name = "Temakis",
                items = listOf(
                    MenuItemDto(
                        id = "itm_temaki_salmao",
                        name = "Temaki de salmão",
                        description = "Salmão fresco, cream cheese e cebolinha.",
                        basePriceMinor = 3290,
                        currencyCode = Money.DEFAULT_CURRENCY_CODE,
                        available = true,
                        allergens = listOf("peixe", "leite", "gergelim"),
                        photoUrl = "demo://temaki/salmao",
                    ),
                ),
            ),
        ),
    )

    private fun greenBowlMenu() = RestaurantMenuResponseDto(
        restaurantId = "rst_green_bowl",
        categories = listOf(
            MenuCategoryDto(
                id = "cat_bowls",
                name = "Bowls",
                items = listOf(
                    MenuItemDto(
                        id = "itm_bowl_quinoa",
                        name = "Bowl de quinoa",
                        description = "Quinoa, grão-de-bico, abacate e molho tahine.",
                        basePriceMinor = 3490,
                        currencyCode = Money.DEFAULT_CURRENCY_CODE,
                        available = true,
                        allergens = listOf("gergelim"),
                        photoUrl = "demo://green/quinoa",
                    ),
                ),
            ),
        ),
    )

    private fun burgerGarageMenu() = RestaurantMenuResponseDto(
        restaurantId = "rst_burger_garage",
        categories = listOf(
            MenuCategoryDto(
                id = "cat_burgers",
                name = "Burgers",
                items = listOf(
                    MenuItemDto(
                        id = "itm_classic_smash",
                        name = "Classic Smash",
                        description = "Dois blends smash, queijo cheddar e molho da casa.",
                        basePriceMinor = 3790,
                        currencyCode = Money.DEFAULT_CURRENCY_CODE,
                        available = true,
                        allergens = listOf("glúten", "leite", "ovo"),
                        photoUrl = "demo://burger/classic",
                        modifierGroups = listOf(
                            ModifierGroupDto(
                                id = "mod_ponto",
                                name = "Ponto da carne",
                                required = true,
                                minSelections = 1,
                                maxSelections = 1,
                                options = listOf(
                                    option("opt_mal_passado", "Mal passado", 0),
                                    option("opt_ao_ponto", "Ao ponto", 0),
                                ),
                            ),
                            ModifierGroupDto(
                                id = "mod_extras_burger",
                                name = "Extras",
                                required = false,
                                minSelections = 0,
                                maxSelections = 3,
                                options = listOf(
                                    option("opt_bacon", "Bacon", 500),
                                    option("opt_ovo", "Ovo", 400),
                                    option("opt_cheddar_extra", "Cheddar extra", 450),
                                ),
                            ),
                        ),
                    ),
                    MenuItemDto(
                        id = "itm_batata_frita",
                        name = "Batata frita",
                        description = "Porção individual com sal e páprica.",
                        basePriceMinor = 1490,
                        currencyCode = Money.DEFAULT_CURRENCY_CODE,
                        available = true,
                        allergens = listOf("sem alérgenos declarados"),
                        photoUrl = "demo://burger/fries",
                    ),
                ),
            ),
        ),
    )

    private fun option(id: String, name: String, priceDeltaMinor: Long) =
        ModifierOptionDto(
            id = id,
            name = name,
            priceDeltaMinor = priceDeltaMinor,
            currencyCode = Money.DEFAULT_CURRENCY_CODE,
        )
}
