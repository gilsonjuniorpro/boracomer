package com.boracomer.core.address.data

import com.boracomer.core.address.domain.CoverageFees
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test

class InMemoryCoverageFeesRepositoryTest {

    @Test
    fun setFees_updatesObservedFees() = runTest {
        val repository = InMemoryCoverageFeesRepository()
        val fees = CoverageFees(deliveryFeeMinor = 900, serviceFeeMinor = 250)

        repository.setFees(fees)

        assertThat(repository.fees.first()).isEqualTo(fees)
    }
}
