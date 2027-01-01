package nl.rensjaspers.luwte.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import java.text.Collator
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import nl.rensjaspers.luwte.domain.InstalledApp

class AppCatalog(private val context: Context) {
    private val packages = context.packageManager
    private val collator = Collator.getInstance(Locale.forLanguageTag("nl"))

    suspend fun load(): List<InstalledApp> = withContext(Dispatchers.IO) {
        val query = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        packages.queryIntentActivities(query, PackageManager.ResolveInfoFlags.of(0))
            .filter { it.activityInfo.packageName != context.packageName }
            .distinctBy { it.activityInfo.packageName }
            .map(::createApp)
            .sortedWith(compareBy(collator) { it.label })
    }

    fun findLabel(packageName: String): String {
        try {
            return packages.getApplicationInfo(packageName, PackageManager.ApplicationInfoFlags.of(0)).loadLabel(packages).toString()
        } catch (_: PackageManager.NameNotFoundException) {
            return packageName
        }
    }

    private fun createApp(info: ResolveInfo): InstalledApp {
        return InstalledApp(info.activityInfo.packageName, info.loadLabel(packages).toString())
    }
}
