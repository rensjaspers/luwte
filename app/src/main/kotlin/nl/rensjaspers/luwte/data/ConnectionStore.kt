package nl.rensjaspers.luwte.data

import android.content.Context
import androidx.core.content.edit
import nl.rensjaspers.luwte.domain.HouseConnection

class ConnectionStore(context: Context) {
    private val preferences = context.getSharedPreferences("connection", Context.MODE_PRIVATE)

    fun read(): HouseConnection? {
        val url = preferences.getString("url", null) ?: return null
        val key = preferences.getString("key", null) ?: return null
        return HouseConnection(url, key)
    }

    fun save(connection: HouseConnection) {
        preferences.edit {
            putString("url", connection.url)
            putString("key", connection.key)
        }
    }
}
