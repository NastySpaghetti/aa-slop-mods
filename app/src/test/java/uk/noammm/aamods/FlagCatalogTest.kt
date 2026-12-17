package uk.noammm.aamods

import java.nio.ByteBuffer
import java.nio.ByteOrder
import org.junit.Assert.*
import org.junit.Test

class FlagCatalogTest {
    private fun dex(vararg strings: String): ByteArray {
        val contents = strings.map { byteArrayOf(it.length.toByte()) + it.toByteArray() + byteArrayOf(0) }
        val bytes = ByteArray(112 + strings.size * 4 + contents.sumOf { it.size })
        "dex\n039\u0000".toByteArray().copyInto(bytes)
        val buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        buffer.putInt(32, bytes.size); buffer.putInt(36, 112); buffer.putInt(40, 0x12345678)
        buffer.putInt(56, strings.size); buffer.putInt(60, 112)
        var cursor = 112 + strings.size * 4
        contents.forEachIndexed { index, value -> buffer.putInt(112 + index * 4, cursor); value.copyInto(bytes, cursor); cursor += value.size }
        return bytes
    }
    @Test fun extractsOnlyCanonicalNamesAndDeduplicates() {
        assertEquals(setOf("Flag__first", "Other__second_2"), FlagCatalog.names(dex("hello", "Flag__first", "Flag__first", "Other__second_2", "a b__c", "https://example.test")))
    }
    @Test fun rejectsMalformedHeadersAndTables() {
        listOf<(ByteBuffer) -> Unit>(
            { it.putInt(32, 1) }, { it.putInt(36, 1) }, { it.putInt(40, 0) },
            { it.putInt(56, Int.MAX_VALUE) }, { it.putInt(60, -1) }, { it.putInt(112, Int.MAX_VALUE) },
        ).forEach { mutate ->
            val bytes = dex("Flag__a"); mutate(ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN))
            assertThrows(IllegalArgumentException::class.java) { FlagCatalog.names(bytes) }
        }
        assertThrows(IllegalArgumentException::class.java) { FlagCatalog.names(ByteArray(8)) }
        val version = dex("Flag__a"); version[4] = '9'.code.toByte()
        assertThrows(IllegalArgumentException::class.java) { FlagCatalog.names(version) }
    }
    @Test fun rejectsUnterminatedLength() {
        val bytes = dex("Flag__a")
        for (index in 116..120) bytes[index] = 128.toByte()
        assertThrows(IllegalArgumentException::class.java) { FlagCatalog.names(bytes) }
    }
    @Test fun skipsInconsistentAsciiLengthAndRejectsMissingTerminator() {
        val mismatched = dex("Flag__a"); mismatched[116] = 1
        assertTrue(FlagCatalog.names(mismatched).isEmpty())
        val truncated = dex("Flag__a"); truncated[truncated.lastIndex] = 65
        assertThrows(IllegalArgumentException::class.java) { FlagCatalog.names(truncated) }
    }
}
