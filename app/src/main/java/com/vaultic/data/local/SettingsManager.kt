package com.vaultic.data.local

import android.content.Context
import android.content.SharedPreferences
import com.vaultic.data.model.Currency
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsManager @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs: SharedPreferences = context.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    private val _currency = MutableStateFlow(getCurrency())
    val currency: StateFlow<Currency> = _currency.asStateFlow()

    fun getCurrency(): Currency {
        val currencyCode = prefs.getString(KEY_CURRENCY, Currency.USD.code)
        return Currency.fromCode(currencyCode ?: Currency.USD.code)
    }

    fun setCurrency(currency: Currency) {
        prefs.edit().putString(KEY_CURRENCY, currency.code).apply()
        _currency.value = currency
    }

    companion object {
        private const val PREFS_NAME = "vaultic_settings"
        private const val KEY_CURRENCY = "currency"
    }
}
