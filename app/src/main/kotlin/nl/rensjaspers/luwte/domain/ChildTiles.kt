package nl.rensjaspers.luwte.domain

class ChildTiles {
    fun arrange(layout: HomeLayout, apps: List<InstalledApp>): List<HomeTile> {
        val familiar = layout.shortcuts.mapNotNull { createTile(it, apps) }
        val shown = familiar.map { it.app.packageName }.toSet()
        val others = apps.filter { it.isAllowed && it.packageName !in shown }.map(::createOwnTile)
        return (familiar + others).distinctBy { it.app.packageName }.sortedByDescending { it.app.isAllowed }
    }

    private fun createTile(shortcut: Shortcut, apps: List<InstalledApp>): HomeTile? {
        val candidates = shortcut.packages.mapNotNull { name -> apps.find { it.packageName == name } }
        val chosen = candidates.find { it.packageName == shortcut.chosen }
        val app = (listOfNotNull(chosen) + candidates).maxByOrNull { it.isAllowed }
        return app?.let { HomeTile(shortcut, it, candidates) }
    }

    private fun createOwnTile(app: InstalledApp) = HomeTile(Shortcut(listOf(app.packageName)), app, listOf(app))
}
