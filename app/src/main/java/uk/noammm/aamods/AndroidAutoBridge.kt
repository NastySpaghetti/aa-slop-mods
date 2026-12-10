package uk.noammm.aamods

import android.content.ContentProvider
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.os.ParcelFileDescriptor
import java.io.FileNotFoundException
import org.json.JSONObject

// What the module asks of AA Mods from inside Android Auto, and only Android Auto may: the phone screen's link
// (see PhoneScreen), stopping an app closed from the recents screen, and reporting it runs there (WelcomeActivity)
class AndroidAutoBridge : ContentProvider() {
    // Returned as a file, the link is closed here once sent, so either side closing its end ends the other's reads
    override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor {
        checkCaller()
        return PhoneScreen.take() ?: throw FileNotFoundException("No phone screen waiting")
    }

    // Android's stop-app, as root: it ends the app and its services like a swipe in recents, but keeps its alarms and
    // jobs, so a messenger still gets its notifications (force-stop would cancel those). Without stop-app (before
    // Android 14) only the app's background processes are ended.
    // Binder reports from several Android Auto processes can arrive together.
    // Serialize the preferences read/modify/commit so none erases another's report.
    @Synchronized
    override fun call(method: String, arg: String?, extras: Bundle?): Bundle? {
        checkCaller()
        if (method == SERVER_STOPPED) {
            if (arg?.length == 36) PhoneScreen.serverStopped(arg)
            return null
        }
        // Written before returning, since AA Mods is often started just for this call
        if (method == LOADED) {
            // Vector can retain the previous module APK after an in-place update.
            // Do not stamp its reports with the newly installed APK's identity.
            if (extras?.getString(BUILD_ID) != BuildConfig.MODULE_BUILD_ID) return null
            val app = context!!
            val state = app.getSharedPreferences(AppState.FILE, Context.MODE_PRIVATE)
            val aaUpdated = app.packageManager.getPackageInfo(Entry.GEARHEAD, 0).lastUpdateTime
            val moduleUpdated = app.packageManager.getPackageInfo(app.packageName, 0).lastUpdateTime
            val bootCount = android.provider.Settings.Global.getInt(app.contentResolver,
                android.provider.Settings.Global.BOOT_COUNT, -1)
            val edit = state.edit()
                .putString(AppState.LOADED_VERSION, arg)
                .putString(AppState.LOADED_BUILD_ID, extras.getString(BUILD_ID))
                .putLong(AppState.LOADED_AT, System.currentTimeMillis())
                .putLong(AppState.LOADED_AA_UPDATED_AT, aaUpdated)
            if (extras != null) {
                val process = requireNotNull(extras.getString(PROCESS))
                require(process == Entry.GEARHEAD || process.startsWith("${Entry.GEARHEAD}:"))
                require(process.length <= 160)
                val digest = requireNotNull(extras.getString(BASE_SHA256))
                require(digest == "unknown" || digest.matches(Regex("[0-9a-f]{64}")))
                val profile = requireNotNull(extras.getString(PROFILE))
                require(profile.length <= 100)
                val encoded = requireNotNull(extras.getString(HOOKS))
                require(encoded.length <= 16_384)
                val hooks = JSONObject(encoded)
                require(hooks.length() <= 64)
                hooks.keys().forEach { key ->
                    require(key.length <= 100 && hooks.get(key) is String && hooks.getString(key).length <= 500)
                }
                // Keep process reports separate. A provider report cannot erase a projection failure.
                val sameGeneration = state.getLong(AppState.LOADED_AA_UPDATED_AT, 0) == aaUpdated &&
                    state.getLong(AppState.REPORT_MODULE_UPDATED_AT, 0) == moduleUpdated &&
                    bootCount >= 0 && state.getInt(AppState.REPORT_BOOT_COUNT, -1) == bootCount
                val reports = if (sameGeneration) JSONObject(state.getString(AppState.HOOK_REPORTS, "{}").orEmpty()) else JSONObject()
                reports.put(process, JSONObject().apply {
                    put("baseSha256", digest)
                    put("profile", profile)
                    put("at", System.currentTimeMillis())
                    put("pid", extras.getInt("pid"))
                    put("hooks", hooks)
                })
                val unavailable = reports.keys().asSequence().map { reports.getJSONObject(it) }
                    .filter { it.optString("baseSha256") == digest }
                    .any { report ->
                        val states = report.getJSONObject("hooks")
                        states.keys().asSequence().map { states.getString(it) }
                            .any { it !in setOf("installed", "disabled") }
                    }
                edit.putString(AppState.HOOK_REPORTS, reports.toString())
                    .putBoolean(AppState.HOOKS_UNAVAILABLE, unavailable)
                    .putLong(AppState.REPORT_MODULE_UPDATED_AT, moduleUpdated)
                    .putInt(AppState.REPORT_BOOT_COUNT, bootCount)
            }
            edit.commit()
        }
        if (method == STOP_APP && arg != null && arg.matches(PACKAGE_NAME) && arg != Entry.GEARHEAD && arg != BuildConfig.APPLICATION_ID) {
            Thread { runAsRoot("am stop-app $arg || am kill $arg") }.start()
        }
        return null
    }

    private fun checkCaller() {
        if (callingPackage != Entry.GEARHEAD) throw SecurityException("Only Android Auto may use AA Mods' bridge")
    }

    override fun onCreate() = true
    override fun query(uri: Uri, projection: Array<out String>?, selection: String?, selectionArgs: Array<out String>?, sortOrder: String?) = null
    override fun getType(uri: Uri) = null
    override fun insert(uri: Uri, values: ContentValues?) = null
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?) = 0
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?) = 0

    companion object {
        val URI: Uri = Uri.parse("content://uk.noammm.aamods.bridge")
        const val STOP_APP = "stop_app"
        const val SERVER_STOPPED = "server_stopped"
        const val LOADED = "loaded"
        const val PROCESS = "process"
        const val BASE_SHA256 = "base_sha256"
        const val PROFILE = "profile"
        const val HOOKS = "hooks"
        const val BUILD_ID = "build_id"
        private val PACKAGE_NAME = Regex("[A-Za-z0-9_.]+")
    }
}
