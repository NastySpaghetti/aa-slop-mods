package uk.noammm.aamods

import org.junit.Assert.*
import org.junit.Test

class FlagOverridesTest {
    @Test fun firstRecordHasNoArtificialBlankLine() {
        assertEquals("A__b=true", FlagOverrides.replace("", "A__b", FlagOverrides.Flag("A__b", "true", true)))
        assertEquals("", FlagOverrides.replace("=legacy", "", null))
    }
    @Test fun legacySemanticsAndDuplicates() {
        val result = FlagOverrides.parse(" # comment\n Flag__a = first=part \ninvalid\nFlag__a=last\nFlag__empty=\n")
        assertEquals("last", result["Flag__a"]?.value)
        assertEquals("", result["Flag__empty"]?.value)
        assertEquals(2, result.size)
    }
    @Test fun editingPreservesOtherTextAndRemovesEveryDuplicate() {
        val original = "# keep me\nodd legacy line\n A__x = 1\nB__y=a=b\nA__x=2\n# @aa-mods-disabled A__x=3"
        val changed = FlagOverrides.replace(original, "A__x", FlagOverrides.Flag("A__x", "4", false))
        assertEquals("# keep me\nodd legacy line\nB__y=a=b\n# @aa-mods-disabled A__x=4", changed)
        assertEquals(false, FlagOverrides.parse(changed)["A__x"]?.enabled)
        val enabled = FlagOverrides.replace(changed, "A__x", FlagOverrides.Flag("A__x", "4", true))
        assertEquals("4", FlagOverrides.parse(enabled)["A__x"]?.value)
        assertEquals(true, FlagOverrides.parse(enabled)["A__x"]?.enabled)
        assertFalse(FlagOverrides.parse(FlagOverrides.replace(enabled, "A__x", null)).containsKey("A__x"))
    }
    @Test fun disabledCommentsCannotShadowActiveRecords() {
        assertEquals("true", FlagOverrides.parse("A__b=true\n# @aa-mods-disabled A__b=false")["A__b"]?.value)
    }
    @Test fun validatesNamesAndTypedValues() {
        listOf("", "a b", "a=b", "#a", "a\nb", "a".repeat(513)).forEach { assertFalse(it, FlagOverrides.validName(it)) }
        listOf("Flag__name", "namespace.flag:1", "a").forEach { assertTrue(it, FlagOverrides.validName(it)) }
        assertTrue(FlagOverrides.validValue("true", "Boolean"))
        assertFalse(FlagOverrides.validValue("TRUE", "Boolean"))
        assertTrue(FlagOverrides.validValue(Long.MAX_VALUE.toString(), "Integer"))
        assertFalse(FlagOverrides.validValue("9223372036854775808", "Integer"))
        listOf("NaN", "Infinity", "1e9999").forEach { assertFalse(FlagOverrides.validValue(it, "Decimal")) }
        assertTrue(FlagOverrides.validValue("-1.25e2", "Decimal"))
        assertTrue(FlagOverrides.validValue("https://example.test/?a=b", "Text"))
        assertFalse(FlagOverrides.validValue("a\nb", "Text"))
    }
}
