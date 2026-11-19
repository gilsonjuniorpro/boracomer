package com.boracomer.core.catalog.data

import com.boracomer.core.catalog.data.dto.DiscoverRestaurantsResponseDto
import com.boracomer.core.catalog.data.dto.ListRestaurantsResponseDto
import com.boracomer.core.catalog.domain.CatalogError
import com.boracomer.core.catalog.domain.RestaurantDiscoveryFilter
import com.boracomer.core.catalog.fakes.FakeCatalogDataSource
import com.boracomer.core.catalog.fakes.sampleRestaurantDto
import com.boracomer.core.demo.DemoNetworkSimulator
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Test

class CatalogRepositoryImplTest {

    @Test
    fun listRestaurants_mapsDtosToDomain() = runTest {
        val dataSource = FakeCatalogDataSource(
            response = ListRestaurantsResponseDto(listOf(sampleRestaurantDto(id = "rst_a"))),
        )
        val repository = CatalogRepositoryImpl(dataSource)

        val result = repository.listRestaurants()

        assertThat(result.isSuccess).isTrue()
        assertThat(result.getOrThrow().single().id.value).isEqualTo("rst_a")
    }

    @Test
    fun listRestaurants_mapsForcedNetworkFailureToUnavailable() = runTest {
        val dataSource = FakeCatalogDataSource(
            error = IllegalStateException(DemoNetworkSimulator.FORCED_FAILURE_MESSAGE),
        )
        val repository = CatalogRepositoryImpl(dataSource)

        val result = repository.listRestaurants()

        assertThat(result.exceptionOrNull()).isEqualTo(CatalogError.Unavailable)
    }

    @Test
    fun listRestaurants_mapsUnknownFailures() = runTest {
        val dataSource = FakeCatalogDataSource(error = IllegalStateException("boom"))
        val repository = CatalogRepositoryImpl(dataSource)

        val result = repository.listRestaurants()

        assertThat(result.exceptionOrNull()).isInstanceOf(CatalogError.Unknown::class.java)
    }

    @Test
    fun listRestaurants_passthroughCatalogError() = runTest {
        val dataSource = FakeCatalogDataSource(error = CatalogError.Unavailable)
        val repository = CatalogRepositoryImpl(dataSource)

        assertThat(repository.listRestaurants().exceptionOrNull()).isEqualTo(CatalogError.Unavailable)
    }

    @Test
    fun discoverRestaurants_mapsFilterAndCuisines() = runTest {
        val dto = sampleRestaurantDto(id = "rst_a").copy(cuisine = "Japonesa")
        val dataSource = FakeCatalogDataSource(
            discoverResponse = DiscoverRestaurantsResponseDto(
                restaurants = listOf(dto),
                availableCuisines = listOf("Japonesa"),
            ),
        )
        val repository = CatalogRepositoryImpl(dataSource)

        val result = repository.discoverRestaurants(
            RestaurantDiscoveryFilter(
                query = "temaki",
                cuisine = "Japonesa",
                maxPriceTier = 3,
                maxEtaMinutes = 40,
            ),
        ).getOrThrow()

        assertThat(result.restaurants.single().id.value).isEqualTo("rst_a")
        assertThat(result.availableCuisines).containsExactly("Japonesa")
    }
}
