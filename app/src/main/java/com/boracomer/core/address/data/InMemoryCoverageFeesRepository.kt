package com.boracomer.core.address.data

import com.boracomer.core.address.domain.CoverageFees
import com.boracomer.core.address.domain.CoverageFeesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InMemoryCoverageFeesRepository @Inject constructor() : CoverageFeesRepository {
    private val feesState = MutableStateFlow(CoverageFees.defaults)

    override val fees: Flow<CoverageFees> = feesState.asStateFlow()

    override suspend fun setFees(fees: CoverageFees) {
        feesState.value = fees
    }
}
