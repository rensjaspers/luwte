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
            return listOf(MenuOption("Kinderslot instellen", "Kies een code van vier cijfers. Daarna gaat de tv aan in kindermodus, met alleen toegestane apps. Dit werkt alleen als de Home-knop Luwte opent.") { askNewCode() })
        }
        return listOf(
            MenuOption("Code van kinderslot wijzigen", "Voer eerst de huidige code in en kies dan een nieuwe. Het kinderslot blijft aan.") { askToUnlock("Huidige code", ::askNewCode) },
            MenuOption("Kinderslot uitzetten", "Vraagt om de code. Daarna is er geen kindermodus meer en opent iedereen alle apps.") { askToUnlock("Code om het slot uit te zetten", lock::disable) },
        )
    }

    fun createAppOptions(app: InstalledApp): List<MenuOption> {
        if (!lock.isEnabled) {
            return emptyList()
        }
        val explanation = "Aan: kinderen openen deze app zonder code.\nUit: de app is op slot tot iemand de code invoert."
        return listOf(MenuOption.createSwitch("Mag in kindermodus", explanation, lock.isAllowed(app.packageName)) { lock.toggleApp(app.packageName) })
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
