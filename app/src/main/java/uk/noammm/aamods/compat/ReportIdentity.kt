package uk.noammm.aamods.compat

// Registration freshness is independent of hook behavior or whether a reported PID is still alive.
data class ReportIdentity(
    val version: String?,
    val buildId: String?,
    val moduleUpdatedAt: Long,
    val aaUpdatedAt: Long,
    val bootCount: Int,
    val reportedAt: Long,
) {
    fun matches(version: String, buildId: String, moduleUpdatedAt: Long, aaUpdatedAt: Long?, bootCount: Int): Boolean =
        aaUpdatedAt != null && moduleUpdatedAt > 0 && aaUpdatedAt > 0 && bootCount >= 0 &&
            this.version == version && this.buildId == buildId &&
            this.moduleUpdatedAt == moduleUpdatedAt && this.aaUpdatedAt == aaUpdatedAt &&
            this.bootCount == bootCount && reportedAt > moduleUpdatedAt && reportedAt > aaUpdatedAt
}
