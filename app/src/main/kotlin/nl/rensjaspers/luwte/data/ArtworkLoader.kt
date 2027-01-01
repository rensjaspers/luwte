package nl.rensjaspers.luwte.data

import android.content.Context
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class AppArtwork(val image: ImageBitmap, val isBanner: Boolean)

class ArtworkLoader(context: Context) {
    private val packages = context.packageManager
    private val cache = ConcurrentHashMap<String, AppArtwork>()

    fun find(packageName: String): AppArtwork? = cache[packageName]

    fun clear() = cache.clear()

    suspend fun load(packageName: String): AppArtwork? = withContext(Dispatchers.IO) {
        cache[packageName] ?: readArtwork(packageName)?.also { cache[packageName] = it }
    }

    private fun readArtwork(packageName: String): AppArtwork? {
        try {
            val banner = readBanner(packageName)
                ?: return AppArtwork(draw(packages.getApplicationIcon(packageName), ICON_PX, ICON_PX), isBanner = false)
            return AppArtwork(draw(banner, BANNER_WIDTH_PX, BANNER_HEIGHT_PX), isBanner = true)
        } catch (_: PackageManager.NameNotFoundException) {
            return null
        }
    }

    private fun readBanner(packageName: String): Drawable? {
        val activityBanner = packages.getLeanbackLaunchIntentForPackage(packageName)?.let(packages::getActivityBanner)
        return activityBanner ?: packages.getApplicationBanner(packageName)
    }

    private fun draw(drawable: Drawable, width: Int, height: Int): ImageBitmap {
        return drawable.toBitmap(width, height).asImageBitmap()
    }

    private companion object {
        const val BANNER_WIDTH_PX = 352
        const val BANNER_HEIGHT_PX = 198
        const val ICON_PX = 128
    }
}
