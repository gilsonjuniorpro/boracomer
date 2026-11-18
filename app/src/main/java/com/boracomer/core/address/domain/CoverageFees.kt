package com.boracomer.core.address.domain

data class CoverageFees(
    val deliveryFeeMinor: Long,
    val serviceFeeMinor: Long,
) {
    init {
        require(deliveryFeeMinor >= 0)
        require(serviceFeeMinor >= 0)
    }

    companion object {
        val defaults = CoverageFees(
            deliveryFeeMinor = 799L,
            serviceFeeMinor = 199L,
        )
        val presets: List<CoverageFees> = listOf(
            defaults,
            CoverageFees(deliveryFeeMinor = 499L, serviceFeeMinor = 199L),
            CoverageFees(deliveryFeeMinor = 999L, serviceFeeMinor = 299L),
        )
    }
}
