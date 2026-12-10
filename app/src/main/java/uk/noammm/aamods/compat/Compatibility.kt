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
        ),
        CompatibilityProfile(
            "18.2.664624-arm64-api32", 182664624,
            "978f5f9a21460646d71abf0415062a15aa3dfcf881465c90b3d1e0eb002c9934",
            FlagSymbols("xgs", "ew", "ex", "acsy", listOf(
                TypedFlagAccessor("xgy", "l", true, FlagValueType.BOOLEAN),
                TypedFlagAccessor("xhe", "l", true, FlagValueType.LONG),
                TypedFlagAccessor("xhc", "k", false, FlagValueType.DOUBLE),
            )), setOf("flags", "telemetry binds", "forced apps"),
            ForcedAppsSymbols(listOf(MethodSymbol("mhq", "b"), MethodSymbol("tiz", "a")),
                MethodSymbol("ksf", "c"), MethodSymbol("ovt", "k")),
        ),
    )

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
