package uk.noammm.aamods.compat

// Verified native setup intent shared by the three exact supported artifacts.
// Check identity before reading extras from unrelated activity launches.
object DeveloperSetupLaunch {
    fun isTarget(action: String?, packageName: String?, className: String?): Boolean =
        action == "com.google.android.gms.carsetup.START_DUPLEX" &&
            packageName == "com.google.android.projection.gearhead" &&
            className == "com.google.android.apps.auto.carservice.gmscorecompat.FirstActivityImpl"

    fun isDeveloperConnection(type: Int, hasConnection: Boolean): Boolean =
        type == 3 && hasConnection
}
