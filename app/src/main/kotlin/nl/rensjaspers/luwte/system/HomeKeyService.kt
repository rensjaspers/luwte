package nl.rensjaspers.luwte.system

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import nl.rensjaspers.luwte.LuwteApplication
import nl.rensjaspers.luwte.MainActivity

class HomeKeyService : AccessibilityService(), ViewerWatcher.Listener {
    private val container by lazy { (application as LuwteApplication).container }
    private val handler = Handler(Looper.getMainLooper())
    private val openQuickPanel = Runnable { handleHold() }
    private val watcher by lazy { ViewerWatcher(this, container.viewer, this) }
    private val scope = MainScope()
    private val keeper by lazy {
        LockKeeper(this, container.lock, container.gate, container.guard, container.viewer, ::replaceBlockedApp)
    }
    private val coveredKeys = CoveredKeys()
    private val cover by lazy { HomeCover(this) }
    private var otherHome: ComponentName? = null
    private var isChooserWaiting = false
    private var isHomeDown = false
    private var isHoldHandled = false

    override fun onServiceConnected() {
        otherHome = container.otherHome.find()
        watcher.start()
        keeper.start()
        scope.launch { container.lock.state.collect { watchPackages(findUsualPackages()) } }
        if (SystemClock.elapsedRealtime() < JUST_BOOTED_MS) {
            replaceHomeAfterBoot()
        }
    }

    override fun onKeyEvent(event: KeyEvent): Boolean {
        if (event.keyCode != KeyEvent.KEYCODE_HOME) {
            return handleOtherKey(event)
        }
        if (event.action == KeyEvent.ACTION_DOWN) {
            return handleDown(event)
        }
        return handleUp(event)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        recordFront(event)
        if (event.packageName != otherHome?.packageName) {
            handleOpenedApp(event)
            return
        }
        handleOtherLauncher(event)
    }

    private fun handleOtherLauncher(event: AccessibilityEvent) {
        isChooserWaiting = event.className == OtherHome.PROFILE_CHOOSER
        when (event.className) {
            OtherHome.PROFILE_CHOOSER -> handleChooser()
            otherHome?.className -> handleOtherHome()
            else -> keeper.checkFront()
        }
    }

    override fun onCheckStarted(canCover: Boolean) {
        watchPackages(null)
        if (canCover && container.guard.canTakeHomeKey()) {
            cover.show(CHECK_LIMIT_MS)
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
        keeper.stop()
        scope.cancel()
        cover.hide()
        super.onDestroy()
    }

    private fun handleOtherKey(event: KeyEvent): Boolean {
        if (coveredKeys.shouldHoldBack(event, cover.isShown)) {
            return true
        }
        if (isChooserWaiting && coveredKeys.isConfirmed(event) && container.guard.canTakeHomeKey()) {
            isChooserWaiting = false
            cover.show(CHOICE_LIMIT_MS)
        }
        return false
    }

    private fun handleDown(event: KeyEvent): Boolean {
        if (event.repeatCount > 0) {
            return isHomeDown
        }
        isHomeDown = container.guard.canTakeHomeKey() && canOpenLuwte()
        isHoldHandled = false
        if (isHomeDown) {
            handler.postDelayed(openQuickPanel, HOLD_MS)
        }
        return isHomeDown
    }

    private fun canOpenLuwte(): Boolean = container.viewer.isAdult() && !watcher.isChecking

    private fun handleUp(event: KeyEvent): Boolean {
        handler.removeCallbacks(openQuickPanel)
        val wasHomeDown = isHomeDown
        isHomeDown = false
        when {
            isHoldHandled || event.isCanceled -> Unit
            !wasHomeDown -> checkAfterHomeKey()
            canOpenLuwte() -> startLuwte()
        }
        return wasHomeDown
    }

    private fun checkAfterHomeKey() {
        if (container.guard.canTakeHomeKey()) {
            watcher.handleUnclaimedHomeKey()
        }
    }

    private fun handleHold() {
        isHoldHandled = true
        when {
            !container.viewer.isAdult() -> Unit
            container.lock.isLocked -> startLuwte()
            else -> container.opener.openQuickPanel()
        }
    }

    private fun recordFront(event: AccessibilityEvent) {
        val isOwnCover = event.packageName == packageName && event.className != MainActivity::class.java.name
        if (!isOwnCover) {
            event.packageName?.toString()?.let(keeper::recordFront)
        }
    }

    private fun handleChooser() {
        val isOwnQuestion = container.viewer.isChoosing.value || !container.guard.canReplaceOtherHome()
        if (isOwnQuestion || !container.lock.isEnabled || !watcher.confirmAdult()) {
            watcher.handleChooser()
            return
        }
        isChooserWaiting = false
    }

    private fun handleOpenedApp(event: AccessibilityEvent) {
        val openedPackage = event.packageName?.toString() ?: return
        when {
            event.className == MainActivity::class.java.name -> handleLuwteOpened()
            openedPackage != packageName && container.opener.isTvApp(openedPackage) -> watcher.stopChecking()
        }
        keeper.checkFront()
    }

    private fun handleLuwteOpened() {
        if (watcher.isChecking) {
            watcher.stopChecking()
            return
        }
        cover.hideWithin(DRAWING_MS)
    }

    private fun handleOtherHome() {
        val isVisit = container.viewer.isAdult() && !container.guard.canReplaceOtherHome()
        if (isVisit) {
            return
        }
        if (container.viewer.hasProfiles()) {
            watcher.handleHome()
            return
        }
        replaceOtherHome()
    }

    private fun findUsualPackages(): Array<String>? {
        if (container.lock.isEnabled) {
            return null
        }
        return arrayOf(otherHome?.packageName ?: packageName, packageName)
    }

    private fun watchPackages(packages: Array<String>?) {
        serviceInfo = serviceInfo.apply { packageNames = packages }
    }

    private fun replaceOtherHome() {
        if (container.guard.canReplaceOtherHome()) {
            startLuwte()
            return
        }
        cover.hide()
    }

    private fun replaceHomeAfterBoot() {
        when {
            container.viewer.isAdult() -> replaceOtherHome()
            container.lock.isEnabled -> watcher.confirmAdult()
        }
    }

    private fun replaceBlockedApp(packageName: String) = startLuwte(hasBlockedApp = packageName != otherHome?.packageName)

    private fun startLuwte(hasBlockedApp: Boolean = false) {
        container.guard.recordStart()
        if (container.opener.openLuwte(hasBlockedApp)) {
            cover.hideWithin(OPENING_LIMIT_MS)
            return
        }
        cover.hide()
    }

    private companion object {
        const val CHOICE_LIMIT_MS = 1_000L
        const val CHECK_LIMIT_MS = 6_000L
        const val OPENING_LIMIT_MS = 2_000L
        const val DRAWING_MS = 500L
        const val HOLD_MS = 600L
        const val JUST_BOOTED_MS = 180_000L
    }
}
