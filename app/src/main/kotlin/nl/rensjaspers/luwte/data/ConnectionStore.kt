package nl.rensjaspers.luwte.data

import android.content.Context
import androidx.core.content.edit
import androidx.core.net.toUri

data class HouseConnection(val url: String, val key: String) {
    fun isValid(): Boolean {
        val address = url.toUri()
        return address.scheme in setOf("http", "https") && !address.host.isNullOrEmpty()
    }
}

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
