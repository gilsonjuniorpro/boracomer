package com.boracomer.core.checkout.domain

interface CheckoutRepository {
    suspend fun quote(): Result<CheckoutQuote>
}
