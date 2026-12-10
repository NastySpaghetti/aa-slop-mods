package uk.noammm.aamods.compat

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DeveloperSetupLaunchTest {
    private val action = "com.google.android.gms.carsetup.START_DUPLEX"
    private val packageName = "com.google.android.projection.gearhead"
    private val activity = "com.google.android.apps.auto.carservice.gmscorecompat.FirstActivityImpl"

    @Test fun exactNativeDeveloperSetupIsSelected() {
        assertTrue(DeveloperSetupLaunch.isTarget(action, packageName, activity))
        assertTrue(DeveloperSetupLaunch.isDeveloperConnection(3, true))
    }

    @Test fun otherConnectionTypesAndMissingDescriptorAreExcluded() {
        for (type in listOf(-1, 0, 1, 2, 4, Int.MAX_VALUE)) {
            assertFalse(DeveloperSetupLaunch.isDeveloperConnection(type, true))
        }
        assertFalse(DeveloperSetupLaunch.isDeveloperConnection(3, false))
    }

    @Test fun OtherNativeScreensAndIncompleteTargetsAreExcluded() {
        assertFalse(DeveloperSetupLaunch.isTarget(null, packageName, activity))
        assertFalse(DeveloperSetupLaunch.isTarget(action, null, activity))
        assertFalse(DeveloperSetupLaunch.isTarget(action, packageName, null))
        assertFalse(DeveloperSetupLaunch.isTarget("android.intent.action.MAIN", packageName, activity))
        assertFalse(DeveloperSetupLaunch.isTarget(action, "com.google.android.gms", activity))
        assertFalse(DeveloperSetupLaunch.isTarget(action, packageName,
            "com.google.android.projection.gearhead.system.applauncher.GhAppLauncherService"))
    }
}
