package uk.noammm.aamods

import java.util.UUID
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

internal object RootCommand {
    enum class Result { SUCCESS, UNAVAILABLE, UNCONFIRMED, COMMAND_FAILED, TIMED_OUT }

    // Drain output without logging commands or root-manager diagnostics. A root
    // identity marker separates shell authorization from the command's exit.
    fun execute(command: String, timeoutMs: Long = 15_000,
                start: () -> Process = { ProcessBuilder("su").redirectErrorStream(true).start() }): Result {
        val process = try { start() } catch (_: Exception) { return Result.UNAVAILABLE }
        val marker = "AAMODS_ROOT_" + UUID.randomUUID().toString().replace("-", "")
        val confirmed = AtomicBoolean()
        val reader = Thread {
            runCatching {
                process.inputStream.bufferedReader().useLines { lines ->
                    lines.forEach { if (it == marker) confirmed.set(true) }
                }
            }
        }.apply { isDaemon = true; this.start() }
        try {
            process.outputStream.bufferedWriter().use {
                it.write("if [ \"\$(id -u)\" != 0 ]; then exit 125; fi\necho $marker\n$command\nexit \$?\n")
            }
            if (!process.waitFor(timeoutMs, TimeUnit.MILLISECONDS)) return Result.TIMED_OUT
            reader.join(1_000)
            return when {
                !confirmed.get() -> Result.UNCONFIRMED
                process.exitValue() != 0 -> Result.COMMAND_FAILED
                else -> Result.SUCCESS
            }
        } catch (_: InterruptedException) {
            Thread.currentThread().interrupt()
            return Result.TIMED_OUT
        } catch (_: Exception) {
            return if (confirmed.get()) Result.COMMAND_FAILED else Result.UNCONFIRMED
        } finally {
            if (process.isAlive) process.destroyForcibly()
            runCatching { process.inputStream.close() }
            runCatching { process.errorStream.close() }
        }
    }
}
