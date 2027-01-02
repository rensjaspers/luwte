package nl.rensjaspers.luwte.ui.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Icon
import androidx.tv.material3.Text
import nl.rensjaspers.luwte.ui.theme.FocusStyle
import nl.rensjaspers.luwte.ui.theme.LocalSurfaces
import nl.rensjaspers.luwte.ui.theme.Palette
import nl.rensjaspers.luwte.ui.theme.TextStyles

@Composable
fun MenuPanel(menu: OptionMenu) {
    Box(Modifier.fillMaxSize().background(Palette.scrim), Alignment.Center) {
        Column(Modifier.heightIn(max = 460.dp).clip(RoundedCornerShape(20.dp)).background(LocalSurfaces.current.menu).padding(18.dp)) {
            Text(menu.title, Modifier.padding(start = 14.dp, bottom = 10.dp), style = TextStyles.title, color = Palette.text)
            Row {
                MenuRows(menu, Modifier.width(364.dp))
                if (menu.hasExplanations) {
                    Explanation(menu.selectedExplanation)
                }
            }
        }
    }
}

@Composable
private fun MenuRows(menu: OptionMenu, modifier: Modifier) {
    val list = rememberLazyListState()
    LaunchedEffect(menu.selected) { list.animateScrollToItem((menu.selected - VISIBLE_BEFORE).coerceAtLeast(0)) }
    LazyColumn(modifier, list, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        itemsIndexed(menu.options) { index, option -> MenuRow(option, index == menu.selected) }
    }
}

@Composable
private fun Explanation(text: String) {
    Text(
        text,
        Modifier.width(300.dp).heightIn(min = 156.dp).padding(start = 28.dp, top = 12.dp, end = 10.dp),
        style = TextStyles.body,
        color = Palette.muted,
    )
}

@Composable
private fun MenuRow(option: MenuOption, isFocused: Boolean) {
    val style = FocusStyle(isFocused)
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(style.findFill(Color.Transparent)).heightIn(min = 48.dp).padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(option.label, Modifier.weight(1f), style = TextStyles.body, color = style.findContent(Palette.text), maxLines = 1, overflow = TextOverflow.Ellipsis)
        Mark(option.mark, style)
    }
}

@Composable
private fun Mark(mark: OptionMark, style: FocusStyle) {
    when (mark) {
        OptionMark.NONE -> Unit
        OptionMark.CHOSEN -> Icon(Icons.Rounded.Check, contentDescription = "Gekozen", tint = style.findContent(Palette.text))
        OptionMark.ON -> Text("Aan", style = TextStyles.label, color = style.findContent(Palette.active))
        OptionMark.OFF -> Text("Uit", style = TextStyles.label, color = style.findContent(Palette.muted))
    }
}

private const val VISIBLE_BEFORE = 4
