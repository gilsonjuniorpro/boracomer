package com.boracomer.core.catalog.data

import com.boracomer.core.catalog.data.mapper.toDomain
import com.boracomer.core.catalog.domain.CatalogError
import com.boracomer.core.catalog.domain.CatalogRepository
import com.boracomer.core.catalog.domain.RestaurantSummary
import com.boracomer.core.demo.DemoNetworkSimulator
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CatalogRepositoryImpl @Inject constructor(
    private val dataSource: CatalogDataSource,
) : CatalogRepository {
    override suspend fun listRestaurants(): Result<List<RestaurantSummary>> =
        runCatching {
            dataSource.listRestaurants().restaurants.map { it.toDomain() }
        }.fold(
            onSuccess = { Result.success(it) },
            onFailure = { throwable ->
                Result.failure(throwable.toCatalogError())
            },
        )
}

private fun Throwable.toCatalogError(): CatalogError =
    when {
        this is CatalogError -> this
        message == DemoNetworkSimulator.FORCED_FAILURE_MESSAGE -> CatalogError.Unavailable
        else -> CatalogError.Unknown(message ?: "Unknown catalog error")
    }
