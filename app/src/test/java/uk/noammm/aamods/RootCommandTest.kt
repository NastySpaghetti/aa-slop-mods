package uk.noammm.aamods

import org.junit.Assert.*
import org.junit.Test
import java.io.File
import java.io.IOException

class RootCommandTest {
    private fun probe(mode: String): Process = ProcessBuilder(
        File(System.getProperty("java.home"), "bin/java").absolutePath,
        "-cp", File(requireNotNull(RootCommandProbe::class.java.protectionDomain).codeSource.location.toURI()).absolutePath,
        RootCommandProbe::class.java.name, mode,
    ).redirectErrorStream(true).start()

    @Test fun shellLaunchFailureIsSeparateFromAuthorization() {
        assertEquals(RootCommand.Result.UNAVAILABLE, RootCommand.execute("id") { throw IOException("no su") })
        assertEquals(RootCommand.Result.UNCONFIRMED, RootCommand.execute("id") { probe("denied") })
    }

    @Test fun authorizedCommandFailureDoesNotBlameRootGrant() {
        assertEquals(RootCommand.Result.COMMAND_FAILED, RootCommand.execute("false") { probe("failed") })
        assertEquals(RootCommand.Result.SUCCESS, RootCommand.execute("true") { probe("ok") })
    }

    @Test fun outputLargerThanPipeCapacityIsDrained() {
        assertEquals(RootCommand.Result.SUCCESS, RootCommand.execute("true") { probe("noisy") })
    }

    @Test fun hungCommandIsBoundedAndChildIsTerminated() {
        val child = probe("timeout")
        val start = System.nanoTime()
        assertEquals(RootCommand.Result.TIMED_OUT, RootCommand.execute("true", 500) { child })
        assertTrue("Runner exceeded its bounded cleanup", (System.nanoTime() - start) / 1_000_000 < 5_000)
        assertTrue(child.waitFor(3, java.util.concurrent.TimeUnit.SECONDS))
    }
}
