package nl.rensjaspers.luwte.data

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppearanceStore(context: Context) {
    private val preferences = context.getSharedPreferences("appearance", Context.MODE_PRIVATE)
    private val current = MutableStateFlow(preferences.getBoolean(KEY, true))
    val isPureBlack: StateFlow<Boolean> = current.asStateFlow()

    fun setPureBlack(isPureBlack: Boolean) {
        preferences.edit { putBoolean(KEY, isPureBlack) }
        current.value = isPureBlack
    }

    private companion object {
        const val KEY = "isPureBlack"
    }
}
