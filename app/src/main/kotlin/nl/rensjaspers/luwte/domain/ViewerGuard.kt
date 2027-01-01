package nl.rensjaspers.luwte.domain

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

interface ViewerProfiles {
    fun hasAny(): Boolean
    fun isChildActive(): Boolean
}

class ViewerGuard(private val profiles: ViewerProfiles) {
    private val visits = MutableStateFlow(0)
    private var isAdultConfirmed = false

    val childVisits: StateFlow<Int> = visits.asStateFlow()

    var isChoosing = false
        private set

    fun hasProfiles(): Boolean = profiles.hasAny()

    fun isChildActive(): Boolean = profiles.isChildActive()

    fun isAdult(): Boolean = !profiles.isChildActive() && (isAdultConfirmed || !profiles.hasAny())

    fun recordChoosing() {
        isChoosing = true
        isAdultConfirmed = false
    }

    fun recordChild() {
        isChoosing = false
        isAdultConfirmed = false
        visits.update { it + 1 }
    }

    fun confirmAdult(): Boolean {
        if (profiles.isChildActive()) {
            return false
        }
        isChoosing = false
        isAdultConfirmed = true
        return true
    }
}
