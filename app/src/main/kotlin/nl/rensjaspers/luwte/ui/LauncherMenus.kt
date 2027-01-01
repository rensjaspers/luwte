package nl.rensjaspers.luwte.ui

import nl.rensjaspers.luwte.data.AppearanceStore
import nl.rensjaspers.luwte.data.VideoSource
import nl.rensjaspers.luwte.domain.HomeTile
import nl.rensjaspers.luwte.domain.InstalledApp
import nl.rensjaspers.luwte.domain.TakeoverGuard
import nl.rensjaspers.luwte.domain.ViewerGuard
import nl.rensjaspers.luwte.system.AppOpener
import nl.rensjaspers.luwte.ui.menu.MenuOption
import nl.rensjaspers.luwte.ui.menu.OptionMenu

class LauncherMenus(
    private val home: HomePresenter,
    private val apps: AppsPresenter,
    private val opener: AppOpener,
    private val guard: TakeoverGuard,
    private val viewer: ViewerGuard,
    private val appearance: AppearanceStore,
    private val childLock: ChildLockPresenter,
) {
    fun createTileMenu(tile: HomeTile): OptionMenu {
        val choices = tile.candidates.filter { tile.candidates.size > 1 }.map { app ->
            MenuOption("Open ${app.label}", app == tile.app) { home.chooseApp(tile, app) }
        }
        val edits = listOf(
            MenuOption("Verplaatsen") { home.startMoving() },
            MenuOption("Van startscherm halen") { home.removeTile(tile) },
        )
        return OptionMenu(tile.app.label, choices + edits + childLock.createAppOptions(tile.app))
    }

    fun createAppMenu(app: InstalledApp, isPinned: Boolean): OptionMenu {
        return OptionMenu(app.label, listOf(MenuOption("Op startscherm", isPinned) { apps.togglePin(app) }) + childLock.createAppOptions(app))
    }

    fun createSourceMenu(sources: List<VideoSource>): OptionMenu {
        return OptionMenu("Bronnen", sources.map { source -> MenuOption(source.label) { opener.openSource(source.id) } })
    }

    fun createSettingsMenu(): OptionMenu = OptionMenu(
        "Instellingen",
        childLock.createSettingsOptions() + createProfileOptions() + listOf(
            MenuOption("Instellingen van de tv") { opener.openSettings() },
            MenuOption("Echt zwarte achtergrond", appearance.isPureBlack.value) { appearance.setPureBlack(!appearance.isPureBlack.value) },
            MenuOption("Google-startscherm openen") { openOtherHome() },
            MenuOption("Home-knop opent Luwte", guard.isEnabled) { guard.setEnabled(!guard.isEnabled) },
        ),
    )

    private fun createProfileOptions(): List<MenuOption> {
        if (!viewer.hasProfiles()) {
            return emptyList()
        }
        return listOf(MenuOption("Wissel van profiel") { viewer.recordChoosing() })
    }

    private fun openOtherHome() {
        guard.allowOtherHome()
        opener.openOtherHome()
    }
}
