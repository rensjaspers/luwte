package nl.rensjaspers.luwte.data

import android.content.Context
import androidx.core.content.edit
import nl.rensjaspers.luwte.domain.TakeoverMemory

class TakeoverStore(context: Context) : TakeoverMemory {
    private val preferences = context.getSharedPreferences("takeover", Context.MODE_PRIVATE)

    override var isEnabled: Boolean
        get() = preferences.getBoolean("enabled", true)
        set(value) = preferences.edit { putBoolean("enabled", value) }

    // Written synchronously: a crash right after a start must not lose the count.
    override var unconfirmedStarts: Int
        get() = preferences.getInt("unconfirmedStarts", 0)
        set(value) = preferences.edit(commit = true) { putInt("unconfirmedStarts", value) }
}
