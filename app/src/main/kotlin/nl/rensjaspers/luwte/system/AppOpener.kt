package nl.rensjaspers.luwte.system

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.media.tv.TvContract
import android.provider.Settings
import nl.rensjaspers.luwte.MainActivity

class AppOpener(private val context: Context, private val otherHome: OtherHome) {
    fun isTvApp(packageName: String): Boolean = findLaunchIntent(packageName) != null

    fun openApp(packageName: String): Boolean {
        val intent = findLaunchIntent(packageName) ?: return false
        return open(intent)
    }

    fun openSource(inputId: String): Boolean {
        return open(Intent(Intent.ACTION_VIEW, TvContract.buildChannelUriForPassthroughInput(inputId)))
    }

    fun openSettings(): Boolean = open(Intent(Settings.ACTION_SETTINGS))

    fun openQuickPanel(): Boolean = open(Intent(QUICK_PANEL)) || openSettings()

    fun openOtherHome(): Boolean {
        val component = otherHome.find() ?: return false
        return open(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).setComponent(component))
    }

    fun openProfileChooser(): Boolean {
        val component = otherHome.find() ?: return false
        return openOtherHome() && open(Intent().setClassName(component.packageName, OtherHome.PROFILE_CHOOSER))
    }

    fun openLuwte(hasBlockedApp: Boolean = false): Boolean {
        val intent = Intent(context, MainActivity::class.java).putExtra(MainActivity.HAS_BLOCKED_APP, hasBlockedApp)
        return open(intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION))
    }

    private fun findLaunchIntent(packageName: String): Intent? = context.packageManager.getLeanbackLaunchIntentForPackage(packageName)

    private fun open(intent: Intent): Boolean {
        try {
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            return true
        } catch (_: ActivityNotFoundException) {
            return false
        } catch (_: SecurityException) {
            return false
        }
    }

    private companion object {
        const val QUICK_PANEL = "android.app.action.OPEN_NOTIFICATION_HANDLER_PANEL"
    }
}
