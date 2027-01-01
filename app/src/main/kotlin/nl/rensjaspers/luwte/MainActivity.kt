package nl.rensjaspers.luwte

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import nl.rensjaspers.luwte.ui.LauncherScreen
import nl.rensjaspers.luwte.ui.LauncherViewModel
import nl.rensjaspers.luwte.ui.theme.LuwteTheme

class MainActivity : ComponentActivity() {
    private val container by lazy { (application as LuwteApplication).container }
    private val viewModel: LauncherViewModel by viewModels {
        viewModelFactory { initializer { LauncherViewModel(container) } }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycleScope.launch { repeatOnLifecycle(Lifecycle.State.STARTED) { viewModel.refreshWhileVisible() } }
        lifecycleScope.launch { repeatOnLifecycle(Lifecycle.State.STARTED) { leaveWhenChildWatches() } }
        lifecycleScope.launch { repeatOnLifecycle(Lifecycle.State.RESUMED) { giveWayToChooser() } }
        lifecycleScope.launch { repeatOnLifecycle(Lifecycle.State.RESUMED) { confirmStart() } }
        showLockNotice(intent)
        setContent {
            val isPureBlack by container.appearance.isPureBlack.collectAsStateWithLifecycle()
            LuwteTheme(isPureBlack) { LauncherScreen(viewModel, container.artwork) }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        container.guard.confirmStart()
        viewModel.returnToStart()
        showLockNotice(intent)
    }

    override fun onResume() {
        super.onResume()
        container.guard.endOtherHomeVisit()
    }

    override fun onStop() {
        super.onStop()
        viewModel.pin.cancel()
    }

    private fun showLockNotice(intent: Intent) {
        if (intent.getBooleanExtra(HAS_BLOCKED_APP, false)) {
            viewModel.showLockNotice()
        }
    }

    private suspend fun giveWayToChooser() {
        container.viewer.isChoosing.filter { it }.collect { container.opener.openProfileChooser() }
    }

    private suspend fun leaveWhenChildWatches() {
        container.viewer.childVisits.filter { container.viewer.isChildActive() }.first()
        container.opener.openOtherHome()
        finish()
    }

    private suspend fun confirmStart() {
        delay(CONFIRM_AFTER_MS)
        container.guard.confirmStart()
    }

    companion object {
        const val HAS_BLOCKED_APP = "hasBlockedApp"
        private const val CONFIRM_AFTER_MS = 2_000L
    }
}
