package com.boracomer.core.catalog.data

import com.boracomer.core.catalog.domain.RestaurantId
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test

class InMemoryFavoriteRestaurantsRepositoryTest {

    @Test
    fun toggleFavorite_addsAndRemoves() = runTest {
        val repository = InMemoryFavoriteRestaurantsRepository()
        val id = RestaurantId("rst_1")

        assertThat(repository.favoriteIds.first()).isEmpty()
        repository.toggleFavorite(id)
        assertThat(repository.favoriteIds.first()).containsExactly(id)
        repository.toggleFavorite(id)
        assertThat(repository.favoriteIds.first()).isEmpty()
    }
}
