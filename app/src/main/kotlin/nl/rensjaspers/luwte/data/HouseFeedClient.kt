package nl.rensjaspers.luwte.data

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import nl.rensjaspers.luwte.domain.HouseConnection
import nl.rensjaspers.luwte.domain.HouseFeed

class HouseFeedClient(private val connections: ConnectionStore, private val json: Json) {
    fun isConfigured(): Boolean = connections.read() != null

    suspend fun load(): HouseFeed? = withContext(Dispatchers.IO) {
        val connection = connections.read() ?: return@withContext null
        try {
            json.decodeFromString<HouseFeed>(request(connection))
        } catch (_: IOException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    private fun request(connection: HouseConnection): String {
        val http = URL(connection.url).openConnection() as HttpURLConnection
        http.connectTimeout = TIMEOUT_MS
        http.readTimeout = TIMEOUT_MS
        http.instanceFollowRedirects = false
        http.setRequestProperty("X-Luwte-Key", connection.key)
        try {
            return http.inputStream.bufferedReader().use { it.readText() }
        } finally {
            http.disconnect()
        }
    }

    private companion object {
        const val TIMEOUT_MS = 5_000
    }
}
