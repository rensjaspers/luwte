package nl.rensjaspers.luwte.ui.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Text
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.delay
import nl.rensjaspers.luwte.ui.theme.Palette
import nl.rensjaspers.luwte.ui.theme.TextStyles

private val dutch = Locale.forLanguageTag("nl-NL")
private val timeFormat = DateTimeFormatter.ofPattern("HH:mm", dutch)
private val dateFormat = DateTimeFormatter.ofPattern("EEEE d MMMM", dutch)

@Composable
fun Clock(headline: String) {
    val now by produceState(LocalDateTime.now()) {
        while (true) {
            value = LocalDateTime.now()
            delay(1_000L - System.currentTimeMillis() % 1_000L)
        }
    }
    Column {
        Text(now.format(timeFormat), style = TextStyles.clock, color = Palette.text)
        Text(now.format(dateFormat), Modifier.padding(start = 4.dp), style = TextStyles.title, color = Palette.text)
        Text(headline, Modifier.padding(start = 4.dp, top = 4.dp), style = TextStyles.body, color = Palette.muted)
    }
}
