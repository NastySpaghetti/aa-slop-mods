package uk.noammm.aamods

import android.content.Context
import android.os.Build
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

    // Render the same allowlisted snapshot used by export; never show raw report errors.
    fun describe(context: Context): String {
        val report = JSONObject(snapshot(context))
        return buildString {
            appendLine(context.getString(if (report.getBoolean("reportsMatchCurrentInstallation"))
                R.string.diagnostics_current else R.string.diagnostics_stale))
            appendLine(context.getString(R.string.diagnostics_registration_only))
            appendLine()
            appendLine("AA Mods ${report.getString("moduleVersion")}")
            appendLine("Android Auto ${report.optString("androidAutoVersion", "—")}")
            val entries = report.getJSONArray("processes")
            if (entries.length() == 0) appendLine(context.getString(R.string.diagnostics_no_reports))
            for (i in 0 until entries.length()) {
                val process = entries.getJSONObject(i)
                appendLine()
                appendLine(process.getString("process").removePrefix(Entry.GEARHEAD).ifEmpty { "main" })
                appendLine(process.getString("profile"))
                val hooks = process.getJSONObject("registration")
                val labels = linkedMapOf("installed" to R.string.diagnostics_installed,
                    "disabled" to R.string.diagnostics_disabled, "unsupported" to R.string.diagnostics_unsupported,
                    "blocked" to R.string.diagnostics_blocked, "failed" to R.string.diagnostics_hook_failed,
                    "unreported" to R.string.diagnostics_unreported)
                for ((status, label) in labels) {
                    val matching = features.filter { hooks.optString(it) == status }
                    if (matching.isNotEmpty()) appendLine("${context.getString(label)}: ${matching.joinToString()}")
                }
            }
        }.trim()
    }

    fun snapshot(context: Context): String {
        val state = context.getSharedPreferences(AppState.FILE, Context.MODE_PRIVATE)
        val aa = runCatching { context.packageManager.getPackageInfo(Entry.GEARHEAD, 0) }.getOrNull()
        val current = AppState.isCurrent(context)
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
