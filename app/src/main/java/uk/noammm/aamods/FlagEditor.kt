package uk.noammm.aamods

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.widget.*
import androidx.fragment.app.DialogFragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

/** Explicit Save only; draft state survives activity recreation. */
class FlagEditor : DialogFragment() {
    private lateinit var key: EditText
    private lateinit var value: EditText
    private lateinit var format: Spinner
    private lateinit var enabled: CheckBox
    private val prefs get() = Prefs.open(requireContext()) ?: requireContext().getSharedPreferences(Prefs.FILE, Context.MODE_PRIVATE)
    private fun raw() = prefs.getString(Prefs.FLAGS, "").orEmpty()
    private fun save(text: String) {
        prefs.edit().putString(Prefs.FLAGS, text).apply()
        parentFragmentManager.setFragmentResult("flags-changed", Bundle())
    }
    override fun onCreateDialog(state: Bundle?): Dialog {
        val rawMode = arguments?.getBoolean("raw") == true
        val name = arguments?.getString("name")
        val current = name?.let { FlagOverrides.parse(raw())[it] }
        val context = requireContext()
        val box = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            val padding = (24 * resources.displayMetrics.density).toInt()
            setPadding(padding, 0, padding, 0)
        }
        key = TextInputEditText(context).apply { hint = "Flag__name"; setSingleLine(); setText(state?.getString("key") ?: name.orEmpty()); isEnabled = name == null }
        value = (if (rawMode) TextInputEditText(context) else MaterialAutoCompleteTextView(context)).apply {
            hint = "Override value"
            setText(state?.getString("value") ?: if (rawMode) raw() else current?.value.orEmpty())
            if (rawMode) { minLines = 6; maxLines = 12; gravity = android.view.Gravity.TOP } else setSingleLine()
        }
        format = Spinner(context).apply {
            adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, listOf("Text", "Boolean", "Integer", "Decimal"))
            setSelection(state?.getInt("format") ?: 0)
        }
        enabled = CheckBox(context).apply { text = "Enabled"; isChecked = state?.getBoolean("enabled") ?: current?.enabled ?: true }
        if (rawMode) box.addView(value) else {
            box.addView(TextInputLayout(context).apply { addView(key) })
            box.addView(TextView(context).apply { text = "Value format" })
            box.addView(format)
            val valueBox = TextInputLayout(context).apply { addView(value) }
            box.addView(valueBox)
            box.addView(enabled)
            format.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onNothingSelected(parent: AdapterView<*>?) = Unit
                override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                    val choices = value as MaterialAutoCompleteTextView
                    choices.setAdapter(ArrayAdapter(context, android.R.layout.simple_dropdown_item_1line,
                        if (position == 1) listOf("true", "false") else emptyList()))
                    valueBox.endIconMode = if (position == 1) TextInputLayout.END_ICON_DROPDOWN_MENU else TextInputLayout.END_ICON_NONE
                }
            }
        }
        val builder = MaterialAlertDialogBuilder(context).setTitle(if (rawMode) "Raw overrides: name=value" else "Edit flag")
            .setMessage(if (rawMode) "One per line. Comments begin with #. Saved verbatim; malformed records are ignored by the hook." else "Input format validates your value; the installed flag's runtime type is not inferred.")
            .setView(ScrollView(context).apply { addView(box) }).setPositiveButton("Save", null).setNegativeButton("Cancel", null)
        if (!rawMode && current != null) builder.setNeutralButton("Remove") { _, _ -> save(FlagOverrides.replace(raw(), current.name, null)) }
        val dialog = builder.create()
        dialog.setOnShowListener { dialog.getButton(-1).setOnClickListener {
            if (rawMode) { save(value.text.toString()); dismiss(); return@setOnClickListener }
            val flagName = key.text.toString().trim(); val text = value.text.toString().trim()
            when {
                !FlagOverrides.validName(flagName) -> key.error = "Use a name without spaces, # or = (maximum 512 characters)"
                !FlagOverrides.validValue(text, format.selectedItem.toString()) -> value.error = "Invalid ${format.selectedItem} value"
                name == null && FlagOverrides.parse(raw()).containsKey(flagName) -> key.error = "Already saved. Edit the existing entry instead."
                else -> { save(FlagOverrides.replace(raw(), flagName, FlagOverrides.Flag(flagName, text, enabled.isChecked))); dismiss() }
            }
        } }
        return dialog
    }
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("key", key.text.toString()); outState.putString("value", value.text.toString())
        outState.putInt("format", format.selectedItemPosition); outState.putBoolean("enabled", enabled.isChecked)
    }
}
