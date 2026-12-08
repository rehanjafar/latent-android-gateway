package study.focus.core

const val HISTORY_LIMIT = 250
const val MAX_LABEL = 80

data class ActiveSession(
    val id: String,
    val label: String,
    val elapsedMs: Long = 0,
    val runningSinceMs: Long? = null,
) {
    fun durationAt(nowMs: Long): Long =
        elapsedMs + (runningSinceMs?.let { (nowMs - it).coerceAtLeast(0) } ?: 0)
}

data class SessionRecord(val id: String, val label: String, val durationMs: Long, val endedEpochMs: Long)

data class FocusState(
    val active: ActiveSession? = null,
    val history: List<SessionRecord> = emptyList(),
) {
    fun start(id: String, label: String, nowMs: Long): FocusState =
        if (active != null || history.any { it.id == id }) this else
            copy(active = ActiveSession(id, label.trim().take(MAX_LABEL).ifBlank { "Focus" }, runningSinceMs = nowMs))

    fun pause(nowMs: Long): FocusState {
        val a = active ?: return this
        if (a.runningSinceMs == null) return this
        return copy(active = a.copy(elapsedMs = a.durationAt(nowMs), runningSinceMs = null))
    }

    fun resume(nowMs: Long): FocusState {
        val a = active ?: return this
        if (a.runningSinceMs != null) return this
        return copy(active = a.copy(runningSinceMs = nowMs))
    }

    fun finish(nowMs: Long, timestampMs: Long): FocusState {
        val a = pause(nowMs).active ?: return this
        val record = SessionRecord(a.id, a.label, a.elapsedMs, timestampMs)
        return FocusState(history = (listOf(record) + history).take(HISTORY_LIMIT))
    }
}
