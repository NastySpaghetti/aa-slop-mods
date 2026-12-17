package uk.noammm.aamods

import android.content.Context
import android.util.AtomicFile
import java.io.File
import java.security.MessageDigest
import java.util.zip.ZipFile

/** Package-private cache contains names only; package changes invalidate it automatically. */
internal object InstalledFlagCatalog {
    private const val PACKAGE = "com.google.android.projection.gearhead"
    private fun identity(context: Context): Pair<String, List<String>> {
        val info = context.packageManager.getPackageInfo(PACKAGE, 0)
        val application = requireNotNull(info.applicationInfo)
        val paths = listOf(application.sourceDir) + application.splitSourceDirs.orEmpty().sorted()
        val material = "${androidx.core.content.pm.PackageInfoCompat.getLongVersionCode(info)}:${info.lastUpdateTime}:" + paths.joinToString("|") {
            val file = File(it); "$it:${file.length()}:${file.lastModified()}"
        }
        val digest = MessageDigest.getInstance("SHA-256").digest(material.toByteArray()).joinToString("") { "%02x".format(it) }
        return digest to paths
    }
    fun load(context: Context, force: Boolean): Set<String> {
        val (key, paths) = identity(context)
        val cache = AtomicFile(File(context.cacheDir, "flag-catalog-v1.txt"))
        if (!force) runCatching {
            cache.openRead().bufferedReader().use { reader ->
                if (reader.readLine() == key) {
                    val names = reader.lineSequence().take(50001).toSet()
                    if (names.size <= 50000 && names.all { FlagOverrides.validName(it) } && identity(context).first == key)
                        return names
                }
            }
        }
        val names = sortedSetOf<String>()
        var total = 0L
        var dexCount = 0
        paths.forEach { path -> ZipFile(path).use { zip ->
            zip.entries().asSequence().filter { Regex("classes[0-9]*\\.dex").matches(it.name) }.forEach { entry ->
                require(++dexCount <= 32 && entry.size in 112..67108864) { "DEX scan limit exceeded" }
                total += entry.size; require(total <= 201326592) { "APK scan limit exceeded" }
                val bytes = zip.getInputStream(entry).use { input ->
                    val output = java.io.ByteArrayOutputStream(entry.size.toInt())
                    val buffer = ByteArray(16384)
                    while (true) {
                        if (Thread.currentThread().isInterrupted) throw InterruptedException()
                        val count = input.read(buffer); if (count < 0) break
                        require(output.size().toLong() + count <= entry.size)
                        output.write(buffer, 0, count)
                    }
                    output.toByteArray()
                }
                names.addAll(FlagCatalog.names(bytes)); require(names.size <= 50000)
            }
        } }
        require(dexCount > 0) { "No standard DEX files found" }
        check(identity(context).first == key) { "Android Auto changed during scan; refresh to retry" }
        if (Thread.currentThread().isInterrupted) throw InterruptedException()
        var stream: java.io.FileOutputStream? = null
        try {
            stream = cache.startWrite()
            stream.write((key + "\n" + names.joinToString("\n")).toByteArray())
            cache.finishWrite(stream)
        } catch (_: java.io.IOException) { cache.failWrite(stream) }
        return names
    }
}
