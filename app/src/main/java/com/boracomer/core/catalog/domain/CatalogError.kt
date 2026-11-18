package com.boracomer.core.catalog.domain

sealed class CatalogError : Exception() {
    data object Unavailable : CatalogError() {
        private fun readResolve(): Any = Unavailable
    }

    data class Unknown(override val message: String) : CatalogError()
}
