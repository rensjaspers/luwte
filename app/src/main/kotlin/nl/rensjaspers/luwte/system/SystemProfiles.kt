package nl.rensjaspers.luwte.system

import android.content.Context
import android.os.Process
import android.os.UserHandle
import android.os.UserManager
import nl.rensjaspers.luwte.domain.ViewerProfiles

class SystemProfiles(context: Context) : ViewerProfiles {
    private val users = context.getSystemService(UserManager::class.java)

    override fun hasAny(): Boolean = findOthers().isNotEmpty()

    override fun isAnyActive(): Boolean = findOthers().any(users::isUserRunning)

    private fun findOthers(): List<UserHandle> = users.userProfiles - Process.myUserHandle()
}
