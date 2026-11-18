package com.boracomer.core.address.domain

data class AddressId(val value: String) {
    init {
        require(value.isNotBlank())
    }
}

data class DeliveryAddress(
    val id: AddressId,
    val label: String,
    val street: String,
    val number: String,
    val neighborhood: String,
    val city: String,
    val state: String,
    val postalCode: String,
    val latitude: Double,
    val longitude: Double,
) {
    init {
        require(label.isNotBlank())
        require(street.isNotBlank())
        require(neighborhood.isNotBlank())
        require(city.isNotBlank())
        require(postalCode.isNotBlank())
    }

    val shortLine: String
        get() = "$street, $number — $neighborhood"
}

sealed class CoverageStatus {
    data class InCoverage(
        val areaName: String,
        val etaMinutesMin: Int,
        val etaMinutesMax: Int,
    ) : CoverageStatus()

    data object OutOfCoverage : CoverageStatus()
}

data class CoverageArea(
    val id: String,
    val name: String,
    val neighborhoodKeywords: Set<String>,
    val postalCodePrefixes: Set<String>,
    val etaMinutesMin: Int,
    val etaMinutesMax: Int,
)
