package nl.rensjaspers.luwte.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.darkColorScheme
import nl.rensjaspers.luwte.R

object Palette {
    val background = Color(0xFF10161D)
    val text = Color(0xFFF4EFE6)
    val muted = Color(0xFFB9C2C9)
    val active = Color(0xFF9CCBB8)
    val alert = Color(0xFFF2B463)
    val focus = Color(0xFFFFFFFF)
    val onFocus = Color(0xFF10161D)
    val scrim = Color(0xB3000000)
}

data class Surfaces(val backdrop: Brush, val raised: Color, val menu: Color) {
    companion object {
        private val soft = Surfaces(
            backdrop = Brush.verticalGradient(listOf(Color(0xFF1C2A33), Palette.background, Color(0xFF0B0F14))),
            raised = Color(0x14FFFFFF),
            menu = Color(0xFF1B242E),
        )
        private val black = Surfaces(backdrop = SolidColor(Color.Black), raised = Color.Transparent, menu = Color(0xFF141414))

        fun choose(isPureBlack: Boolean): Surfaces {
            if (isPureBlack) {
                return black
            }
            return soft
        }
    }
}

val LocalSurfaces = staticCompositionLocalOf { Surfaces.choose(isPureBlack = true) }

object Spacing {
    val screenHorizontal = 48.dp
    val screenVertical = 32.dp
    val tileGap = 16.dp
    val tileWidth = 160.dp
    val tileHeight = 90.dp
}

object TextStyles {
    private val nunito = FontFamily(createFont(300), createFont(500), createFont(700))
    val clock = TextStyle(fontFamily = nunito, fontWeight = FontWeight(300), fontSize = 84.sp, lineHeight = 88.sp, fontFeatureSettings = "tnum")
    val title = TextStyle(fontFamily = nunito, fontWeight = FontWeight(700), fontSize = 22.sp, lineHeight = 28.sp)
    val body = TextStyle(fontFamily = nunito, fontWeight = FontWeight(500), fontSize = 19.sp, lineHeight = 24.sp)
    val label = TextStyle(fontFamily = nunito, fontWeight = FontWeight(700), fontSize = 16.sp, lineHeight = 20.sp)

    @OptIn(ExperimentalTextApi::class)
    private fun createFont(weight: Int): Font {
        return Font(R.font.nunito, FontWeight(weight), variationSettings = FontVariation.Settings(FontVariation.weight(weight)))
    }
}

@Composable
fun LuwteTheme(isPureBlack: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = darkColorScheme(onBackground = Palette.text, onSurface = Palette.text)) {
        CompositionLocalProvider(LocalSurfaces provides Surfaces.choose(isPureBlack), content)
    }
}
