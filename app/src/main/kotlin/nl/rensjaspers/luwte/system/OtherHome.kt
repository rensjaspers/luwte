package nl.rensjaspers.luwte.system

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager

class OtherHome(private val context: Context) {
    fun find(): ComponentName? {
        val query = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val activities = context.packageManager.queryIntentActivities(query, PackageManager.ResolveInfoFlags.of(0))
        val other = activities.map { it.activityInfo }.firstOrNull { it.packageName != context.packageName } ?: return null
        return ComponentName(other.packageName, other.name)
    }

    companion object {
        const val PROFILE_CHOOSER = "com.google.android.apps.tv.launcherx.profile.chooser.ProfileChooserActivity"
    }
}
