package uk.noammm.aamods.compat

import java.util.concurrent.Callable
import java.util.concurrent.ExecutionException
import java.util.concurrent.FutureTask
import java.lang.reflect.InvocationTargetException

// Wait for one posted native command, not the later projection handshake. An
// interrupted caller must not abandon a command that may already be executing.
object NativeStartDispatch {
    fun <T> run(post: (Runnable) -> Unit, command: () -> T): T {
        val task = FutureTask(Callable { command() })
        post(task)
        var interrupted = false
        try {
            while (true) {
                try {
                    return task.get()
                } catch (_: InterruptedException) {
                    interrupted = true
                } catch (failure: ExecutionException) {
                    val cause = failure.cause ?: failure
                    throw (if (cause is InvocationTargetException) cause.cause ?: cause else cause)
                }
            }
        } finally {
            if (interrupted) Thread.currentThread().interrupt()
        }
    }
}
