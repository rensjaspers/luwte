package nl.rensjaspers.luwte.data

import android.content.Context
import androidx.core.content.edit
import nl.rensjaspers.luwte.domain.ViewerMemory

class ViewerStore(context: Context) : ViewerMemory {
    private val preferences = context.getSharedPreferences("viewer", Context.MODE_PRIVATE)

    override var isRestricted: Boolean
        get() = preferences.getBoolean("isRestricted", false)
        set(value) = preferences.edit { putBoolean("isRestricted", value) }
}
