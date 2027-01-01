package nl.rensjaspers.luwte.domain

interface TakeoverMemory {
    var isEnabled: Boolean
    var unconfirmedStarts: Int
}

class TakeoverGuard(private val memory: TakeoverMemory) {
    private var isOtherHomeAllowed = false

    val isEnabled: Boolean get() = memory.isEnabled

    fun canTakeHomeKey(): Boolean = memory.isEnabled && memory.unconfirmedStarts < MAX_UNCONFIRMED_STARTS

    fun canReplaceOtherHome(): Boolean = canTakeHomeKey() && !isOtherHomeAllowed

    fun allowOtherHome() {
        isOtherHomeAllowed = true
    }

    fun setEnabled(isEnabled: Boolean) {
        memory.isEnabled = isEnabled
    }

    fun endOtherHomeVisit() {
        isOtherHomeAllowed = false
    }

    fun recordStart() {
        endOtherHomeVisit()
        memory.unconfirmedStarts += 1
    }

    fun confirmStart() {
        if (memory.unconfirmedStarts > 0) {
            memory.unconfirmedStarts = 0
        }
    }

    private companion object {
        const val MAX_UNCONFIRMED_STARTS = 3
    }
}
