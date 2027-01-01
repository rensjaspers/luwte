package nl.rensjaspers.luwte.ui.pin

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Text
import nl.rensjaspers.luwte.ui.theme.FocusStyle
import nl.rensjaspers.luwte.ui.theme.LocalSurfaces
import nl.rensjaspers.luwte.ui.theme.Palette
import nl.rensjaspers.luwte.ui.theme.TextStyles

@Composable
fun PinPanel(state: PinState) {
    Box(Modifier.fillMaxSize().background(Palette.scrim), Alignment.Center) {
        Column(
            Modifier.width(400.dp).clip(RoundedCornerShape(20.dp)).background(LocalSurfaces.current.menu).padding(24.dp),
            Arrangement.spacedBy(16.dp),
            Alignment.CenterHorizontally,
        ) {
            Text(state.title, style = TextStyles.title, color = Palette.text, textAlign = TextAlign.Center)
            Dots(state.digits.length)
            Text(state.notice.orEmpty(), style = TextStyles.label, color = Palette.alert)
            Keypad(state.selected)
        }
    }
}

@Composable
private fun Dots(count: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        repeat(PinState.LENGTH) { index ->
            val fill = Palette.text.takeIf { index < count } ?: Color.Transparent
            Box(Modifier.size(16.dp).border(2.dp, Palette.muted, CircleShape).clip(CircleShape).background(fill))
        }
    }
}

@Composable
private fun Keypad(selected: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        PinState.KEYS.withIndex().chunked(PinState.COLUMNS).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEach { (index, label) -> Key(label, index == selected) }
            }
        }
    }
}

@Composable
private fun Key(label: String, isFocused: Boolean) {
    val style = FocusStyle(isFocused)
    Box(Modifier.size(84.dp, 48.dp).clip(RoundedCornerShape(12.dp)).background(style.findFill(LocalSurfaces.current.raised)), Alignment.Center) {
        Text(label, style = TextStyles.body, color = style.findContent(Palette.text))
    }
}
