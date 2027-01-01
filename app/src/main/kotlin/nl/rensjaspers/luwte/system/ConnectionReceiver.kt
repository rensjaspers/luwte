package nl.rensjaspers.luwte.system

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import nl.rensjaspers.luwte.LuwteApplication
import nl.rensjaspers.luwte.domain.HouseConnection

class ConnectionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val url = intent.getStringExtra("url") ?: return
        val key = intent.getStringExtra("key") ?: return
        val connection = HouseConnection(url, key)
        if (connection.isValid()) {
            (context.applicationContext as LuwteApplication).container.connections.save(connection)
            resultCode = Activity.RESULT_OK
        }
    }
}
