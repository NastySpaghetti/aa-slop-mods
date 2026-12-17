package uk.noammm.aamods.headunit

// Per-session progress, rather than a global last error from another attempt.
internal class StartupException(val stage: Stage, cause: Throwable) :
    Exception("Phone projection failed at $stage", cause) {
    enum class Stage { LINK, TLS, VIDEO, ROOT_UNAVAILABLE, ROOT_UNCONFIRMED, ROOT_COMMAND, ROOT_TIMEOUT, ACK }
}
