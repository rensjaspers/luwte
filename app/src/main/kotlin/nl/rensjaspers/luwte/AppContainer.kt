package nl.rensjaspers.luwte

import android.content.Context
import kotlinx.serialization.json.Json
import nl.rensjaspers.luwte.data.AppCatalog
import nl.rensjaspers.luwte.data.AppearanceStore
import nl.rensjaspers.luwte.data.ArtworkLoader
import nl.rensjaspers.luwte.data.ConnectionStore
import nl.rensjaspers.luwte.data.HouseFeedClient
import nl.rensjaspers.luwte.data.LayoutStore
import nl.rensjaspers.luwte.data.SourceCatalog
import nl.rensjaspers.luwte.data.TakeoverStore
import nl.rensjaspers.luwte.data.ViewerStore
import nl.rensjaspers.luwte.domain.LayoutEditor
import nl.rensjaspers.luwte.domain.TakeoverGuard
import nl.rensjaspers.luwte.domain.ViewerGuard
import nl.rensjaspers.luwte.system.AppOpener
import nl.rensjaspers.luwte.system.OtherHome
import nl.rensjaspers.luwte.system.SystemProfiles

class AppContainer(context: Context) {
    private val json = Json { ignoreUnknownKeys = true }
    val connections = ConnectionStore(context)
    val feed = HouseFeedClient(connections, json)
    val layouts = LayoutStore(context, json)
    val appearance = AppearanceStore(context)
    val layoutEditor = LayoutEditor()
    val apps = AppCatalog(context)
    val artwork = ArtworkLoader(context)
    val sources = SourceCatalog(context)
    val guard = TakeoverGuard(TakeoverStore(context))
    val viewer = ViewerGuard(ViewerStore(context), SystemProfiles(context))
    val otherHome = OtherHome(context)
    val opener = AppOpener(context, otherHome)
}
