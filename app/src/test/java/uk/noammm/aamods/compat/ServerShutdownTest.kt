package uk.noammm.aamods.compat

import org.junit.Assert.*
import org.junit.Test

class ServerShutdownTest {
    private fun failure() = NullPointerException("Attempt to invoke java.net.ServerSocket.isClosed() on null").apply {
        stackTrace = arrayOf(StackTraceElement("xzi", "run", "AndroidAuto", 426))
    }

    @Test fun onlyKnownShutdownRaceCanBeHandled() {
        assertTrue(ServerShutdown.isExpectedRace(failure(), "xzi", true, true))
        assertFalse(ServerShutdown.isExpectedRace(failure(), "xzi", false, true))
        assertFalse(ServerShutdown.isExpectedRace(failure(), "xzi", true, false))
        assertFalse(ServerShutdown.isExpectedRace(failure(), "other", true, true))
    }

    @Test fun unrelatedFailuresRemainVisible() {
        assertFalse(ServerShutdown.isExpectedRace(NullPointerException("other failure"), "xzi", true, true))
        assertFalse(ServerShutdown.isExpectedRace(IllegalStateException("java.net.ServerSocket.isClosed()"), "xzi", true, true))
        assertFalse(ServerShutdown.isExpectedRace(null, "xzi", true, true))
    }
}
