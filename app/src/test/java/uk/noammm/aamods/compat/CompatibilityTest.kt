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

    @Test fun releaseReplacesDailyBetaWithoutChangingOlderContracts() {
        val release = Compatibility.select("9f05c25427842b0aed6527fd5059a87e44e7dff07b25e0fe642d21e37f631b3a")!!
        assertEquals(183665004L, release.versionCode)
        assertNull(Compatibility.select("b74c3ca57ef47814d9d5f8206a4b5c2eba1603e39b4745e389c87b95cfb2b86e"))
        assertEquals(3, Compatibility.profiles.size)
        assertEquals("q", release.navigation.dashboardMethod)
        assertEquals("k", release.recents.mediaComponentField)
        assertEquals("dh", release.recents.screenFinish)
        assertEquals(1, release.connection.shutdownWorker!!.branch)
        for (hash in listOf("fc9109c7c174da43576b60113cfeb72245fd10d4410f7271564c1d7f5daed4fc",
            "978f5f9a21460646d71abf0415062a15aa3dfcf881465c90b3d1e0eb002c9934")) {
            val older = Compatibility.select(hash)!!
            assertEquals("p", older.navigation.dashboardMethod)
            assertEquals("l", older.recents.mediaComponentField)
        }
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
