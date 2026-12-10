package uk.noammm.aamods.compat

import org.junit.Assert.*
import org.junit.Test

class RegistrationPreflightTest {
    abstract class Targets {
        fun valid(): Any = "value"
        fun wrongReturn(): Boolean = true
        abstract fun abstractRead(): Any
        companion object { @JvmStatic fun staticRead(): Any = "value" }
    }

    @Test fun concreteInstanceAccessorIsAccepted() {
        Registration.requireConcreteMethod(Targets::class.java.getDeclaredMethod("valid"), Any::class.java)
    }

    @Test fun wrongReturnStaticAndAbstractAccessorsAreRejectedBeforeRegistration() {
        for (name in listOf("wrongReturn", "staticRead", "abstractRead")) {
            var registrations = 0
            try {
                Registration.requireConcreteMethod(Targets::class.java.getDeclaredMethod(name), Any::class.java)
                Registration.install(listOf({ ++registrations })) { }
                fail("Accepted incompatible accessor $name")
            } catch (_: IllegalArgumentException) {
                assertEquals("No hook may be installed for $name", 0, registrations)
            }
        }
    }

    @Test fun everyUnavailableDependencyBlocksDependents() {
        for (state in listOf(null, "disabled", "unsupported", "failed: missing symbol", "blocked: other")) {
            val states = if (state == null) emptyMap() else mapOf("open apps" to state)
            assertEquals(listOf("open apps"), Registration.unavailableDependencies(listOf("open apps"), states))
        }
        assertTrue(Registration.unavailableDependencies(listOf("open apps"), mapOf("open apps" to "installed")).isEmpty())
    }

    @Test fun dependencyCheckKeepsAllMissingPrerequisitesInDeclaredOrder() {
        assertEquals(listOf("first", "third"), Registration.unavailableDependencies(
            listOf("first", "second", "third"), mapOf("second" to "installed")))
        assertTrue(Registration.unavailableDependencies(emptyList(), emptyMap()).isEmpty())
    }
}
