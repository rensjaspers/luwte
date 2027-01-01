package nl.rensjaspers.luwte.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import nl.rensjaspers.luwte.data.ArtworkLoader
import nl.rensjaspers.luwte.domain.HomeTile
import nl.rensjaspers.luwte.ui.HomeRow
import nl.rensjaspers.luwte.ui.HomeState
import nl.rensjaspers.luwte.ui.HouseState
import nl.rensjaspers.luwte.ui.components.AppTile
import nl.rensjaspers.luwte.ui.theme.Spacing

@Composable
fun HomeScreen(state: HomeState, house: HouseState, artwork: ArtworkLoader) {
    Column(Modifier.fillMaxSize().padding(vertical = Spacing.screenVertical)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = Spacing.screenHorizontal), Arrangement.SpaceBetween, Alignment.Top) {
            Clock(house.feed?.headline.orEmpty())
            HousePanel(house)
        }
        Spacer(Modifier.weight(1f))
        TileRow(state, artwork)
        ToolRow(state, Modifier.padding(start = Spacing.screenHorizontal, top = 30.dp))
    }
}

@Composable
private fun TileRow(state: HomeState, artwork: ArtworkLoader) {
    val list = rememberLazyListState()
    LaunchedEffect(state.tileIndex) { list.animateScrollToItem((state.tileIndex - LAST_VISIBLE).coerceAtLeast(0)) }
    LazyRow(
        state = list,
        contentPadding = PaddingValues(horizontal = Spacing.screenHorizontal, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(Spacing.tileGap),
    ) {
        itemsIndexed(state.tiles, key = { _, tile -> tile.app.packageName }) { index, tile ->
            val isFocused = state.row == HomeRow.TILES && index == state.tileIndex
            AppTile(tile.app, findCaption(state, tile, isFocused), isFocused, artwork)
        }
    }
}

private fun findCaption(state: HomeState, tile: HomeTile, isFocused: Boolean): String {
    if (state.isMoving && isFocused) {
        return "◀  verplaats  ▶"
    }
    return tile.app.label
}

private const val LAST_VISIBLE = 4
