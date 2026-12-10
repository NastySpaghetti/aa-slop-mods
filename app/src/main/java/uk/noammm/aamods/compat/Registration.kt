package uk.noammm.aamods.compat

import java.lang.reflect.Method
import java.lang.reflect.Modifier

// Resolve every prerequisite before entering this operation. Rollback removes only
// this group's newly installed hooks; callbacks already executed require a restart.
object Registration {
    fun requireConcreteMethod(method: Method, returnType: Class<*>, isStatic: Boolean = false) {
        require(method.returnType == returnType && Modifier.isStatic(method.modifiers) == isStatic &&
            !Modifier.isAbstract(method.modifiers)) { "Unexpected hook method: $method" }
    }

    fun unavailableDependencies(dependencies: List<String>, states: Map<String, String>): List<String> =
        dependencies.filter { states[it] != "installed" }

    fun <T> install(operations: List<() -> T>, undo: (T) -> Unit): List<T> {
        require(operations.isNotEmpty()) { "No hook registrations resolved" }
        val installed = ArrayList<T>()
        try {
            operations.forEach { installed += it() }
        } catch (failure: Throwable) {
            installed.asReversed().forEach { handle ->
                try {
                    undo(handle)
                } catch (rollbackFailure: Throwable) {
                    failure.addSuppressed(rollbackFailure)
                }
            }
            throw failure
        }
        return installed
    }
}
