package uk.noammm.aamods.compat

// Resolve every prerequisite before entering this operation. Rollback removes only
// this group's newly installed hooks; callbacks already executed require a restart.
object Registration {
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
