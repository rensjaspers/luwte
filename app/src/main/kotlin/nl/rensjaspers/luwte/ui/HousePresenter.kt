package nl.rensjaspers.luwte.ui

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import nl.rensjaspers.luwte.data.HouseFeedClient

class HousePresenter(private val client: HouseFeedClient) {
    private val current = MutableStateFlow(HouseState())
    val state: StateFlow<HouseState> = current.asStateFlow()

    suspend fun refreshContinuously() {
        var failures = 0
        while (currentCoroutineContext().isActive) {
            failures = refresh(failures)
            delay(findPause(failures))
        }
    }

    private suspend fun refresh(earlierFailures: Int): Int {
        val feed = client.load()
        if (feed != null) {
            current.value = HouseState(feed)
            return 0
        }
        val failures = earlierFailures + 1
        if (failures >= FAILURES_BEFORE_NOTICE && client.isConfigured()) {
            current.value = HouseState(isUnreachable = true)
        }
        return failures
    }

    private fun findPause(failures: Int): Long {
        if (failures in 1..FAILURES_BEFORE_NOTICE) {
            return RETRY_MS
        }
        return REFRESH_MS
    }

    private companion object {
        const val FAILURES_BEFORE_NOTICE = 3
        const val RETRY_MS = 5_000L
        const val REFRESH_MS = 20_000L
    }
}
