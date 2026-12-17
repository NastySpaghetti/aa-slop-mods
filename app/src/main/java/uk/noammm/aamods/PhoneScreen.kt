package uk.noammm.aamods

import android.net.Uri
import android.os.ParcelFileDescriptor
import android.util.Log
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import uk.noammm.aamods.compat.ServerStopRequest
import uk.noammm.aamods.headunit.StartupException

// The phone screen talks to Android Auto's own head unit server (port 5277), which isn't exported, so it's started and
// stopped as root; "shutdown" closes its socket first. The phone screen opens no network socket in AA Mods, so a
// firewall can't block it: the module takes one end of a Unix socket pair (the link) and connects it in Android Auto.
object PhoneScreen {
    const val HOST = "127.0.0.1"
    const val PORT = 5277
    const val EXTRA_LINK = "uk.noammm.aamods.PHONE_SCREEN_LINK"
    const val EXTRA_STOP_REQUEST = "uk.noammm.aamods.PHONE_SCREEN_STOP_REQUEST"
    val LINK: Uri = AndroidAutoBridge.URI.buildUpon().appendPath("phone_screen_link").build()
    private const val SERVER = "com.google.android.projection.gearhead/.companion.DeveloperHeadUnitNetworkService"
    // Cold Vector/AA initialization took ten seconds before the first teardown
    // acknowledgement in the VM. Keep a bound without cancelling a live cold start.
    private const val SERVER_STOP_TIMEOUT_SECONDS = 20L
    private var waiting: ParcelFileDescriptor? = null
    private var startup: ServerStopRequest? = null
    private val commands = Executors.newSingleThreadExecutor()

    // Starts the server with the link's far end waiting; returns the phone screen's end
    @Synchronized
    internal fun connect(onFailure: (StartupException.Stage) -> Unit): ParcelFileDescriptor {
        val (ours, theirs) = ParcelFileDescriptor.createSocketPair()
        startup?.cancel()
        waiting?.close()
        waiting = theirs
        val request = ServerStopRequest().also { startup = it }
        commands.execute {
            if (!current(request)) return@execute
            // A DHU session can leave a listening service with a stale car Binder.
            // Wait for service destruction AND accepted forwarding/remote stop
            // completion before creating its replacement.
            val stop = "am start-foreground-service -a shutdown -n $SERVER --es $EXTRA_STOP_REQUEST ${request.id}"
            val stopResult = RootCommand.execute(stop)
            if (stopResult != RootCommand.Result.SUCCESS) {
                failStartup(request, stopResult.startupStage(), onFailure)
                return@execute
            }
            if (!request.await(SERVER_STOP_TIMEOUT_SECONDS, TimeUnit.SECONDS) || !current(request)) {
                failStartup(request, StartupException.Stage.ACK, onFailure)
                return@execute
            }
            Log.i("AAModsPhoneScreen", "prior developer server shutdown acknowledged")
            val startResult = RootCommand.execute("am start-foreground-service -n $SERVER --ez $EXTRA_LINK true")
            if (startResult != RootCommand.Result.SUCCESS) failStartup(request, startResult.startupStage(), onFailure)
        }
        return ours
    }

    @Synchronized
    fun take(): ParcelFileDescriptor? = waiting.also { waiting = null }

    @Synchronized
    fun serverStopped(id: String?) { startup?.acknowledge(id) }

    @Synchronized
    private fun current(request: ServerStopRequest) = startup === request && !request.isCancelled

    @Synchronized
    private fun failStartup(request: ServerStopRequest, stage: StartupException.Stage,
                            onFailure: (StartupException.Stage) -> Unit) {
        if (startup !== request || request.isCancelled) return
        onFailure(stage) // Publish before closing the descriptor wakes the reader.
        request.cancel()
        startup = null
        waiting?.close()
        waiting = null
        Log.w("AAModsPhoneScreen", "developer server startup failed: $stage")
    }

    @Synchronized
    fun stopServer() {
        startup?.cancel()
        startup = null
        waiting?.close()
        waiting = null
        commands.execute { runAsRoot("am start-foreground-service -a shutdown -n $SERVER") }
    }
}

private fun RootCommand.Result.startupStage() = when (this) {
    RootCommand.Result.UNAVAILABLE -> StartupException.Stage.ROOT_UNAVAILABLE
    RootCommand.Result.UNCONFIRMED -> StartupException.Stage.ROOT_UNCONFIRMED
    RootCommand.Result.COMMAND_FAILED -> StartupException.Stage.ROOT_COMMAND
    RootCommand.Result.TIMED_OUT -> StartupException.Stage.ROOT_TIMEOUT
    RootCommand.Result.SUCCESS -> error("Successful command has no failure stage")
}

fun runAsRoot(command: String): Boolean = RootCommand.execute(command) == RootCommand.Result.SUCCESS
