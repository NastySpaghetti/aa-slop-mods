package uk.noammm.aamods

import java.nio.ByteBuffer
import java.nio.ByteOrder

/** Reads only ASCII candidate names, never executable code or guessed flag defaults. */
object FlagCatalog {
    private val canonical = Regex("[A-Za-z][A-Za-z0-9_]*__[A-Za-z0-9_]+")
    fun names(dex: ByteArray): Set<String> {
        require(dex.size >= 112 && dex.size <= 64 * 1024 * 1024) { "Invalid DEX size" }
        require(String(dex, 0, 4, Charsets.US_ASCII) == "dex\n" && dex[7] == 0.toByte()) { "Unsupported DEX" }
        require(String(dex, 4, 3, Charsets.US_ASCII).toIntOrNull() in 35..40) { "Unsupported DEX version" }
        val buffer = ByteBuffer.wrap(dex).order(ByteOrder.LITTLE_ENDIAN)
        require(buffer.getInt(32) == dex.size && buffer.getInt(36) == 112 && buffer.getInt(40) == 0x12345678) { "Invalid DEX header" }
        val count = buffer.getInt(56)
        val offset = buffer.getInt(60)
        require(count >= 0 && offset >= 112 && offset.toLong() + count.toLong() * 4 <= dex.size) { "Invalid string table" }
        return buildSet {
            repeat(count) { index ->
                if (Thread.currentThread().isInterrupted) throw InterruptedException()
                var cursor = buffer.getInt(offset + index * 4)
                require(cursor in 112 until dex.size) { "Invalid string offset" }
                var ended = false
                var length = 0L
                for (i in 0..4) {
                    require(cursor < dex.size) { "Truncated string length" }
                    val byte = dex[cursor++].toInt() and 255
                    require(i < 4 || byte <= 15) { "Invalid string length" }
                    length = length or ((byte and 127).toLong() shl (i * 7))
                    if (byte and 128 == 0) { ended = true; break }
                }
                require(ended) { "Invalid string length" }
                val start = cursor
                while (cursor < dex.size && dex[cursor] != 0.toByte() && cursor - start <= 512) cursor++
                require(cursor < dex.size || cursor - start > 512) { "Unterminated string" }
                if (cursor < dex.size && dex[cursor] == 0.toByte() && cursor - start <= 512 && length == (cursor - start).toLong()) {
                    val name = String(dex, start, cursor - start, Charsets.US_ASCII)
                    if (canonical.matches(name)) add(name)
                }
                require(size <= 50000) { "Catalogue too large" }
            }
        }
    }
}
