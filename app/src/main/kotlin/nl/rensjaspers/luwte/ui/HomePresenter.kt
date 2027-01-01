package nl.rensjaspers.luwte.ui

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import nl.rensjaspers.luwte.data.LayoutStore
import nl.rensjaspers.luwte.domain.ChildLock
import nl.rensjaspers.luwte.domain.ChildTiles
import nl.rensjaspers.luwte.domain.HomeTile
import nl.rensjaspers.luwte.domain.InstalledApp
import nl.rensjaspers.luwte.domain.LayoutEditor
import nl.rensjaspers.luwte.ui.input.RemotePress

class HomePresenter(
    private val layouts: LayoutStore,
    private val editor: LayoutEditor,
    private val lock: ChildLock,
    private val childTiles: ChildTiles,
) {
    private val current = MutableStateFlow(HomeState())
    private var apps = emptyList<InstalledApp>()
    private var hasSources = false
    val state: StateFlow<HomeState> = current.asStateFlow()

    init {
        arrangeTools()
    }

    fun show(apps: List<InstalledApp>, hasSources: Boolean) {
        this.apps = apps
        this.hasSources = hasSources
        arrangeTools()
        arrangeTiles()
    }

    fun arrangeTiles() {
        val tiles = findTiles()
        current.update {
            val index = it.tileIndex.coerceIn(0, tiles.lastIndex.coerceAtLeast(0))
            it.copy(tiles = tiles, tileIndex = index, row = findRow(it, tiles), isMoving = it.isMoving && tiles.isNotEmpty())
        }
    }

    fun returnToStart() {
        arrangeTools()
        arrangeTiles()
        current.update { it.copy(row = findRow(HomeState(), it.tiles), tileIndex = 0, toolIndex = 0, isMoving = false) }
    }

    fun startMoving() = current.update { it.copy(isMoving = true) }

    fun stopMoving() = current.update { it.copy(isMoving = false) }

    fun removeTile(tile: HomeTile) {
        layouts.save(editor.remove(layouts.layout.value, tile.app, apps))
        arrangeTiles()
    }

    fun chooseApp(tile: HomeTile, app: InstalledApp) {
        layouts.save(editor.chooseApp(layouts.layout.value, tile.shortcut, app.packageName))
        arrangeTiles()
    }

    fun move(press: RemotePress) {
        val state = current.value
        when {
            state.isMoving -> moveTile(state, findStep(press))
            press == RemotePress.DOWN -> current.value = state.copy(row = HomeRow.TOOLS)
            press == RemotePress.UP && state.tiles.isNotEmpty() -> current.value = state.copy(row = HomeRow.TILES)
            else -> current.value = moveSideways(state, findStep(press))
        }
    }

    private fun arrangeTools() {
        val tools = findTools().filter { it != Tool.SOURCES || hasSources }
        current.update { it.copy(tools = tools, toolIndex = it.toolIndex.coerceAtMost(tools.lastIndex)) }
    }

    private fun findTools(): List<Tool> = when {
        lock.isLocked -> listOf(Tool.SOURCES, Tool.UNLOCK)
        lock.isEnabled -> listOf(Tool.ALL_APPS, Tool.SOURCES, Tool.SETTINGS, Tool.LOCK)
        else -> listOf(Tool.ALL_APPS, Tool.SOURCES, Tool.SETTINGS)
    }

    private fun findTiles(): List<HomeTile> {
        if (!lock.isLocked) {
            return editor.arrangeTiles(layouts.layout.value, apps)
        }
        return childTiles.arrange(layouts.layout.value, apps.map { it.copy(isAllowed = lock.isAllowed(it.packageName)) })
    }

    private fun findRow(state: HomeState, tiles: List<HomeTile>): HomeRow = when {
        tiles.isEmpty() -> HomeRow.TOOLS
        state.tiles.isEmpty() -> HomeRow.TILES
        else -> state.row
    }

    private fun moveSideways(state: HomeState, step: Int): HomeState {
        if (state.row == HomeRow.TOOLS) {
            return state.copy(toolIndex = (state.toolIndex + step).coerceIn(state.tools.indices))
        }
        return state.copy(tileIndex = (state.tileIndex + step).coerceIn(state.tiles.indices))
    }

    private fun moveTile(state: HomeState, step: Int) {
        val target = state.tileIndex + step
        if (step == 0 || target !in state.tiles.indices) {
            return
        }
        layouts.save(editor.swap(layouts.layout.value, state.tiles[state.tileIndex].shortcut, state.tiles[target].shortcut))
        current.update { it.copy(tileIndex = target) }
        arrangeTiles()
    }

    private fun findStep(press: RemotePress): Int = when (press) {
        RemotePress.LEFT -> -1
        RemotePress.RIGHT -> 1
        else -> 0
    }
}
