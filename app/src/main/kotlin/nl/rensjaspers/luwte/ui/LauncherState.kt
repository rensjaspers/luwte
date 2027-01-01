package nl.rensjaspers.luwte.ui

import nl.rensjaspers.luwte.domain.HomeTile
import nl.rensjaspers.luwte.domain.HouseFeed
import nl.rensjaspers.luwte.domain.InstalledApp
import nl.rensjaspers.luwte.ui.menu.OptionMenu

enum class Tool(val label: String) {
    ALL_APPS("Alle apps"),
    SOURCES("Bronnen"),
    SETTINGS("Instellingen"),
}

enum class HomeRow { TILES, TOOLS }

data class HomeState(
    val tiles: List<HomeTile> = emptyList(),
    val tools: List<Tool> = listOf(Tool.ALL_APPS, Tool.SETTINGS),
    val row: HomeRow = HomeRow.TILES,
    val tileIndex: Int = 0,
    val toolIndex: Int = 0,
    val isMoving: Boolean = false,
) {
    val selectedTile: HomeTile? get() = tiles.getOrNull(tileIndex)
}

data class AppsState(val apps: List<InstalledApp> = emptyList(), val pinned: Set<String> = emptySet(), val selected: Int = 0)

data class HouseState(val feed: HouseFeed? = null, val isUnreachable: Boolean = false)

data class LauncherState(
    val isShowingApps: Boolean = false,
    val menu: OptionMenu? = null,
    val notice: String? = null,
)
