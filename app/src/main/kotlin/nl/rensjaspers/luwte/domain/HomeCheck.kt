package nl.rensjaspers.luwte.domain

enum class HomeVerdict { WAIT, SHOW_OTHER_HOME, ADULT, CHILD }

class HomeCheck(private val settleMs: Long, private val startedWithChild: Boolean) {
    fun decide(elapsedMs: Long, isChildActive: Boolean): HomeVerdict = when {
        isChildActive -> decideWithChild(elapsedMs)
        elapsedMs < settleMs -> HomeVerdict.WAIT
        else -> HomeVerdict.ADULT
    }

    private fun decideWithChild(elapsedMs: Long): HomeVerdict = when {
        !startedWithChild || elapsedMs >= CHILD_STOP_LIMIT_MS -> HomeVerdict.CHILD
        elapsedMs >= COVER_LIMIT_MS -> HomeVerdict.SHOW_OTHER_HOME
        else -> HomeVerdict.WAIT
    }

    companion object {
        const val COVER_LIMIT_MS = 3_000L
        const val CHILD_STOP_LIMIT_MS = 10_000L
    }
}
