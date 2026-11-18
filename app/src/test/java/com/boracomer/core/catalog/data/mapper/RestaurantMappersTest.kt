package com.boracomer.core.catalog.data.mapper

import com.boracomer.core.catalog.domain.FulfillmentMode
import com.boracomer.core.catalog.domain.RestaurantAvailability
import com.boracomer.core.catalog.fakes.sampleRestaurantDto
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class RestaurantMappersTest {

    @Test
    fun toDomain_mapsSeedFields() {
        val domain = sampleRestaurantDto(
            id = "rst_boteco_do_centro",
            availability = "PAUSED",
            fulfillmentMode = "DELIVERY_AND_PICKUP",
            deliveryFeeMinor = 599,
        ).toDomain()

        assertThat(domain.id.value).isEqualTo("rst_boteco_do_centro")
        assertThat(domain.availability).isEqualTo(RestaurantAvailability.PAUSED)
        assertThat(domain.fulfillmentMode).isEqualTo(FulfillmentMode.DELIVERY_AND_PICKUP)
        assertThat(domain.deliveryFee.amountMinor).isEqualTo(599)
        assertThat(domain.deliveryFee.currencyCode).isEqualTo("BRL")
    }
}
