package com.boracomer.core.address.data

import com.boracomer.core.address.domain.AddressId
import com.boracomer.core.address.domain.CoverageStatus
import com.boracomer.core.address.domain.DeliveryAddress
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class CoverageSeedTest {

    @Test
    fun coverageFor_centroAddress_isInCoverage() {
        val status = CoverageSeed.coverageFor(CoverageSeed.demoAddresses.first { it.id.value == "addr_centro_demo" })

        assertThat(status).isInstanceOf(CoverageStatus.InCoverage::class.java)
        val inCoverage = status as CoverageStatus.InCoverage
        assertThat(inCoverage.areaName).isEqualTo("Centro")
    }

    @Test
    fun coverageFor_moemaAddress_isOutOfCoverage() {
        val status = CoverageSeed.coverageFor(CoverageSeed.demoAddresses.first { it.id.value == "addr_fora_demo" })

        assertThat(status).isEqualTo(CoverageStatus.OutOfCoverage)
    }

    @Test
    fun coverageFor_matchesPostalPrefixEvenWithDifferentNeighborhoodLabel() {
        val address = DeliveryAddress(
            id = AddressId("addr_postal"),
            label = "CEP Jardins",
            street = "Rua Teste",
            number = "1",
            neighborhood = "Bairro Qualquer",
            city = "São Paulo",
            state = "SP",
            postalCode = "01420-000",
            latitude = -23.56,
            longitude = -46.65,
        )

        val status = CoverageSeed.coverageFor(address) as CoverageStatus.InCoverage
        assertThat(status.areaName).isEqualTo("Jardins")
    }
}
