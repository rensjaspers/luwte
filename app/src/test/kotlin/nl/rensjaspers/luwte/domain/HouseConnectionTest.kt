package nl.rensjaspers.luwte.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class HouseConnectionTest {
    @Test
    fun `accepts only complete web addresses`() {
        val addresses = mapOf(
            "http://192.168.1.2:8123/api/luwte" to true,
            "https://home.example/api/luwte" to true,
            "file:///etc/hosts" to false,
            "https://" to false,
            "http://home.example:abc/api/luwte" to false,
            "home.example" to false,
            "" to false,
        )
        assertEquals(addresses, addresses.mapValues { HouseConnection(it.key, "key").isValid() })
    }
}
