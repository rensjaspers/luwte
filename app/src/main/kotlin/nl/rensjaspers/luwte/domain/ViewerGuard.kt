package nl.rensjaspers.luwte.domain

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

interface ViewerMemory {
    var isRestricted: Boolean
}

interface ViewerProfiles {
    fun hasAny(): Boolean
    fun isAnyActive(): Boolean
}

enum class HomeCheck { ADULT, UNDECIDED, RESTRICTED }

class ViewerGuard(private val memory: ViewerMemory, private val profiles: ViewerProfiles) {
    private val restriction = MutableStateFlow(memory.isRestricted)
    private var isAdultConfirmed = false

    val isRestricted: StateFlow<Boolean> = restriction.asStateFlow()

    var isChoosing = false
        private set

    fun isAdult(): Boolean = !profiles.hasAny() || (isAdultConfirmed && !profiles.isAnyActive())

    fun isProfileActive(): Boolean = profiles.isAnyActive()

    fun hasProfiles(): Boolean = profiles.hasAny()

    fun recordChoosing() {
        isChoosing = true
        isAdultConfirmed = false
    }

    fun recordRestricted() {
        isChoosing = false
        isAdultConfirmed = false
        storeRestriction(true)
    }

    fun checkHome(): HomeCheck {
        if (profiles.isAnyActive()) {
            return HomeCheck.UNDECIDED
        }
        if (profiles.hasAny() && memory.isRestricted && !isChoosing) {
            return HomeCheck.RESTRICTED
        }
        confirmAdult()
        return HomeCheck.ADULT
    }

    private fun confirmAdult() {
        isChoosing = false
        isAdultConfirmed = true
        storeRestriction(false)
    }

    private fun storeRestriction(isRestricted: Boolean) {
        memory.isRestricted = isRestricted
        restriction.value = isRestricted
    }
}
