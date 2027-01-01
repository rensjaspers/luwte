package nl.rensjaspers.luwte.ui.home

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Doorbell
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Flatware
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalLaundryService
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import nl.rensjaspers.luwte.ui.theme.Palette

object HouseStyle {
    private val icons = mapOf(
        "alert" to Icons.Rounded.ErrorOutline,
        "washer" to Icons.Rounded.LocalLaundryService,
        "dishwasher" to Icons.Rounded.Flatware,
        "vacuum" to Icons.Rounded.CleaningServices,
        "doorbell" to Icons.Rounded.Doorbell,
        "energy" to Icons.Rounded.Bolt,
        "sun" to Icons.Rounded.WbSunny,
        "climate" to Icons.Rounded.Thermostat,
    )

    fun findIcon(name: String): ImageVector = icons[name] ?: Icons.Rounded.Home

    fun findColor(level: String): Color = when (level) {
        "alert" -> Palette.alert
        "active" -> Palette.active
        else -> Palette.muted
    }
}
