package uk.noammm.aamods.compat

// A destroyed listening service may still own accepted connections. Acknowledge
// an owned handoff only after every forwarding call returned successfully.
class ServerTeardown<T> {
    private val connections = mutableSetOf<T>()
    private var request: String? = null
    private var destroyed = false
    private var failed = false

    @Synchronized fun started(connection: T): Boolean {
        connections.add(connection)
        return request != null
    }

    @Synchronized fun requestStop(id: String): List<T> {
        request = id
        return connections.toList()
    }

    @Synchronized fun finished(connection: T, success: Boolean): String? {
        if (!connections.remove(connection)) return null
        if (!success) failed = true
        return acknowledgement()
    }

    @Synchronized fun destroyed(success: Boolean): String? {
        destroyed = true
        if (!success) failed = true
        return acknowledgement()
    }

    private fun acknowledgement(): String? {
        if (!destroyed || connections.isNotEmpty() || failed) return null
        return request.also { request = null }
    }
}
