package uk.noammm.aamods

/** Editing never normalizes unrelated lines: legacy comments and unknown values survive. */
object FlagOverrides {
    private const val DISABLED = "# @aa-mods-disabled "
    data class Flag(val name: String, val value: String, val enabled: Boolean)
    fun parse(text: String): Map<String, Flag> = buildMap {
        text.lineSequence().forEach { line ->
            val trimmed = line.trim()
            val disabled = trimmed.startsWith(DISABLED)
            val record = if (disabled) trimmed.removePrefix(DISABLED) else trimmed
            if (record.isNotEmpty() && !record.startsWith('#') && '=' in record) {
                val name = record.substringBefore('=').trim()
                // Disabled records are comments to the hook. An active record always wins.
                if (!disabled || get(name)?.enabled != true)
                    put(name, Flag(name, record.substringAfter('=').trim(), !disabled))
            }
        }
    }
    fun validName(name: String) = name.isNotEmpty() && name.length <= 512 &&
        name.none { it.isWhitespace() || it.isISOControl() || it == '=' || it == '#' }
    fun validValue(value: String, format: String): Boolean = !value.contains('\n') && !value.contains('\r') && when (format) {
        "Boolean" -> value.toBooleanStrictOrNull() != null
        "Integer" -> value.toLongOrNull() != null
        "Decimal" -> value.toDoubleOrNull()?.isFinite() == true
        else -> true
    }
    fun replace(text: String, name: String, flag: Flag?): String {
        val kept = (if (text.isEmpty()) emptyList() else text.lines()).filterNot { line ->
            val record = line.trim().removePrefix(DISABLED)
            !record.startsWith('#') && '=' in record && record.substringBefore('=').trim() == name
        }.toMutableList()
        if (flag != null) {
            require(validName(name))
            require(flag.name == name && validValue(flag.value, "Text"))
            kept.add((if (flag.enabled) "" else DISABLED) + name + "=" + flag.value)
        }
        return kept.joinToString("\n")
    }
}
