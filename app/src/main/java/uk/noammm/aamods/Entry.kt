package uk.noammm.aamods

import android.annotation.SuppressLint
import android.app.AndroidAppHelper
import android.app.ActivityOptions
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.ContentProviderClient
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.TypedValue
import android.view.KeyEvent
import android.view.Display
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.os.PatternMatcher
import android.os.Process
import android.os.SystemClock
import android.system.Os
import android.system.OsConstants
import android.os.UserHandle
import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XC_MethodReplacement
import de.robv.android.xposed.XSharedPreferences
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage
import de.robv.android.xposed.callbacks.XCallback
import java.io.FileInputStream
import java.io.FileOutputStream
import java.lang.reflect.Method
import java.net.ConnectException
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import java.net.SocketAddress
import java.security.SecureRandom
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import javax.net.ssl.KeyManager
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager
import java.lang.reflect.Modifier
import java.util.concurrent.Executor
import java.util.function.Consumer
import uk.noammm.aamods.compat.Compatibility
import uk.noammm.aamods.compat.CompatibilityProfile
import uk.noammm.aamods.compat.Registration
import uk.noammm.aamods.compat.FlagValueType
import uk.noammm.aamods.compat.RailViewOwnership
import org.json.JSONObject
import java.io.File

// Class and member names are the obfuscated ones from Android Auto 17.6 and change between versions
class Entry : IXposedHookLoadPackage {
    private lateinit var prefs: XSharedPreferences
    private lateinit var cl: ClassLoader
    private var profile: CompatibilityProfile? = null
    private var baseSha256 = "unknown"
    private var processName = ""
    private val hookStates = LinkedHashMap<String, String>()
    private val initialized = java.util.concurrent.atomic.AtomicBoolean(false)

    override fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam) {
        if (lpparam.packageName == SYSTEM_FRAMEWORK) {
            if (Prefs.on(XSharedPreferences(BuildConfig.APPLICATION_ID, Prefs.FILE), Prefs.MICROG)) {
                safely("system access lifecycle") { scheduleSystemAccess(lpparam.classLoader) }
            }
            return
        }
        if (lpparam.packageName != GEARHEAD) return
        // Native-app hosting can load another AA package context in the same process.
        // It is not the application's loader and must not replace the active adapters.
        if (!lpparam.isFirstApplication || !initialized.compareAndSet(false, true)) return
        cl = lpparam.classLoader
        prefs = XSharedPreferences(BuildConfig.APPLICATION_ID, Prefs.FILE)
        processName = lpparam.processName
        safely("identify build") {
            baseSha256 = Compatibility.sha256(File(lpparam.appInfo.sourceDir))
            profile = Compatibility.select(baseSha256)
        }
        log("loaded into ${lpparam.processName}")
        log("compatibility profile: ${profile?.id ?: "unsupported"}; base SHA-256: $baseSha256")

        install("flags") { hookFlags() }
        install("phone screen") { hookPhoneScreen() }
        install("phone screen on USB changes") { keepPhoneScreenOnUsbChanges() }
        install("lockouts", Prefs.on(prefs, Prefs.NO_LOCKOUTS)) { hookDrivingStatus() }
        install("forced apps", Prefs.on(prefs, Prefs.NO_FORCED_APPS)) { hookForcedApps() }
        install("app allowlist", Prefs.on(prefs, Prefs.ANY_CAR_APP)) { hookAppAllowlist() }
        install("telemetry binds", Prefs.on(prefs, Prefs.NO_TELEMETRY)) { hookTelemetryBinds() }
        install("microG", Prefs.on(prefs, Prefs.MICROG)) { hookMicroG() }
        if (Prefs.on(prefs, Prefs.ANY_APP_LAUNCHER)) {
            install("phone app rail") { keepRailBesidePhoneApps() }
        } else {
            hookStates["phone app rail"] = "disabled"
        }
        val scale = prefs.getInt(Prefs.PHONE_APP_SCALE, 100)
        install("phone app size", scale != 100) { hookPhoneAppDensity(scale) }
        val pinned = prefs.getString(Prefs.PINNED_APPS, "").orEmpty().split(',').filter { it.isNotEmpty() }
        install("pinned apps", pinned.isNotEmpty()) { hookPinnedApps(pinned) }
        install("open apps", needsOpenAppTracking()) { hookOpenApps() }
        install("start on launcher", Prefs.on(prefs, Prefs.START_ON_LAUNCHER), listOf("open apps")) { hookStartOnLauncher() }
        install("recents", Prefs.on(prefs, Prefs.RECENTS), listOf("open apps")) { hookRecents() }
        install("frame rate", Prefs.on(prefs, Prefs.LIGHTER)) { hookFrameRate() }
        val resolution = prefs.getString(Prefs.VIDEO_RESOLUTION, "").orEmpty()
        install("resolution", resolution.isNotEmpty()) { hookResolution(resolution) }
        install("assistant tiles", Prefs.on(prefs, Prefs.HIDE_NEWS_WEATHER)) { hookAssistantTiles() }
        install("default apps") { hookDefaultApps() }
        install("notifications", Prefs.on(prefs, Prefs.MUTE_NOTIFICATIONS)) { hookNotifications() }
        safely("report") { reportLoaded() }
    }

    // Every Phenotype flag is read through wck.fE() / wck.fF(Context); field b holds the flag name
    private fun hookFlags() {
        val symbols = requireNotNull(profile).flags
        val overrides = flagOverrides()
        val allowAll = if (Prefs.on(prefs, Prefs.ANY_APP_LAUNCHER)) setOf(PHONE_APPS_FILTER) else emptySet()
        if (overrides.isEmpty() && allowAll.isEmpty()) {
            hookStates["flags"] = "disabled"
            return
        }
        // Resolve both exact methods and all accessed fields before installing either hook.
        val owner = XposedHelpers.findClass(symbols.owner, cl)
        val read = owner.getDeclaredMethod(symbols.read).apply { isAccessible = true }
        val readWithContext = owner.getDeclaredMethod(symbols.readWithContext, Context::class.java).apply { isAccessible = true }
        for (method in listOf(read, readWithContext)) {
            Registration.requireConcreteMethod(method, Any::class.java)
        }
        // 18.2's primitive getters have their own cache fast path and bypass ew/ex.
        // Hook their actual getters, rather than invalidating caches on every read.
        val typed = symbols.typedAccessors.map { accessor ->
            val parameters = if (accessor.withContext) arrayOf(Context::class.java) else emptyArray()
            XposedHelpers.findClass(accessor.owner, cl).getDeclaredMethod(accessor.method, *parameters).apply {
                isAccessible = true
                val expected = when (accessor.type) {
                    FlagValueType.BOOLEAN -> Boolean::class.javaPrimitiveType
                    FlagValueType.LONG -> Long::class.javaPrimitiveType
                    FlagValueType.DOUBLE -> Double::class.javaPrimitiveType
                }
                Registration.requireConcreteMethod(this, requireNotNull(expected))
            }
        }
        val name = owner.getDeclaredField("b").apply { isAccessible = true }
        require(name.type == String::class.java) { "Unexpected flag-name field type" }
        // Package filter proto: b is the has-bits, c the mode
        val allowAllFilter = if (allowAll.isEmpty()) null else {
            val filter = XposedHelpers.findClass(symbols.packageFilter, cl)
            val bits = filter.getDeclaredField("b").apply { isAccessible = true }
            val mode = filter.getDeclaredField("c").apply { isAccessible = true }
            require(bits.type == Int::class.javaPrimitiveType && mode.type == Int::class.javaPrimitiveType) {
                "Unexpected package-filter fields"
            }
            filter.getDeclaredConstructor().apply { isAccessible = true }.newInstance().also {
                bits.setInt(it, 1)
                mode.setInt(it, FILTER_ALLOW_ALL)
            }
        }
        val hook = object : XC_MethodHook() {
            override fun afterHookedMethod(param: MethodHookParam) {
                if (param.hasThrowable()) return
                val flagName = name.get(param.thisObject) as? String ?: return
                if (allowAllFilter != null && flagName in allowAll) {
                    param.result = allowAllFilter
                    logOnce("flag override applied: $flagName (package filter)")
                    return
                }
                val value = overrides[flagName] ?: return
                convert(param.result, value)?.let {
                    param.result = it
                    logOnce("flag override applied: $flagName (${it.javaClass.simpleName})")
                }
            }
        }
        val methods = listOf(read, readWithContext) + typed
        Registration.install(methods.map { method -> { XposedBridge.hookMethod(method, hook) } }) { it.unhook() }
        log("installed ${methods.size} flag accessors for ${overrides.size + allowAll.size} overrides")
    }

    private fun flagOverrides(): Map<String, String> {
        val map = LinkedHashMap<String, String>()
        if (Prefs.on(prefs, Prefs.NO_TELEMETRY)) map.putAll(NO_TELEMETRY_FLAGS)
        if (Prefs.on(prefs, Prefs.LIGHTER)) map.putAll(LIGHTER_FLAGS)
        // Google's hidden "Phone Apps" launcher tab (codename Cradle), which runs phone apps natively on the car
        // screen. Its package filter is replaced in hookFlags, since the default only lets through a few games
        if (Prefs.on(prefs, Prefs.ANY_APP_LAUNCHER)) map["CradleFeature__all_app_launcher_enabled"] = "true"
        // Showing only the open apps needs the canonical layout, where an app on its own fills the screen and the
        // dashboard (map + cards) only shows on demand. Wide screens otherwise get the widescreen layout, whose app area
        // always stops at the dashboard column. Android Auto picks widescreen from this width (1240dp by default) up.
        if (onlyOpenApps()) map["SystemUi__widescreen_breakpoint_dp"] = "1000000"
        // Optional setup policy override for the exact APK already accepted by
        // the compatibility boundary. Do not falsify installed package versions.
        if (Prefs.on(prefs, Prefs.IGNORE_AA_UPDATE)) profile?.let {
            map["LegacyFrx__frx_gearhead_min_version"] = it.versionCode.toString()
        }
        // The user's own overrides come last so they win over the presets
        prefs.getString(Prefs.FLAGS, "").orEmpty().lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("#") && '=' in it }
            .forEach { map[it.substringBefore('=').trim()] = it.substringAfter('=').trim() }
        // Google's own switch for running without Maps and the Google app
        if (Prefs.on(prefs, Prefs.NO_FORCED_APPS)) map["SystemUi__allow_missing_core_apps"] = "true"
        if (Prefs.on(prefs, Prefs.CUSTOM_TILE)) {
            map["UxPrototype__enabled"] = "true"
            prefs.getString(Prefs.CUSTOM_TILE_URL, "").orEmpty().takeIf { it.isNotBlank() }
                ?.let { map["UxPrototype__url"] = it }
        }
        return map
    }

    private fun convert(original: Any?, value: String): Any? = when (original) {
        is Boolean -> value.toBooleanStrictOrNull()
        is Long -> value.toLongOrNull()
        is Double -> value.toDoubleOrNull()
        is String -> value
        else -> null
    }

    // Three separate checks must all say "not driving" to keep typing and lists unlocked: the car's driving status
    // sensor (a bitmask, 0 = unrestricted), liu's parked/moving guess from real speed and gear, and the speed-bump rate
    // limiter.
    private fun hookDrivingStatus() {
        profile?.driving?.let { hookRefactoredDrivingStatus(it); return }
        hookDrivingStatusSensor()
        hookParkedFusion()
        hookSpeedBump()
    }

    private fun hookRefactoredDrivingStatus(symbols: uk.noammm.aamods.compat.DrivingSymbols) {
        val sensor = XposedHelpers.findClass(symbols.sensorMessage, cl)
        val event = XposedHelpers.findClass("com.google.android.gms.car.CarSensorEvent", cl)
        val eventBytes = event.getDeclaredField("e").apply { isAccessible = true }
        require(eventBytes.type == ByteArray::class.java)
        val converters = symbols.converters.map { symbol ->
            XposedHelpers.findClass(symbol.owner, cl).getDeclaredMethod(symbol.method, Int::class.javaPrimitiveType, sensor)
                .apply { isAccessible = true; require(returnType == event && Modifier.isStatic(modifiers)) }
        }
        val proto = XposedHelpers.findClass(symbols.protoBase, cl)
        val parse = proto.getDeclaredMethod(symbols.parseMethod, proto, ByteArray::class.java, XposedHelpers.findClass(symbols.registry, cl))
            .apply { isAccessible = true; require(returnType == proto && Modifier.isStatic(modifiers)) }
        val driving = XposedHelpers.findClass(symbols.drivingMessage, cl)
        require(proto.isAssignableFrom(driving))
        val mask = driving.getDeclaredField("b").apply { isAccessible = true }
        require(mask.type == Int::class.javaPrimitiveType)
        val fusion = XposedHelpers.findClass(symbols.fusion, cl)
        val update = fusion.getDeclaredMethod("a").apply { isAccessible = true; require(returnType == Void.TYPE) }
        val parking = XposedHelpers.findClass(symbols.parking, cl)
        val parked = parking.getDeclaredField("b").apply { isAccessible = true }.get(null)
        require((parked as Enum<*>).name == "CAR_PARKED")
        val speed = fusion.getDeclaredField("h").apply { isAccessible = true }
        val enabled = fusion.getDeclaredField("i").apply { isAccessible = true }
        val gear = fusion.getDeclaredField("j").apply { isAccessible = true }
        require(speed.type == parking && enabled.type == Boolean::class.javaPrimitiveType && gear.type == Int::class.javaPrimitiveType)
        val moderation = XposedHelpers.findClass(symbols.moderation, cl)
        val unlimited = moderation.getDeclaredField("d").apply { isAccessible = true }.get(null)
        require((unlimited as Enum<*>).name == "UNLIMITED")
        val moderate = XposedHelpers.findClass(symbols.moderator, cl).getDeclaredMethod("j", moderation)
            .apply { isAccessible = true; require(returnType == Void.TYPE) }
        val toEvent = object : XC_MethodHook() {
            override fun afterHookedMethod(param: MethodHookParam) {
                if (param.hasThrowable() || param.args[0] != SENSOR_DRIVING_STATUS) return
                val result = param.result ?: return
                val bytes = eventBytes.get(result) as ByteArray
                if (bytes.isNotEmpty()) {
                    bytes[0] = 0
                    logOnce("lockouts: driving-status event adapter executed")
                }
            }
        }
        val operations = converters.map { method -> { XposedBridge.hookMethod(method, toEvent) } }.toMutableList()
        operations.add { XposedBridge.hookMethod(parse, object : XC_MethodHook() {
            override fun afterHookedMethod(param: MethodHookParam) {
                if (!param.hasThrowable() && driving.isInstance(param.result)) {
                    mask.setInt(param.result, 0)
                    logOnce("lockouts: driving-status message adapter executed")
                }
            }
        }) }
        operations.add { XposedBridge.hookMethod(update, object : XC_MethodHook() {
            override fun beforeHookedMethod(param: MethodHookParam) {
                speed.set(param.thisObject, parked)
                enabled.setBoolean(param.thisObject, true)
                gear.setInt(param.thisObject, 101)
                logOnce("lockouts: parking fusion adapter executed")
            }
        }) }
        operations.add { XposedBridge.hookMethod(moderate, object : XC_MethodHook() {
            override fun beforeHookedMethod(param: MethodHookParam) {
                param.args[0] = unlimited
                logOnce("lockouts: moderation adapter executed")
            }
        }) }
        Registration.install(operations) { it.unhook() }
    }

    // The car reports driving status as sensor 11, a bitmask where 0 means unrestricted.
    // It enters in the :car process through these three paths, and every other process gets it from there.
    private fun hookDrivingStatusSensor() {
        val toEvent = object : XC_MethodHook() {
            override fun afterHookedMethod(param: MethodHookParam) {
                if (param.args[0] != SENSOR_DRIVING_STATUS) return
                val bytes = XposedHelpers.getObjectField(param.result ?: return, "e") as? ByteArray ?: return
                if (bytes.isNotEmpty()) bytes[0] = 0
            }
        }
        val abpy = XposedHelpers.findClass("abpy", cl)
        XposedHelpers.findAndHookMethod("qtd", cl, "n", Int::class.javaPrimitiveType, abpy, toEvent)
        XposedHelpers.findAndHookMethod("fyq", cl, "f", Int::class.javaPrimitiveType, abpy, toEvent)

        val xkg = XposedHelpers.findClass("xkg", cl)
        XposedHelpers.findAndHookMethod(
            "abox", cl, "B",
            XposedHelpers.findClass("abox", cl), ByteArray::class.java, XposedHelpers.findClass("abol", cl),
            object : XC_MethodHook() {
                override fun afterHookedMethod(param: MethodHookParam) {
                    val msg = param.result
                    if (xkg.isInstance(msg)) XposedHelpers.setIntField(msg, "b", 0)
                }
            })
    }

    // liu fuses real speed (GPS/wheel sensors, unrelated to sensor 11) and gear into a parked/moving
    // LiveData that gates the keyboard and the "Safety pause" overlay. Force its three inputs to
    // "parked" right before every recompute, so a car that's actually moving still reads as parked.
    private fun hookParkedFusion() {
        val liy = XposedHelpers.findClass("liy", cl)
        val carParked = XposedHelpers.getStaticObjectField(liy, "b")
        XposedHelpers.findAndHookMethod("liu", cl, "a", object : XC_MethodHook() {
            override fun beforeHookedMethod(param: MethodHookParam) {
                XposedHelpers.setObjectField(param.thisObject, "h", carParked)
                XposedHelpers.setBooleanField(param.thisObject, "i", true)
                XposedHelpers.setIntField(param.thisObject, "j", 101) // EnergyProfile.EVCONNECTOR_TYPE_OTHER, a valid "gear" value liu treats as parked
            }
        })
    }

    // Belt-and-braces: force the speed-bump rate limiter itself to UNLIMITED whenever it's set,
    // in case anything reaches it without going through the parked fusion above.
    private fun hookSpeedBump() {
        val lzh = XposedHelpers.findClass("lzh", cl)
        val unlimited = XposedHelpers.getStaticObjectField(lzh, "d")
        XposedHelpers.findAndHookMethod("lzi", cl, "j", lzh, object : XC_MethodHook() {
            override fun beforeHookedMethod(param: MethodHookParam) {
                param.args[0] = unlimited
            }
        })
    }

    // Setup refuses to project until the Google app, Maps and Speech Services are installed and up to date.
    // lfp (Android Auto side) and sfo (car setup side) each check one required package: 1 means OK.
    private fun hookForcedApps() {
        val symbols = requireNotNull(profile).forcedApps
        // Resolve the complete feature before registering anything. The version getter
        // next to the package check has the same signature but different semantics.
        val checks = symbols.packageChecks.map { symbol ->
            val owner = XposedHelpers.findClass(symbol.owner, cl)
            val method = owner.getDeclaredMethod(symbol.method, Context::class.java).apply { isAccessible = true }
            require(method.returnType == Int::class.javaPrimitiveType && !Modifier.isStatic(method.modifiers))
            val field = owner.getDeclaredField("a").apply { isAccessible = true }
            require(field.type == String::class.java && !Modifier.isStatic(field.modifiers))
            method to field
        }
        fun booleanMethod(symbol: uk.noammm.aamods.compat.MethodSymbol, argument: Class<*>): Method =
            XposedHelpers.findClass(symbol.owner, cl).getDeclaredMethod(symbol.method, argument).apply {
                isAccessible = true
                require(returnType == Boolean::class.javaPrimitiveType && Modifier.isStatic(modifiers))
            }
        val assistant = booleanMethod(symbols.assistantAvailable, Context::class.java)
        val customizable = booleanMethod(symbols.launcherCustomizable, ComponentName::class.java)
        val operations = checks.map { (method, field) ->
            { XposedBridge.hookMethod(method, object : XC_MethodHook() {
                override fun afterHookedMethod(param: MethodHookParam) {
                    if (!param.hasThrowable() && field.get(param.thisObject) == GEARHEAD) {
                        // Keep AA's own update policy intact, but make an otherwise
                        // opaque setup refusal diagnosable for an exact supported APK.
                        runCatching {
                            val minimum = field.declaringClass.getDeclaredField("c").apply { isAccessible = true }
                            val installed = (param.args[0] as Context).packageManager.getPackageInfo(GEARHEAD, 0).versionCode
                            logOnce("required AA version: ${method.declaringClass.name}.${method.name}; installed=$installed; minimum=${minimum.getInt(param.thisObject)}; status=${param.result}")
                        }
                    }
                    if (!param.hasThrowable() && field.get(param.thisObject) != GEARHEAD) {
                        param.result = 1
                        logOnce("forced apps: package check override applied")
                    }
                }
            }) }
        }.toMutableList()
        // Without the Google app Android Auto hides every messaging app; keep them
        // Lets Maps be hidden in the launcher customisation like any other app
        for ((method, label) in listOf(assistant to "assistant availability", customizable to "launcher customization")) {
            operations.add { XposedBridge.hookMethod(method, object : XC_MethodReplacement() {
                override fun replaceHookedMethod(param: MethodHookParam): Any {
                    logOnce("forced apps: $label override applied")
                    return true
                }
            }) }
        }
        Registration.install(operations) { it.unhook() }
    }

    // iyh.z(pkg, category, _, checkUses, _, _) is where every car app check ends up: a blocklist, the manifest check M
    // (a <uses> for the category in the app's car XML, which A finds), then Play Store and signature checks. Keep only
    // M, as z applies it (not to native apps), so sideloaded apps work and undeclared ones stay out.
    private fun hookAppAllowlist() {
        profile?.appValidation?.let { hookRefactoredAppAllowlist(it); return }
        val iyh = XposedHelpers.findClass("iyh", cl)
        val qqe = XposedHelpers.findClass("qqe", cl)
        val optional = XposedHelpers.findClass("j\$.util.Optional", cl) // AA's desugared Optional, not java.util's
        val ofNullable = XposedHelpers.findMethodExact(optional, "ofNullable", Any::class.java)
        val usesXml = XposedHelpers.findMethodExact(iyh, "A", String::class.java)
        val declaresUses = XposedHelpers.findMethodExact(iyh, "M", optional, optional, String::class.java, qqe)
        val nativeApp = XposedHelpers.getStaticObjectField(qqe, "j")
        XposedHelpers.findAndHookMethod(
            iyh, "z", String::class.java, qqe,
            Boolean::class.javaPrimitiveType, Boolean::class.javaPrimitiveType, Boolean::class.javaPrimitiveType,
            XposedHelpers.findClass("yhx", cl),
            object : XC_MethodReplacement() {
                override fun replaceHookedMethod(param: MethodHookParam): Any {
                    val pkg = param.args[0] as String
                    if (param.args[3] != true || param.args[1] === nativeApp) return true
                    return try {
                        val desc = usesXml.invoke(param.thisObject, pkg) as Int
                        val res = if (desc == 0) null
                        else AndroidAppHelper.currentApplication().packageManager.getResourcesForApplication(pkg)
                        declaresUses.invoke(
                            param.thisObject, ofNullable.invoke(null, res), ofNullable.invoke(null, desc.takeIf { it != 0 }),
                            pkg, param.args[1]
                        ) as Boolean
                    } catch (_: Throwable) {
                        false
                    }
                }
            })
    }

    // 18.2 moved XML parsing into jwr and removed the old optional checkUses arguments.
    // Preserve the declaration check for car apps; native phone apps have no car XML.
    private fun hookRefactoredAppAllowlist(symbols: uk.noammm.aamods.compat.AppValidationSymbols) {
        val validator = XposedHelpers.findClass(symbols.validator, cl)
        val category = XposedHelpers.findClass(symbols.category, cl)
        val helper = XposedHelpers.findClass(symbols.resourceValidator, cl)
        val resourceField = validator.getDeclaredField(symbols.resourceField).apply { isAccessible = true }
        require(resourceField.type == helper)
        val nativeField = category.getDeclaredField("j").apply { isAccessible = true }
        require(nativeField.type == category && Modifier.isStatic(nativeField.modifiers))
        val nativeApp = nativeField.get(null)
        val descriptor = helper.getDeclaredMethod("a", String::class.java).apply { isAccessible = true }
        require(descriptor.returnType == Int::class.javaPrimitiveType)
        val declaresUses = helper.getDeclaredMethod("c", android.content.res.Resources::class.java,
            Int::class.javaObjectType, String::class.java, category).apply { isAccessible = true }
        require(declaresUses.returnType == Boolean::class.javaPrimitiveType)
        val allowed = validator.getDeclaredMethod(symbols.allowedMethod, String::class.java, category,
            Boolean::class.javaPrimitiveType, XposedHelpers.findClass(symbols.categorySet, cl)).apply { isAccessible = true }
        require(allowed.returnType == Boolean::class.javaPrimitiveType && !Modifier.isStatic(allowed.modifiers))
        Registration.install(listOf({ XposedBridge.hookMethod(allowed, object : XC_MethodReplacement() {
            override fun replaceHookedMethod(param: MethodHookParam): Any {
                if (param.args[1] === nativeApp) {
                    logOnce("app allowlist: native validation override applied")
                    return true
                }
                return try {
                    val pkg = param.args[0] as? String ?: return false
                    val resourceValidator = resourceField.get(param.thisObject)
                    val id = descriptor.invoke(resourceValidator, pkg) as Int
                    val resources = if (id == 0) null else
                        AndroidAppHelper.currentApplication().packageManager.getResourcesForApplication(pkg)
                    (declaresUses.invoke(resourceValidator, resources, id.takeIf { it != 0 }, pkg, param.args[1]) as Boolean)
                        .also { logOnce("app allowlist: car declaration check executed") }
                } catch (_: Throwable) {
                    logOnce("app allowlist: declaration check failed closed")
                    false
                }
            }
        }) })) { it.unhook() }
    }

    // With the microG switch Android Auto gets everything it would from Play Services from an installed microG app and
    // never reaches Play Services itself. It only gets there through framework calls, all hooked here: service binds,
    // content providers, code loaded with createPackageContext. What microG lacks is refused, as without Play Services.
    // This optional Xposed integration intentionally resolves host-framework internals.
    // Strict member/type checks precede transactional hook installation.
    @SuppressLint("SoonBlockedPrivateApi")
    private fun hookMicroG() {
        val symbols = requireNotNull(profile).microG
        val operations = ArrayList<() -> XC_MethodHook.Unhook>()
        val available = XposedHelpers.findClass(symbols.availability, cl).getDeclaredMethod("b", Context::class.java, Int::class.javaPrimitiveType)
            .apply { isAccessible = true; require(returnType == Int::class.javaPrimitiveType && Modifier.isStatic(modifiers)) }
        val dynamite = XposedHelpers.findClass("com.google.android.gms.dynamite.DynamiteModule", cl)
        val permitted = dynamite.getDeclaredMethod(symbols.dynamitePermission, Context::class.java).apply { isAccessible = true }
        require(permitted.returnType == Boolean::class.javaPrimitiveType && Modifier.isStatic(permitted.modifiers))
        val legacyLoader = dynamite.getDeclaredField("f").apply { isAccessible = true }
        require(legacyLoader.type == Boolean::class.javaPrimitiveType && Modifier.isStatic(legacyLoader.modifiers))
        val verifier = XposedHelpers.findClass(symbols.verify.owner, cl)
        val result = XposedHelpers.findClass(symbols.result, cl)
        val verify = verifier.getDeclaredMethod(symbols.verify.method, String::class.java).apply { isAccessible = true }
        require(verify.returnType == result)
        val verifierContext = verifier.getDeclaredField(symbols.verifierContext).apply { isAccessible = true }
        require(verifierContext.type == if (symbols.contextIsObject) Any::class.java else Context::class.java)
        val accepted = result.getDeclaredField("b").apply { isAccessible = true }
        require(accepted.type == Boolean::class.javaPrimitiveType)
        val allowed = result.getDeclaredField("a").apply { isAccessible = true; require(type == result && Modifier.isStatic(modifiers)) }.get(null)
        require(accepted.getBoolean(allowed))
        require(ContentResolver::class.java.getDeclaredField("mContext").type == Context::class.java)
        require(ContentProviderClient::class.java.getDeclaredField("mContentResolver").type == ContentResolver::class.java)
        val binds = object : XC_MethodHook() {
            override fun beforeHookedMethod(param: MethodHookParam) {
                val intent = param.args.firstOrNull { it is Intent } as? Intent ?: return
                val context = param.thisObject as Context
                val target = microGPackage(context) ?: return
                if (!redirectGmsIntent(intent, target, context)) {
                    param.result = if (param.method.name == "bindService") false else null
                }
            }
        }
        val code = object : XC_MethodHook() {
            override fun beforeHookedMethod(param: MethodHookParam) {
                if (param.args[0] != GMS_PACKAGE) return
                val target = microGPackage(param.thisObject as Context) ?: return
                param.args[0] = target
                logOnce("microG: Play Services code -> $target")
            }
        }
        // Calls go through ContextWrapper (Activity/Service/Application) down to ContextImpl; hooking both is
        // idempotent because a rewritten call no longer names Play Services, so the second hook is a no-op.
        for (klass in listOf("android.content.ContextWrapper", "android.app.ContextImpl")) {
            val c = XposedHelpers.findClass(klass, cl)
            for ((name, hook) in listOf("bindService" to binds, "startService" to binds, "startForegroundService" to binds,
                    "createPackageContext" to code, "createPackageContextAsUser" to code)) {
                val methods = c.declaredMethods.filter { it.name == name && !Modifier.isAbstract(it.modifiers) && !Modifier.isStatic(it.modifiers) }
                require(methods.isNotEmpty()) { "No concrete microG framework target $klass.$name" }
                for (method in methods) operations.add { XposedBridge.hookMethod(method, hook) }
            }
        }

        // Every Play Services and Services Framework authority becomes microG's (com.google.android.gms.phenotype ->
        // app.revanced.android.gms.phenotype). Providers check a Uri's authority, so Uris are rewritten too, in every
        // method that takes one. An authority microG doesn't declare then doesn't exist, as without Play Services.
        val providers = object : XC_MethodHook() {
            override fun beforeHookedMethod(param: MethodHookParam) {
                val resolver = param.thisObject as? ContentResolver
                    ?: XposedHelpers.getObjectField(param.thisObject, "mContentResolver") as ContentResolver
                val context = XposedHelpers.getObjectField(resolver, "mContext") as Context
                val target = microGPackage(context) ?: return
                val args = param.args
                for (i in args.indices) {
                    val uri = args[i] as? Uri ?: continue
                    val moved = microGAuthority(uri.authority ?: continue, target, context) ?: continue
                    args[i] = uri.buildUpon().authority(moved).build()
                }
                if (namesAuthority(param.method as Method)) {
                    microGAuthority(args[0] as String, target, context)?.let { args[0] = it }
                }
            }
        }
        for (c in listOf(ContentResolver::class.java, ContentProviderClient::class.java)) {
            val methods = c.declaredMethods
                .filter { !Modifier.isAbstract(it.modifiers) && !Modifier.isStatic(it.modifiers) }
                .filter { m -> m.parameterTypes.any { it == Uri::class.java } || namesAuthority(m) }
            require(methods.isNotEmpty()) { "No concrete microG provider targets in $c" }
            methods.forEach { method -> operations.add { XposedBridge.hookMethod(method, providers) } }
        }

        // sli.b is isGooglePlayServicesAvailable, which sks (GoogleApiAvailability) also goes through. Every client
        // asks it before connecting, and without Play Services it answers "missing", so microG would never be asked.
        operations.add { XposedBridge.hookMethod(available, object : XC_MethodHook() {
            override fun beforeHookedMethod(param: MethodHookParam) {
                if (microGPackage(param.args[0] as Context) != null) param.result = 0
            }
        }) }

        // DynamiteModule.h loads Play Services modules only when com.google.android.gms.chimera belongs to
        // com.google.android.gms, which turns away a renamed microG and makes the car service refuse Android Auto's car
        // screens (CAR.AUTH). Accept microG on the V1 path (f); its loader comes from the createPackageContext hook.
        operations.add { XposedBridge.hookMethod(permitted, object : XC_MethodHook() {
            override fun beforeHookedMethod(param: MethodHookParam) {
                if (microGPackage(param.args[0] as Context) == null) return
                legacyLoader.setBoolean(null, true)
                param.result = true
            }
        }) }

        // Android Auto lets only Google-signed apps such as Maps use its privileged car APIs (slj.f), which asks microG
        // with this switch on. microG lacks some keys Google signs its car apps with, so Android Auto refuses Maps
        // ("Wrong signature") and Maps crashes. Accept those keys too; slf.a is the verifier's own "allowed".
        operations.add { XposedBridge.hookMethod(verify, object : XC_MethodHook() {
            override fun afterHookedMethod(param: MethodHookParam) {
                if (param.hasThrowable() || accepted.getBoolean(param.result ?: return)) return
                val context = verifierContext.get(param.thisObject) as? Context ?: return
                if (microGPackage(context) == null || !signedWithKeyMicroGMisses(context, param.args[0] as String)) return
                param.result = allowed
                logOnce("microG: ${param.args[0]} is Google-signed")
            }
        }) }
        Registration.install(operations) { it.unhook() }
    }

    private fun signedWithKeyMicroGMisses(context: Context, pkg: String): Boolean = try {
        val signatures = if (Build.VERSION.SDK_INT >= 28) {
            context.packageManager.getPackageInfo(pkg, PackageManager.GET_SIGNING_CERTIFICATES)
                .signingInfo?.apkContentsSigners.orEmpty()
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(pkg, PackageManager.GET_SIGNATURES).signatures.orEmpty()
        }
        val sha1 = java.security.MessageDigest.getInstance("SHA-1")
        signatures.any {
            sha1.digest(it.toByteArray()).joinToString("") { b -> "%02x".format(b) } in GOOGLE_KEYS_MICROG_MISSES
        }
    } catch (_: PackageManager.NameNotFoundException) {
        false
    }

    // ContentResolver.call(authority, ...), ContentProviderClient.call(authority, ...) and acquire*(authority)
    private fun namesAuthority(m: Method): Boolean {
        val p = m.parameterTypes
        return p.firstOrNull() == String::class.java &&
            (m.name == "call" && p.size == 4 || m.name.startsWith("acquire") && p.size == 1)
    }

    // Play Services' authority under microG's vendor prefix, or null when it isn't one of Play Services'. Logs each
    // authority once with whether microG serves it.
    private fun microGAuthority(authority: String, target: String, context: Context): String? {
        if (GMS_AUTHORITIES.none { authority == it || authority.startsWith("$it.") }) return null
        val moved = target.removeSuffix(".android.gms") + authority.removePrefix("com.google")
        if (logged.add("provider $authority")) {
            val served = context.packageManager.resolveContentProvider(moved, 0) != null
            log("microG: provider $authority -> ${if (served) moved else "refused (microG has no equivalent)"}")
        }
        return moved
    }

    // Points an intent aimed at Play Services at microG's equivalent service, or returns false when microG has none so
    // the caller refuses it. Every Play Services call is logged once either way, so the log lists everything Android
    // Auto asks Play Services for.
    private fun redirectGmsIntent(intent: Intent, target: String, context: Context): Boolean {
        val comp = intent.component
        if ((comp?.packageName ?: intent.`package`) != GMS_PACKAGE) return true
        val name = comp?.className ?: intent.action
        val pm = context.packageManager
        if (comp != null) {
            // Explicit component (e.g. GetToken): keep the class, swap the package, only if microG declares that class.
            val candidate = ComponentName(target, comp.className)
            if (pm.resolveService(Intent().setComponent(candidate), 0) != null) {
                intent.component = candidate
                logOnce("microG: $name -> $target")
                return true
            }
        } else if (name != null) {
            // Implicit action + setPackage(gms). microG keeps some actions under com.google.android.gms and renames
            // others to its own vendor prefix (com.google -> app.revanced for MicroG-RE), so try the action as-is
            // first, then vendor-renamed, taking whichever microG actually resolves.
            val renamed = target.removeSuffix(".android.gms") + name.removePrefix("com.google")
            for (action in listOf(name, renamed).distinct()) {
                if (pm.resolveService(Intent(intent).setAction(action).setPackage(target), 0) == null) continue
                intent.action = action
                intent.setPackage(target)
                logOnce("microG: $name -> ${if (action == name) "" else "$action @ "}$target")
                return true
            }
        }
        logOnce("microG: refused $name (microG has no equivalent)")
        return false
    }

    // Clients that look their service up dynamically (spa, ServiceBindIntentUtils) get Play Services' chimera proxy
    // service back with the real action in the data, chimera-action:<action>, so the class name doesn't say which API
    // it is. Any client whose minimum Play Services version is 211700000 or newer binds this way.
    private fun chimeraAction(intent: Intent): String? =
        intent.data?.takeIf { it.scheme == CHIMERA_SCHEME }?.schemeSpecificPart

    // Phenotype and friends rebind many times per session; one line per distinct event keeps Vector's log readable
    private val logged = java.util.Collections.newSetFromMap(java.util.concurrent.ConcurrentHashMap<String, Boolean>())

    private fun logOnce(msg: String) {
        if (logged.add(msg)) log(msg)
    }

    // The telemetry flags quiet Android Auto's loggers, but it still hands logs to Play Services' Clearcut, usage
    // reporting and client telemetry services. A refused bind reads as "service not found" and the client libraries
    // drop the logs. Hooked before the microG switch, so these never get redirected.
    private fun hookTelemetryBinds() {
        val methods = listOf("android.content.ContextWrapper", "android.app.ContextImpl").flatMap { klass ->
            val owner = XposedHelpers.findClass(klass, cl)
            listOf("bindService", "startService", "startForegroundService").flatMap { name ->
                owner.declaredMethods.filter { it.name == name && !Modifier.isAbstract(it.modifiers) && !Modifier.isStatic(it.modifiers) }
                    .also { candidates ->
                        require(candidates.isNotEmpty()) { "No concrete telemetry target $klass.$name" }
                        require(candidates.all { it.parameterTypes.contains(Intent::class.java) })
                        require(candidates.all { it.returnType == if (name == "bindService") Boolean::class.javaPrimitiveType else ComponentName::class.java })
                    }
            }
        }
        val block = object : XC_MethodHook(XCallback.PRIORITY_HIGHEST) {
            override fun beforeHookedMethod(param: MethodHookParam) {
                val intent = param.args.firstOrNull { it is Intent } as? Intent ?: return
                val name = listOfNotNull(chimeraAction(intent), intent.component?.className, intent.action)
                    .firstOrNull { n -> TELEMETRY_SERVICES.any { n.endsWith(it) } } ?: return
                param.result = if (param.method.name == "bindService") false else null
                logOnce("telemetry: blocked $name")
            }
        }
        Registration.install(methods.map { method -> { XposedBridge.hookMethod(method, block) } }) { it.unhook() }
    }

    @Volatile private var microGChecked = false
    private var microG: String? = null

    // The installed microG app, found once per process by a class every microG fork keeps (GetToken), since its package
    // name is up to whoever builds it. Takes the hooked call's context because some calls come before Android Auto's
    // Application exists.
    private fun microGPackage(context: Context): String? {
        if (microGChecked) return microG
        synchronized(this) {
            if (!microGChecked) {
                microG = try {
                    @Suppress("DEPRECATION")
                    context.packageManager.getInstalledPackages(PackageManager.GET_SERVICES)
                        .firstOrNull { it.packageName != GMS_PACKAGE && it.services?.any { s -> s.name == GMS_GET_TOKEN } == true }
                        ?.packageName
                } catch (t: Throwable) {
                    log("microG: detection failed: $t")
                    null
                }
                microGChecked = true
                log(
                    when {
                        microG != null -> "microG: Android Auto uses $microG instead of Play Services"
                        isMicroG(context, GMS_PACKAGE) -> "microG: microG is installed as Play Services itself, nothing to route"
                        else -> "microG: no microG app installed, nothing changed"
                    }
                )
            }
        }
        return microG
    }

    private fun isMicroG(context: Context, pkg: String) = try {
        context.packageManager.getPackageInfo(pkg, PackageManager.GET_SERVICES).services?.any { it.name.startsWith("org.microg.") } == true
    } catch (_: PackageManager.NameNotFoundException) {
        false
    }

    // mps.b asks each screen region's provider (mpz) for its startup intent: mqb (map regions) answers with the last
    // navigation app, mqe (the app region) with nothing, and an empty app region makes oyp open the dashboard. Swap the
    // two. lqn decides music autoplay once per drive; lqj.e is its "user turned autoplay off".
    private fun hookStartOnLauncher() {
        val symbols = requireNotNull(profile).navigation
        val token = XposedHelpers.findClass(symbols.token, cl)
        val startupParameters = if (symbols.startupWithToken) arrayOf(token) else emptyArray()
        val startup = listOf(symbols.mapStartup, symbols.appStartup).map { owner ->
            XposedHelpers.findClass(owner, cl).getDeclaredMethod(symbols.startupMethod, *startupParameters).apply {
                isAccessible = true; require(returnType == Intent::class.java)
            }
        }
        val decision = XposedHelpers.findClass(symbols.autoplayDecision, cl)
        val optedOut = decision.getDeclaredField("e").apply { isAccessible = true }.get(null)
        require((optedOut as Enum<*>).name == "NO_AUTOPLAY_USER_OPTED_OUT")
        val result = XposedHelpers.findClass(symbols.autoplayResult, cl)
        val constructor = result.getDeclaredConstructor(decision, ComponentName::class.java).apply { isAccessible = true }
        val target = result.getDeclaredField("b").apply { isAccessible = true }
        require(target.type == ComponentName::class.java)
        val get = XposedHelpers.findClass(symbols.autoplay, cl).getDeclaredMethod("get").apply {
            isAccessible = true; require(returnType == Any::class.java)
        }
        val operations = startup.mapIndexed { index, method ->
            { XposedBridge.hookMethod(method, object : XC_MethodReplacement() {
                override fun replaceHookedMethod(param: MethodHookParam): Any {
                    logOnce("start on launcher: startup-region override applied")
                    return if (index == 0) Intent() else Intent().setComponent(ComponentName(GEARHEAD, APP_LAUNCHER))
                }
            }) }
        }.toMutableList()
        operations.add { XposedBridge.hookMethod(get, object : XC_MethodHook() {
            override fun afterHookedMethod(param: MethodHookParam) {
                if (param.hasThrowable()) return
                val value = param.result ?: return
                param.result = constructor.newInstance(optedOut, target.get(value))
                logOnce("start on launcher: autoplay opted out")
            }
        }) }
        Registration.install(operations) { it.unhook() }
    }

    // Android Auto counts every wired connection as USB and closes them all when the USB state changes (shi.a), even
    // for a charger. The developer server's connections (the phone screen's) aren't USB, and there's one car connection
    // at a time, so USB changes are left alone while that's the latest one (jqk.d starts each).
    private fun keepPhoneScreenOnUsbChanges() {
        val symbols = requireNotNull(profile).connection
        val start = XposedHelpers.findClass(symbols.start, cl).getDeclaredMethod("d", Long::class.javaPrimitiveType,
            Int::class.javaPrimitiveType, Bundle::class.java, XposedHelpers.findClass(symbols.callback, cl)).apply { isAccessible = true }
        val usb = XposedHelpers.findClass(symbols.usbState, cl).getDeclaredMethod("a", Intent::class.java).apply { isAccessible = true }
        require(start.returnType == Void.TYPE && usb.returnType == Void.TYPE)
        val startHook = object : XC_MethodHook() {
            override fun beforeHookedMethod(param: MethodHookParam) {
                connectionType = param.args[1] as Int
                logOnce("phone screen USB: connection-type callback executed")
            }
        }
        val usbHook = object : XC_MethodHook() {
            override fun beforeHookedMethod(param: MethodHookParam) {
                if (connectionType == DEVELOPER_SERVER_CONNECTION) {
                    param.result = null
                    logOnce("phone screen USB: developer connection preserved")
                }
            }
        }
        Registration.install(listOf({ XposedBridge.hookMethod(start, startHook) }, { XposedBridge.hookMethod(usb, usbHook) })) { it.unhook() }
    }

    @Volatile private var connectionType = 0

    // The phone screen's side inside Android Auto: link it to the head unit server (linkPhoneScreen), keep that server
    // (it listens on port 5277 of every network) on the phone itself, and accept exactly AA Mods' certificate besides
    // the ones chaining to Google's Automotive Link root (the trust manager next to rvx in its car SSLContext).
    // ActivityOptions.fromBundle is a host-framework hook contract, checked before
    // registration and observed in the rooted runtime; it has no public equivalent.
    @SuppressLint("SoonBlockedPrivateApi")
    private fun hookPhoneScreen() {
        val symbols = requireNotNull(profile).connection
        val tlsContext = PhoneScreenTlsContext()
        val start = XposedHelpers.findClass(PHONE_SCREEN_SERVER, cl).getDeclaredMethod("onStartCommand", Intent::class.java,
            Int::class.javaPrimitiveType, Int::class.javaPrimitiveType).apply { isAccessible = true }
        require(start.returnType == Int::class.javaPrimitiveType)
        val bind = ServerSocket::class.java.getDeclaredMethod("bind", SocketAddress::class.java, Int::class.javaPrimitiveType)
        val init = SSLContext::class.java.getDeclaredMethod("init", Array<KeyManager>::class.java, Array<TrustManager>::class.java, SecureRandom::class.java)
        val launch = XposedHelpers.findClass("android.app.ContextImpl", cl).getDeclaredMethod(
            "startActivity", Intent::class.java, Bundle::class.java).apply {
            Registration.requireConcreteMethod(this, Void.TYPE)
        }
        // Hidden in the SDK stubs; retain the native options instead of replacing
        // animation, task or caller metadata with a new default bundle.
        val readOptions = ActivityOptions::class.java.getDeclaredMethod("fromBundle", Bundle::class.java).apply {
            isAccessible = true
            Registration.requireConcreteMethod(this, ActivityOptions::class.java, isStatic = true)
        }
        val serviceClass = start.declaringClass
        val duplex = XposedHelpers.findClass(symbols.duplexController, cl).getDeclaredMethod("f",
            XposedHelpers.findClass(symbols.descriptorBinder, cl), Int::class.javaPrimitiveType,
            Boolean::class.javaPrimitiveType, Boolean::class.javaPrimitiveType).apply {
            Registration.requireConcreteMethod(this, Void.TYPE)
        }
        // Verified on all three exact artifacts: this call owns accepted-socket
        // forwarding and invokes the remote stop operation before returning.
        val forwarding = serviceClass.getDeclaredMethod("a", java.net.Socket::class.java).apply {
            Registration.requireConcreteMethod(this, Void.TYPE)
        }
        val teardowns = java.util.WeakHashMap<Any, uk.noammm.aamods.compat.ServerTeardown<java.net.Socket>>()
        fun teardown(service: Any) = synchronized(teardowns) {
            teardowns.getOrPut(service) { uk.noammm.aamods.compat.ServerTeardown() }
        }
        fun acknowledge(service: Any, request: String?) {
            if (request == null) return
            runCatching {
                (service as Context).contentResolver.call(AndroidAutoBridge.URI, AndroidAutoBridge.SERVER_STOPPED, request, null)
                logOnce("phone screen: prior server connections and service teardown acknowledged")
            }.onFailure { log("phone screen teardown acknowledgement: ${it.javaClass.simpleName}") }
        }
        fun closeAccepted(socket: java.net.Socket) {
            runCatching { socket.close() }.onFailure { log("phone screen accepted socket close: ${it.javaClass.simpleName}") }
        }
        val activeForwarders = java.util.Collections.synchronizedMap(java.util.WeakHashMap<Any, Int>())
        fun lifecycle(service: Any, event: String, failure: Throwable? = null) {
            if (!BuildConfig.DEBUG) return
            log("server-lifecycle-test: " + JSONObject().apply {
                put("moduleBuildId", BuildConfig.MODULE_BUILD_ID)
                put("profile", profile?.id)
                put("service", System.identityHashCode(service))
                put("event", event)
                put("activeForwarders", activeForwarders[service] ?: 0)
                failure?.let { put("failure", it.javaClass.simpleName) }
                put("at", System.currentTimeMillis())
            })
        }
        val destroy = serviceClass.getDeclaredMethod("onDestroy").apply { isAccessible = true }
        Registration.requireConcreteMethod(destroy, Void.TYPE)
        val shutdowns = java.util.Collections.synchronizedMap(java.util.WeakHashMap<Any, Boolean>())
        val worker = symbols.shutdownWorker?.let { worker ->
            val owner = XposedHelpers.findClass(worker.owner, cl)
            require(Runnable::class.java.isAssignableFrom(owner))
            val run = owner.getDeclaredMethod("run").apply { isAccessible = true; require(returnType == Void.TYPE) }
            val context = owner.getDeclaredField(worker.contextField).apply { isAccessible = true }
            val branch = owner.getDeclaredField(worker.branchField).apply { isAccessible = true }
            val socket = serviceClass.getDeclaredField("c").apply { isAccessible = true }
            require(context.type == Any::class.java && branch.type == Int::class.javaPrimitiveType && socket.type == ServerSocket::class.java)
            run to object : XC_MethodHook() {
                override fun afterHookedMethod(param: MethodHookParam) {
                    if (branch.getInt(param.thisObject) != worker.branch) return
                    val service = context.get(param.thisObject) ?: return
                    if (!serviceClass.isInstance(service)) return
                    if (uk.noammm.aamods.compat.ServerShutdown.isExpectedRace(param.throwable, worker.owner,
                            shutdowns[service] == true, socket.get(service) == null)) {
                        param.result = null
                        logOnce("phone screen: handled developer-server shutdown race")
                    }
                }
            }
        }
        val startHook = object : XC_MethodHook() {
            override fun beforeHookedMethod(param: MethodHookParam) {
                val intent = param.args[0] as? Intent
                lifecycle(param.thisObject, if (intent?.action == "shutdown") "shutdown-request" else "start-request")
                if (intent?.action == "shutdown") {
                    shutdowns[param.thisObject] = true
                    intent.getStringExtra(PhoneScreen.EXTRA_STOP_REQUEST)?.takeIf { it.matches(Regex("[0-9a-f-]{36}")) }
                        ?.let { request -> teardown(param.thisObject).requestStop(request).forEach(::closeAccepted) }
                }
                if (intent?.getBooleanExtra(PhoneScreen.EXTRA_LINK, false) != true) return
                val service = param.thisObject as Context
                Thread({ linkPhoneScreen(service) }, "AA Mods phone screen link").start()
                logOnce("phone screen: local link requested")
            }
        }
        val destroyHook = object : XC_MethodHook() {
            override fun afterHookedMethod(param: MethodHookParam) {
                lifecycle(param.thisObject, "service-destroyed", param.throwable)
                acknowledge(param.thisObject, teardown(param.thisObject).destroyed(!param.hasThrowable()))
            }
        }
        val bindHook = object : XC_MethodHook() {
            override fun beforeHookedMethod(param: MethodHookParam) {
                if ((param.args[0] as? InetSocketAddress)?.port == PhoneScreen.PORT) {
                    param.args[0] = InetSocketAddress(InetAddress.getByName(PhoneScreen.HOST), PhoneScreen.PORT)
                    logOnce("phone screen: developer server bound to loopback")
                }
            }
        }
        val trustHook = object : XC_MethodHook() {
            override fun beforeHookedMethod(param: MethodHookParam) {
                if (!tlsContext.matches(param.args[0] as? Array<*>)) return
                val managers = param.args[1] as? Array<*> ?: return
                val index = managers.indexOfFirst { it is X509TrustManager }
                if (index < 0) return
                val google = managers[index] as X509TrustManager
                if (google is PhoneScreenTrust) return
                val context = AndroidAppHelper.currentApplication() ?: return
                val certificate = moduleContext(context).assets.open("headunit/cert.pem").use {
                    CertificateFactory.getInstance("X.509").generateCertificate(it) as X509Certificate
                }
                @Suppress("UNCHECKED_CAST")
                val updated = (managers as Array<TrustManager?>).clone()
                updated[index] = PhoneScreenTrust(google, certificate)
                param.args[1] = updated
                logOnce("phone screen: GAL certificate identity matched; additional pinned certificate configured")
            }
        }
        val operations = mutableListOf({ XposedBridge.hookMethod(start, startHook) },
            { XposedBridge.hookMethod(destroy, destroyHook) },
            { XposedBridge.hookMethod(bind, bindHook) }, { XposedBridge.hookMethod(init, trustHook) })
        operations.add { XposedBridge.hookMethod(duplex, object : XC_MethodHook() {
            override fun beforeHookedMethod(param: MethodHookParam) {
                if (param.args[1] != DEVELOPER_SERVER_CONNECTION || param.args[0] == null) return
                val main = android.os.Looper.getMainLooper()
                if (Thread.currentThread() == main.thread) return
                // Native f explicitly skips its connection-tag wait on main.
                // Off-main that wait never ends if setup aborts before assigning
                // a tag. Preserve its native asynchronous path; the developer
                // service still joins both socket pumps and invokes native stop.
                val handler = android.os.Handler(main)
                try {
                    param.result = uk.noammm.aamods.compat.NativeStartDispatch.run({ task ->
                        if (!handler.post(task)) throw java.util.concurrent.RejectedExecutionException("AA main looper stopped")
                    }) { XposedBridge.invokeOriginalMethod(duplex, param.thisObject, param.args) }
                    logOnce("phone screen: native developer start dispatched on main")
                } catch (failure: Throwable) {
                    // A callback exception alone is logged/ignored by Xposed,
                    // which could execute native f a second time on Binder.
                    param.throwable = failure
                }
            }
        }) }
        operations.add { XposedBridge.hookMethod(launch, object : XC_MethodHook() {
            override fun beforeHookedMethod(param: MethodHookParam) {
                val intent = param.args[0] as? Intent ?: return
                val target = intent.component
                val policy = uk.noammm.aamods.compat.DeveloperSetupLaunch
                if (!policy.isTarget(intent.action, target?.packageName, target?.className)) return
                if (!policy.isDeveloperConnection(intent.getIntExtra("connection_type", -1),
                        intent.hasExtra("connection_fd"))) return
                // DisplayManager removal can precede Window Manager discarding
                // the old launch area. Do not inherit that dying 1x1 display for
                // this native developer setup trampoline.
                val options = (param.args[1] as? Bundle)?.let { readOptions.invoke(null, it) as? ActivityOptions }
                    ?: ActivityOptions.makeBasic()
                val previous = options.launchDisplayId
                options.setLaunchDisplayId(Display.DEFAULT_DISPLAY)
                param.args[1] = options.toBundle()
                logOnce("phone screen: developer setup anchored to default display")
                if (BuildConfig.DEBUG) log("setup-display-test: " + JSONObject().apply {
                    put("moduleBuildId", BuildConfig.MODULE_BUILD_ID)
                    put("profile", profile?.id)
                    put("previousDisplay", previous)
                    put("launchDisplay", options.launchDisplayId)
                    put("connectionType", DEVELOPER_SERVER_CONNECTION)
                    put("at", System.currentTimeMillis())
                })
            }
        }) }
        val previousForwarding = java.util.concurrent.atomic.AtomicBoolean(false)
        operations.add { XposedBridge.hookMethod(forwarding, object : XC_MethodHook() {
            override fun beforeHookedMethod(param: MethodHookParam) {
                val socket = param.args[0] as java.net.Socket
                if (teardown(param.thisObject).started(socket)) closeAccepted(socket)
                synchronized(activeForwarders) {
                    activeForwarders[param.thisObject] = (activeForwarders[param.thisObject] ?: 0) + 1
                }
                lifecycle(param.thisObject, "forwarding-started")
                // Native stop can return before its virtual display is removed.
                // An immediate new setup activity may then land on that dying
                // display and leave the remote start-duplex transaction waiting.
                // This is only the developer server's accepted-socket worker.
                if (previousForwarding.get() && !socket.isClosed) {
                    val displays = (param.thisObject as Context).getSystemService(android.hardware.display.DisplayManager::class.java)
                    fun previousDisplayPresent() = displays.displays.any { it.name == "CarVirtualDeviceActivityVD" }
                    if (previousDisplayPresent()) {
                        lifecycle(param.thisObject, "awaiting-display-release")
                        val deadline = SystemClock.elapsedRealtime() + 5_000
                        while (!socket.isClosed && previousDisplayPresent() && SystemClock.elapsedRealtime() < deadline) {
                            Thread.sleep(25)
                        }
                        if (socket.isClosed || previousDisplayPresent()) {
                            closeAccepted(socket)
                            lifecycle(param.thisObject, "display-release-timeout")
                            param.result = null
                        } else lifecycle(param.thisObject, "display-release-ready")
                    }
                }
            }
            override fun afterHookedMethod(param: MethodHookParam) {
                previousForwarding.set(true)
                synchronized(activeForwarders) {
                    activeForwarders[param.thisObject] = ((activeForwarders[param.thisObject] ?: 1) - 1).coerceAtLeast(0)
                }
                lifecycle(param.thisObject, "forwarding-returned", param.throwable)
                acknowledge(param.thisObject, teardown(param.thisObject).finished(param.args[0] as java.net.Socket, !param.hasThrowable()))
            }
        }) }
        worker?.let { (method, hook) -> operations.add { XposedBridge.hookMethod(method, hook) } }
        Registration.install(operations) { it.unhook() }
    }

    // ivf.a picks the frame rate for each video mode the car offers: 60 where the car allows it, 30 otherwise. Every
    // frame is drawn, H.264-encoded and encrypted on the phone, so 30 halves that work (and the bitrate) on 60 fps cars.
    private fun hookFrameRate() {
        val symbols = requireNotNull(profile).video
        val method = XposedHelpers.findClass(symbols.frameRate.owner, cl).getDeclaredMethod(
            symbols.frameRate.method, XposedHelpers.findClass(symbols.configuration, cl),
        ).apply { isAccessible = true }
        require(method.returnType == Int::class.javaPrimitiveType && Modifier.isStatic(method.modifiers))
        Registration.install(listOf({ XposedBridge.hookMethod(method, object : XC_MethodHook() {
            override fun afterHookedMethod(param: MethodHookParam) {
                if (param.hasThrowable()) return
                param.result = minOf(param.result as Int, 30)
                logOnce("frame rate: 30 fps cap applied")
            }
        }) })) { it.unhook() }
    }

    // Android Auto's own developer setting "Video resolution" (car_video_resolution in its carservice prefs) limits
    // which of the car's video sizes it accepts. It's answered with the user's choice while Android Auto checks the
    // car's sizes (ivn.B), and only when the car offers one within it: otherwise the car's own size is kept.
    private fun hookResolution(resolution: String) {
        val allowed = requireNotNull(RESOLUTION_SIZES[resolution]) { "Unknown resolution setting" }
        val symbols = requireNotNull(profile).video
        val owner = XposedHelpers.findClass(symbols.configurationCheck.owner, cl)
        val check = owner.getDeclaredMethod(symbols.configurationCheck.method, Int::class.javaPrimitiveType)
            .apply { isAccessible = true; require(returnType == Boolean::class.javaPrimitiveType) }
        val configurations = owner.getDeclaredField("i").apply { isAccessible = true }
        require(List::class.java.isAssignableFrom(configurations.type))
        val size = XposedHelpers.findClass(symbols.configuration, cl).getDeclaredField("c").apply { isAccessible = true }
        require(size.type == Int::class.javaPrimitiveType)
        val getString = XposedHelpers.findClass("android.app.SharedPreferencesImpl", cl).getDeclaredMethod("getString",
            String::class.java, String::class.java).apply { isAccessible = true }
        require(getString.returnType == String::class.java)
        val limiting = ThreadLocal<java.util.ArrayDeque<Boolean>>()
        val checkHook = object : XC_MethodHook() {
            override fun beforeHookedMethod(param: MethodHookParam) {
                val configs = configurations.get(param.thisObject) as List<*>
                val stack = limiting.get() ?: java.util.ArrayDeque<Boolean>().also { limiting.set(it) }
                stack.addLast(configs.any { size.getInt(it) in allowed })
            }

            override fun afterHookedMethod(param: MethodHookParam) {
                limiting.get()?.let { stack -> stack.pollLast(); if (stack.isEmpty()) limiting.remove() }
            }
        }
        val preferenceHook = object : XC_MethodHook() {
            override fun beforeHookedMethod(param: MethodHookParam) {
                if (param.args[0] == "car_video_resolution" && limiting.get()?.peekLast() == true) {
                    param.result = resolution
                    logOnce("resolution: requested limit applied to offered video configuration")
                }
            }
        }
        Registration.install(listOf({ XposedBridge.hookMethod(check, checkHook) },
            { XposedBridge.hookMethod(getString, preferenceHook) })) { it.unhook() }
    }

    // Recents needs tracking even when the user keeps Android Auto's native layout.
    private fun needsOpenAppTracking() = Prefs.on(prefs, Prefs.START_ON_LAUNCHER) || Prefs.on(prefs, Prefs.RECENTS)
    private fun onlyOpenApps() = needsOpenAppTracking() && Prefs.on(prefs, Prefs.OPEN_APPS_LAYOUT)

    // The navigation app on the car screen, the music app the user opened, and every app opened this drive with its
    // category, newest last. An app stays open after you switch away (music keeps playing) until it's closed. All of
    // this lives in :projection, where the dashboard and the recents screen run.
    @Volatile private var openNav: ComponentName? = null
    @Volatile private var navRegion: Any? = null
    @Volatile private var openMedia: ComponentName? = null
    private val openApps = java.util.Collections.synchronizedMap(LinkedHashMap<ComponentName, String>())

    // mpj.k(region, app, time) records the app now showing in a region, or null when it went away; mqj.b is the app's
    // category (mqg: NAVIGATION, MEDIA, ...)
    private fun hookOpenApps() {
        val symbols = requireNotNull(profile).navigation
        val state = XposedHelpers.findClass(symbols.state, cl)
        val app = XposedHelpers.findClass(requireNotNull(profile).launcher.projectionApp, cl)
        val componentMethod = app.getDeclaredMethod("a").apply { isAccessible = true }
        require(componentMethod.returnType == ComponentName::class.java)
        val categoryField = app.getDeclaredField("b").apply { isAccessible = true }
        require(categoryField.type.isEnum)
        val categories = requireNotNull(categoryField.type.enumConstants).map { (it as Enum<*>).name }
        require(categories.containsAll(listOf("NAVIGATION", "MEDIA")))
        val track = state.getDeclaredMethod("k", XposedHelpers.findClass(CAR_REGION_ID, cl), app, Long::class.javaPrimitiveType)
            .apply { isAccessible = true; require(returnType == Void.TYPE) }
        val getState = state.getDeclaredMethod("b").apply { isAccessible = true }
        val getShowing = state.getDeclaredMethod("f").apply { isAccessible = true }
        require(getState.returnType == state && Modifier.isStatic(getState.modifiers) && getShowing.returnType == app)
        val starter = XposedHelpers.findClass(symbols.starter, cl)
        val getStarter = starter.getDeclaredMethod("a").apply { isAccessible = true }
        val launch = starter.getDeclaredMethod("i", Intent::class.java).apply { isAccessible = true }
        require(getStarter.returnType == starter && Modifier.isStatic(getStarter.modifiers) && launch.returnType == Void.TYPE)
        val dashboardStart = starter.getDeclaredMethod("k", Intent::class.java, XposedHelpers.findClass(symbols.route, cl))
            .apply { isAccessible = true; require(returnType == Void.TYPE) }
        val showDashboard = if (onlyOpenApps()) symbols.dashboardControllers.map { owner ->
            XposedHelpers.findClass(owner, cl).getDeclaredMethod(symbols.dashboardMethod, Boolean::class.javaPrimitiveType,
                XposedHelpers.findClass(ANIMATION_PARAMS, cl)).apply { isAccessible = true; require(returnType == Void.TYPE) }
        } else emptyList()
        val trackHook = object : XC_MethodHook() {
            override fun afterHookedMethod(param: MethodHookParam) {
                if (param.hasThrowable()) return
                val region = param.args[0]
                val app = param.args[1]
                val component = app?.let { componentMethod.invoke(it) as ComponentName }
                val category = app?.let { (categoryField.get(it) as Enum<*>).name }
                if (component != null && category != null && component.className !in NOT_APPS) {
                    openApps.remove(component)
                    openApps[component] = category
                    reconnectMusicApp(component.packageName)
                    refreshRail()
                    logOnce("open apps: app-region tracking callback executed")
                }
                when (category) {
                    "NAVIGATION" -> {
                        openNav = component
                        navRegion = region
                    }
                    "MEDIA" -> openMedia = component
                    else -> if (region == navRegion) {
                        openNav = null
                        navRegion = null
                    }
                }
            }
        }
        // Android Auto has two dashboard controllers (mun, muc) and uses one per layout; both start the default
        // navigation app to fill the dashboard's map, marking that start for the dashboard, which only opening a
        // navigation app may do here
        val startupHook = object : XC_MethodHook() {
            override fun beforeHookedMethod(param: MethodHookParam) {
                if ((param.args[0] as Intent).getBooleanExtra(EXTRA_FOR_DASHBOARD, false)) param.result = null
            }
        }
        val dashboard = object : XC_MethodHook() {
            override fun beforeHookedMethod(param: MethodHookParam) {
                val nav = openNav
                val media = openMedia
                if (nav != null && media != null) return
                param.result = null
                val launcher = ComponentName(GEARHEAD, APP_LAUNCHER)
                val showing = getShowing.invoke(getState.invoke(null))?.let { componentMethod.invoke(it) }
                // Starting the open app again is what its launcher icon does: it comes to the front on its own
                launch.invoke(getStarter.invoke(null), Intent().setComponent(if (showing == launcher) nav ?: media ?: launcher else launcher))
                logOnce("open apps: dashboard toggle adapter executed")
            }
        }
        val operations = showDashboard.map { method -> { XposedBridge.hookMethod(method, dashboard) } }.toMutableList()
        operations.add { XposedBridge.hookMethod(track, trackHook) }
        if (onlyOpenApps()) operations.add { XposedBridge.hookMethod(dashboardStart, startupHook) }
        Registration.install(operations) { it.unhook() }
    }

    // Android Auto's own way to start an app on the car screen (mpk.i, which picks its region)
    private fun startCarApp(component: ComponentName, intent: Intent = Intent()) {
        val starter = XposedHelpers.callStaticMethod(XposedHelpers.findClass(requireNotNull(profile).navigation.starter, cl), "a")
        XposedHelpers.callMethod(starter, "i", intent.setComponent(component))
    }

    private fun hookRecents() {
        val pending = ArrayList<() -> XC_MethodHook.Unhook>()
        recentsRegistrations = pending
        try {
            preflightRecents()
            recentsButton()
            recentsScreen()
            closeReceiver()
            keepClosedMusicAppsClosed()
            if (onlyOpenApps()) railShowsOpenApps()
            Registration.install(pending) { it.unhook() }
        } finally { recentsRegistrations = null }
    }

    private var recentsRegistrations: MutableList<() -> XC_MethodHook.Unhook>? = null

    private fun inheritedMethod(owner: Class<*>, name: String, vararg parameters: Class<*>): Method {
        var current: Class<*>? = owner
        while (current != null) {
            try { return current.getDeclaredMethod(name, *parameters).apply { isAccessible = true } }
            catch (_: NoSuchMethodException) { current = current.superclass }
        }
        return owner.getMethod(name, *parameters).apply { isAccessible = true }
    }

    private fun queueRecentsMethod(owner: String, name: String, parameters: Array<Class<*>>, hook: XC_MethodHook) {
        val method = inheritedMethod(XposedHelpers.findClass(owner, cl), name, *parameters)
        require(method.returnType == Void.TYPE && !Modifier.isAbstract(method.modifiers))
        requireNotNull(recentsRegistrations).add { XposedBridge.hookMethod(method, hook) }
    }

    private fun preflightRecents() {
        val button = XposedHelpers.findClass(NATIVE_RAIL_BUTTON, cl)
        require(android.widget.TextView::class.java.isAssignableFrom(button))
        button.getDeclaredConstructor(Context::class.java)
        Registration.requireConcreteMethod(inheritedMethod(button, "i", android.graphics.drawable.Drawable::class.java), Void.TYPE)
        Registration.requireConcreteMethod(inheritedMethod(button, "k", android.content.res.ColorStateList::class.java), Void.TYPE)
        for (name in listOf("h", "z", requireNotNull(profile).recents.iconPaddingField))
            require(button.superclass.getDeclaredField(name).type == Int::class.javaPrimitiveType)
        val focus = XposedHelpers.findClass(NATIVE_FOCUS_WRAPPER, cl)
        require(ViewGroup::class.java.isAssignableFrom(focus))
        focus.getDeclaredConstructor(Context::class.java)
        val symbols = requireNotNull(profile).recents
        fun type(name: String) = XposedHelpers.findClass(name, cl)
        fun field(owner: Class<*>, name: String, expected: Class<*>) {
            require(owner.getDeclaredField(name).type == expected) { "Unexpected $owner.$name type" }
        }
        val rail = type(symbols.rail)
        val model = type(symbols.railModel)
        field(rail, "c", model)
        require(symbols.railViews.size == RAIL_SLOTS.size)
        for (name in symbols.railViews) require(View::class.java.isAssignableFrom(rail.getDeclaredField(name).type))
        val item = type(symbols.railItem)
        val category = type(symbols.railCategory)
        val recent = category.getDeclaredField(symbols.recentField).apply { isAccessible = true }.get(null)
        require((recent as Enum<*>).name == "RECENT")
        val keyType = symbols.railKeyFactory?.let { factory ->
            val method = inheritedMethod(type(factory.owner), factory.method, ComponentName::class.java)
            require(Modifier.isStatic(method.modifiers) && method.returnType == type(requireNotNull(profile).launcher.appKey))
            method.returnType
        } ?: ComponentName::class.java
        require(symbols.railFactoryFlags in 3..4)
        val factoryParameters = listOf(keyType, category) + List(symbols.railFactoryFlags) { Boolean::class.javaPrimitiveType!! }
        require(inheritedMethod(model, symbols.railFactory, *factoryParameters.toTypedArray()).returnType == item)
        val empty = inheritedMethod(type(symbols.emptyItem.owner), symbols.emptyItem.method)
        require(empty.returnType == item && Modifier.isStatic(empty.modifiers))
        val screen = type(symbols.screen)
        require(Context::class.java.isAssignableFrom(screen))
        require(inheritedMethod(screen, symbols.screenIntent).returnType == Intent::class.java)
        require(inheritedMethod(screen, symbols.screenView, View::class.java).returnType == Void.TYPE)
        require(inheritedMethod(screen, symbols.screenFinish).returnType == Void.TYPE)
        val manager = type(symbols.activityManager)
        require(Map::class.java.isAssignableFrom(manager.getDeclaredField("u").type))
        val displays = type(symbols.displayManager)
        val multimap = displays.getDeclaredField("f").type
        require(Collection::class.java.isAssignableFrom(inheritedMethod(multimap, "c", Any::class.java).returnType))
        val activity = type(symbols.activity)
        require(inheritedMethod(activity, "H").returnType == Boolean::class.javaPrimitiveType)
        require(inheritedMethod(activity, "y", activity).returnType == Void.TYPE)
        require(inheritedMethod(activity, "l").returnType == Void.TYPE)
        val media = type(symbols.mediaConnection)
        field(media, symbols.mediaComponentField, ComponentName::class.java)
        require(inheritedMethod(media, "b").returnType == Void.TYPE)
        require(inheritedMethod(media, "m", Any::class.java).returnType == Void.TYPE)
        require(inheritedMethod(media, "n").returnType == Boolean::class.javaPrimitiveType)
        val status = type(symbols.mediaStatus)
        for ((name, semantic) in listOf("a" to "CONNECTING", "f" to "DISCONNECTED_OUT_OF_CONNECTION_LIFECYCLE")) {
            val value = status.getDeclaredField(name).apply { isAccessible = true }.get(null)
            require((value as Enum<*>).name == semantic)
        }
        val state = inheritedMethod(type(symbols.mediaState), "a", status)
        require(state.returnType == type(symbols.mediaState) && Modifier.isStatic(state.modifiers))
    }

    // The rail fragment (njv) keeps the apps button (launcher_and_dashboard_icon), or next to phone apps the exit
    // button (native_app_exit_icon), alone in a container at the rail's end with the mic stacked on it. The recents
    // button goes in that container, so everything stacked on it moves along.
    private fun recentsButton() {
        queueRecentsMethod(requireNotNull(profile).recents.rail, "onViewCreated", arrayOf(View::class.java, Bundle::class.java), object : XC_MethodHook() {
            override fun afterHookedMethod(param: MethodHookParam) {
                val root = param.args[0] as View
                fun id(name: String) = root.resources.getIdentifier(name, "id", GEARHEAD)
                val rows = listOf("launcher_and_dashboard_icon", "native_app_exit_icon")
                    .mapNotNull { root.findViewById<View>(id(it))?.let { button -> addRecentsNextTo(button) } }
                if (rows.isEmpty()) return
                logOnce("recents: rail button inserted")
                // Arranged after the layout pass that reveals the rail's shape, never inside it
                fun arrange() {
                    root.post {
                        val vertical = root.height > root.width
                        rows.forEach { it.arrange(vertical, root.width) }
                        if (vertical) fitShortcuts(root, ::id)
                    }
                }
                root.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> arrange() }
                arrange()
                if (BuildConfig.DEBUG) root.viewTreeObserver.addOnGlobalLayoutListener {
                    root.post { reportRailLayoutForTest(root, rows, root.findViewById(id("assistant_icon_container"))) }
                }
                if (BuildConfig.DEBUG) root.viewTreeObserver.addOnGlobalFocusChangeListener { _, focused ->
                    fun inside(view: View?, container: View): Boolean {
                        var current = view
                        while (current != null) {
                            if (current === container) return true
                            current = current.parent as? View
                        }
                        return false
                    }
                    val role = when {
                        rows.any { inside(focused, it.recents) } -> "recents"
                        rows.any { inside(focused, it.next) } -> "launcher"
                        root.findViewById<View>(id("assistant_icon_container"))?.let { inside(focused, it) } == true -> "microphone"
                        else -> "other"
                    }
                    log("rail-focus-test: " + JSONObject().put("moduleBuildId", BuildConfig.MODULE_BUILD_ID)
                        .put("profile", profile?.id).put("role", role).put("type", focused?.javaClass?.name)
                        .put("orientation", if (root.height > root.width) "vertical" else "horizontal")
                        .put("at", System.currentTimeMillis()))
                    root.post { reportRailLayoutForTest(root, rows, root.findViewById(id("assistant_icon_container"))) }
                }
            }
        })
    }

    // The rail's app shortcuts show the open apps, newest first, instead of Android Auto's picks (its navigation, music
    // and phone apps and a recent one). njv.m binds each slot; nkj.k builds the item for any app, phone apps included,
    // whose tap starts it the usual way (mpk.i), and an empty item (kfn.h) hides the slot.
    private val railOwnership = RailViewOwnership<Any>()
    private val rail: Any? get() = railOwnership.current?.owner

    private fun railShowsOpenApps() {
        val symbols = requireNotNull(profile).recents
        queueRecentsMethod(symbols.rail, "onViewCreated", arrayOf(View::class.java, Bundle::class.java), object : XC_MethodHook() {
            override fun afterHookedMethod(param: MethodHookParam) {
                if (param.hasThrowable()) return
                val lease = railOwnership.created(param.thisObject)
                (param.args[0] as View).addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
                    override fun onViewAttachedToWindow(view: View) {
                        // Native layouts may detach and reattach the same view.
                        // A replaced generation must never reclaim ownership.
                        railOwnership.attached(lease)
                    }
                    override fun onViewDetachedFromWindow(view: View) {
                        // An old view can detach after its replacement was created.
                        railOwnership.detached(lease)
                    }
                })
            }
        })
        queueRecentsMethod(symbols.rail, symbols.railBind, arrayOf(XposedHelpers.findClass(RAIL_SLOT, cl), XposedHelpers.findClass(symbols.railItem, cl)), object : XC_MethodHook() {
            override fun beforeHookedMethod(param: MethodHookParam) {
                val view = param.args[0] as View
                val slot = if (view.id == View.NO_ID) -1 else RAIL_SLOTS.indexOf(view.resources.getResourceEntryName(view.id))
                if (slot >= 0) railItem(slot)?.let { param.args[1] = it }
            }
        })
    }

    private fun railItem(slot: Int): Any? {
        val symbols = requireNotNull(profile).recents
        val model = rail?.let { XposedHelpers.getObjectField(it, "c") } ?: return null
        val app = synchronized(openApps) { openApps.keys.toList() }.asReversed().getOrNull(slot)
            ?: return XposedHelpers.callStaticMethod(XposedHelpers.findClass(symbols.emptyItem.owner, cl), symbols.emptyItem.method)
        val recent = XposedHelpers.getStaticObjectField(XposedHelpers.findClass(symbols.railCategory, cl), symbols.recentField)
        val key = symbols.railKeyFactory?.let { factory ->
            XposedHelpers.callStaticMethod(XposedHelpers.findClass(factory.owner, cl), factory.method, app)
        } ?: app
        val arguments = listOf(key, recent) + List(symbols.railFactoryFlags) { false }
        return XposedHelpers.callMethod(model, symbols.railFactory, *arguments.toTypedArray())
    }

    // Binds all four slots again (fitShortcuts makes room for them, rather than Android Auto's two to four by height)
    private fun refreshRail() {
        val lease = railOwnership.current ?: return
        val fragment = lease.owner
        val symbols = requireNotNull(profile).recents
        val slots = symbols.railViews.map { XposedHelpers.getObjectField(fragment, it) as View? }
        val first = slots.firstOrNull() ?: return
        first.post {
            // Region callbacks may queue a refresh just before teardown. Never
            // bind old views with a new session's model (railItem reads rail).
            if (railOwnership.current !== lease || !first.isAttachedToWindow) return@post
            safely("rail apps") {
                slots.forEachIndexed { slot, view ->
                    if (view != null && view.isAttachedToWindow) XposedHelpers.callStaticMethod(fragment.javaClass, symbols.railBind, view, railItem(slot) ?: return@forEachIndexed)
                }
            }
        }
    }

    // The recents button and the button it sits next to: recents first reads top to bottom on a vertical rail. On a
    // horizontal one the button keeps the rail's end and recents goes on its far side: after it when the button is on
    // the left, before it on right-hand drive rails. Called outside layout passes, so moving the views is safe.
    private class RecentsRow(val row: LinearLayout, val recents: View, val next: View) {
        fun arrange(vertical: Boolean, railWidth: Int) {
            val nextOnLeft = IntArray(2).also { next.getLocationInWindow(it) }[0] < railWidth / 2
            val recentsFirst = vertical || !nextOnLeft
            val orientation = if (vertical) LinearLayout.VERTICAL else LinearLayout.HORIZONTAL
            if (row.orientation == orientation && (row.getChildAt(0) === recents) == recentsFirst) return
            row.orientation = orientation
            row.removeView(recents)
            row.addView(recents, if (recentsFirst) 0 else 1)
        }
    }

    private val railTestSnapshots = java.util.WeakHashMap<View, String>()

    // Debug-only geometry evidence for the mandatory per-artifact regression gate.
    // No labels, app lists, preferences or raw user content enter this probe.
    private fun reportRailLayoutForTest(root: View, rows: List<RecentsRow>, microphone: View?) {
        if (!BuildConfig.DEBUG || !root.isShown || root.width <= 0 || root.height <= 0) return
        fun bounds(view: View): uk.noammm.aamods.compat.RailBounds {
            val location = IntArray(2).also { view.getLocationInWindow(it) }
            return uk.noammm.aamods.compat.RailBounds(location[0], location[1], location[0] + view.width, location[1] + view.height)
        }
        fun icon(view: View): uk.noammm.aamods.compat.RailIcon? {
            if (view is android.widget.TextView) {
                val drawable = view.compoundDrawablesRelative.firstOrNull { it != null }
                if (drawable != null) return uk.noammm.aamods.compat.RailIcon(drawable.bounds.width(), drawable.bounds.height(),
                    drawable.bounds.left, drawable.bounds.top, view.gravity,
                    listOf(view.paddingLeft, view.paddingTop, view.paddingRight, view.paddingBottom))
            }
            if (view is ViewGroup) for (index in 0 until view.childCount) icon(view.getChildAt(index))?.let { return it }
            return null
        }
        val rail = bounds(root)
        fun drawingState(view: View): org.json.JSONArray {
            val states = org.json.JSONArray()
            fun visit(child: View) {
                if (child is android.widget.TextView) states.put(JSONObject().apply {
                    put("type", child.javaClass.simpleName)
                    put("alpha", child.alpha.toDouble())
                    put("shown", child.isShown)
                    put("enabled", child.isEnabled)
                    put("icon", icon(child)?.toString())
                    put("tint", child.compoundDrawableTintList?.getColorForState(child.drawableState, 0))
                    put("drawables", org.json.JSONArray(child.compoundDrawablesRelative.map { drawable ->
                        drawable?.let { JSONObject().put("type", it.javaClass.simpleName).put("alpha", it.alpha) }
                    }))
                })
                if (child is ViewGroup) for (index in 0 until child.childCount) visit(child.getChildAt(index))
            }
            visit(view)
            return states
        }
        val checks = org.json.JSONArray()
        for (row in rows.filter { it.recents.isShown && it.next.isShown }) {
            val controls = listOfNotNull(row.next, row.recents, microphone?.takeIf { it.isShown }).map(::bounds)
            val nativeIcon = icon(row.next)
            val recentsIcon = icon(row.recents)
            checks.put(JSONObject().apply {
                put("controls", org.json.JSONArray(controls.map { listOf(it.left, it.top, it.right, it.bottom) }))
                put("nativeIcon", nativeIcon?.toString())
                put("recentsIcon", recentsIcon?.toString())
                put("nativeFocusable", row.next.isFocusable)
                put("recentsFocusable", row.recents.isFocusable)
                put("nativeFocusableInTouchMode", row.next.isFocusableInTouchMode)
                put("recentsFocusableInTouchMode", row.recents.isFocusableInTouchMode)
                put("inTouchMode", root.isInTouchMode)
                put("violations", org.json.JSONArray(uk.noammm.aamods.compat.RailLayoutContract.violations(rail, controls, nativeIcon, recentsIcon)))
            })
        }
        if (checks.length() == 0) return
        val report = JSONObject().apply {
            put("moduleBuildId", BuildConfig.MODULE_BUILD_ID)
            put("profile", profile?.id)
            put("orientation", if (root.height > root.width) "vertical" else "horizontal")
            microphone?.let { put("microphoneDrawing", drawingState(it)) }
            if (BuildConfig.DEBUG) put("focusOrder", org.json.JSONArray(runCatching {
                root.getFocusables(View.FOCUS_FORWARD).map { view ->
                    fun resourceName(id: Int) = if (id == View.NO_ID) "none" else
                        runCatching { root.resources.getResourceEntryName(id) }.getOrDefault("generated")
                    JSONObject().put("type", view.javaClass.simpleName).put("id", resourceName(view.id))
                        .put("forward", resourceName(view.nextFocusForwardId))
                        .put("recents", rows.any { it.recents === view })
                }
            }.getOrElse { failure ->
                put("focusOrderError", failure.javaClass.simpleName)
                emptyList()
            }))
            put("checks", checks)
        }
        val signature = report.toString()
        if (railTestSnapshots[root] == signature) return
        railTestSnapshots[root] = signature
        report.put("at", System.currentTimeMillis())
        log("rail-layout-test: $report")
    }

    // The shortcut column (dock_container) is centred on the whole rail, so the recents button's taller stack would
    // push shortcuts into the mic. Fit them between the status bar and the mic, scaled down as needed but not below a
    // rail button's icon size; any that still don't fit are collapsed.
    private val shortcutSizes = java.util.WeakHashMap<View, Int>()

    private fun fitShortcuts(root: View, id: (String) -> Int) {
        val dock = root.findViewById<View>(id("dock_container")) ?: return
        val column = root.findViewById<ViewGroup>(id("rail_hotseat_container")) ?: return
        fun top(view: View) = IntArray(2).also { view.getLocationInWindow(it) }[1]
        fun shown(name: String) = root.findViewById<View>(id(name))?.takeIf { it.visibility == View.VISIBLE && it.height > 0 }
        val above = listOfNotNull(shown("status_bar"), shown("etc_icon")).maxOfOrNull { top(it) + it.height } ?: 0
        val below = listOfNotNull(shown("ongoing_widget_container"), shown("assistant_icon_container")).minOfOrNull { top(it) } ?: return
        val shortcuts = (0 until column.childCount).map { column.getChildAt(it) }.filter { it.visibility == View.VISIBLE }
        if (shortcuts.isEmpty()) return
        val full = shortcuts.maxOf { shortcutSizes.getOrPut(it) { it.layoutParams.height } }
        val smallest = root.resources.getDimensionPixelSize(root.resources.getIdentifier("coolwalk_rail_button_icon_size", "dimen", GEARHEAD))
        val space = below - above
        val size = (space / shortcuts.size).coerceIn(minOf(smallest, full), full)
        shortcuts.forEachIndexed { i, shortcut ->
            val height = if (i < space / size) size else 0
            if (shortcut.layoutParams.height != height) shortcut.layoutParams = shortcut.layoutParams.apply { this.height = height }
            shortcut.scaleX = size.toFloat() / full
            shortcut.scaleY = size.toFloat() / full
        }
        val centre = top(dock) - dock.translationY + dock.height / 2f
        val shift = (above + below) / 2f - centre
        if (Math.abs(dock.translationY - shift) > 1) dock.translationY = shift
    }

    private fun addRecentsNextTo(next: View): RecentsRow? {
        // Controller-enabled AA wraps its native button in a FocusInterceptor.
        // Its only child must remain the original FocusRingHolder, not our row.
        val adjacent = (next.parent as? View)?.takeIf {
            it.javaClass.name == NATIVE_FOCUS_WRAPPER
        } ?: next
        val container = adjacent.parent as? ViewGroup ?: return null
        val context = next.context
        val placement = adjacent.layoutParams
        val size = next.layoutParams.width
        val height = next.layoutParams.height
        if (size <= 0 || height <= 0) return null
        val button = XposedHelpers.findClass(NATIVE_RAIL_BUTTON, cl).getDeclaredConstructor(Context::class.java)
            .newInstance(context) as android.widget.TextView
        button.apply {
            val module = moduleContext(context)
            text = ""
            minimumWidth = 0
            minimumHeight = 0
            gravity = (next as android.widget.TextView).gravity
            setPadding(next.paddingLeft, next.paddingTop, next.paddingRight, next.paddingBottom)
            XposedHelpers.setIntField(this, "h", XposedHelpers.getIntField(next, "h"))
            XposedHelpers.setIntField(this, "z", XposedHelpers.getIntField(next, "z"))
            val iconPaddingField = requireNotNull(profile).recents.iconPaddingField
            XposedHelpers.setIntField(this, iconPaddingField, XposedHelpers.getIntField(next, iconPaddingField))
            compoundDrawablePadding = next.compoundDrawablePadding
            backgroundTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.TRANSPARENT)
            XposedHelpers.callMethod(this, "i", module.getDrawable(R.drawable.ic_recents)?.mutate())
            XposedHelpers.callMethod(this, "k", android.content.res.ColorStateList.valueOf(RAIL_ICON))
            contentDescription = module.getString(R.string.recents_title)
            isFocusable = true
            setOnClickListener { startCarApp(ComponentName(GEARHEAD, RECENTS_HOST), Intent().putExtra(EXTRA_RECENTS, true)) }
        }
        // Own the wrapper explicitly: CoolwalkButton's attach callback must not replace
        // a child later behind RecentsRow's back when its orientation is rearranged.
        val focusButton = (XposedHelpers.findClass(NATIVE_FOCUS_WRAPPER, cl).getDeclaredConstructor(Context::class.java)
            .newInstance(context) as ViewGroup).apply {
                isFocusableInTouchMode = adjacent.isFocusableInTouchMode
                isFocusable = adjacent.isFocusable
                addView(button, ViewGroup.LayoutParams(size, height))
            }
        container.removeView(adjacent)
        val row = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            addView(focusButton, LinearLayout.LayoutParams(size, height))
            addView(adjacent, LinearLayout.LayoutParams(size, height))
        }
        // Sibling constraints (including the microphone) target this container ID.
        // Keep that anchor on a direct child of the rail, outside the native focus wrapper.
        val anchor = android.widget.FrameLayout(context).apply {
            if (adjacent !== next) {
                id = adjacent.id
                adjacent.id = View.NO_ID
            }
            addView(row)
        }
        container.addView(anchor, placement)
        return RecentsRow(row, focusButton, adjacent)
    }

    // The recents screen borrows the climate control screen (HvacCarActivityService, car activity lgu), which only cars
    // with climate controls use. qrd.q is a car activity's start intent and ovs.w sets its view; a host still open in
    // the background comes back through qsk.e (onNewIntent), so the list is rebuilt there too.
    private fun recentsScreen() {
        val symbols = requireNotNull(profile).recents
        queueRecentsMethod(symbols.screen, "a", arrayOf(Bundle::class.java), object : XC_MethodHook() {
            override fun afterHookedMethod(param: MethodHookParam) {
                val screen = param.thisObject
                if ((XposedHelpers.callMethod(screen, symbols.screenIntent) as? Intent)?.getBooleanExtra(EXTRA_RECENTS, false) == true) showRecents(screen)
            }
        })
        queueRecentsMethod(symbols.screenBase, "e", arrayOf(Intent::class.java), object : XC_MethodHook() {
            override fun afterHookedMethod(param: MethodHookParam) {
                if (param.thisObject.javaClass.name == symbols.screen && (param.args[0] as Intent).getBooleanExtra(EXTRA_RECENTS, false)) {
                    showRecents(param.thisObject)
                }
            }
        })
    }

    private fun showRecents(screen: Any) {
        val context = screen as Context
        val view = RecentsScreen(
            context, moduleContext(context), openApps.keys.toList(),
            onOpen = { leaveRecents(screen, it) },
            onClose = {
                closeApp(context, it)
                afterClosing(screen)
            },
            onCloseAll = {
                openApps.keys.toList().forEach { closeApp(context, it) }
                afterClosing(screen)
            },
        ).build()
        XposedHelpers.callMethod(screen, requireNotNull(profile).recents.screenView, view)
        logOnce("recents: app list rendered")
    }

    // One app left: it gets the screen to itself. None left: the launcher. Otherwise the updated list.
    private fun afterClosing(screen: Any) {
        val left = openApps.keys.toList()
        when (left.size) {
            0 -> leaveRecents(screen, ComponentName(GEARHEAD, APP_LAUNCHER))
            1 -> leaveRecents(screen, left.first())
            else -> showRecents(screen)
        }
    }

    // Opens the app, then finishes the recents screen (qrd.ew) so the next time it opens fresh
    private fun leaveRecents(screen: Any, app: ComponentName) {
        startCarApp(app)
        XposedHelpers.callMethod(screen, requireNotNull(profile).recents.screenFinish)
    }

    // Asks :car to stop the app's car screen, then AA Mods to stop the app itself (not Android Auto's own apps). Music
    // apps show through Android Auto's media screen and Car App Library apps through its template hosts (navigation
    // apps their own), so those are stopped for them; music is also paused.
    private fun closeApp(context: Context, app: ComponentName) {
        val category = openApps.remove(app)
        refreshRail()
        if (app == openNav) {
            openNav = null
            navRegion = null
        }
        val carScreen = when {
            category == "MEDIA" -> {
                if (app == openMedia) openMedia = null
                endMusicConnections(app.packageName)
                val audio = context.getSystemService(AudioManager::class.java)
                audio.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PAUSE))
                audio.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PAUSE))
                ComponentName(GEARHEAD, MEDIA_HOST)
            }
            app.packageName == GEARHEAD || isCarAppLibraryApp(context, app) ->
                ComponentName(GEARHEAD, if (category == "NAVIGATION") TEMPLATE_NAV_HOST else TEMPLATE_HOST)
            else -> app
        }
        context.sendBroadcast(Intent(ACTION_CLOSE).setPackage(GEARHEAD).putExtra(EXTRA_COMPONENT, carScreen))
        if (app.packageName != GEARHEAD) Thread {
            safely("stop app") { context.contentResolver.call(AndroidAutoBridge.URI, AndroidAutoBridge.STOP_APP, app.packageName, null) }
        }.start()
    }

    // Android Auto keeps a media connection (lns, a LiveData) to the music app it shows and reconnects when it dies
    // (lns.s, up to five times), which would start a closed app again. A closed app's connections are ended (lns.b),
    // shown disconnected and kept from connecting (lns.a) until it's opened again.
    private val musicConnections = java.util.Collections.synchronizedList(ArrayList<java.lang.ref.WeakReference<Any>>())
    private val closedMusicApps: MutableSet<String> = java.util.concurrent.ConcurrentHashMap.newKeySet()

    private fun keepClosedMusicAppsClosed() {
        val symbols = requireNotNull(profile).recents
        val parameters = mutableListOf<Class<*>>(Context::class.java, ComponentName::class.java)
        if (symbols.mediaBundle) parameters.add(Bundle::class.java)
        val constructor = XposedHelpers.findClass(symbols.mediaConnection, cl).getDeclaredConstructor(*parameters.toTypedArray())
            .apply { isAccessible = true }
        val constructed = object : XC_MethodHook() {
            override fun afterHookedMethod(param: MethodHookParam) {
                musicConnections += java.lang.ref.WeakReference(param.thisObject)
            }
        }
        requireNotNull(recentsRegistrations).add { XposedBridge.hookMethod(constructor, constructed) }
        queueRecentsMethod(symbols.mediaConnection, "a", emptyArray(), object : XC_MethodHook() {
            override fun beforeHookedMethod(param: MethodHookParam) {
                if (musicApp(param.thisObject) in closedMusicApps) param.result = null
            }
        })
        queueRecentsMethod(requireNotNull(profile).navigation.starter, "i", arrayOf(Intent::class.java), object : XC_MethodHook() {
            override fun beforeHookedMethod(param: MethodHookParam) {
                (param.args[0] as Intent).component?.let { reconnectMusicApp(it.packageName) }
            }
        })
    }

    private fun musicApp(connection: Any) = (XposedHelpers.getObjectField(connection, requireNotNull(profile).recents.mediaComponentField) as ComponentName).packageName

    private fun musicConnectionsOf(app: String) = synchronized(musicConnections) {
        musicConnections.removeAll { it.get() == null }
        musicConnections.mapNotNull { it.get() }.filter { musicApp(it) == app }
    }

    private fun connectionState(name: String): Any {
        val symbols = requireNotNull(profile).recents
        return XposedHelpers.callStaticMethod(XposedHelpers.findClass(symbols.mediaState, cl), "a",
            XposedHelpers.getStaticObjectField(XposedHelpers.findClass(symbols.mediaStatus, cl), name))
    }

    // Shown as Android Auto shows a connection it ended itself at the end of a car session (lor.f)
    private fun endMusicConnections(app: String) {
        closedMusicApps += app
        for (connection in musicConnectionsOf(app)) {
            XposedHelpers.callMethod(connection, "b")
            XposedHelpers.callMethod(connection, "m", connectionState("f"))
        }
    }

    // What lns does when it becomes active (lor.a, connecting), for the connections still watched (eqp.n)
    private fun reconnectMusicApp(app: String) {
        if (!closedMusicApps.remove(app)) return
        for (connection in musicConnectionsOf(app)) {
            if (XposedHelpers.callMethod(connection, "n") != true) continue
            XposedHelpers.callMethod(connection, "m", connectionState("a"))
            XposedHelpers.callMethod(connection, "a")
        }
    }

    private fun isCarAppLibraryApp(context: Context, app: ComponentName) = context.packageManager
        .queryIntentServices(Intent("androidx.car.app.CarAppService").setPackage(app.packageName), 0)
        .any { it.serviceInfo.name == app.className }

    @Volatile private var carActivities: Any? = null

    // ioh, the car activity manager of each car connection, lives in :car. The recents screen asks it to close an app
    // with a broadcast only Android Auto itself can send: a not-exported receiver, or before Android 13 Android Auto's
    // own signature permission for exactly that.
    // API 33+ uses NOT_EXPORTED; the older branch is restricted by AA's signature
    // permission because that platform has no equivalent NOT_EXPORTED overload.
    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    private fun closeReceiver() {
        val constructors = XposedHelpers.findClass(requireNotNull(profile).recents.activityManager, cl).declaredConstructors
        require(constructors.isNotEmpty())
        val hook = object : XC_MethodHook() {
            override fun afterHookedMethod(param: MethodHookParam) {
                val first = carActivities == null
                carActivities = param.thisObject
                if (!first) return
                val context = AndroidAppHelper.currentApplication() ?: return
                val receiver = object : BroadcastReceiver() {
                    override fun onReceive(c: Context, intent: Intent) {
                        @Suppress("DEPRECATION")
                        val app = intent.getParcelableExtra<ComponentName>(EXTRA_COMPONENT) ?: return
                        safely("close app") { finishCarScreens(carActivities ?: return@safely, app) }
                    }
                }
                if (Build.VERSION.SDK_INT >= 33) {
                    context.registerReceiver(receiver, IntentFilter(ACTION_CLOSE), Context.RECEIVER_NOT_EXPORTED)
                } else {
                    context.registerReceiver(receiver, IntentFilter(ACTION_CLOSE), NOT_EXPORTED_PERMISSION, null)
                }
            }
        }
        for (constructor in constructors) {
            constructor.isAccessible = true
            requireNotNull(recentsRegistrations).add { XposedBridge.hookMethod(constructor, hook) }
        }
    }

    // What ioh.au does, for hidden screens too: ioh.u holds a manager set per display (inu), whose multimap f gives the
    // screens (inn) of a component. A started one (H) is stopped the way au stops it (y); one an app in front of it
    // covers isn't started, so au skips it, and is finished instead (l, finishManager: out of its task and unbound).
    private fun finishCarScreens(carActivities: Any, app: ComponentName) = synchronized(carActivities) {
        val screen = XposedHelpers.findClass(requireNotNull(profile).recents.activity, cl)
        val stop = XposedHelpers.findMethodExact(screen, "y", screen)
        for (display in (XposedHelpers.getObjectField(carActivities, "u") as Map<*, *>).values) {
            val screens = XposedHelpers.callMethod(XposedHelpers.getObjectField(display, "f"), "c", app) as Collection<*>
            for (manager in screens.toList()) {
                if (XposedHelpers.callMethod(manager, "H") as Boolean) stop.invoke(manager, null) else XposedHelpers.callMethod(manager, "l")
            }
        }
    }

    private var module: Context? = null

    // AA Mods' own package, for its strings and icons inside Android Auto
    private fun moduleContext(context: Context) =
        module ?: context.createPackageContext(BuildConfig.APPLICATION_ID, Context.CONTEXT_IGNORE_SECURITY).also { module = it }

    // Tells AA Mods the module runs in Android Auto, and which version, for the welcome screen's check. Only from
    // :provider, the process that check starts, once its Application exists.
    private fun reportLoaded() = Thread {
        val deadline = SystemClock.elapsedRealtime() + 10_000
        var app = AndroidAppHelper.currentApplication()
        while (app == null && SystemClock.elapsedRealtime() < deadline) {
            Thread.sleep(100)
            app = AndroidAppHelper.currentApplication()
        }
        app?.let { context -> safely("report") {
            val report = Bundle().apply {
                putString(AndroidAutoBridge.PROCESS, processName)
                putString(AndroidAutoBridge.BASE_SHA256, baseSha256)
                putString(AndroidAutoBridge.PROFILE, profile?.id ?: "unsupported")
                putString(AndroidAutoBridge.HOOKS, JSONObject(hookStates.toMap()).toString())
                putString(AndroidAutoBridge.BUILD_ID, BuildConfig.MODULE_BUILD_ID)
                putInt("pid", Process.myPid())
            }
            context.contentResolver.call(AndroidAutoBridge.URI, AndroidAutoBridge.LOADED, BuildConfig.VERSION_NAME, report)
        } }
    }.start()

    // Takes the phone screen's end of its link from AA Mods and pipes it to the head unit server. The server starts a
    // moment after it's asked to, so a refused connection is retried. Nothing else is: Android Auto parks every
    // connection it accepted with no timeout, so a second one would strand.
    private fun linkPhoneScreen(context: Context) {
        val link = try {
            context.contentResolver.openFileDescriptor(PhoneScreen.LINK, "rw") ?: return
        } catch (e: Exception) {
            log("phone screen link: $e")
            return
        }
        val deadline = SystemClock.elapsedRealtime() + PHONE_SCREEN_START_MS
        var socket: Socket
        while (true) {
            socket = Socket()
            try {
                socket.connect(InetSocketAddress(PhoneScreen.HOST, PhoneScreen.PORT), 2000)
                break
            } catch (e: ConnectException) {
                socket.close()
                if (SystemClock.elapsedRealtime() > deadline) {
                    log("phone screen: the head unit server didn't start")
                    link.close()
                    return
                }
                Thread.sleep(300)
            }
        }
        socket.tcpNoDelay = true
        // Either side ending ends both; a shutdown wakes the read still blocked on the link
        val end = {
            runCatching { socket.close() }
            runCatching { Os.shutdown(link.fileDescriptor, OsConstants.SHUT_RDWR) }
            runCatching { link.close() }
        }
        Thread {
            runCatching { FileInputStream(link.fileDescriptor).copyTo(socket.getOutputStream(), 1 shl 16) }
            end()
        }.start()
        runCatching { socket.getInputStream().copyTo(FileOutputStream(link.fileDescriptor), 1 shl 16) }
        end()
    }

    // Android Auto marks every phone app immersive (lvg: mqj with isImmersiveApp), which runs it in the full-screen
    // IMMERSIVE area (launch rule nrw) and hides the rail until a swipe (nrm). Not immersive, a phone app runs in the
    // normal app area beside the rail, like any Android Auto app.
    private fun keepRailBesidePhoneApps() {
        val symbols = requireNotNull(profile).launcher
        val bool = Boolean::class.javaPrimitiveType
        val owner = XposedHelpers.findClass(symbols.projectionApp, cl)
        val category = XposedHelpers.findClass(symbols.category, cl)
        val constructors = listOf(XposedHelpers.findClass(symbols.appKey, cl), ComponentName::class.java).map {
            owner.getDeclaredConstructor(it, category, bool, bool, bool).apply { isAccessible = true }
        }
        // The native-app finder calls the ComponentName overload. Hook it directly
        // as well as the key overload, so an inlined delegation cannot bypass this.
        val hook = object : XC_MethodHook() {
            override fun beforeHookedMethod(param: MethodHookParam) {
                if (param.args[4] == true) {
                    param.args[3] = false // isNativeApp -> not isImmersiveApp
                    logOnce("phone app rail: native app made non-immersive")
                }
            }
        }
        Registration.install(constructors.map { constructor -> { XposedBridge.hookMethod(constructor, hook) } }) { it.unhook() }
    }

    // fyq.e picks the density of phone apps on the car screen from that car's screen size and dpi. Scale it rather than
    // replace it, so one setting suits every car.
    private fun hookPhoneAppDensity(percent: Int) {
        require(percent in 25..300) { "Phone app scale outside supported range" }
        val symbols = requireNotNull(profile).appUi
        val method = XposedHelpers.findClass(symbols.density.owner, cl).getDeclaredMethod(
            symbols.density.method, XposedHelpers.findClass("com.google.android.gms.car.DrawingSpec", cl),
            XposedHelpers.findClass(symbols.densityPolicy, cl)).apply { isAccessible = true }
        require(method.returnType == Int::class.javaPrimitiveType && Modifier.isStatic(method.modifiers))
        Registration.install(listOf({ XposedBridge.hookMethod(method,
            object : XC_MethodHook() {
                override fun afterHookedMethod(param: MethodHookParam) {
                    if (param.hasThrowable()) return
                    param.result = (param.result as Int) * percent / 100
                    logOnce("phone app size: density scale applied")
                }
            }) })) { it.unhook() }
    }

    // mqs.a builds every launcher tab's grid from its app list (mre, whose a.c.a() is the component). Pinned apps go
    // first, in the order they were pinned; sortedBy is stable, so the rest keep Android Auto's order.
    private fun hookPinnedApps(pinned: List<String>) {
        val symbols = requireNotNull(profile).appUi
        val method = XposedHelpers.findClass(symbols.grid, cl).getDeclaredMethod("a", List::class.java).apply { isAccessible = true }
        val item = XposedHelpers.findClass(symbols.item, cl)
        val itemField = XposedHelpers.findClass(symbols.itemStatus, cl).getDeclaredField("a").apply { isAccessible = true }
        require(itemField.type == item)
        val app = XposedHelpers.findClass(requireNotNull(profile).launcher.projectionApp, cl)
        val appField = item.getDeclaredField("c").apply { isAccessible = true }
        require(appField.type == app)
        val component = app.getDeclaredMethod("a").apply { isAccessible = true }
        require(component.returnType == ComponentName::class.java)
        Registration.install(listOf({ XposedBridge.hookMethod(method, object : XC_MethodHook() {
            override fun beforeHookedMethod(param: MethodHookParam) {
                val apps = param.args[0] as? List<*> ?: return
                param.args[0] = apps.sortedBy {
                    val projectionApp = appField.get(itemField.get(it))
                    val pkg = (component.invoke(projectionApp) as ComponentName).packageName
                    pinned.indexOf(pkg).let { i -> if (i < 0) pinned.size else i }
                }
                logOnce("pinned apps: stable launcher ordering applied")
            }
        }) })) { it.unhook() }
    }

    // mqv.e builds the launcher's Google Assistant shortcut tiles; each is keyed by a fake component package
    private fun hookAssistantTiles() {
        val hidden = setOf("NewsAssistantAction", "WeatherAssistantAction")
        val symbols = requireNotNull(profile).appUi
        val list = XposedHelpers.findClass(symbols.immutableList, cl)
        val copy = list.getDeclaredMethod("o", Collection::class.java).apply { isAccessible = true }
        require(copy.returnType == list && Modifier.isStatic(copy.modifiers))
        val app = XposedHelpers.findClass(requireNotNull(profile).launcher.projectionApp, cl)
        val appField = XposedHelpers.findClass(symbols.item, cl).getDeclaredField("c").apply { isAccessible = true }
        require(appField.type == app)
        val component = app.getDeclaredMethod("a").apply { isAccessible = true }
        require(component.returnType == ComponentName::class.java)
        val method = XposedHelpers.findClass(symbols.assistant, cl).getDeclaredMethod("e",
            XposedHelpers.findClass(symbols.token, cl), Boolean::class.javaPrimitiveType).apply { isAccessible = true }
        require(method.returnType == list && Modifier.isStatic(method.modifiers))
        val producerHook = object : XC_MethodHook() {
                override fun afterHookedMethod(param: MethodHookParam) {
                    if (param.hasThrowable()) return
                    val tiles = (param.result as? List<*>) ?: return
                    val filtered = tiles.filter {
                        (component.invoke(appField.get(it)) as ComponentName).packageName !in hidden
                    }
                    param.result = copy.invoke(null, filtered)
                    logOnce("assistant tiles: producer removed ${tiles.size - filtered.size} shortcuts")
                }
            }
        Registration.install(listOf({ XposedBridge.hookMethod(method, producerHook) })) { it.unhook() }
    }

    // qji is the default app manager; a(mqg) and b(mqg) are what everything asks for the default per category.
    // mqg.h is the category id: 1 navigation, 3 media.
    private fun hookDefaultApps() {
        val chosen = mapOf(1 to Prefs.DEFAULT_NAV, 3 to Prefs.DEFAULT_MEDIA)
            .mapValues { ComponentName.unflattenFromString(prefs.getString(it.value, "").orEmpty()) }
            .filterValues { it != null }
        if (chosen.isEmpty()) { hookStates["default apps"] = "disabled"; return }
        val symbols = requireNotNull(profile).appUi
        val category = XposedHelpers.findClass(requireNotNull(profile).launcher.category, cl)
        val categoryId = category.getDeclaredField("h").apply { isAccessible = true }
        require(categoryId.type == Int::class.javaPrimitiveType)
        val methods = listOf("a", "b").map { name ->
            XposedHelpers.findClass(symbols.defaultApps, cl).getDeclaredMethod(name, category).apply {
                isAccessible = true
                require(returnType == ComponentName::class.java && !Modifier.isStatic(modifiers))
            }
        }
        val hook = object : XC_MethodHook() {
            override fun afterHookedMethod(param: MethodHookParam) {
                if (param.hasThrowable()) return
                chosen[categoryId.getInt(param.args[0])]?.let {
                    param.result = it
                    logOnce("default apps: selected category override applied")
                }
            }
        }
        Registration.install(methods.map { method -> { XposedBridge.hookMethod(method, hook) } }) { it.unhook() }
    }

    // nuz.j is where every car notification enters (centre and heads-up). Only calls, media and navigation get through.
    private fun hookNotifications() {
        val keep = setOf("PENDING_CALL", "ONGOING_CALL", "MEDIA", "NAVIGATION", "NAVIGATION_ALERT")
        val symbols = requireNotNull(profile).appUi
        val notification = XposedHelpers.findClass(symbols.notification, cl)
        val type = notification.getDeclaredField("x").apply { isAccessible = true }
        require(type.type.isEnum)
        val names = requireNotNull(type.type.enumConstants).map { (it as Enum<*>).name }.toSet()
        require(names.containsAll(keep)) { "Missing required notification categories" }
        val method = XposedHelpers.findClass(symbols.notifications, cl).getDeclaredMethod("j",
            String::class.java, Long::class.javaPrimitiveType, notification).apply { isAccessible = true }
        require(method.returnType == Void.TYPE)
        Registration.install(listOf({ XposedBridge.hookMethod(method,
            object : XC_MethodHook() {
                override fun beforeHookedMethod(param: MethodHookParam) {
                    val category = type.get(param.args[2]) as Enum<*>
                    if (category.name !in keep) {
                        param.result = null
                        logOnce("notifications: suppressed ${category.name}")
                    } else logOnce("notifications: allowed ${category.name}")
                }
            }) })) { it.unhook() }
    }

    // Runs in system_server. A preinstalled Android Auto has Google's privileged allowlist and the car projection role,
    // but microG ROMs ship none, and a Play Store copy's projection dies at its car setup's blocked background start.
    // Every permission check ends in one of these two methods, so they answer for what a preinstalled copy gets.
    private fun scheduleSystemAccess(loader: ClassLoader) {
        val ams = XposedHelpers.findClass("com.android.server.am.ActivityManagerService", loader)
        val contextField = XposedHelpers.findField(ams, "mContext").apply { isAccessible = true }
        require(contextField.type == Context::class.java)
        val ready = ams.declaredMethods.filter { it.name == "systemReady" && !Modifier.isAbstract(it.modifiers) }
        require(ready.isNotEmpty())
        require(ready.all { it.returnType == Void.TYPE && !Modifier.isStatic(it.modifiers) })
        val started = java.util.concurrent.atomic.AtomicBoolean(false)
        val hook = object : XC_MethodHook() {
            override fun afterHookedMethod(param: MethodHookParam) {
                if (param.hasThrowable() || !started.compareAndSet(false, true)) return
                safely("system access readiness") {
                    val context = contextField.get(param.thisObject) as Context
                    val lock = Any()
                    var activeDigest: String? = null
                    var handles = emptyList<XC_MethodHook.Unhook>()
                    fun update(user: UserHandle) = synchronized(lock) {
                        val digest = try {
                            Compatibility.sha256(File(context.packageManager.getApplicationInfo(GEARHEAD, 0).sourceDir))
                        } catch (failure: Exception) {
                            log("microG system access: APK identity unavailable (${failure.javaClass.simpleName})")
                            null
                        }
                        val supported = digest?.let { Compatibility.select(it)?.supports("microG") } == true
                        if (!supported || digest != activeDigest) {
                            handles.asReversed().forEach { handle ->
                                runCatching { handle.unhook() }.onFailure { log("microG system access: unhook failed: $it") }
                            }
                            handles = emptyList()
                            activeDigest = null
                        }
                        if (!supported) {
                            log("microG system access: unsupported or absent Android Auto APK; no permission hooks")
                            return@synchronized
                        }
                        if (handles.isEmpty()) {
                            handles = hookSystemAccess(loader)
                            activeDigest = digest
                            log("microG system access: exact Android Auto profile accepted")
                        }
                        grantRolePermissions(context, user)
                    }
                    val receiver = object : BroadcastReceiver() {
                        override fun onReceive(c: Context, intent: Intent) {
                            safely("system access package update") {
                                update(UserHandle.getUserHandleForUid(intent.getIntExtra(Intent.EXTRA_UID, 0)))
                            }
                        }
                    }
                    val filter = IntentFilter(Intent.ACTION_PACKAGE_ADDED).apply {
                        addAction(Intent.ACTION_PACKAGE_REPLACED)
                        addAction(Intent.ACTION_PACKAGE_REMOVED)
                        addDataScheme("package")
                        addDataSchemeSpecificPart(GEARHEAD, PatternMatcher.PATTERN_LITERAL)
                    }
                    inheritedMethod(context.javaClass, "registerReceiverForAllUsers", BroadcastReceiver::class.java,
                        IntentFilter::class.java, String::class.java, android.os.Handler::class.java)
                        .invoke(context, receiver, filter, null, null)
                    update(Process.myUserHandle())
                }
            }
        }
        Registration.install(ready.map { method -> { XposedBridge.hookMethod(method, hook) } }) { it.unhook() }
    }

    private fun hookSystemAccess(cl: ClassLoader): List<XC_MethodHook.Unhook> {
        val operations = ArrayList<() -> XC_MethodHook.Unhook>()
        val localServices = XposedHelpers.findClass("com.android.server.LocalServices", cl)
        val pmiClass = XposedHelpers.findClass("android.content.pm.PackageManagerInternal", cl)
        val packageForUid = XposedHelpers.findMethodExact(pmiClass, "getPackage", Int::class.javaPrimitiveType)
        val packageName = inheritedMethod(packageForUid.returnType, "getPackageName")
        require(packageName.returnType == String::class.java)
        val service = inheritedMethod(localServices, "getService", Class::class.java)
        require(Modifier.isStatic(service.modifiers))
        fun isGearhead(uid: Int): Boolean {
            val pmi = service.invoke(null, pmiClass) ?: return false
            val pkg = packageForUid.invoke(pmi, uid) ?: return false
            return packageName.invoke(pkg) == GEARHEAD
        }
        val grant = object : XC_MethodHook() {
            override fun afterHookedMethod(param: MethodHookParam) {
                if (param.hasThrowable()) return
                if (param.result == PackageManager.PERMISSION_GRANTED) return
                if (param.args.none { it is String && it in SYSTEM_GRANTS }) return
                val uid = param.args[0] as? Int
                if (if (uid != null) isGearhead(uid) else GEARHEAD in param.args) {
                    param.result = PackageManager.PERMISSION_GRANTED
                }
            }
        }
        val pms = XposedHelpers.findClass("com.android.server.pm.permission.PermissionManagerService", cl)
        for (name in listOf("checkPermission", "checkUidPermission")) {
            val methods = pms.declaredMethods.filter { it.name == name && !Modifier.isAbstract(it.modifiers) }
            require(methods.isNotEmpty()) { "Missing system permission target $name" }
            for (method in methods) {
                require(method.returnType == Int::class.javaPrimitiveType)
                operations.add { XposedBridge.hookMethod(method, grant) }
            }
        }

        // The car connection registers the car with CompanionDeviceManager, which skips its confirmation dialog only
        // for a holder of the car projection role and then adds the app to that role. The role controller refuses
        // any app that isn't a system app, so make system_server see Android Auto as holder and the add succeed.
        val roleManager = XposedHelpers.findClass("android.app.role.RoleManager", cl)
        val getHolders = inheritedMethod(roleManager, "getRoleHoldersAsUser", String::class.java, UserHandle::class.java)
        require(List::class.java.isAssignableFrom(getHolders.returnType))
        operations.add { XposedBridge.hookMethod(getHolders, object : XC_MethodHook() {
            override fun afterHookedMethod(param: MethodHookParam) {
                val holders = param.result as? List<*> ?: return
                if (param.args[0] == PROJECTION_ROLE && GEARHEAD !in holders) param.result = holders + GEARHEAD
            }
        }) }
        val addHolder = inheritedMethod(roleManager, "addRoleHolderAsUser", String::class.java, String::class.java,
            Int::class.javaPrimitiveType!!, UserHandle::class.java, Executor::class.java, Consumer::class.java)
        require(addHolder.returnType == Void.TYPE)
        operations.add { XposedBridge.hookMethod(addHolder, object : XC_MethodHook() {
            override fun beforeHookedMethod(param: MethodHookParam) {
                if (param.args[0] != PROJECTION_ROLE || param.args[1] != GEARHEAD) return
                @Suppress("UNCHECKED_CAST")
                val callback = param.args[5] as Consumer<Boolean>
                (param.args[4] as Executor).execute { callback.accept(true) }
                param.result = null
            }
        }) }
        log("granting Android Auto its preinstalled system access")
        return Registration.install(operations) { it.unhook() }
    }

    private fun grantRolePermissions(context: Context, user: UserHandle) {
        val pm = context.packageManager
        for (permission in ROLE_RUNTIME_GRANTS) {
            try {
                val flags = XposedHelpers.callMethod(pm, "getPermissionFlags", permission, GEARHEAD, user) as Int
                if (flags and USER_CHOICE_FLAGS != 0) continue
                XposedHelpers.callMethod(pm, "grantRuntimePermission", GEARHEAD, permission, user)
            } catch (_: Throwable) {
                // Not installed for this user, or a permission this version doesn't request
            }
        }
    }

    private fun install(what: String, enabled: Boolean = true, dependencies: List<String> = emptyList(), block: () -> Unit) {
        if (!enabled) {
            hookStates[what] = "disabled"
            return
        }
        val unavailable = Registration.unavailableDependencies(dependencies, hookStates)
        if (unavailable.isNotEmpty()) {
            hookStates[what] = "blocked: ${unavailable.joinToString()}"
            log("$what: unavailable dependencies: ${unavailable.joinToString()}")
            return
        }
        if (profile?.supports(what) != true) {
            hookStates[what] = "unsupported"
            log("$what: unavailable for this build/profile")
            return
        }
        try {
            block()
            hookStates.putIfAbsent(what, "installed")
        } catch (failure: Throwable) {
            hookStates[what] = "failed: ${failure.javaClass.simpleName}: ${failure.message}".take(500)
            log("$what hook failed: $failure")
        }
    }

    private fun safely(what: String, block: () -> Unit) {
        try {
            block()
        } catch (t: Throwable) {
            log("$what hook failed: $t")
        }
    }

    private fun log(msg: String) = XposedBridge.log("AAMods: $msg")

    companion object {
        const val GEARHEAD = "com.google.android.projection.gearhead"
        const val PHONE_SCREEN_SERVER = "com.google.android.projection.gearhead.companion.DeveloperHeadUnitNetworkService"
        const val PHONE_SCREEN_START_MS = 15_000L
        const val DEVELOPER_SERVER_CONNECTION = 3
        const val RAIL_SLOT = "com.google.android.apps.auto.components.system.facetbar.hotseat.RailHotseatItemView"
        private const val NATIVE_RAIL_BUTTON = "com.google.android.apps.auto.components.coolwalk.button.CoolwalkButton"
        private const val NATIVE_FOCUS_WRAPPER = "com.google.android.apps.auto.components.coolwalk.focusring.FocusInterceptor"
        val RAIL_SLOTS = listOf("hotseat_one", "hotseat_two", "hotseat_three", "hotseat_four")
        const val EXTRA_FOR_DASHBOARD = "com.google.android.apps.auto.components.system.dashboard.EXTRA_FOR_DASHBOARD"
        const val APP_LAUNCHER = "com.google.android.projection.gearhead.system.applauncher.GhAppLauncherService"
        const val CAR_REGION_ID = "com.google.android.gms.car.display.CarRegionId"
        const val RECENTS_HOST = "com.google.android.apps.auto.components.hvac.HvacCarActivityService"
        const val MEDIA_HOST = "com.google.android.projection.gearhead.media.MediaService"
        const val TEMPLATE_HOST = "com.google.android.projection.gearhead.apphost.TemplateService"
        const val TEMPLATE_NAV_HOST = "com.google.android.projection.gearhead.apphost.TemplateNavigationService"
        // Android Auto's own screens, which aren't apps the user opened
        val NOT_APPS = setOf(
            APP_LAUNCHER, RECENTS_HOST,
            "com.google.android.apps.auto.components.system.navigation.fallback.NavigationFallbackCarActivityService",
            "com.google.android.projection.gearhead.system.ProjectionTrampolineFallbackService",
        )
        const val EXTRA_RECENTS = "uk.noammm.aamods.RECENTS"
        const val ACTION_CLOSE = "uk.noammm.aamods.CLOSE_CAR_APP"
        const val EXTRA_COMPONENT = "component"
        const val NOT_EXPORTED_PERMISSION = "com.google.android.projection.gearhead.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"
        val RAIL_ICON = android.graphics.Color.rgb(0xE8, 0xEA, 0xED)
        const val ANIMATION_PARAMS = "com.google.android.gms.car.animation.ProjectionWindowAnimationParams"
        const val SYSTEM_FRAMEWORK = "android"
        const val PROJECTION_ROLE = "android.app.role.SYSTEM_AUTOMOTIVE_PROJECTION"
        const val GMS_PACKAGE = "com.google.android.gms"
        // Play Services' log upload services: Clearcut, usage reporting, the older PlayLog, and client telemetry
        // (IClientTelemetryService and its notification and throttling variants). Matched by suffix so the
        // vendor-renamed actions of a renamed microG match too.
        val TELEMETRY_SERVICES = listOf(
            ".clearcut.service.START", ".usagereporting.service.START", ".playlog.service.START",
            ".common.telemetry.service.START", ".common.telemetry.notification.service.START",
            ".common.telemetry.throttling.service.START",
        )
        const val CHIMERA_SCHEME = "chimera-action"
        // Content provider authorities of Play Services, its Services Framework, and the Services Framework's settings
        val GMS_AUTHORITIES = listOf("com.google.android.gms", "com.google.android.gsf", "com.google.settings")
        // SHA-1s of Google signing keys missing from microG's list: Google Maps' second key (APKMirror lists 3891... and
        // 58e1... as Maps signatures; microG has only the first)
        val GOOGLE_KEYS_MICROG_MISSES = setOf("58e1c4133f7441ec3d2c270270a14802da47ba0e")
        const val GMS_GET_TOKEN = "com.google.android.gms.auth.GetToken"
        const val SENSOR_DRIVING_STATUS = 11
        const val PHONE_APPS_FILTER = "CradleFeature__app_launcher_package_list"
        const val FILTER_ALLOW_ALL = 4

        // Periodic timers get a one-day interval rather than 0, which their schedulers would reject.
        // The audio stats collector is only created when its period is above 0 (irk).
        private const val DAY_MS = "86400000"
        // Lighter on the phone: Android Auto's own frame rate limits (FrameRateRestrictions), which it otherwise only
        // uses when the phone is severely hot (thermal status 3) or at 15% battery. Below 20 fps the map moves visibly.
        val LIGHTER_FLAGS = mapOf(
            "FrameRateRestrictions__fps_limit_for_power_normal_display_idle" to "20",
            "FrameRateRestrictions__min_thermal_status_for_frame_rate_restrictions" to "2",
            "FrameRateRestrictions__fps_limit_for_power_low_display_idle" to "15",
            "FrameRateRestrictions__fps_limit_for_power_low_display_interactive" to "30",
            "FrameRateRestrictions__use_power_save_mode_for_battery_level" to "true",
        )
        // The car video sizes (xqd codes) each resolution choice allows, as in Android Auto's own table (ivh)
        private val RESOLUTION_SIZES = mapOf("720p" to setOf(1, 2, 6), "480p" to setOf(1))

        val NO_TELEMETRY_FLAGS = mapOf(
            "Performance__log_to_telemetry" to "false",
            "Performance__reduce_car_activity_logging_enabled" to "true",
            "Telemetry__high_volume_events_sampling_rate" to "0.0",
            "ConnectivityLogging__heartbeat_interval_ms" to DAY_MS,
            "ProjectionWindowManager__composition_to_transport_direct_telemetry_percent" to "0.0",
            "AudioDiagnosticsFeature__audio_stats_logging_period_milliseconds" to "0",
            "VideoDiagnosticsFeature__video_stats_logging_period_ms" to DAY_MS,
            "CarAppLibrary__use_no_op_latency_logger" to "true",
            "ClientAnrs__log_client_anrs" to "false",
            "MapCapabilitiesGating__metadata_logging_enabled" to "false",
        )

        // Google's privapp-permissions allowlist for Android Auto plus the SYSTEM_AUTOMOTIVE_PROJECTION role's
        // signature/internal permissions (Android 15 Pixel image), limited to what Android Auto 17.6 requests.
        // Runtime permissions aren't here: the user grants those, as on any phone.
        val SYSTEM_GRANTS = setOf(
            "ACTIVITY_EMBEDDING", "BLUETOOTH_PRIVILEGED", "CALL_PRIVILEGED", "CHANGE_COMPONENT_ENABLED_STATE",
            "COMPANION_APPROVE_WIFI_CONNECTIONS", "CONTROL_INCALL_EXPERIENCE", "DUMP", "ENTER_CAR_MODE_PRIORITIZED",
            "LOCAL_MAC_ADDRESS", "LOCATION_HARDWARE", "MANAGE_USB", "MODIFY_AUDIO_ROUTING", "MODIFY_DAY_NIGHT_MODE",
            "READ_PRIVILEGED_PHONE_STATE", "REQUEST_COMPANION_SELF_MANAGED", "START_ACTIVITIES_FROM_BACKGROUND",
            "UPDATE_APP_OPS_STATS",
            "ADD_ALWAYS_UNLOCKED_DISPLAY", "ADD_TRUSTED_DISPLAY", "ASSOCIATE_COMPANION_DEVICES", "CAPTURE_SECURE_VIDEO_OUTPUT",
            "CREATE_VIRTUAL_DEVICE", "RECEIVE_SENSITIVE_NOTIFICATIONS", "REQUEST_COMPANION_PROFILE_AUTOMOTIVE_PROJECTION",
            "TOGGLE_AUTOMOTIVE_PROJECTION",
        ).mapTo(HashSet()) { "android.permission.$it" }

        // The same role's runtime permissions: its microphone, location, nearby_devices and notifications sets plus
        // the single ones
        val ROLE_RUNTIME_GRANTS = listOf(
            "RECORD_AUDIO", "ACCESS_COARSE_LOCATION", "ACCESS_FINE_LOCATION", "BLUETOOTH_ADVERTISE", "BLUETOOTH_CONNECT",
            "BLUETOOTH_SCAN", "NEARBY_WIFI_DEVICES", "POST_NOTIFICATIONS", "CALL_PHONE", "READ_CALENDAR",
            "READ_CALL_LOG", "READ_CONTACTS", "READ_PHONE_STATE", "RECEIVE_SMS", "SEND_SMS",
        ).map { "android.permission.$it" }

        // PackageManager.FLAG_PERMISSION_USER_SET, USER_FIXED and POLICY_FIXED (system API, not in the public SDK)
        const val USER_CHOICE_FLAGS = 1 or 2 or 4
    }
}
