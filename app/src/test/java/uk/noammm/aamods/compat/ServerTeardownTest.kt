package uk.noammm.aamods.compat

import org.junit.Assert.*
import org.junit.Test

class ServerTeardownTest {
    @Test fun destructionCannotAcknowledgeAnActiveForwarder() {
        val state = ServerTeardown<String>()
        assertFalse(state.started("socket"))
        assertEquals(listOf("socket"), state.requestStop("request"))
        assertNull(state.destroyed(true))
        assertEquals("request", state.finished("socket", true))
        assertNull(state.finished("socket", true))
    }

    @Test fun completedForwardingStillWaitsForDestruction() {
        val state = ServerTeardown<String>()
        state.started("socket")
        state.requestStop("request")
        assertNull(state.finished("socket", true))
        assertEquals("request", state.destroyed(true))
        assertNull(state.destroyed(true))
    }

    @Test fun allConnectionsMustReturn() {
        val state = ServerTeardown<String>()
        state.started("one")
        state.started("two")
        state.requestStop("request")
        state.destroyed(true)
        assertNull(state.finished("one", true))
        assertEquals("request", state.finished("two", true))
    }

    @Test fun failedForwardingOrDestructionCannotReleaseStartup() {
        for (forwardingSuccess in listOf(false, true)) {
            val state = ServerTeardown<String>()
            state.started("socket")
            state.requestStop("request")
            assertNull(state.destroyed(!forwardingSuccess))
            assertNull(state.finished("socket", forwardingSuccess))
        }
    }

    @Test fun connectionArrivingDuringOwnedShutdownMustBeClosedAndAwaited() {
        val state = ServerTeardown<String>()
        state.requestStop("request")
        assertTrue(state.started("late"))
        assertNull(state.destroyed(true))
        assertEquals("request", state.finished("late", true))
    }

    @Test fun nativeShutdownWithoutOwnedRequestHasNoAcknowledgement() {
        val state = ServerTeardown<String>()
        state.started("socket")
        assertNull(state.destroyed(true))
        assertNull(state.finished("socket", true))
    }
}
