package uk.noammm.aamods.compat

import java.util.concurrent.TimeUnit
import org.junit.Assert.*
import org.junit.Test

class ServerStopRequestTest {
    @Test fun startupWaitsForItsOwnTeardownAcknowledgement() {
        val request = ServerStopRequest("current")
        assertFalse(request.await(0, TimeUnit.MILLISECONDS))
        assertTrue(request.acknowledge("current"))
        assertTrue(request.await(0, TimeUnit.MILLISECONDS))
    }

    @Test fun latePreviousGenerationAndMissingAcknowledgementsCannotReleaseStartup() {
        val request = ServerStopRequest("new")
        assertFalse(request.acknowledge("old"))
        assertFalse(request.acknowledge(null))
        assertFalse(request.await(0, TimeUnit.MILLISECONDS))
    }

    @Test fun cancellationReleasesWaiterWithoutPermittingStartup() {
        val request = ServerStopRequest("current")
        request.cancel()
        assertTrue(request.isCancelled)
        assertFalse(request.await(0, TimeUnit.MILLISECONDS))
        assertFalse(request.acknowledge("current"))
    }

    @Test fun cancellationAfterAcknowledgementStillPreventsStartup() {
        val request = ServerStopRequest("current")
        assertTrue(request.acknowledge("current"))
        request.cancel()
        assertFalse(request.await(0, TimeUnit.MILLISECONDS))
    }
}
