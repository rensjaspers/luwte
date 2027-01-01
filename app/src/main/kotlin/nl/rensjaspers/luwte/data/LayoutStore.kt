package nl.rensjaspers.luwte.data

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import nl.rensjaspers.luwte.domain.HomeLayout

class LayoutStore(private val context: Context, private val json: Json) {
    private val preferences = context.getSharedPreferences("layout", Context.MODE_PRIVATE)
    private val current = MutableStateFlow(readSaved() ?: readDefault())
    val layout: StateFlow<HomeLayout> = current.asStateFlow()

    fun save(layout: HomeLayout) {
        preferences.edit { putString(KEY, json.encodeToString(layout)) }
        current.value = layout
    }

    private fun readSaved(): HomeLayout? {
        val saved = preferences.getString(KEY, null) ?: return null
        return try {
            json.decodeFromString<HomeLayout>(saved)
        } catch (_: SerializationException) {
            null
        }
    }

    private fun readDefault(): HomeLayout {
        val content = context.assets.open("default_layout.json").bufferedReader().use { it.readText() }
        return json.decodeFromString(content)
    }

    private companion object {
        const val KEY = "layout"
    }
}
