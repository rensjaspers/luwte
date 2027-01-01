package nl.rensjaspers.luwte.system

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import nl.rensjaspers.luwte.LuwteApplication

class HomeKeyService : AccessibilityService() {
    private val container by lazy { (application as LuwteApplication).container }
    private val handler = Handler(Looper.getMainLooper())
    private val openQuickPanel = Runnable { handleHold() }
    private val watcher by lazy { ViewerWatcher(this, container.viewer, ::replaceOtherHome) }
    private var otherHome: ComponentName? = null
    private var isHomeDown = false
    private var isHoldHandled = false

    override fun onServiceConnected() {
        otherHome = container.otherHome.find()
        serviceInfo = serviceInfo.apply { packageNames = arrayOf(otherHome?.packageName ?: packageName) }
        watcher.start()
        if (SystemClock.elapsedRealtime() < JUST_BOOTED_MS && container.viewer.isAdult()) {
            replaceOtherHome()
        }
    }

    override fun onKeyEvent(event: KeyEvent): Boolean {
        if (event.keyCode != KeyEvent.KEYCODE_HOME) {
            return false
        }
        if (event.action == KeyEvent.ACTION_DOWN) {
            return handleDown(event)
        }
        return handleUp(event)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.packageName != otherHome?.packageName) {
            return
        }
        when (event.className) {
            OtherHome.PROFILE_CHOOSER -> watcher.handleChooser()
            otherHome?.className -> handleOtherHome()
        }
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        handler.removeCallbacks(openQuickPanel)
        watcher.stop()
        super.onDestroy()
    }

    private fun handleDown(event: KeyEvent): Boolean {
        if (event.repeatCount > 0) {
            return isHomeDown
        }
        isHomeDown = container.guard.canTakeHomeKey() && container.viewer.isAdult()
        isHoldHandled = false
        when {
            isHomeDown -> handler.postDelayed(openQuickPanel, HOLD_MS)
            else -> watcher.handleUnclaimedHomeKey()
        }
        return isHomeDown
    }

    private fun handleUp(event: KeyEvent): Boolean {
        handler.removeCallbacks(openQuickPanel)
        val wasHomeDown = isHomeDown
        isHomeDown = false
        if (wasHomeDown && !isHoldHandled && !event.isCanceled && container.viewer.isAdult()) {
            startLuwte()
        }
        return wasHomeDown
    }

    private fun handleHold() {
        isHoldHandled = true
        if (container.viewer.isAdult()) {
            container.opener.openQuickPanel()
        }
    }

    private fun handleOtherHome() {
        if (container.viewer.isAdult()) {
            replaceOtherHome()
            return
        }
        watcher.handleHome()
    }

    private fun replaceOtherHome() {
        if (container.guard.canReplaceOtherHome()) {
            startLuwte()
        }
    }

    private fun startLuwte() {
        container.guard.recordStart()
        container.opener.openLuwte()
    }

    private companion object {
        const val HOLD_MS = 600L
        const val JUST_BOOTED_MS = 180_000L
    }
}
