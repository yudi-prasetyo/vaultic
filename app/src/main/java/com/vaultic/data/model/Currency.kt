package com.vaultic.data.model

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

enum class Currency(
    val code: String,
    val symbol: String,
    val displayName: String,
    val thousandsSeparator: Char,
    val decimalSeparator: Char,
    val decimalPlaces: Int
) {
    USD(
        code = "USD",
        symbol = "$",
        displayName = "US Dollar",
        thousandsSeparator = ',',
        decimalSeparator = '.',
        decimalPlaces = 2
    ),
    IDR(
        code = "IDR",
        symbol = "Rp",
        displayName = "Indonesian Rupiah",
        thousandsSeparator = '.',
        decimalSeparator = ',',
        decimalPlaces = 0
    ),
    EUR(
        code = "EUR",
        symbol = "€",
        displayName = "Euro",
        thousandsSeparator = '.',
        decimalSeparator = ',',
        decimalPlaces = 2
    );

    companion object {
        fun fromCode(code: String): Currency {
            return values().find { it.code == code } ?: USD
        }
    }
}

fun formatAmount(amount: Double, currency: Currency = Currency.USD): String {
    val symbols = DecimalFormatSymbols(Locale.US).apply {
        groupingSeparator = currency.thousandsSeparator
        decimalSeparator = currency.decimalSeparator
    }

    val pattern = if (currency.decimalPlaces > 0) {
        "#,##0.${"0".repeat(currency.decimalPlaces)}"
    } else {
        "#,##0"
    }

    val formatter = DecimalFormat(pattern, symbols)
    val formattedNumber = formatter.format(amount)

    return "${currency.symbol} $formattedNumber"
}
