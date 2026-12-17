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
    val projectionApp: String, val appKey: String, val category: String,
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
    val shutdownWorker: ShutdownWorker? = null, val duplexController: String, val descriptorBinder: String,
    val additionalKeyManagers: List<String> = emptyList())
data class NavigationSymbols(
    val state: String, val starter: String, val route: String, val token: String,
    val dashboardControllers: List<String>, val mapStartup: String, val appStartup: String,
    val autoplay: String, val autoplayDecision: String, val autoplayResult: String,
    val startupMethod: String = "b", val startupWithToken: Boolean = true,
    val dashboardMethod: String = "p",
)
data class RecentsSymbols(
    val rail: String, val railModel: String, val railItem: String, val railCategory: String,
    val recentField: String, val railFactory: String, val emptyItem: MethodSymbol,
    val screen: String, val screenBase: String, val screenIntent: String, val screenView: String, val screenFinish: String,
    val activityManager: String, val displayManager: String, val activity: String,
    val mediaConnection: String, val mediaBundle: Boolean, val mediaState: String, val mediaStatus: String,
    val railBind: String = "m", val railViews: List<String> = listOf("H", "I", "J", "K"),
    val railKeyFactory: MethodSymbol? = null, val railFactoryFlags: Int = 3,
    val iconPaddingField: String = "i", val mediaComponentField: String = "l",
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
            LauncherSymbols("mqj", "mqi", "mqg"),
            AppUiSymbols(MethodSymbol("fyq", "e"), "jkr", "mqs", "mre", "mrd", "mqv", "qsh",
                "ygw", "qji", "nuz", "nvh"),
            ConnectionSymbols("rvx", "jqk", "rxr", "shi", ShutdownWorker("wuj", "a", "b", 13), "rad", "ral"),
            NavigationSymbols("mpj", "mpk", "qrh", "qsh", listOf("mun", "muc"), "mqb", "mqe", "lqn", "lqj", "lqk"),
            RecentsSymbols("njv", "nkj", "nne", "nkf", "g", "k", MethodSymbol("kfn", "h"),
                "lgu", "qsk", "q", "w", "ew", "ioh", "inu", "inn", "lns", false, "lnp", "lor", iconPaddingField = "u"),
            MicroGSymbols("sli", MethodSymbol("slj", "f"), "d", false, "slf"),
        ),
        CompatibilityProfile(
            "18.2.664624-arm64-api32", 182664624,
            "978f5f9a21460646d71abf0415062a15aa3dfcf881465c90b3d1e0eb002c9934",
            FlagSymbols("xgs", "ew", "ex", "acsy", listOf(
                TypedFlagAccessor("xgy", "l", true, FlagValueType.BOOLEAN),
                TypedFlagAccessor("xhe", "l", true, FlagValueType.LONG),
                TypedFlagAccessor("xhc", "k", false, FlagValueType.DOUBLE),
            )), setOf("flags", "telemetry binds", "forced apps", "frame rate", "phone app rail", "app allowlist",
                "phone app size", "pinned apps", "assistant tiles", "default apps", "notifications", "lockouts",
                "phone screen", "phone screen on USB changes", "resolution", "open apps", "start on launcher", "recents", "microG"),
            ForcedAppsSymbols(listOf(MethodSymbol("mhq", "b"), MethodSymbol("tiz", "a")),
                MethodSymbol("ksf", "c"), MethodSymbol("ovt", "k")),
            VideoSymbols(MethodSymbol("jtq", "a"), "yrt", MethodSymbol("jty", "E")),
            LauncherSymbols("nti", "nth", "ntf"),
            AppUiSymbols(MethodSymbol("com.android.appfunctions.schema.devicestate.v1.\$AdjustNumericDeviceStateItemByPercentageParamsFactory", "v"),
                "klj", "nts", "nug", "nuf", "ntx", "rvi", "zis", "rmi", "oyf", "oyq"),
            ConnectionSymbols("szm", "kra", "tbg", "tku", ShutdownWorker("xzi", "a", "\$cid", 7), "sdh", "sdp"),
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
        // One maintained 18.3 release mapping, bound to the supplied exact base APK.
        // The earlier daily beta is deliberately no longer admitted.
        stable + stable.last().copy(
            id = "18.3.665004-release-arm64-api32", versionCode = 183665004,
            baseSha256 = "9f05c25427842b0aed6527fd5059a87e44e7dff07b25e0fe642d21e37f631b3a",
            flags = FlagSymbols("yce", "eo", "ep", "adod", listOf(
                TypedFlagAccessor("yck", "l", true, FlagValueType.BOOLEAN),
                TypedFlagAccessor("ycq", "l", true, FlagValueType.LONG),
                TypedFlagAccessor("yco", "k", false, FlagValueType.DOUBLE),
            )),
            migratedFeatures = setOf("flags", "telemetry binds", "forced apps", "frame rate",
                "phone app rail", "app allowlist", "phone app size", "pinned apps", "assistant tiles",
                "default apps", "notifications", "lockouts", "phone screen", "phone screen on USB changes",
                "resolution", "microG", "open apps", "start on launcher", "recents"),
            forcedApps = ForcedAppsSymbols(listOf(MethodSymbol("mzn", "b"), MethodSymbol("ued", "a")),
                MethodSymbol("ljj", "c"), MethodSymbol("pqd", "m")),
            video = VideoSymbols(MethodSymbol("kjm", "a"), "znl", MethodSymbol("kju", "F")),
            launcher = LauncherSymbols("oll", "olk", "oli"),
            appUi = AppUiSymbols(MethodSymbol("kxc", "m"), "lca", "olu", "omi", "omh", "olz", "spx",
                "aaez", "sgw", "pss", "ptc"),
            connection = ConnectionSymbols("tup", "lid", "twk", "ufw", ShutdownWorker("yyk", "a", "\$cid", 1), "sxw", "sye", listOf("krb")),
            navigation = NavigationSymbols("okl", "okm", "sou", "spx", listOf("oqk", "opy"),
                "old", "olg", "nkc", "njx", "njy", "c", false, "q"),
            recents = RecentsSymbols("phm", "phc", "pkr", "pgz", "f", "m", MethodSymbol("pkp", "c"),
                "nar", "sqa", "s", "x", "dh", "kca", "kbl", "kbe", "nhh", true, "nhe", "nig",
                "l", listOf("G", "H", "I", "J"), MethodSymbol("olk", "c"), 4, mediaComponentField = "k"),
            microG = MicroGSymbols("uka", MethodSymbol("ukb", "d"), "c", true, "ujx", "j"),
            appValidation = AppValidationSymbols("kmx", "snr", "aaga", "kmm", "t", "t"),
            driving = DrivingSymbols(listOf(MethodSymbol("sqx", "n"), MethodSymbol("kxc", "o")),
                "adlv", "adkt", "adkh", "zhm", "ncs", "ncw", "ntn", "ntm", "A"),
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
