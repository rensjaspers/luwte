package nl.rensjaspers.luwte.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Text
import nl.rensjaspers.luwte.data.AppArtwork
import nl.rensjaspers.luwte.data.ArtworkLoader
import nl.rensjaspers.luwte.domain.InstalledApp
import nl.rensjaspers.luwte.ui.theme.LocalSurfaces
import nl.rensjaspers.luwte.ui.theme.Palette
import nl.rensjaspers.luwte.ui.theme.Spacing
import nl.rensjaspers.luwte.ui.theme.TextStyles

private val shape = RoundedCornerShape(12.dp)

@Composable
fun AppTile(app: InstalledApp, caption: String, isFocused: Boolean, loader: ArtworkLoader) {
    val scale by animateFloatAsState(findScale(isFocused), label = "schaal")
    val artwork by produceState(loader.find(app.packageName), app) { value = loader.load(app.packageName) }
    Column(Modifier.width(Spacing.tileWidth), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.graphicsLayer { scaleX = scale; scaleY = scale }.size(Spacing.tileWidth, Spacing.tileHeight)
                .border(3.dp, findOutline(isFocused), shape).padding(5.dp).clip(RoundedCornerShape(8.dp)).background(LocalSurfaces.current.menu),
            Alignment.Center,
        ) { Artwork(artwork) }
        Text(
            caption, Modifier.padding(top = 10.dp).fillMaxWidth(), style = TextStyles.label, color = findCaptionColor(isFocused),
            maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun Artwork(artwork: AppArtwork?) {
    if (artwork == null) {
        return
    }
    if (artwork.isBanner) {
        Image(artwork.image, contentDescription = null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        return
    }
    Image(artwork.image, contentDescription = null, Modifier.size(52.dp))
}

private fun findScale(isFocused: Boolean): Float {
    if (isFocused) {
        return 1.06f
    }
    return 1f
}

private fun findOutline(isFocused: Boolean): Color {
    if (isFocused) {
        return Palette.focus
    }
    return Color.Transparent
}

private fun findCaptionColor(isFocused: Boolean): Color {
    if (isFocused) {
        return Palette.text
    }
    return Palette.muted
}
