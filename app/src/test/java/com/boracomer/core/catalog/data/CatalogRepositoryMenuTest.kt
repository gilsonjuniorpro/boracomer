package com.boracomer.core.catalog.data

import com.boracomer.core.catalog.data.dto.RestaurantResponseDto
import com.boracomer.core.catalog.data.mock.CatalogSeed
import com.boracomer.core.catalog.domain.CatalogError
import com.boracomer.core.catalog.domain.RestaurantId
import com.boracomer.core.catalog.fakes.FakeCatalogDataSource
import com.boracomer.core.catalog.fakes.sampleRestaurantDto
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Test

class CatalogRepositoryMenuTest {

    @Test
    fun getRestaurant_returnsMappedSummary() = runTest {
        val dto = sampleRestaurantDto(id = "rst_sample")
        val repository = CatalogRepositoryImpl(
            FakeCatalogDataSource(restaurantResponse = RestaurantResponseDto(dto)),
        )

        val result = repository.getRestaurant(RestaurantId("rst_sample"))

        assertThat(result.getOrThrow().id.value).isEqualTo("rst_sample")
        assertThat(result.getOrThrow().name).isEqualTo("Sample")
    }

    @Test
    fun getMenu_returnsMappedCategories() = runTest {
        val menuDto = CatalogSeed.menuByRestaurantId("rst_burger_garage")!!
        val repository = CatalogRepositoryImpl(
            FakeCatalogDataSource(menuResponse = menuDto),
        )

        val result = repository.getMenu(RestaurantId("rst_burger_garage"))

        assertThat(result.getOrThrow().categories.first().items).isNotEmpty()
        assertThat(result.getOrThrow().categories.first().items.first().modifierGroups).isNotEmpty()
    }

    @Test
    fun getRestaurant_mapsNotFound() = runTest {
        val repository = CatalogRepositoryImpl(FakeCatalogDataSource())

        val result = repository.getRestaurant(RestaurantId("rst_missing"))

        assertThat(result.exceptionOrNull()).isEqualTo(CatalogError.NotFound)
    }
}
