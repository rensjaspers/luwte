package nl.rensjaspers.luwte.system

import android.content.Context
import android.os.Process
import android.os.UserHandle
import android.os.UserManager
import nl.rensjaspers.luwte.domain.ViewerProfiles

class SystemProfiles(private val context: Context) : ViewerProfiles {
    private val users = context.getSystemService(UserManager::class.java)

    override fun hasAny(): Boolean = findOthers().isNotEmpty()

    // Google suspends every app that is not allowed, this one included, for as long as a child is watching.
    override fun isChildActive(): Boolean = context.packageManager.isPackageSuspended || findOthers().any(users::isUserRunning)

    private fun findOthers(): List<UserHandle> = users.userProfiles - Process.myUserHandle()
}
