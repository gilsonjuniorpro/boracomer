package com.boracomer.core.courier.data

import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test

class InMemoryCourierAvailabilityRepositoryTest {

    @Test
    fun setOnline_updatesFlow() = runTest {
        val repository = InMemoryCourierAvailabilityRepository()
        assertThat(repository.isOnline.first()).isFalse()

        repository.setOnline(true)
        assertThat(repository.isOnline.first()).isTrue()

        repository.setOnline(false)
        assertThat(repository.isOnline.first()).isFalse()
    }
}
