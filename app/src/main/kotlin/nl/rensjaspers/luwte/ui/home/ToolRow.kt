package nl.rensjaspers.luwte.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Input
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Icon
import androidx.tv.material3.Text
import nl.rensjaspers.luwte.ui.HomeRow
import nl.rensjaspers.luwte.ui.HomeState
import nl.rensjaspers.luwte.ui.Tool
import nl.rensjaspers.luwte.ui.theme.LocalSurfaces
import nl.rensjaspers.luwte.ui.theme.Palette
import nl.rensjaspers.luwte.ui.theme.TextStyles

private data class ToolColors(val fill: Color, val content: Color)

@Composable
fun ToolRow(state: HomeState, modifier: Modifier = Modifier) {
    Row(modifier, Arrangement.spacedBy(12.dp)) {
        state.tools.forEachIndexed { index, tool -> ToolButton(tool, state.row == HomeRow.TOOLS && index == state.toolIndex) }
    }
}

@Composable
private fun ToolButton(tool: Tool, isFocused: Boolean) {
    val colors = findColors(isFocused)
    Row(
        Modifier.clip(CircleShape).background(colors.fill).padding(horizontal = 18.dp, vertical = 10.dp),
        Arrangement.spacedBy(8.dp),
        Alignment.CenterVertically,
    ) {
        Icon(findIcon(tool), contentDescription = null, Modifier.size(20.dp), tint = colors.content)
        Text(tool.label, style = TextStyles.label, color = colors.content)
    }
}

@Composable
private fun findColors(isFocused: Boolean): ToolColors {
    if (isFocused) {
        return ToolColors(Palette.focus, Palette.onFocus)
    }
    return ToolColors(LocalSurfaces.current.raised, Palette.muted)
}

private fun findIcon(tool: Tool): ImageVector = when (tool) {
    Tool.ALL_APPS -> Icons.Rounded.Apps
    Tool.SOURCES -> Icons.Rounded.Input
    Tool.SETTINGS -> Icons.Rounded.Settings
}
