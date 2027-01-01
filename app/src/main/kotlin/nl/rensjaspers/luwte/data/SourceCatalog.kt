package nl.rensjaspers.luwte.data

import android.content.Context
import android.media.tv.TvInputInfo
import android.media.tv.TvInputManager

data class VideoSource(val id: String, val label: String)

class SourceCatalog(private val context: Context) {
    private val inputs = context.getSystemService(TvInputManager::class.java)

    fun load(): List<VideoSource> {
        val available = inputs?.tvInputList.orEmpty()
        return available.filter { it.isPassthroughInput && !it.isHidden(context) }.map(::createSource).sortedBy { it.label }
    }

    private fun createSource(info: TvInputInfo): VideoSource {
        val label = info.loadCustomLabel(context) ?: info.loadLabel(context)
        return VideoSource(info.id, label.toString())
    }
}
