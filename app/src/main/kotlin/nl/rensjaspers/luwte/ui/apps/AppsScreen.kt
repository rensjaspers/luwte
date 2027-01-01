package nl.rensjaspers.luwte.ui.apps

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Text
import nl.rensjaspers.luwte.data.ArtworkLoader
import nl.rensjaspers.luwte.ui.AppsPresenter
import nl.rensjaspers.luwte.ui.AppsState
import nl.rensjaspers.luwte.ui.components.AppTile
import nl.rensjaspers.luwte.ui.theme.Palette
import nl.rensjaspers.luwte.ui.theme.Spacing
import nl.rensjaspers.luwte.ui.theme.TextStyles

@Composable
fun AppsScreen(state: AppsState, artwork: ArtworkLoader) {
    val grid = rememberLazyGridState()
    LaunchedEffect(state.selected) { grid.animateScrollToItem((state.selected - AppsPresenter.COLUMNS).coerceAtLeast(0)) }
    Column(Modifier.fillMaxSize().padding(horizontal = Spacing.screenHorizontal)) {
        Text("Alle apps", Modifier.padding(top = Spacing.screenVertical), style = TextStyles.title, color = Palette.text)
        Text("Houd OK ingedrukt om een app op het startscherm te zetten", style = TextStyles.label, color = Palette.muted)
        LazyVerticalGrid(
            GridCells.Fixed(AppsPresenter.COLUMNS), state = grid,
            contentPadding = PaddingValues(top = 20.dp, bottom = Spacing.screenVertical),
            horizontalArrangement = Arrangement.spacedBy(Spacing.tileGap), verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            itemsIndexed(state.apps, key = { _, app -> app.packageName }) { index, app ->
                AppTile(app, app.label, index == state.selected, artwork)
            }
        }
    }
}
