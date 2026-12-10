package uk.noammm.aamods

import android.content.Context
import android.os.Build
import android.provider.Settings
import org.json.JSONArray
import org.json.JSONObject
import uk.noammm.aamods.compat.Compatibility

// Explicit allowlist: never export settings, arbitrary exception messages or raw logs.
object Diagnostics {
    private val features = listOf("flags", "phone screen", "phone screen on USB changes", "lockouts",
        "forced apps", "app allowlist", "telemetry binds", "microG", "phone app rail", "phone app size",
        "pinned apps", "open apps", "start on launcher", "recents", "frame rate", "resolution",
        "assistant tiles", "default apps", "notifications")
    private val processes = listOf("", ":provider", ":projection", ":car", ":shared", ":watchdog")
    private val digestPattern = Regex("[0-9a-f]{64}")

    fun snapshot(context: Context): String {
        val state = context.getSharedPreferences(AppState.FILE, Context.MODE_PRIVATE)
        val module = context.packageManager.getPackageInfo(context.packageName, 0)
        val aa = runCatching { context.packageManager.getPackageInfo(Entry.GEARHEAD, 0) }.getOrNull()
        val boot = Settings.Global.getInt(context.contentResolver, Settings.Global.BOOT_COUNT, -1)
        val current = aa != null && boot >= 0 &&
            state.getString(AppState.LOADED_BUILD_ID, null) == BuildConfig.MODULE_BUILD_ID &&
            state.getString(AppState.LOADED_VERSION, null) == BuildConfig.VERSION_NAME &&
            state.getInt(AppState.REPORT_BOOT_COUNT, -1) == boot &&
            state.getLong(AppState.REPORT_MODULE_UPDATED_AT, 0) == module.lastUpdateTime &&
            state.getLong(AppState.LOADED_AA_UPDATED_AT, 0) == aa.lastUpdateTime &&
            state.getLong(AppState.LOADED_AT, 0) > module.lastUpdateTime
        val reports = runCatching {
            JSONObject(state.getString(AppState.HOOK_REPORTS, "{}").orEmpty())
        }.getOrElse { JSONObject() }
        return JSONObject().apply {
            put("schemaVersion", 1)
            put("moduleVersion", BuildConfig.VERSION_NAME)
            put("moduleBuildId", BuildConfig.MODULE_BUILD_ID)
            put("androidSdk", Build.VERSION.SDK_INT)
            put("androidAutoVersion", aa?.versionName ?: JSONObject.NULL)
            put("reportsMatchCurrentInstallation", current)
            put("coverage", "Registration only; retained reports do not prove a live process or exercised behavior")
            put("processes", JSONArray().apply {
                for (suffix in processes) {
                    val name = Entry.GEARHEAD + suffix
                    val report = reports.optJSONObject(name) ?: continue
                    val digest = report.optString("baseSha256").takeIf { digestPattern.matches(it) }
                    put(JSONObject().apply {
                        put("process", name)
                        put("baseSha256", digest ?: JSONObject.NULL)
                        put("profile", digest?.let { Compatibility.select(it)?.id } ?: "unsupported")
                        put("reportedAt", report.optLong("at", 0))
                        put("registration", JSONObject().apply {
                            val hooks = report.optJSONObject("hooks")
                            for (feature in features) {
                                val status = hooks?.optString(feature).orEmpty().substringBefore(':')
                                put(feature, status.takeIf { it in setOf("installed", "disabled", "unsupported", "blocked", "failed") }
                                    ?: "unreported")
                            }
                        })
                    })
                }
            })
        }.toString(2)
    }
}
