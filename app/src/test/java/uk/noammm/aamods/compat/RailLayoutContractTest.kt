package uk.noammm.aamods.compat

import org.junit.Assert.*
import org.junit.Test

class RailLayoutContractTest {
    private val icon = RailIcon(24, 24, 0, 0, 17, listOf(8, 8, 8, 8))
    private val horizontal = listOf(RailBounds(0, 0, 48, 48), RailBounds(48, 0, 96, 48), RailBounds(96, 0, 144, 48))

    @Test fun separateHorizontalAndVerticalControlsPass() {
        assertTrue(RailLayoutContract.violations(RailBounds(0, 0, 144, 48), horizontal, icon, icon).isEmpty())
        val vertical = horizontal.map { RailBounds(it.top, it.left, it.bottom, it.right) }
        assertTrue(RailLayoutContract.violations(RailBounds(0, 0, 48, 144), vertical, icon, icon).isEmpty())
    }

    @Test fun stackedLauncherAndMicrophoneAreRejected() {
        val stacked = horizontal.toMutableList().apply { set(2, first()) }
        assertTrue(RailLayoutContract.violations(RailBounds(0, 0, 144, 48), stacked, icon, icon).any { it.startsWith("overlap") })
    }

    @Test fun tinyAndLeftAlignedRecentsAreRejected() {
        val rail = RailBounds(0, 0, 144, 48)
        assertTrue("icon-size" in RailLayoutContract.violations(rail, horizontal, icon, icon.copy(width = 12, height = 12)))
        assertTrue("icon-alignment" in RailLayoutContract.violations(rail, horizontal, icon, icon.copy(left = -12, gravity = 3)))
        assertTrue("icon-alignment" in RailLayoutContract.violations(rail, horizontal, icon, icon.copy(padding = listOf(0, 0, 0, 0))))
    }

    @Test fun clippedMissingAndZeroSizedControlsCannotPass() {
        val rail = RailBounds(0, 0, 100, 48)
        assertTrue(RailLayoutContract.violations(rail, horizontal, icon, icon).any { it.startsWith("clipped") })
        assertTrue("missing-control" in RailLayoutContract.violations(rail, horizontal.take(2), icon, icon))
        assertTrue("missing-icon" in RailLayoutContract.violations(rail, horizontal, icon, null))
    }
}
