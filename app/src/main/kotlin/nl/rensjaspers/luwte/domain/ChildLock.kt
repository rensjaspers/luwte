package nl.rensjaspers.luwte.domain

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

interface ChildLockMemory {
    var code: HashedCode?
    var allowedApps: Set<String>
}

data class LockState(val isEnabled: Boolean, val isLocked: Boolean)

enum class UnlockResult { UNLOCKED, WRONG_CODE, MUST_WAIT }

class ChildLock(private val memory: ChildLockMemory, private val hasher: CodeHasher, private val readElapsedMs: () -> Long) {
    private val current = MutableStateFlow(LockState(isEnabled = memory.code != null, isLocked = memory.code != null))
    private var wrongCodes = 0
    private var waitUntil = 0L

    val state: StateFlow<LockState> = current.asStateFlow()
    val isEnabled: Boolean get() = current.value.isEnabled
    val isLocked: Boolean get() = current.value.isLocked

    fun isAllowed(packageName: String): Boolean = packageName in memory.allowedApps

    fun toggleApp(packageName: String) {
        if (isAllowed(packageName)) {
            memory.allowedApps -= packageName
            return
        }
        memory.allowedApps += packageName
    }

    fun lock() {
        current.value = LockState(isEnabled, isLocked = isEnabled)
    }

    fun unlock(code: String): UnlockResult {
        val saved = memory.code ?: return UnlockResult.UNLOCKED
        if (readElapsedMs() < waitUntil) {
            return UnlockResult.MUST_WAIT
        }
        if (!hasher.matches(code, saved)) {
            return recordWrongCode()
        }
        openLock()
        return UnlockResult.UNLOCKED
    }

    fun saveCode(code: String) {
        memory.code = hasher.createHash(code)
        openLock()
    }

    fun disable() {
        memory.code = null
        current.value = LockState(isEnabled = false, isLocked = false)
    }

    private fun openLock() {
        wrongCodes = 0
        current.value = LockState(isEnabled = true, isLocked = false)
    }

    private fun recordWrongCode(): UnlockResult {
        wrongCodes += 1
        if (wrongCodes < MAX_WRONG_CODES) {
            return UnlockResult.WRONG_CODE
        }
        wrongCodes = 0
        waitUntil = readElapsedMs() + WAIT_MS
        return UnlockResult.MUST_WAIT
    }

    companion object {
        const val MAX_WRONG_CODES = 5
        const val WAIT_MS = 60_000L
    }
}
