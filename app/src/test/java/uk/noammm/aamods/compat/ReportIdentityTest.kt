package uk.noammm.aamods.compat

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReportIdentityTest {
    private val current = ReportIdentity("rc", "source-a", 100, 120, 4, 150)
    private fun accepted(report: ReportIdentity) = report.matches("rc", "source-a", 100, 120, 4)

    @Test fun matchingRegistrationGenerationIsCurrent() {
        assertTrue(accepted(current))
    }

    @Test fun sameVersionRebuildDoesNotReusePreviousSourceReports() {
        assertFalse(accepted(current.copy(buildId = "source-b")))
        assertFalse(accepted(current.copy(buildId = null)))
        assertFalse(accepted(current.copy(version = "previous")))
    }

    @Test fun packageUpdatesInvalidateReportsEvenWithMatchingSource() {
        assertFalse(current.matches("rc", "source-a", 140, 120, 4))
        assertFalse(current.matches("rc", "source-a", 100, 140, 4))
    }

    @Test fun anotherBootOrUnknownBootCannotBeCurrent() {
        assertFalse(current.matches("rc", "source-a", 100, 120, 5))
        assertFalse(current.copy(bootCount = -1).matches("rc", "source-a", 100, 120, -1))
    }

    @Test fun reportMustPostdateBothInstallations() {
        assertFalse(accepted(current.copy(reportedAt = 100)))
        assertFalse(accepted(current.copy(reportedAt = 120)))
        assertFalse(accepted(current.copy(reportedAt = 110)))
    }

    @Test fun absentAndroidAutoAndMissingGenerationNeverPass() {
        assertFalse(current.matches("rc", "source-a", 100, null, 4))
        val empty = ReportIdentity(null, null, 0, 0, -1, 0)
        assertFalse(accepted(empty))
        assertFalse(empty.matches("rc", "source-a", 0, 0, -1))
    }
}
