package nl.rensjaspers.luwte.system

import android.accessibilityservice.AccessibilityService
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.WindowManager
import android.view.WindowManager.LayoutParams

class HomeCover(private val service: AccessibilityService) {
    private val windows = service.getSystemService(WindowManager::class.java)
    private val handler = Handler(Looper.getMainLooper())
    private val hideWhenExpired = Runnable { hide() }
    private var view: View? = null

    val isShown: Boolean get() = view != null

    fun show() {
        if (isShown) {
            return
        }
        view = View(service).apply { setBackgroundColor(Color.BLACK) }.also { windows.addView(it, createLayout()) }
        handler.postDelayed(hideWhenExpired, MAX_SHOWN_MS)
    }

    fun hideSoon() {
        handler.removeCallbacks(hideWhenExpired)
        handler.postDelayed(hideWhenExpired, OPENING_MS)
    }

    fun hide() {
        handler.removeCallbacks(hideWhenExpired)
        view?.let(windows::removeViewImmediate)
        view = null
    }

    private fun createLayout() = LayoutParams(
        LayoutParams.MATCH_PARENT,
        LayoutParams.MATCH_PARENT,
        LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
        LayoutParams.FLAG_NOT_FOCUSABLE or LayoutParams.FLAG_NOT_TOUCHABLE or LayoutParams.FLAG_LAYOUT_IN_SCREEN,
        PixelFormat.OPAQUE,
    )

    private companion object {
        const val OPENING_MS = 2_000L
        const val MAX_SHOWN_MS = 6_000L
    }
}
