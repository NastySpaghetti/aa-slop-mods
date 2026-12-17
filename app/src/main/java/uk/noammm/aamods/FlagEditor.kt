package uk.noammm.aamods

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.widget.*
import androidx.fragment.app.DialogFragment
import androidx.core.widget.doAfterTextChanged
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

/** Explicit Save only; draft state survives activity recreation. */
class FlagEditor : DialogFragment() {
    private lateinit var key: EditText
    private lateinit var value: EditText
    private lateinit var format: Spinner
    private lateinit var enabled: CheckBox
    private lateinit var booleanValue: Spinner
    private lateinit var keyBox: TextInputLayout
    private lateinit var valueBox: TextInputLayout
    private fun updateSaveEnabled() {
        (dialog as? androidx.appcompat.app.AlertDialog)?.getButton(-1)?.isEnabled =
            format.selectedItemPosition != 1 || booleanValue.selectedItemPosition > 0
    }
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
        box.addView(TextView(context).apply {
            text = if (rawMode) "One per line. Comments begin with #. Saved verbatim; malformed records are ignored by the hook."
                else "Choose a value format. The flag's expected format is unknown."
            setPadding(0, 0, 0, (12 * resources.displayMetrics.density).toInt())
        })
        // Draft fields have one restoration owner. Dialog hierarchy restoration
        // otherwise races the format callback and can reset a Boolean picker
        // before the hidden text field has regained its saved contents.
        key = TextInputEditText(context).apply {
            id = R.id.flag_name; isSaveEnabled = false; hint = "Flag__name"; setSingleLine()
            setText(state?.getString("key") ?: name.orEmpty()); isEnabled = name == null
        }
        value = TextInputEditText(context).apply {
            id = R.id.flag_value; isSaveEnabled = false
            hint = "Override value"
            setText(state?.getString("value") ?: if (rawMode) raw() else current?.value.orEmpty())
            if (rawMode) { minLines = 6; maxLines = 12; gravity = android.view.Gravity.TOP } else setSingleLine()
        }
        format = Spinner(context).apply {
            id = R.id.flag_format; isSaveEnabled = false
            adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, listOf("Text", "Boolean", "Integer", "Decimal"))
            setSelection(state?.getInt("format") ?: 0)
        }
        enabled = CheckBox(context).apply { isSaveEnabled = false; text = "Enabled"; isChecked = state?.getBoolean("enabled") ?: current?.enabled ?: true }
        booleanValue = Spinner(context).apply {
            isSaveEnabled = false
            adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, listOf("Choose true or false", "true", "false"))
            setSelection(state?.getInt("booleanChoice") ?: when (value.text.toString()) { "true" -> 1; "false" -> 2; else -> 0 })
            onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onNothingSelected(parent: AdapterView<*>?) = Unit
                override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                    if (position > 0) value.setText(if (position == 1) "true" else "false")
                    updateSaveEnabled()
                }
            }
        }
        if (rawMode) box.addView(value) else {
            keyBox = TextInputLayout(context).apply { addView(key) }
            box.addView(keyBox)
            box.addView(TextView(context).apply { text = "Value format" })
            box.addView(format)
            valueBox = TextInputLayout(context).apply { addView(value) }
            key.doAfterTextChanged { keyBox.error = null }
            value.doAfterTextChanged { valueBox.error = null }
            box.addView(valueBox)
            val booleanBox = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                addView(TextView(context).apply { text = "Override value" })
                addView(booleanValue)
            }
            box.addView(booleanBox)
            box.addView(enabled)
            var previousFormat = state?.getInt("format") ?: 0
            format.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onNothingSelected(parent: AdapterView<*>?) = Unit
                override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                    if (position == 1 && previousFormat != 1) booleanValue.setSelection(when (value.text.toString()) { "true" -> 1; "false" -> 2; else -> 0 })
                    previousFormat = position
                    valueBox.visibility = if (position == 1) android.view.View.GONE else android.view.View.VISIBLE
                    booleanBox.visibility = if (position == 1) android.view.View.VISIBLE else android.view.View.GONE
                    updateSaveEnabled()
                }
            }
        }
        // AlertDialog's custom panel can otherwise measure a wrapping ScrollView
        // at its full content height and place its actions outside a short window.
        var topInset = 0
        var bottomInset = 0
        val scroll = object : ScrollView(context) {
            override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
                val density = resources.displayMetrics.density
                val wm = context.getSystemService(android.view.WindowManager::class.java)
                var top = topInset
                var bottom = bottomInset
                val height = if (android.os.Build.VERSION.SDK_INT >= 30) {
                    // Use the host window bounds, never this wrapping dialog's
                    // own visible frame: subtracting from that frame repeatedly
                    // shrinks the form on each keyboard layout pass.
                    val metrics = wm.currentWindowMetrics
                    val bars = metrics.windowInsets.getInsets(android.view.WindowInsets.Type.systemBars())
                    top = maxOf(top, bars.top)
                    bottom = maxOf(bottom, bars.bottom, metrics.windowInsets.getInsets(android.view.WindowInsets.Type.ime()).bottom)
                    metrics.bounds.height()
                } else {
                    val metrics = android.util.DisplayMetrics()
                    @Suppress("DEPRECATION")
                    wm.defaultDisplay.getRealMetrics(metrics)
                    metrics.heightPixels
                }
                val available = height - top - bottom
                val cap = (available - 168 * density).toInt().coerceAtLeast((48 * density).toInt())
                val parentCap = if (android.view.View.MeasureSpec.getMode(heightMeasureSpec) == android.view.View.MeasureSpec.UNSPECIFIED)
                    cap else minOf(cap, android.view.View.MeasureSpec.getSize(heightMeasureSpec))
                super.onMeasure(widthMeasureSpec, android.view.View.MeasureSpec.makeMeasureSpec(parentCap, android.view.View.MeasureSpec.AT_MOST))
            }
        }.apply { addView(box) }
        ViewCompat.setOnApplyWindowInsetsListener(scroll) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val bottom = maxOf(bars.bottom, insets.getInsets(WindowInsetsCompat.Type.ime()).bottom)
            if (topInset != bars.top || bottomInset != bottom) {
                topInset = bars.top; bottomInset = bottom
                view.requestLayout()
            }
            insets
        }
        val builder = MaterialAlertDialogBuilder(context).setTitle(if (rawMode) "Raw overrides: name=value" else "Edit flag")
            // Material's h480dp resources reserve 80dp above and below even
            // after the IME reduces the usable height. Keep a modest margin.
            .setBackgroundInsetTop((12 * context.resources.displayMetrics.density).toInt())
            .setBackgroundInsetBottom((12 * context.resources.displayMetrics.density).toInt())
            .setView(scroll).setPositiveButton("Save", null).setNegativeButton("Cancel", null)
        if (!rawMode && current != null) builder.setNeutralButton("Remove") { _, _ -> save(FlagOverrides.replace(raw(), current.name, null)) }
        val dialog = builder.create()
        dialog.window?.let {
            WindowCompat.setDecorFitsSystemWindows(it, true)
            it.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        }
        dialog.setOnShowListener {
            ViewCompat.requestApplyInsets(scroll)
            updateSaveEnabled()
            dialog.getButton(-1).setOnClickListener {
            if (rawMode) { save(value.text.toString()); dismiss(); return@setOnClickListener }
            val flagName = key.text.toString().trim(); val text = value.text.toString().trim()
            when {
                !FlagOverrides.validName(flagName) -> { keyBox.error = "Use a name without spaces, # or = (maximum 512 characters)"; key.requestFocus() }
                !FlagOverrides.validValue(text, format.selectedItem.toString()) -> { valueBox.error = "Invalid ${format.selectedItem} value"; value.requestFocus() }
                name == null && FlagOverrides.parse(raw()).containsKey(flagName) -> { keyBox.error = "Already saved. Edit the existing entry instead."; key.requestFocus() }
                else -> { save(FlagOverrides.replace(raw(), flagName, FlagOverrides.Flag(flagName, text, enabled.isChecked))); dismiss() }
            }
        } }
        return dialog
    }
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("key", key.text.toString()); outState.putString("value", value.text.toString())
        outState.putInt("booleanChoice", booleanValue.selectedItemPosition)
        outState.putInt("format", format.selectedItemPosition); outState.putBoolean("enabled", enabled.isChecked)
    }
}
