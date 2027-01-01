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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Icon
import androidx.tv.material3.Text
import nl.rensjaspers.luwte.data.AppArtwork
import nl.rensjaspers.luwte.data.ArtworkLoader
import nl.rensjaspers.luwte.domain.InstalledApp
import nl.rensjaspers.luwte.ui.theme.FocusStyle
import nl.rensjaspers.luwte.ui.theme.LocalSurfaces
import nl.rensjaspers.luwte.ui.theme.Palette
import nl.rensjaspers.luwte.ui.theme.Spacing
import nl.rensjaspers.luwte.ui.theme.TextStyles

private val shape = RoundedCornerShape(12.dp)

private data class ArtworkLook(val alpha: Float, val filter: ColorFilter?) {
    companion object {
        private val normal = ArtworkLook(1f, null)
        private val grey = ArtworkLook(0.3f, ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) }))

        fun choose(isAllowed: Boolean): ArtworkLook {
            if (isAllowed) {
                return normal
            }
            return grey
        }
    }
}

@Composable
fun AppTile(app: InstalledApp, caption: String, isFocused: Boolean, loader: ArtworkLoader) {
    val style = FocusStyle(isFocused)
    val scale by animateFloatAsState(style.findScale(), label = "schaal")
    val artwork by produceState(loader.find(app.packageName), app) { value = loader.load(app.packageName) }
    Column(Modifier.width(Spacing.tileWidth), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.graphicsLayer { scaleX = scale; scaleY = scale }.size(Spacing.tileWidth, Spacing.tileHeight)
                .border(3.dp, style.findOutline(), shape).padding(5.dp).clip(RoundedCornerShape(8.dp)).background(LocalSurfaces.current.menu),
            Alignment.Center,
        ) {
            Artwork(artwork, app.isAllowed)
            if (!app.isAllowed) {
                LockBadge(Modifier.align(Alignment.BottomEnd))
            }
        }
        Text(
            caption, Modifier.padding(top = 10.dp).fillMaxWidth(), style = TextStyles.label, color = style.findCaption(),
            maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun LockBadge(modifier: Modifier) {
    Box(modifier.padding(6.dp).clip(CircleShape).background(Palette.scrim).padding(5.dp)) {
        Icon(Icons.Rounded.Lock, contentDescription = "Op slot", Modifier.size(16.dp), tint = Palette.text)
    }
}

@Composable
private fun Artwork(artwork: AppArtwork?, isAllowed: Boolean) {
    if (artwork == null) {
        return
    }
    val look = ArtworkLook.choose(isAllowed)
    if (artwork.isBanner) {
        Image(artwork.image, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop, alpha = look.alpha, colorFilter = look.filter)
        return
    }
    Image(artwork.image, null, Modifier.size(52.dp), alpha = look.alpha, colorFilter = look.filter)
}
