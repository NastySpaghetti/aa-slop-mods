package uk.noammm.aamods.compat

import org.junit.Assert.*
import org.junit.Test
import java.io.File

class CompatibilityTest {
    @Test fun unknownBuildCannotSelectProfile() {
        assertNull(Compatibility.select("0".repeat(64)))
        assertNull(Compatibility.select("18.2.664624"))
    }

    @Test fun latestProfileCannotEnableUnmigratedHooks() {
        val latest = Compatibility.select("978f5f9a21460646d71abf0415062a15aa3dfcf881465c90b3d1e0eb002c9934")!!
        assertTrue(latest.supports("flags"))
        assertFalse(latest.supports("unrecognized feature"))
    }

    @Test fun hashingBindsToFileBytes() {
        val file = File.createTempFile("aa-profile", ".bin")
        try {
            file.writeText("abc")
            assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", Compatibility.sha256(file))
            file.appendText("d")
            assertNull(Compatibility.select(Compatibility.sha256(file)))
        } finally {
            file.delete()
        }
    }

    @Test fun failedInstallRollsBackInReverseOrderAndKeepsOriginalFailure() {
        val undone = ArrayList<Int>()
        val failure = IllegalStateException("registration failed")
        try {
            Registration.install(listOf({ 1 }, { 2 }, { throw failure })) { handle ->
                undone += handle
                if (handle == 2) throw IllegalStateException("unhook failed")
            }
            fail("Expected failure")
        } catch (caught: IllegalStateException) {
            assertSame(failure, caught)
            assertEquals(listOf(2, 1), undone)
            assertEquals(1, caught.suppressed.size)
        }
    }

    @Test fun emptyInstallCannotReportSuccess() {
        try {
            Registration.install(emptyList<() -> Int>()) { }
            fail("Expected rejection")
        } catch (_: IllegalArgumentException) {
            // Deliberately rejects the silent no-hook case from hookAllMethods.
        }
    }
}
