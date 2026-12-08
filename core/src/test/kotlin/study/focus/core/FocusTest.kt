package study.focus.core

import org.junit.Assert.*
import org.junit.Test

class FocusTest {
    @Test fun pauseAndResumeExcludeBreakTime() {
        val running = FocusState().start("a", "  Calculus  ", 1000)
        val paused = running.pause(3900)
        assertEquals(2900L, paused.active!!.durationAt(12000))
        val done = paused.resume(12500).finish(14100, 99000)
        assertEquals(SessionRecord("a", "Calculus", 4500, 99000), done.history.single())
        assertNull(done.active)
    }

    @Test fun pausedCheckpointSurvivesRestartWithDifferentMonotonicOrigin() {
        val saved = FocusState().start("a", "", 5000).pause(8000)
        assertEquals("Focus", saved.active!!.label)
        assertEquals(3000L, saved.active!!.durationAt(2))
        assertEquals(4000L, saved.resume(2).pause(1002).active!!.elapsedMs)
    }

    @Test fun repeatedButtonsDoNotDuplicateOrRestartSessions() {
        val a = FocusState().start("a", "Proofs", 100).resume(300).start("b", "Mistake", 450)
        assertEquals(400L, a.active!!.durationAt(500))
        assertEquals(a.pause(500), a.pause(500).pause(900))
        val done = a.finish(500, 99)
        assertEquals(done, done.finish(500, 99))
        assertEquals(done, done.start("a", "Duplicate", 500))
    }

    @Test fun safeDurationAndBoundedHistory() {
        var state = FocusState()
        repeat(HISTORY_LIMIT + 4) {
            state = state.start(it.toString(), "x".repeat(100), 50).finish(40, it.toLong())
        }
        assertEquals(HISTORY_LIMIT, state.history.size)
        assertEquals("253", state.history.first().id)
        assertEquals("4", state.history.last().id)
        assertEquals(MAX_LABEL, state.history.first().label.length)
        assertEquals(0L, state.history.first().durationMs)
    }

    @Test fun disconnectedBoundaryNeverClaimsRemoteData() {
        for (capability in SocialCapability.entries) {
            assertTrue(DisconnectedIntegration.availability(capability) is IntegrationAvailability.Unavailable)
        }
    }
}
