package nl.rensjaspers.luwte.system

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import nl.rensjaspers.luwte.domain.HomeCheck
import nl.rensjaspers.luwte.domain.HomeVerdict
import nl.rensjaspers.luwte.domain.ViewerGuard

class ViewerWatcher(private val context: Context, private val viewer: ViewerGuard, private val listener: Listener) {
    interface Listener {
        fun onCheckStarted(canCover: Boolean)
        fun onOtherHomeNeeded()
        fun onCheckStopped()
        fun onAdultConfirmed()
    }

    private val handler = Handler(Looper.getMainLooper())
    private val runCheck = Runnable { checkHome() }
    private var check: HomeCheck? = null
    private var checkStartedAt = 0L
    private var isStarted = false
    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) = handleBroadcast(intent)
    }

    val isChecking: Boolean get() = check != null

    fun start() {
        if (isStarted) {
            return
        }
        isStarted = true
        val filter = IntentFilter(Intent.ACTION_PROFILE_ACCESSIBLE).apply { addAction(Intent.ACTION_SCREEN_OFF) }
        context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
    }

    fun stop() {
        handler.removeCallbacks(runCheck)
        if (isStarted) {
            isStarted = false
            context.unregisterReceiver(receiver)
        }
    }

    fun handleChooser() {
        stopChecking()
        viewer.recordChoosing()
    }

    // Google shows its home screen before it opens the chooser or starts the chosen profile.
    fun handleHome() {
        if (isChecking) {
            checkStartedAt = SystemClock.elapsedRealtime()
            return
        }
        val isChildActive = viewer.isChildActive()
        check = HomeCheck(findSettleMs(), isChildActive)
        checkStartedAt = SystemClock.elapsedRealtime()
        listener.onCheckStarted(canCover = viewer.isChoosing.value || !isChildActive)
        handler.postDelayed(runCheck, TICK_MS)
    }

    fun handleUnclaimedHomeKey() {
        if (!viewer.isChoosing.value) {
            handleHome()
        }
    }

    fun confirmAdult(): Boolean {
        if (!viewer.confirmAdult()) {
            return false
        }
        handler.removeCallbacks(runCheck)
        check = null
        listener.onAdultConfirmed()
        return true
    }

    fun stopChecking() {
        handler.removeCallbacks(runCheck)
        check = null
        listener.onCheckStopped()
    }

    private fun handleBroadcast(intent: Intent) {
        if (intent.action == Intent.ACTION_SCREEN_OFF) {
            stopChecking()
            return
        }
        handleChild()
    }

    private fun handleChild() {
        stopChecking()
        viewer.recordChild()
    }

    private fun checkHome() {
        val elapsedMs = SystemClock.elapsedRealtime() - checkStartedAt
        when (check?.decide(elapsedMs, viewer.isChildActive())) {
            HomeVerdict.ADULT -> handleAdult()
            HomeVerdict.CHILD -> handleChild()
            HomeVerdict.SHOW_OTHER_HOME -> keepChecking(listener::onOtherHomeNeeded)
            HomeVerdict.WAIT -> keepChecking {}
            null -> Unit
        }
    }

    private fun keepChecking(act: () -> Unit) {
        act()
        handler.postDelayed(runCheck, TICK_MS)
    }

    private fun handleAdult() {
        if (!confirmAdult()) {
            handleChild()
        }
    }

    private fun findSettleMs(): Long = when {
        viewer.isAdult() -> KNOWN_ADULT_MS
        SystemClock.elapsedRealtime() < JUST_BOOTED_MS -> AFTER_BOOT_MS
        else -> SETTLE_MS
    }

    private companion object {
        const val TICK_MS = 100L
        const val KNOWN_ADULT_MS = 700L
        const val SETTLE_MS = 1_200L
        const val AFTER_BOOT_MS = 2_500L
        const val JUST_BOOTED_MS = 180_000L
    }
}
