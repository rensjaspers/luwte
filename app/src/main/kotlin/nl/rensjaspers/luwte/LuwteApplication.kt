package nl.rensjaspers.luwte

import android.app.Application

class LuwteApplication : Application() {
    val container by lazy { AppContainer(this) }
}
