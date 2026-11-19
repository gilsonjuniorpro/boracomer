package com.boracomer.core.catalog.data.dto

import com.google.common.truth.Truth.assertThat
import kotlinx.serialization.json.Json
import org.junit.Test

class CatalogErrorDtoTest {

    @Test
    fun serializesAndDeserializes() {
        val dto = CatalogErrorDto(code = "NOT_FOUND", message = "missing")
        val encoded = Json.encodeToString(CatalogErrorDto.serializer(), dto)
        val decoded = Json.decodeFromString(CatalogErrorDto.serializer(), encoded)

        assertThat(decoded).isEqualTo(dto)
    }
}
