package nl.rensjaspers.luwte.system

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import nl.rensjaspers.luwte.domain.ChildLock

class AppGate(private val context: Context, private val lock: ChildLock, private val otherHome: OtherHome) {
    private val packages = context.packageManager

    fun isBlocked(packageName: String): Boolean = when {
        packageName == context.packageName || lock.isAllowed(packageName) -> false
        isSettings(packageName) -> true
        packageName in findHandlers(SOURCE_ACTIONS) -> false
        else -> isOpenable(packageName)
    }

    fun isOpenable(packageName: String): Boolean {
        val launchIntent = packages.getLeanbackLaunchIntentForPackage(packageName) ?: packages.getLaunchIntentForPackage(packageName)
        return launchIntent != null || packageName == otherHome.find()?.packageName || isSettings(packageName)
    }

    private fun isSettings(packageName: String): Boolean = packageName in findHandlers(SETTINGS_ACTIONS)

    private fun findHandlers(actions: List<String>): Set<String> {
        return actions.flatMap { packages.queryIntentActivities(Intent(it), PackageManager.ResolveInfoFlags.of(0)) }
            .map { it.activityInfo.packageName }.toSet()
    }

    private companion object {
        val SOURCE_ACTIONS = listOf("com.android.tv.action.VIEW_INPUTS", "android.media.tv.action.SETUP_INPUTS")
        val SETTINGS_ACTIONS = listOf(Settings.ACTION_SETTINGS)
    }
}
