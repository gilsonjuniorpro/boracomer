package com.boracomer.feature.customer.menu

import androidx.lifecycle.SavedStateHandle
import com.boracomer.core.catalog.domain.CatalogError
import com.boracomer.core.catalog.domain.FulfillmentMode
import com.boracomer.core.catalog.domain.MenuCategory
import com.boracomer.core.catalog.domain.MenuItem
import com.boracomer.core.catalog.domain.MenuItemId
import com.boracomer.core.catalog.domain.RestaurantAvailability
import com.boracomer.core.catalog.domain.RestaurantId
import com.boracomer.core.catalog.domain.RestaurantMenu
import com.boracomer.core.catalog.domain.RestaurantSummary
import com.boracomer.core.catalog.fakes.FakeCatalogRepository
import com.boracomer.core.money.Money
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RestaurantMenuViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun init_emitsSuccessWhenRestaurantAndMenuLoad() = runTest(dispatcher) {
        val restaurant = sampleRestaurant()
        val menu = sampleMenu(restaurant.id)
        val viewModel = RestaurantMenuViewModel(
            savedStateHandle = SavedStateHandle(
                mapOf("restaurantId" to restaurant.id.value),
            ),
            catalogRepository = FakeCatalogRepository(
                restaurantResult = Result.success(restaurant),
                menuResult = Result.success(menu),
            ),
        )

        advanceUntilIdle()

        val state = viewModel.uiState.value as RestaurantMenuUiState.Success
        assertThat(state.restaurant).isEqualTo(restaurant)
        assertThat(state.menu).isEqualTo(menu)
    }

    @Test
    fun init_emitsNotFoundWhenRestaurantMissing() = runTest(dispatcher) {
        val viewModel = RestaurantMenuViewModel(
            savedStateHandle = SavedStateHandle(mapOf("restaurantId" to "rst_missing")),
            catalogRepository = FakeCatalogRepository(
                restaurantResult = Result.failure(CatalogError.NotFound),
                menuResult = Result.success(sampleMenu(RestaurantId("rst_missing"))),
            ),
        )

        advanceUntilIdle()

        val state = viewModel.uiState.value as RestaurantMenuUiState.Error
        assertThat(state.reason).isEqualTo(RestaurantMenuErrorReason.NOT_FOUND)
    }

    @Test
    fun refresh_reloadsMenuAfterFailure() = runTest(dispatcher) {
        val restaurant = sampleRestaurant()
        val menu = sampleMenu(restaurant.id)
        val repository = FakeCatalogRepository(
            restaurantResult = Result.failure(CatalogError.Unavailable),
            menuResult = Result.failure(CatalogError.Unavailable),
        )
        val viewModel = RestaurantMenuViewModel(
            savedStateHandle = SavedStateHandle(mapOf("restaurantId" to restaurant.id.value)),
            catalogRepository = repository,
        )
        advanceUntilIdle()

        repository.restaurantResult = Result.success(restaurant)
        repository.menuResult = Result.success(menu)
        viewModel.refresh()
        advanceUntilIdle()

        assertThat(viewModel.uiState.value).isInstanceOf(RestaurantMenuUiState.Success::class.java)
    }

    private fun sampleRestaurant(): RestaurantSummary =
        RestaurantSummary(
            id = RestaurantId("rst_sample"),
            name = "Sample",
            cuisine = "Brasileira",
            availability = RestaurantAvailability.OPEN,
            fulfillmentMode = FulfillmentMode.DELIVERY,
            etaMinutesMin = 20,
            etaMinutesMax = 30,
            deliveryFee = Money.brl(500),
            priceTier = 2,
        )

    private fun sampleMenu(restaurantId: RestaurantId): RestaurantMenu =
        RestaurantMenu(
            restaurantId = restaurantId,
            categories = listOf(
                MenuCategory(
                    id = "cat_main",
                    name = "Principais",
                    items = listOf(
                        MenuItem(
                            id = MenuItemId("itm_1"),
                            name = "Prato",
                            description = "Descrição",
                            basePrice = Money.brl(2500),
                            available = true,
                            allergens = listOf("glúten"),
                            photoUrl = null,
                            modifierGroups = emptyList(),
                        ),
                    ),
                ),
            ),
        )
}
