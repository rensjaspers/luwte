package nl.rensjaspers.luwte.domain

import kotlinx.serialization.Serializable

@Serializable
data class Shortcut(val packages: List<String>, val chosen: String? = null)

@Serializable
data class HomeLayout(val shortcuts: List<Shortcut>)

data class InstalledApp(val packageName: String, val label: String, val isAllowed: Boolean = true)

data class HomeTile(val shortcut: Shortcut, val app: InstalledApp, val candidates: List<InstalledApp>)
