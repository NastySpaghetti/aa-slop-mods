package uk.noammm.aamods.compat

import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.RejectedExecutionException
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import org.junit.Assert.*
import org.junit.Test
import java.lang.reflect.InvocationTargetException

class NativeStartDispatchTest {
    @Test(timeout = 3000) fun commandRunsOnceOnThePostedThreadAndReturnsItsResult() {
        val executor = Executors.newSingleThreadExecutor { Thread(it, "native-main-fixture") }
        val calls = AtomicInteger()
        try {
            val result = NativeStartDispatch.run({ executor.execute(it) }) {
                calls.incrementAndGet()
                Thread.currentThread().name
            }
            assertEquals("native-main-fixture", result)
            assertEquals(1, calls.get())
        } finally { executor.shutdownNow() }
    }

    @Test fun originalFailureIsPropagatedWithoutAnExecutionWrapper() {
        val expected = IllegalStateException("Already connected")
        try {
            NativeStartDispatch.run({ it.run() }) { throw expected }
            fail("Original failure was hidden")
        } catch (actual: IllegalStateException) { assertSame(expected, actual) }
    }

    @Test fun rejectedPostDoesNotRunOrReportSuccess() {
        val called = AtomicBoolean()
        try {
            NativeStartDispatch.run({ throw RejectedExecutionException() }) { called.set(true) }
            fail("Rejected command reported success")
        } catch (_: RejectedExecutionException) { assertFalse(called.get()) }
    }

    @Test fun reflectiveNativeFailurePreservesItsOriginalCause() {
        val expected = IllegalStateException("Already connected")
        try {
            NativeStartDispatch.run({ it.run() }) { throw InvocationTargetException(expected) }
            fail("Native failure was hidden")
        } catch (actual: IllegalStateException) { assertSame(expected, actual) }
    }

    @Test(timeout = 3000) fun interruptionDoesNotAbandonOrRepeatAnAlreadyPostedCommand() {
        val entered = CountDownLatch(1)
        val release = CountDownLatch(1)
        val calls = AtomicInteger()
        val result = AtomicInteger()
        val restored = AtomicBoolean()
        val executor = Executors.newSingleThreadExecutor()
        val caller = Thread {
            result.set(NativeStartDispatch.run({ executor.execute(it) }) {
                calls.incrementAndGet()
                entered.countDown()
                check(release.await(2, TimeUnit.SECONDS))
                42
            })
            restored.set(Thread.currentThread().isInterrupted)
        }
        try {
            caller.start()
            assertTrue(entered.await(1, TimeUnit.SECONDS))
            caller.interrupt()
            release.countDown()
            caller.join(1500)
            assertFalse(caller.isAlive)
            assertEquals(42, result.get())
            assertEquals(1, calls.get())
            assertTrue(restored.get())
        } finally {
            release.countDown()
            executor.shutdownNow()
        }
    }
}
