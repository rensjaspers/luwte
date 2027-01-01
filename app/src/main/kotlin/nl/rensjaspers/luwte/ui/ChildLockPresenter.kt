package nl.rensjaspers.luwte.ui

import nl.rensjaspers.luwte.domain.ChildLock
import nl.rensjaspers.luwte.domain.InstalledApp
import nl.rensjaspers.luwte.domain.UnlockResult
import nl.rensjaspers.luwte.ui.menu.MenuOption
import nl.rensjaspers.luwte.ui.pin.PinPresenter

class ChildLockPresenter(private val lock: ChildLock, private val pin: PinPresenter) {
    fun askToUnlock(title: String, onUnlocked: () -> Unit) = pin.ask(title) { code ->
        val result = lock.unlock(code)
        if (result == UnlockResult.UNLOCKED) {
            onUnlocked()
        }
        findNotice(result)
    }

    fun createSettingsOptions(): List<MenuOption> {
        if (!lock.isEnabled) {
            return listOf(MenuOption("Kinderslot instellen") { askNewCode() })
        }
        return listOf(
            MenuOption("Code van het kinderslot wijzigen") { askToUnlock("Huidige code", ::askNewCode) },
            MenuOption("Kinderslot uitzetten") { askToUnlock("Code om het slot uit te zetten", lock::disable) },
        )
    }

    fun createAppOptions(app: InstalledApp): List<MenuOption> {
        if (!lock.isEnabled) {
            return emptyList()
        }
        return listOf(MenuOption("Mag in kindermodus", lock.isAllowed(app.packageName)) { lock.toggleApp(app.packageName) })
    }

    private fun askNewCode() = pin.ask("Kies een code van vier cijfers") { first ->
        pin.ask("Voer de code nog een keer in") { second -> saveCode(first, second) }
        null
    }

    private fun saveCode(first: String, second: String): String? {
        if (first != second) {
            return "Die is anders dan de eerste code"
        }
        lock.saveCode(first)
        return null
    }

    private fun findNotice(result: UnlockResult): String? = when (result) {
        UnlockResult.UNLOCKED -> null
        UnlockResult.WRONG_CODE -> "Die code klopt niet"
        UnlockResult.MUST_WAIT -> "Te vaak fout. Probeer het over een minuut"
    }
}
