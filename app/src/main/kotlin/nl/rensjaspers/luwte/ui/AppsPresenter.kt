package nl.rensjaspers.luwte.ui

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import nl.rensjaspers.luwte.data.LayoutStore
import nl.rensjaspers.luwte.domain.HomeTile
import nl.rensjaspers.luwte.domain.InstalledApp
import nl.rensjaspers.luwte.domain.LayoutEditor
import nl.rensjaspers.luwte.ui.input.RemotePress

class AppsPresenter(private val layouts: LayoutStore, private val editor: LayoutEditor) {
    private val current = MutableStateFlow(AppsState())
    val state: StateFlow<AppsState> = current.asStateFlow()
    val selectedApp: InstalledApp? get() = current.value.apps.getOrNull(current.value.selected)

    fun show(apps: List<InstalledApp>) {
        current.update { it.copy(apps = apps, selected = it.selected.coerceIn(0, apps.lastIndex.coerceAtLeast(0))) }
        arrangeTiles()
    }

    fun returnToTop() {
        current.update { it.copy(selected = 0) }
        arrangeTiles()
    }

    fun togglePin(app: InstalledApp) {
        val layout = layouts.layout.value
        val tile = findTile(app)
        if (tile == null) {
            layouts.save(editor.add(layout, app.packageName))
        } else {
            layouts.save(editor.remove(layout, tile.shortcut))
        }
        arrangeTiles()
    }

    fun isPinned(app: InstalledApp): Boolean = findTile(app) != null

    fun move(press: RemotePress) = current.update { it.copy(selected = findTarget(it, press)) }

    private fun findTile(app: InstalledApp): HomeTile? = current.value.tiles.find { it.app == app }

    private fun arrangeTiles() {
        current.update { it.copy(tiles = editor.arrangeTiles(layouts.layout.value, it.apps)) }
    }

    private fun findTarget(state: AppsState, press: RemotePress): Int {
        val column = state.selected % COLUMNS
        return when (press) {
            RemotePress.LEFT -> state.selected - minOf(column, 1)
            RemotePress.RIGHT -> stepRight(state, column)
            RemotePress.UP -> stepUp(state)
            RemotePress.DOWN -> stepDown(state)
            else -> state.selected
        }
    }

    private fun stepRight(state: AppsState, column: Int): Int {
        if (column == COLUMNS - 1) {
            return state.selected
        }
        return (state.selected + 1).coerceAtMost(state.apps.lastIndex)
    }

    private fun stepUp(state: AppsState): Int {
        if (state.selected < COLUMNS) {
            return state.selected
        }
        return state.selected - COLUMNS
    }

    private fun stepDown(state: AppsState): Int {
        val isLastRow = state.selected / COLUMNS == state.apps.lastIndex / COLUMNS
        if (isLastRow) {
            return state.selected
        }
        return (state.selected + COLUMNS).coerceAtMost(state.apps.lastIndex)
    }

    companion object {
        const val COLUMNS = 5
    }
}
