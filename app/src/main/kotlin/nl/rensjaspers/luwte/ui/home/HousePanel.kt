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
        Text("Geen verbinding met Home Assistant", style = TextStyles.label, color = Palette.muted)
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
    }
}

@Composable
private fun HouseRow(item: HouseItem) {
    val color = HouseStyle.findColor(item.level)
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Icon(HouseStyle.findIcon(item.icon), contentDescription = null, Modifier.size(24.dp), tint = color)
        Column {
            Text(item.title, style = TextStyles.body, color = Palette.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (item.text.isNotEmpty()) {
                Text(item.text, style = TextStyles.label, color = Palette.muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

private const val MAX_ITEMS = 4
