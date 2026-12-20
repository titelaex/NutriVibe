package com.unitbv.fmi.fitnessapp.data.repository

import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Preferinte simple (sistemul de unitati) expuse reactiv ca StateFlow. */
class UserPreferencesRepository(private val prefs: SharedPreferences) {

    private val _useImperial = MutableStateFlow(prefs.getBoolean(KEY_IMPERIAL, false))
    val useImperial: StateFlow<Boolean> = _useImperial.asStateFlow()

    fun setUseImperial(value: Boolean) {
        prefs.edit { putBoolean(KEY_IMPERIAL, value) }
        _useImperial.value = value
    }

    private companion object { const val KEY_IMPERIAL = "use_imperial_units" }
}
