package nl.rensjaspers.luwte.system

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import nl.rensjaspers.luwte.domain.ChildLock
import nl.rensjaspers.luwte.domain.TakeoverGuard
import nl.rensjaspers.luwte.domain.ViewerGuard

class LockKeeper(
    private val context: Context,
    private val lock: ChildLock,
    private val gate: AppGate,
    private val guard: TakeoverGuard,
    private val viewer: ViewerGuard,
    private val onBlocked: (String) -> Unit,
) {
    private var front: String? = null
    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) = handleScreenChange(isOff = intent.action == Intent.ACTION_SCREEN_OFF)
    }

    fun start() {
        val filter = IntentFilter(Intent.ACTION_SCREEN_OFF).apply { addAction(Intent.ACTION_SCREEN_ON) }
        context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
    }

    fun stop() = context.unregisterReceiver(receiver)

    fun recordFront(packageName: String) {
        if (lock.isEnabled && (packageName == context.packageName || gate.isOpenable(packageName))) {
            front = packageName
        }
    }

    fun checkFront(isCheckedAgain: Boolean = false) {
        val packageName = front ?: return
        if (canBlock() && gate.isBlocked(packageName)) {
            front = packageName.takeIf { isCheckedAgain }
            onBlocked(packageName)
        }
    }

    private fun handleScreenChange(isOff: Boolean) {
        if (!lock.isEnabled) {
            return
        }
        lock.lock()
        guard.endOtherHomeVisit()
        viewer.confirmAdult()
        checkFront(isCheckedAgain = isOff)
    }

    private fun canBlock(): Boolean {
        return lock.isLocked && guard.canTakeHomeKey() && !viewer.isChoosing.value && !viewer.isChildActive()
    }
}
