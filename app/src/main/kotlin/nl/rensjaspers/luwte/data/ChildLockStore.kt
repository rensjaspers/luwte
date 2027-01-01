package nl.rensjaspers.luwte.data

import android.content.Context
import androidx.core.content.edit
import kotlinx.serialization.json.Json
import nl.rensjaspers.luwte.domain.ChildLockMemory
import nl.rensjaspers.luwte.domain.HashedCode

class ChildLockStore(private val context: Context, private val json: Json) : ChildLockMemory {
    private val preferences = context.getSharedPreferences("childLock", Context.MODE_PRIVATE)
    private val defaultApps by lazy { readDefaultApps() }

    override var code: HashedCode?
        get() {
            val salt = preferences.getString("salt", null) ?: return null
            val hash = preferences.getString("hash", null) ?: return null
            return HashedCode(salt, hash)
        }
        set(value) = preferences.edit {
            putString("salt", value?.salt)
            putString("hash", value?.hash)
        }

    override var allowedApps: Set<String>
        get() = preferences.getStringSet("allowedApps", null)?.toSet() ?: defaultApps
        set(value) = preferences.edit { putStringSet("allowedApps", value) }

    private fun readDefaultApps(): Set<String> {
        val content = context.assets.open("default_child_apps.json").bufferedReader().use { it.readText() }
        return json.decodeFromString(content)
    }
}
