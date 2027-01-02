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
        val edits = listOf(
            MenuOption("Verplaatsen", "Schuif de tegel met de pijltjes naar links of rechts. Met OK of Terug zet je hem vast.") { home.startMoving() },
            MenuOption("Van startscherm halen", "Alleen de tegel verdwijnt. De app blijft op de tv en staat bij Alle apps.") { home.removeTile(tile) },
        )
        return OptionMenu(tile.app.label, createAppChoices(tile) + edits + childLock.createAppOptions(tile.app))
    }

    fun createAppMenu(app: InstalledApp, isPinned: Boolean): OptionMenu {
        val explanation = "Aan: de app heeft een tegel op het startscherm.\nUit: de app staat nog wel hier, bij Alle apps."
        val pin = MenuOption.createSwitch("Op startscherm", explanation, isPinned) { apps.togglePin(app) }
        return OptionMenu(app.label, listOf(pin) + childLock.createAppOptions(app))
    }

    fun createSourceMenu(sources: List<VideoSource>): OptionMenu {
        return OptionMenu("Bronnen", sources.map { source -> MenuOption(source.label) { opener.openSource(source.id) } })
    }

    fun createSettingsMenu(): OptionMenu = OptionMenu(
        "Instellingen",
        childLock.createSettingsOptions() + createScreenOptions() + createProfileOptions() + createHomeOptions(),
    )

    private fun createAppChoices(tile: HomeTile): List<MenuOption> {
        if (tile.candidates.size < 2) {
            return emptyList()
        }
        return tile.candidates.map { app ->
            MenuOption.createChoice("Tegel opent ${app.label}", "Met OK kies je welke app deze tegel voortaan opent. Het vinkje staat bij de huidige keuze.", app == tile.app) {
                home.chooseApp(tile, app)
            }
        }
    }

    private fun createScreenOptions(): List<MenuOption> {
        val isPureBlack = appearance.isPureBlack.value
        return listOf(
            MenuOption("Instellingen van de tv", "Beeld, geluid, wifi en alles wat verder bij de tv zelf hoort.") { opener.openSettings() },
            MenuOption.createSwitch("Zwarte achtergrond", "Aan: helemaal zwart, zodat het scherm donker blijft.\nUit: donkerblauw.", isPureBlack) {
                appearance.setPureBlack(!isPureBlack)
            },
        )
    }

    private fun createProfileOptions(): List<MenuOption> {
        if (!viewer.hasProfiles()) {
            return emptyList()
        }
        val explanation = "Opent het keuzescherm met de Google-profielen op deze tv. Elk profiel heeft eigen apps en accounts. Dit staat los van het kinderslot."
        return listOf(MenuOption("Ander Google-profiel kiezen", explanation) { viewer.recordChoosing() })
    }

    private fun createHomeOptions(): List<MenuOption> {
        val isEnabled = guard.isEnabled
        return listOf(
            MenuOption("Startscherm van de tv openen", explainOtherHome(isEnabled)) { openOtherHome() },
            MenuOption.createSwitch("Home-knop opent Luwte", "Aan: Home brengt je naar dit rustige startscherm.\nUit: Home opent het startscherm van de tv zelf. Het kinderslot werkt dan niet.", isEnabled) {
                guard.setEnabled(!isEnabled)
            },
        )
    }

    private fun explainOtherHome(isReturning: Boolean): String {
        val explanation = "Het startscherm dat bij de tv hoort, met reclame en aanbevelingen."
        if (!isReturning) {
            return explanation
        }
        return "$explanation Met de Home-knop ben je weer terug in Luwte."
    }

    private fun openOtherHome() {
        guard.allowOtherHome()
        opener.openOtherHome()
    }
}
