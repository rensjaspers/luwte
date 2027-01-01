package nl.rensjaspers.luwte.system

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import nl.rensjaspers.luwte.LuwteApplication
import nl.rensjaspers.luwte.MainActivity

class HomeKeyService : AccessibilityService(), ViewerWatcher.Listener {
    private val container by lazy { (application as LuwteApplication).container }
    private val handler = Handler(Looper.getMainLooper())
    private val openQuickPanel = Runnable { handleHold() }
    private val watcher by lazy { ViewerWatcher(this, container.viewer, this) }
    private val cover by lazy { HomeCover(this) }
    private var otherHome: ComponentName? = null
    private var isHomeDown = false
    private var isHoldHandled = false

    override fun onServiceConnected() {
        otherHome = container.otherHome.find()
        watchPackages(findUsualPackages())
        watcher.start()
        if (SystemClock.elapsedRealtime() < JUST_BOOTED_MS && container.viewer.isAdult()) {
            replaceOtherHome()
        }
    }

    override fun onKeyEvent(event: KeyEvent): Boolean {
        if (event.keyCode != KeyEvent.KEYCODE_HOME) {
            return cover.isShown && event.keyCode in CONFIRM_KEYS
        }
        if (event.action == KeyEvent.ACTION_DOWN) {
            return handleDown(event)
        }
        return handleUp(event)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.packageName != otherHome?.packageName) {
            handleOpenedApp(event)
            return
        }
        when (event.className) {
            OtherHome.PROFILE_CHOOSER -> watcher.handleChooser()
            otherHome?.className -> handleOtherHome()
        }
    }

    override fun onCheckStarted(canCover: Boolean) {
        watchPackages(null)
        if (canCover) {
            cover.show()
        }
    }

    override fun onOtherHomeNeeded() = cover.hide()

    override fun onCheckStopped() {
        cover.hide()
        watchPackages(findUsualPackages())
    }

    override fun onAdultConfirmed() {
        watchPackages(findUsualPackages())
        container.guard.endOtherHomeVisit()
        replaceOtherHome()
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        handler.removeCallbacks(openQuickPanel)
        watcher.stop()
        cover.hide()
        super.onDestroy()
    }

    private fun handleDown(event: KeyEvent): Boolean {
        if (event.repeatCount > 0) {
            return isHomeDown
        }
        isHomeDown = container.guard.canTakeHomeKey() && container.viewer.isAdult()
        isHoldHandled = false
        followHomeDown()
        return isHomeDown
    }

    private fun followHomeDown() {
        if (isHomeDown) {
            handler.postDelayed(openQuickPanel, HOLD_MS)
            return
        }
        if (container.guard.canTakeHomeKey()) {
            watcher.handleUnclaimedHomeKey()
        }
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

    private fun handleOpenedApp(event: AccessibilityEvent) {
        val openedPackage = event.packageName?.toString() ?: return
        val isOpened = event.className == MainActivity::class.java.name || openedPackage != packageName
        if (isOpened && container.opener.isTvApp(openedPackage)) {
            watcher.stopChecking()
        }
    }

    private fun handleOtherHome() {
        val isVisit = container.viewer.isAdult() && !container.guard.canReplaceOtherHome()
        if (isVisit || !container.guard.canTakeHomeKey()) {
            return
        }
        if (container.viewer.hasProfiles()) {
            watcher.handleHome()
            return
        }
        replaceOtherHome()
    }

    private fun findUsualPackages(): Array<String> = arrayOf(otherHome?.packageName ?: packageName, packageName)

    private fun watchPackages(packages: Array<String>?) {
        serviceInfo = serviceInfo.apply { packageNames = packages }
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
        val CONFIRM_KEYS = setOf(KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER)
        const val HOLD_MS = 600L
        const val JUST_BOOTED_MS = 180_000L
    }
}
