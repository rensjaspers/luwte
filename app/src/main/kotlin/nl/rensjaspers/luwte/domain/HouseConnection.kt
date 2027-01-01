package nl.rensjaspers.luwte.domain

import java.net.MalformedURLException
import java.net.URI
import java.net.URISyntaxException

data class HouseConnection(val url: String, val key: String) {
    fun isValid(): Boolean {
        try {
            val address = URI(url).parseServerAuthority().toURL()
            return address.protocol in setOf("http", "https") && address.host.isNotEmpty()
        } catch (_: URISyntaxException) {
            return false
        } catch (_: MalformedURLException) {
            return false
        } catch (_: IllegalArgumentException) {
            return false
        }
    }
}
