package nl.rensjaspers.luwte.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Icon
import androidx.tv.material3.Text
import nl.rensjaspers.luwte.domain.HouseItem
import nl.rensjaspers.luwte.ui.HouseState
import nl.rensjaspers.luwte.ui.theme.LocalSurfaces
import nl.rensjaspers.luwte.ui.theme.Palette
import nl.rensjaspers.luwte.ui.theme.TextStyles

@Composable
fun HousePanel(state: HouseState) {
    val items = state.feed?.items.orEmpty()
    if (state.isUnreachable) {
        PanelNote("Geen verbinding met Home Assistant")
        return
    }
    if (items.isEmpty()) {
        return
    }
    Column(
        Modifier.width(400.dp).clip(RoundedCornerShape(20.dp)).background(LocalSurfaces.current.raised).padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items.take(MAX_ITEMS).forEach { HouseRow(it) }
        if (items.size > MAX_ITEMS) {
            PanelNote("en nog ${items.size - MAX_ITEMS}")
        }
    }
}

@Composable
private fun HouseRow(item: HouseItem) {
    val color = findColor(item.level)
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Icon(HouseIcons.find(item.icon), contentDescription = null, Modifier.size(24.dp), tint = color)
        Column {
            Text(item.title, style = TextStyles.body, color = Palette.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (item.text.isNotEmpty()) {
                Text(item.text, style = TextStyles.label, color = Palette.muted, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun PanelNote(text: String) {
    Text(text, style = TextStyles.label, color = Palette.muted)
}

private fun findColor(level: String): Color = when (level) {
    "alert" -> Palette.alert
    "active" -> Palette.active
    else -> Palette.muted
}

private const val MAX_ITEMS = 4
