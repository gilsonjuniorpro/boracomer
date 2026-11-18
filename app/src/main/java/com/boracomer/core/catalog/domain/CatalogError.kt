package com.boracomer.core.catalog.domain

sealed class CatalogError : Exception() {
    data object Unavailable : CatalogError() {
        private fun readResolve(): Any = Unavailable
    }

    data object NotFound : CatalogError() {
        private fun readResolve(): Any = NotFound
    }

    data class Unknown(override val message: String) : CatalogError()
}
