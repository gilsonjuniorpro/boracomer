package com.boracomer.core.address.data

import com.boracomer.core.address.domain.AddressId
import com.boracomer.core.address.domain.CoverageArea
import com.boracomer.core.address.domain.CoverageStatus
import com.boracomer.core.address.domain.DeliveryAddress

object CoverageSeed {
    val areas: List<CoverageArea> = listOf(
        CoverageArea(
            id = "area_centro",
            name = "Centro",
            neighborhoodKeywords = setOf("centro", "sé", "republica", "república"),
            postalCodePrefixes = setOf("010", "011", "012"),
            etaMinutesMin = 25,
            etaMinutesMax = 45,
        ),
        CoverageArea(
            id = "area_jardins",
            name = "Jardins",
            neighborhoodKeywords = setOf("jardins", "jardim paulista", "cerqueira césar"),
            postalCodePrefixes = setOf("014"),
            etaMinutesMin = 30,
            etaMinutesMax = 50,
        ),
    )

    val demoAddresses: List<DeliveryAddress> = listOf(
        DeliveryAddress(
            id = AddressId("addr_centro_demo"),
            label = "Casa — Centro",
            street = "Rua Direita",
            number = "100",
            neighborhood = "Centro",
            city = "São Paulo",
            state = "SP",
            postalCode = "01001-000",
            latitude = -23.5505,
            longitude = -46.6333,
        ),
        DeliveryAddress(
            id = AddressId("addr_jardins_demo"),
            label = "Trabalho — Jardins",
            street = "Alameda Santos",
            number = "700",
            neighborhood = "Jardins",
            city = "São Paulo",
            state = "SP",
            postalCode = "01418-000",
            latitude = -23.5667,
            longitude = -46.6533,
        ),
        DeliveryAddress(
            id = AddressId("addr_fora_demo"),
            label = "Fora da área",
            street = "Av. Brasil",
            number = "5000",
            neighborhood = "Moema",
            city = "São Paulo",
            state = "SP",
            postalCode = "04084-000",
            latitude = -23.6010,
            longitude = -46.6650,
        ),
    )

    fun coverageFor(address: DeliveryAddress): CoverageStatus {
        val neighborhood = address.neighborhood.lowercase()
        val postalPrefix = address.postalCode.filter { it.isDigit() }.take(3)
        val area = areas.firstOrNull { coverageArea ->
            coverageArea.neighborhoodKeywords.any { keyword -> neighborhood.contains(keyword) } ||
                coverageArea.postalCodePrefixes.any { prefix -> postalPrefix.startsWith(prefix) }
        }
        return if (area == null) {
            CoverageStatus.OutOfCoverage
        } else {
            CoverageStatus.InCoverage(
                areaName = area.name,
                etaMinutesMin = area.etaMinutesMin,
                etaMinutesMax = area.etaMinutesMax,
            )
        }
    }
}
