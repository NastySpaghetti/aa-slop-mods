package uk.noammm.aamods.compat

import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

// One teardown generation. A late acknowledgement must never release a newer startup.
class ServerStopRequest(val id: String = UUID.randomUUID().toString()) {
    private val stopped = CountDownLatch(1)
    @Volatile var isCancelled = false
        private set

    @Synchronized fun acknowledge(id: String?): Boolean {
        if (id != this.id || isCancelled) return false
        stopped.countDown()
        return true
    }

    @Synchronized fun cancel() {
        isCancelled = true
        stopped.countDown()
    }

    fun await(timeout: Long, unit: TimeUnit): Boolean = stopped.await(timeout, unit) && !isCancelled
}
