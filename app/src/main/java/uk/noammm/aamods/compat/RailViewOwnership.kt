package uk.noammm.aamods.compat

// Lifecycle writes run on the UI thread; region callbacks may read the owner.
// A fragment can own successive views, so fragment identity alone is insufficient.
class RailViewOwnership<T : Any> {
    class Lease<T : Any>(val owner: T)

    private var newest: Lease<T>? = null
    @Volatile var current: Lease<T>? = null
        private set

    fun created(owner: T): Lease<T> = Lease(owner).also {
        newest = it
        current = it
    }

    fun attached(lease: Lease<T>) {
        if (newest === lease) current = lease
    }

    fun detached(lease: Lease<T>) {
        if (current === lease) current = null
    }
}
