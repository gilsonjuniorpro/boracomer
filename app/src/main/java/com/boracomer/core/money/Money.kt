package com.boracomer.core.money

/**
 * Monetary amount in minor units (e.g. cents) with an ISO 4217 currency code.
 * Keeps totals integer-safe across catalog, cart and payment flows.
 */
data class Money(
    val amountMinor: Long,
    val currencyCode: String = DEFAULT_CURRENCY_CODE,
) {
    init {
        require(currencyCode.length == 3) {
            "currencyCode must be a 3-letter ISO 4217 code"
        }
        require(amountMinor >= 0) {
            "amountMinor must be non-negative"
        }
    }

    companion object {
        const val DEFAULT_CURRENCY_CODE = "BRL"

        fun brl(amountMinor: Long): Money = Money(amountMinor = amountMinor, currencyCode = DEFAULT_CURRENCY_CODE)
    }
}
