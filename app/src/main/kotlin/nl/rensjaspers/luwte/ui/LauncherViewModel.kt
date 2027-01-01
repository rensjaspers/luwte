package nl.rensjaspers.luwte.ui

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import nl.rensjaspers.luwte.AppContainer
import nl.rensjaspers.luwte.domain.InstalledApp
import nl.rensjaspers.luwte.ui.input.RemotePress
import nl.rensjaspers.luwte.ui.menu.OptionMenu

class LauncherViewModel(private val container: AppContainer) : ViewModel() {
    val home = HomePresenter(container.layouts, container.layoutEditor)
    val apps = AppsPresenter(container.layouts, container.layoutEditor)
    val house = HousePresenter(container.feed)
    private val menus = LauncherMenus(home, apps, container.opener, container.guard, container.viewer, container.appearance)
    private val current = MutableStateFlow(LauncherState())
    val state: StateFlow<LauncherState> = current.asStateFlow()

    suspend fun refreshWhileVisible() = coroutineScope {
        launch { loadApps() }
        launch { house.refreshContinuously() }
        Unit
    }

    fun returnToStart() {
        current.value = LauncherState()
        home.returnToStart()
    }

    fun handle(press: RemotePress) {
        container.guard.confirmStart()
        val state = current.value
        current.update { it.copy(notice = null) }
        when {
            state.menu != null -> handleMenu(state.menu, press)
            state.isShowingApps -> handleApps(press)
            else -> handleHome(press)
        }
    }

    private suspend fun loadApps() {
        val installed = container.apps.load()
        container.artwork.clear()
        home.show(installed, container.sources.load().isNotEmpty())
        apps.show(installed)
    }

    private fun handleMenu(menu: OptionMenu, press: RemotePress) {
        when (press) {
            RemotePress.BACK, RemotePress.LEFT -> showMenu(null)
            RemotePress.OK -> {
                showMenu(null)
                menu.options[menu.selected].run()
            }
            else -> showMenu(menu.move(press))
        }
    }

    private fun handleApps(press: RemotePress) {
        when (press) {
            RemotePress.BACK -> closeApps()
            RemotePress.OK -> apps.selectedApp?.let(::openApp)
            RemotePress.HOLD_OK -> apps.selectedApp?.let { showMenu(menus.createAppMenu(it, apps.isPinned(it))) }
            else -> apps.move(press)
        }
    }

    private fun handleHome(press: RemotePress) {
        when (press) {
            RemotePress.BACK -> leaveHomeStep()
            RemotePress.OK -> handleHomeOk()
            RemotePress.HOLD_OK -> openTileMenu()
            else -> home.move(press)
        }
    }

    private fun leaveHomeStep() {
        if (home.state.value.isMoving) {
            home.stopMoving()
            return
        }
        home.returnToStart()
    }

    private fun handleHomeOk() {
        val state = home.state.value
        when {
            state.isMoving -> home.stopMoving()
            state.row == HomeRow.TOOLS -> openTool(state.tools[state.toolIndex])
            else -> state.selectedTile?.let { openApp(it.app) }
        }
    }

    private fun openTool(tool: Tool) {
        when (tool) {
            Tool.ALL_APPS -> openApps()
            Tool.SOURCES -> showMenu(menus.createSourceMenu(container.sources.load()))
            Tool.SETTINGS -> showMenu(menus.createSettingsMenu())
        }
    }

    private fun openApps() {
        apps.returnToTop()
        current.update { it.copy(isShowingApps = true) }
    }

    private fun closeApps() {
        home.arrangeTiles()
        current.update { it.copy(isShowingApps = false) }
    }

    private fun openTileMenu() {
        val state = home.state.value
        if (state.row == HomeRow.TILES && !state.isMoving) {
            state.selectedTile?.let { showMenu(menus.createTileMenu(it)) }
        }
    }

    private fun openApp(app: InstalledApp) {
        if (!container.opener.openApp(app.packageName)) {
            current.update { it.copy(notice = "${app.label} kan niet worden geopend") }
        }
    }

    private fun showMenu(menu: OptionMenu?) = current.update { it.copy(menu = menu) }
}
