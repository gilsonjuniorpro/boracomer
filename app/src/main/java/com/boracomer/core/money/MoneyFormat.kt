package com.boracomer.core.money

import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

fun Money.formatBrl(): String {
    val format = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"))
    format.currency = Currency.getInstance(currencyCode)
    return format.format(amountMinor / 100.0)
}
