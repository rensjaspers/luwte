package nl.rensjaspers.luwte.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Text
import nl.rensjaspers.luwte.data.ArtworkLoader
import nl.rensjaspers.luwte.ui.apps.AppsScreen
import nl.rensjaspers.luwte.ui.home.HomeScreen
import nl.rensjaspers.luwte.ui.input.RemoteInput
import nl.rensjaspers.luwte.ui.input.RemotePress
import nl.rensjaspers.luwte.ui.menu.MenuPanel
import nl.rensjaspers.luwte.ui.pin.PinPanel
import nl.rensjaspers.luwte.ui.theme.LocalSurfaces
import nl.rensjaspers.luwte.ui.theme.Palette
import nl.rensjaspers.luwte.ui.theme.TextStyles

@Composable
fun LauncherScreen(viewModel: LauncherViewModel, artwork: ArtworkLoader) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val home by viewModel.home.state.collectAsStateWithLifecycle()
    val apps by viewModel.apps.state.collectAsStateWithLifecycle()
    val pin by viewModel.pin.state.collectAsStateWithLifecycle()
    val house by viewModel.house.state.collectAsStateWithLifecycle()
    val remote = remember { RemoteInput(viewModel::handle, viewModel::typeDigit) }
    val focus = remember { FocusRequester() }
    BackHandler { viewModel.handle(RemotePress.BACK) }
    LaunchedEffect(Unit) { focus.requestFocus() }
    Box(
        Modifier.fillMaxSize().background(LocalSurfaces.current.backdrop).focusRequester(focus)
            .onPreviewKeyEvent { remote.handle(it.nativeKeyEvent) }.focusable(),
    ) {
        if (state.isShowingApps) {
            AppsScreen(apps, artwork)
        } else {
            HomeScreen(home, house, artwork)
        }
        state.notice?.let { Text(it, Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp), style = TextStyles.label, color = Palette.alert) }
        state.menu?.let { MenuPanel(it) }
        pin?.let { PinPanel(it) }
    }
}
