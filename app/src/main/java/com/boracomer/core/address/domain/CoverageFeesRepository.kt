package com.boracomer.core.address.domain

import kotlinx.coroutines.flow.Flow

interface CoverageFeesRepository {
    val fees: Flow<CoverageFees>

    suspend fun setFees(fees: CoverageFees)
}
