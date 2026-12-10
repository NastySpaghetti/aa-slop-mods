package uk.noammm.aamods.compat

import java.io.File
import java.security.MessageDigest

// Profiles bind to the exact analyzed base APK. A version family is not a code identity.
enum class FlagValueType { BOOLEAN, LONG, DOUBLE }
data class TypedFlagAccessor(val owner: String, val method: String, val withContext: Boolean, val type: FlagValueType)

data class MethodSymbol(val owner: String, val method: String)
data class ForcedAppsSymbols(
    val packageChecks: List<MethodSymbol>,
    val assistantAvailable: MethodSymbol,
    val launcherCustomizable: MethodSymbol,
)
data class VideoSymbols(val frameRate: MethodSymbol, val configuration: String, val configurationCheck: MethodSymbol)
data class LauncherSymbols(
    val partitionOwner: String, val partitionField: String, val entertainmentCase: Int, val optimizedCase: Int,
    val tabBuilder: String, val projectionApp: String, val appKey: String, val category: String,
)
data class AppValidationSymbols(val validator: String, val category: String, val categorySet: String,
    val resourceValidator: String, val resourceField: String, val allowedMethod: String = "v")
data class AppUiSymbols(
    val density: MethodSymbol, val densityPolicy: String, val grid: String,
    val itemStatus: String, val item: String, val assistant: String, val token: String,
    val immutableList: String, val defaultApps: String, val notifications: String, val notification: String,
)
data class DrivingSymbols(
    val converters: List<MethodSymbol>, val sensorMessage: String, val protoBase: String,
    val registry: String, val drivingMessage: String, val fusion: String, val parking: String,
    val moderator: String, val moderation: String,
    val parseMethod: String = "B",
)
data class ShutdownWorker(val owner: String, val contextField: String, val branchField: String, val branch: Int)
data class ConnectionSymbols(val keyManager: String, val start: String, val callback: String, val usbState: String,
    val shutdownWorker: ShutdownWorker? = null)
data class NavigationSymbols(
    val state: String, val starter: String, val route: String, val token: String,
    val dashboardControllers: List<String>, val mapStartup: String, val appStartup: String,
    val autoplay: String, val autoplayDecision: String, val autoplayResult: String,
    val startupMethod: String = "b", val startupWithToken: Boolean = true,
)
data class RecentsSymbols(
    val rail: String, val railModel: String, val railItem: String, val railCategory: String,
    val recentField: String, val railFactory: String, val emptyItem: MethodSymbol,
    val screen: String, val screenBase: String, val screenIntent: String, val screenView: String, val screenFinish: String,
    val activityManager: String, val displayManager: String, val activity: String,
    val mediaConnection: String, val mediaBundle: Boolean, val mediaState: String, val mediaStatus: String,
    val railBind: String = "m", val railViews: List<String> = listOf("H", "I", "J", "K"),
    val railKeyFactory: MethodSymbol? = null, val railFactoryFlags: Int = 3,
)
data class MicroGSymbols(val availability: String, val verify: MethodSymbol, val verifierContext: String,
    val contextIsObject: Boolean, val result: String, val dynamitePermission: String = "h")
data class FlagSymbols(
    val owner: String,
    val read: String,
    val readWithContext: String,
    val packageFilter: String,
    val typedAccessors: List<TypedFlagAccessor> = emptyList(),
)

data class CompatibilityProfile(
    val id: String,
    val versionCode: Long,
    val baseSha256: String,
    val flags: FlagSymbols,
    val migratedFeatures: Set<String>?,
    val forcedApps: ForcedAppsSymbols,
    val video: VideoSymbols,
    val launcher: LauncherSymbols,
    val appUi: AppUiSymbols,
    val connection: ConnectionSymbols,
    val navigation: NavigationSymbols,
    val recents: RecentsSymbols,
    val microG: MicroGSymbols,
    val appValidation: AppValidationSymbols? = null,
    val driving: DrivingSymbols? = null,
) {
    fun supports(feature: String) = migratedFeatures == null || feature in migratedFeatures
}

object Compatibility {
    val profiles = listOf(
        CompatibilityProfile(
            "17.6.663454-arm64-api32", 176663454,
            "fc9109c7c174da43576b60113cfeb72245fd10d4410f7271564c1d7f5daed4fc",
            FlagSymbols("wck", "fE", "fF", "absk"), null,
            ForcedAppsSymbols(listOf(MethodSymbol("lfp", "b"), MethodSymbol("sfo", "a")),
                MethodSymbol("jrl", "b"), MethodSymbol("nsn", "k")),
            VideoSymbols(MethodSymbol("ivf", "a"), "xqe", MethodSymbol("ivn", "B")),
            LauncherSymbols("mcz", "a", 9, 10, "gnc", "mqj", "mqi", "mqg"),
            AppUiSymbols(MethodSymbol("fyq", "e"), "jkr", "mqs", "mre", "mrd", "mqv", "qsh",
                "ygw", "qji", "nuz", "nvh"),
            ConnectionSymbols("rvx", "jqk", "rxr", "shi"),
            NavigationSymbols("mpj", "mpk", "qrh", "qsh", listOf("mun", "muc"), "mqb", "mqe", "lqn", "lqj", "lqk"),
            RecentsSymbols("njv", "nkj", "nne", "nkf", "g", "k", MethodSymbol("kfn", "h"),
                "lgu", "qsk", "q", "w", "ew", "ioh", "inu", "inn", "lns", false, "lnp", "lor"),
            MicroGSymbols("sli", MethodSymbol("slj", "f"), "d", false, "slf"),
        ),
        CompatibilityProfile(
            "18.2.664624-arm64-api32", 182664624,
            "978f5f9a21460646d71abf0415062a15aa3dfcf881465c90b3d1e0eb002c9934",
            FlagSymbols("xgs", "ew", "ex", "acsy", listOf(
                TypedFlagAccessor("xgy", "l", true, FlagValueType.BOOLEAN),
                TypedFlagAccessor("xhe", "l", true, FlagValueType.LONG),
                TypedFlagAccessor("xhc", "k", false, FlagValueType.DOUBLE),
            )), setOf("flags", "telemetry binds", "forced apps", "frame rate", "launcher tabs", "phone app rail", "app allowlist",
                "phone app size", "pinned apps", "assistant tiles", "default apps", "notifications", "lockouts",
                "phone screen", "phone screen on USB changes", "resolution", "open apps", "start on launcher", "recents", "microG"),
            ForcedAppsSymbols(listOf(MethodSymbol("mhq", "b"), MethodSymbol("tiz", "a")),
                MethodSymbol("ksf", "c"), MethodSymbol("ovt", "k")),
            VideoSymbols(MethodSymbol("jtq", "a"), "yrt", MethodSymbol("jty", "E")),
            LauncherSymbols("nfa", "\$cid", 13, 14, "gwf", "nti", "nth", "ntf"),
            AppUiSymbols(MethodSymbol("com.android.appfunctions.schema.devicestate.v1.\$AdjustNumericDeviceStateItemByPercentageParamsFactory", "v"),
                "klj", "nts", "nug", "nuf", "ntx", "rvi", "zis", "rmi", "oyf", "oyq"),
            ConnectionSymbols("szm", "kra", "tbg", "tku", ShutdownWorker("xzi", "a", "\$cid", 7)),
            NavigationSymbols("nsj", "nsk", "rue", "rvi", listOf("nxu", "nxk"), "nta", "ntd", "msg", "msc", "msd"),
            RecentsSymbols("onm", "ona", "oqj", "omw", "f", "m", MethodSymbol("dro", "s"),
                "miu", "rvl", "s", "x", "di", "jmd", "jlp", "jlj", "mpl", true, "mpi", "mql"),
            MicroGSymbols("toy", MethodSymbol("toz", "d"), "c", true, "tov"),
            AppValidationSymbols("jwz", "rtb", "zjt", "jwr", "r"),
            DrivingSymbols(listOf(MethodSymbol("rwg", "n"),
                MethodSymbol("com.android.appfunctions.schema.devicestate.v1.\$AdjustNumericDeviceStateItemByPercentageParamsFactory", "x")),
                "acqn", "acpm", "acpa", "yls", "mkx", "mlb", "nbp", "nbo"),
        ),
    ).let { stable ->
        // The beta is an independent exact artifact; every obfuscated symbol group
        // below is explicit so it cannot silently inherit a stable build's mapping.
        stable + stable.last().copy(
            id = "18.3.165004-daily-arm64-api32", versionCode = 183165004,
            baseSha256 = "b74c3ca57ef47814d9d5f8206a4b5c2eba1603e39b4745e389c87b95cfb2b86e",
            flags = FlagSymbols("xub", "ev", "ew", "adhb", listOf(
                TypedFlagAccessor("xug", "m", true, FlagValueType.BOOLEAN),
                TypedFlagAccessor("xum", "m", true, FlagValueType.LONG),
                TypedFlagAccessor("xuk", "l", false, FlagValueType.DOUBLE),
            )),
            migratedFeatures = setOf("flags", "telemetry binds", "forced apps", "frame rate", "launcher tabs",
                "phone app rail", "app allowlist", "phone app size", "pinned apps", "assistant tiles",
                "default apps", "notifications", "lockouts", "phone screen", "phone screen on USB changes",
                "resolution", "microG", "open apps", "start on launcher", "recents"),
            forcedApps = ForcedAppsSymbols(listOf(MethodSymbol("mtj", "b"), MethodSymbol("twt", "a")),
                MethodSymbol("ldt", "c"), MethodSymbol("pjg", "m")),
            video = VideoSymbols(MethodSymbol("keo", "a"), "zfi", MethodSymbol("kew", "E")),
            launcher = LauncherSymbols("nqk", "\$cid", 14, 15, "hdc", "off", "ofe", "ofc"),
            appUi = AppUiSymbols(MethodSymbol("ktp", "p"), "kwr", "ofo", "ogc", "ogb", "oft", "siw",
                "zws", "rzv", "plt", "pme"),
            connection = ConnectionSymbols("tng", "lco", "tpb", "tyn", ShutdownWorker("ynp", "a", "\$cid", 2)),
            navigation = NavigationSymbols("oeg", "oeh", "shu", "siw", listOf("okm", "ojz"),
                "oex", "ofa", "neb", "ndx", "ndy", "c", false),
            recents = RecentsSymbols("pba", "paq", "pdz", "pal", "f", "m", MethodSymbol("pdx", "e"),
                "mun", "siz", "s", "x", "di", "jwz", "jwl", "jwe", "nbe", true, "nba", "ncd",
                "l", listOf("G", "H", "I", "J"), MethodSymbol("ofe", "c"), 4),
            microG = MicroGSymbols("ucq", MethodSymbol("ucr", "d"), "c", true, "ucn", "j"),
            appValidation = AppValidationSymbols("khx", "sgq", "zxu", "kho", "t", "t"),
            driving = DrivingSymbols(listOf(MethodSymbol("sju", "n"), MethodSymbol("ktp", "r")),
                "adet", "addr", "addf", "yzh", "mwp", "mwt", "nni", "nnh", "A"),
        )
    }

    fun select(baseSha256: String) = profiles.singleOrNull { it.baseSha256 == baseSha256 }

    fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().buffered().use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it.toInt() and 0xff) }
    }
}
