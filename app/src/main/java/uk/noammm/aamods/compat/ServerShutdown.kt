package uk.noammm.aamods.compat

object ServerShutdown {
    fun isExpectedRace(error: Throwable?, worker: String, shuttingDown: Boolean, socketMissing: Boolean): Boolean =
        shuttingDown && socketMissing && error is NullPointerException &&
            error.message?.contains("java.net.ServerSocket.isClosed()") == true &&
            error.stackTrace.any { it.className == worker && it.methodName == "run" }
}
