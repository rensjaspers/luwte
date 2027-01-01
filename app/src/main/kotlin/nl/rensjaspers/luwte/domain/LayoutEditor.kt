package nl.rensjaspers.luwte.domain

class LayoutEditor {
    fun arrangeTiles(layout: HomeLayout, apps: List<InstalledApp>): List<HomeTile> {
        return layout.shortcuts.mapNotNull { createTile(it, apps) }.distinctBy { it.app }
    }

    fun add(layout: HomeLayout, packageName: String): HomeLayout {
        return HomeLayout(layout.shortcuts + Shortcut(listOf(packageName)))
    }

    fun remove(layout: HomeLayout, app: InstalledApp, apps: List<InstalledApp>): HomeLayout {
        return HomeLayout(layout.shortcuts.filter { createTile(it, apps)?.app != app })
    }

    fun swap(layout: HomeLayout, first: Shortcut, second: Shortcut): HomeLayout {
        return HomeLayout(layout.shortcuts.map { swapShortcut(it, first, second) })
    }

    fun chooseApp(layout: HomeLayout, shortcut: Shortcut, packageName: String): HomeLayout {
        val chosen = shortcut.copy(chosen = packageName)
        return HomeLayout(layout.shortcuts.map { swapShortcut(it, shortcut, chosen) })
    }

    private fun createTile(shortcut: Shortcut, apps: List<InstalledApp>): HomeTile? {
        val candidates = shortcut.packages.mapNotNull { name -> apps.find { it.packageName == name } }
        val app = candidates.find { it.packageName == shortcut.chosen } ?: candidates.firstOrNull()
        return app?.let { HomeTile(shortcut, it, candidates) }
    }

    private fun swapShortcut(current: Shortcut, first: Shortcut, second: Shortcut): Shortcut = when (current) {
        first -> second
        second -> first
        else -> current
    }
}
