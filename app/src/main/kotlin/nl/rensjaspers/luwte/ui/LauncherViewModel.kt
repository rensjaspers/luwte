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
import nl.rensjaspers.luwte.ui.pin.PinPresenter

class LauncherViewModel(private val container: AppContainer) : ViewModel() {
    val home = HomePresenter(container.layouts, container.layoutEditor, container.lock, container.childTiles)
    val apps = AppsPresenter(container.layouts, container.layoutEditor)
    val house = HousePresenter(container.feed)
    val pin = PinPresenter()
    private val childLock = ChildLockPresenter(container.lock, pin)
    private val menus = LauncherMenus(home, apps, container.opener, container.guard, container.viewer, container.appearance, childLock)
    private var shownLock = container.lock.state.value
    private val current = MutableStateFlow(LauncherState())
    val state: StateFlow<LauncherState> = current.asStateFlow()

    suspend fun refreshWhileVisible() = coroutineScope {
        launch { container.lock.state.collect { followLock() } }
        launch { loadApps() }
        launch { house.refreshContinuously() }
        Unit
    }

    fun showLockNotice() = current.update { it.copy(notice = "Kinderslot is actief") }

    fun returnToStart() {
        shownLock = container.lock.state.value
        pin.cancel()
        current.value = LauncherState()
        home.returnToStart()
    }

    fun handle(press: RemotePress) {
        container.guard.confirmStart()
        followLock()
        routePress(press)
    }

    fun typeDigit(digit: Int) {
        followLock()
        pin.state.value?.let { pin.typeDigit(it, digit) }
    }

    private fun routePress(press: RemotePress) {
        val state = current.value
        current.update { it.copy(notice = null) }
        val question = pin.state.value
        when {
            question != null -> pin.handle(question, press)
            state.menu != null -> handleMenu(state.menu, press)
            state.isShowingApps -> handleApps(press)
            else -> handleHome(press)
        }
    }

    private fun followLock() {
        if (container.lock.state.value != shownLock) {
            returnToStart()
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
            else -> state.selectedTile?.let { openTile(it.app) }
        }
    }

    private fun openTool(tool: Tool) {
        when (tool) {
            Tool.ALL_APPS -> openApps()
            Tool.SOURCES -> showMenu(menus.createSourceMenu(container.sources.load()))
            Tool.SETTINGS -> showMenu(menus.createSettingsMenu())
            Tool.LOCK -> container.lock.lock()
            Tool.UNLOCK -> childLock.askToUnlock("Code van het kinderslot") {}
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
        if (state.row == HomeRow.TILES && !state.isMoving && !container.lock.isLocked) {
            state.selectedTile?.let { showMenu(menus.createTileMenu(it)) }
        }
    }

    private fun openTile(app: InstalledApp) {
        if (app.isAllowed) {
            openApp(app)
            return
        }
        childLock.askToUnlock("Code voor ${app.label}") { openApp(app) }
    }

    private fun openApp(app: InstalledApp) {
        if (!container.opener.openApp(app.packageName)) {
            current.update { it.copy(notice = "${app.label} kan niet worden geopend") }
        }
    }

    private fun showMenu(menu: OptionMenu?) = current.update { it.copy(menu = menu) }
}
