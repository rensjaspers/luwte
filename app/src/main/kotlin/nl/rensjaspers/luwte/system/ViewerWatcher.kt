package nl.rensjaspers.luwte.system

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Handler
import android.os.Looper
import nl.rensjaspers.luwte.domain.HomeCheck
import nl.rensjaspers.luwte.domain.ViewerGuard

class ViewerWatcher(private val context: Context, private val viewer: ViewerGuard, private val onAdult: () -> Unit) {
    private val handler = Handler(Looper.getMainLooper())
    private val check = Runnable { checkHome() }
    private var checksLeft = 0
    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) = handleProfileStart()
    }

    fun start() {
        context.registerReceiver(receiver, IntentFilter(Intent.ACTION_PROFILE_ACCESSIBLE), Context.RECEIVER_NOT_EXPORTED)
    }

    fun stop() {
        handler.removeCallbacks(check)
        context.unregisterReceiver(receiver)
    }

    fun handleChooser() {
        handler.removeCallbacks(check)
        viewer.recordChoosing()
    }

    // Google shows its home screen before it opens the chooser or starts the chosen profile.
    fun handleHome() {
        checksLeft = MAX_CHECKS
        scheduleCheck(SETTLE_MS)
    }

    fun handleUnclaimedHomeKey() {
        if (!viewer.isChoosing) {
            handleHome()
        }
    }

    private fun handleProfileStart() {
        handler.removeCallbacks(check)
        viewer.recordRestricted()
    }

    private fun checkHome() {
        when (viewer.checkHome()) {
            HomeCheck.ADULT -> onAdult()
            HomeCheck.UNDECIDED -> checkAgain()
            HomeCheck.RESTRICTED -> Unit
        }
    }

    private fun checkAgain() {
        checksLeft -= 1
        if (checksLeft > 0) {
            scheduleCheck(RECHECK_MS)
            return
        }
        viewer.recordRestricted()
    }

    private fun scheduleCheck(delayMs: Long) {
        handler.removeCallbacks(check)
        handler.postDelayed(check, delayMs)
    }

    private companion object {
        const val SETTLE_MS = 2_500L
        const val RECHECK_MS = 1_000L
        const val MAX_CHECKS = 8
    }
}
