package nl.rensjaspers.luwte.system

import android.app.Activity
import android.os.Bundle
import nl.rensjaspers.luwte.LuwteApplication

class AppLinkActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        openRequestedApp()
        finish()
    }

    private fun openRequestedApp() {
        val packageName = intent.data?.takeIf { it.isHierarchical }?.getQueryParameter("id") ?: return
        val container = (application as LuwteApplication).container
        if (container.viewer.canOpenApps()) {
            container.opener.openApp(packageName)
        }
    }
}
