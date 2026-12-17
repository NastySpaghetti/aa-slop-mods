package uk.noammm.aamods

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.core.widget.doAfterTextChanged
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.button.MaterialButton
import com.google.android.material.checkbox.MaterialCheckBox
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.util.concurrent.Executors
import java.util.concurrent.Future

class FlagPanel : BottomSheetDialogFragment() {
    private val worker = Executors.newSingleThreadExecutor()
    private val filtering = Executors.newSingleThreadExecutor()
    private val handler = Handler(Looper.getMainLooper())
    private var scan: Future<*>? = null
    private var discovered = emptySet<String>()
    private var query = ""
    private var namespace = "All namespaces"
    private var savedOnly = false
    private var generation = 0
    private var filterGeneration = 0
    private var pendingFilter: Future<*>? = null
    private lateinit var status: TextView
    private lateinit var progress: com.google.android.material.progressindicator.LinearProgressIndicator
    private var scanning = false
    private var scanNote: String? = null
    private lateinit var namespaces: Spinner
    private lateinit var adapter: Rows
    private val prefs get() = Prefs.open(requireContext()) ?: requireContext().getSharedPreferences(Prefs.FILE, Context.MODE_PRIVATE)
    private fun raw() = prefs.getString(Prefs.FLAGS, "").orEmpty()
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    override fun onCreateDialog(state: Bundle?): Dialog {
        query = state?.getString("query").orEmpty()
        namespace = state?.getString("namespace") ?: namespace
        savedOnly = state?.getBoolean("savedOnly") ?: false
        val dialog = super.onCreateDialog(state)
        val context = requireContext()
        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(12), dp(16), dp(24))
        }
        root.addView(TextView(context).apply { setText(R.string.section_flags); textSize = 22f })
        root.addView(TextView(context).apply {
            setText(R.string.flag_panel_help)
            visibility = if (resources.configuration.screenHeightDp < 480) View.GONE else View.VISIBLE
        })
        val searchBox = TextInputLayout(context).apply {
            hint = getString(R.string.flag_search)
            endIconMode = TextInputLayout.END_ICON_CLEAR_TEXT
        }
        searchBox.addView(TextInputEditText(context).apply {
            setSingleLine(); setText(query)
            doAfterTextChanged { query = it.toString(); handler.removeCallbacks(filter); handler.postDelayed(filter, 150) }
        })
        root.addView(searchBox)
        namespaces = Spinner(context)
        root.addView(namespaces)
        namespaces.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                namespace = namespaces.selectedItem.toString(); refresh()
            }
        }
        root.addView(MaterialCheckBox(context).apply {
            setText(R.string.flag_saved_only); isChecked = savedOnly
            setOnCheckedChangeListener { _, checked -> savedOnly = checked; refresh() }
        })
        val actions = LinearLayout(context)
        listOf(R.string.flag_add to { edit(null) }, R.string.flag_refresh to { scan(true) }, R.string.flag_advanced to { rawEditor() }).forEach { (label, action) ->
            actions.addView(MaterialButton(context, null, com.google.android.material.R.attr.materialButtonOutlinedStyle).apply {
                setText(label); setOnClickListener { action() }; insetLeft = 0; insetRight = 0
            }, LinearLayout.LayoutParams(0, -2, 1f))
        }
        root.addView(actions)
        status = TextView(context)
        root.addView(status)
        progress = com.google.android.material.progressindicator.LinearProgressIndicator(context).apply {
            isIndeterminate = true; isVisible = false
        }
        root.addView(progress, LinearLayout.LayoutParams(-1, dp(4)))
        adapter = Rows()
        root.addView(RecyclerView(context).apply { layoutManager = LinearLayoutManager(context); adapter = this@FlagPanel.adapter }, LinearLayout.LayoutParams(-1, 0, 1f))
        dialog.setContentView(root)
        dialog.setOnShowListener {
            val sheet = dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
            sheet?.layoutParams = sheet?.layoutParams?.apply { height = (resources.displayMetrics.heightPixels * .92).toInt() }
            sheet?.let { com.google.android.material.bottomsheet.BottomSheetBehavior.from(it).state = com.google.android.material.bottomsheet.BottomSheetBehavior.STATE_EXPANDED }
        }
        childFragmentManager.setFragmentResultListener("flags-changed", this) { _, _ -> updateNamespaces(); refresh() }
        updateNamespaces(); refresh(); scan()
        return dialog
    }
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("query", query); outState.putString("namespace", namespace); outState.putBoolean("savedOnly", savedOnly)
    }
    private val filter = Runnable { if (isAdded && ::adapter.isInitialized) refresh() }
    private fun updateNamespaces() {
        // Keep a restored selection while the asynchronous catalogue is loading.
        val restored = if (namespace == "All namespaces") emptyList() else listOf(namespace)
        val items = listOf("All namespaces") + ((discovered + FlagOverrides.parse(raw()).keys)
            .map { it.substringBefore("__") } + restored).distinct().sorted()
        namespaces.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, items)
        namespaces.setSelection(items.indexOf(namespace).coerceAtLeast(0))
    }
    private fun refresh() {
        val saved = FlagOverrides.parse(raw())
        val names = if (savedOnly) saved.keys else discovered + saved.keys
        val needle = query.trim().lowercase(java.util.Locale.ROOT)
        val selectedNamespace = namespace
        val discoveredCount = discovered.size
        val current = ++filterGeneration
        pendingFilter?.cancel(true)
        pendingFilter = filtering.submit {
            val results = names.asSequence().filter {
                if (Thread.currentThread().isInterrupted) throw InterruptedException()
                selectedNamespace == "All namespaces" || it.substringBefore("__") == selectedNamespace
            }.filter { needle.isEmpty() || it.lowercase(java.util.Locale.ROOT).contains(needle) || saved[it]?.value?.lowercase(java.util.Locale.ROOT)?.contains(needle) == true }
                .sorted().map { it to saved[it] }.toList()
            handler.post {
                if (isAdded && current == filterGeneration) {
                    adapter.submitList(results)
                    status.text = getString(R.string.flag_counts, results.size, saved.size, discoveredCount) +
                        when {
                            scanning -> "\n" + getString(R.string.flag_scanning)
                            scanNote != null -> "\n" + scanNote
                            results.isEmpty() -> "\n" + getString(R.string.flag_empty)
                            else -> ""
                        }
                }
            }
        }
    }

    private fun scan(force: Boolean = false) {
        scan?.cancel(true)
        val current = ++generation
        scanning = true; scanNote = null; progress.isVisible = true
        status.setText(R.string.flag_scanning)
        val app = requireContext().applicationContext
        scan = worker.submit {
            val result = runCatching { InstalledFlagCatalog.load(app, force) }
            if (!Thread.currentThread().isInterrupted) handler.post {
                if (isAdded && dialog?.isShowing == true && generation == current) {
                    scanning = false; progress.isVisible = false
                    result.onSuccess { discovered = it; updateNamespaces(); refresh() }
                        .onFailure { scanNote = getString(R.string.flag_scan_unavailable); refresh() }
                }
            }
        }
    }
    private fun edit(name: String?) {
        if (childFragmentManager.findFragmentByTag("flag-editor") == null)
            FlagEditor().apply { arguments = Bundle().apply { putString("name", name) } }
                .show(childFragmentManager, "flag-editor")
    }
    private fun rawEditor() {
        if (childFragmentManager.findFragmentByTag("flag-editor") == null)
            FlagEditor().apply { arguments = Bundle().apply { putBoolean("raw", true) } }
                .show(childFragmentManager, "flag-editor")
    }
    override fun onDestroy() {
        generation++; filterGeneration++
        handler.removeCallbacksAndMessages(null); scan?.cancel(true); pendingFilter?.cancel(true)
        worker.shutdownNow(); filtering.shutdownNow(); super.onDestroy()
    }
    private inner class Rows : androidx.recyclerview.widget.ListAdapter<Pair<String, FlagOverrides.Flag?>, Rows.Holder>(
        object : androidx.recyclerview.widget.DiffUtil.ItemCallback<Pair<String, FlagOverrides.Flag?>>() {
            override fun areItemsTheSame(a: Pair<String, FlagOverrides.Flag?>, b: Pair<String, FlagOverrides.Flag?>) = a.first == b.first
            override fun areContentsTheSame(a: Pair<String, FlagOverrides.Flag?>, b: Pair<String, FlagOverrides.Flag?>) = a == b
        }
    ) {
        inner class Holder(val text: TextView) : RecyclerView.ViewHolder(text)
        override fun onCreateViewHolder(parent: ViewGroup, type: Int) = Holder(TextView(parent.context).apply {
            setPadding(dp(8), dp(14), dp(8), dp(14)); minHeight = dp(64)
            layoutParams = RecyclerView.LayoutParams(-1, -2)
        })
        override fun onBindViewHolder(holder: Holder, position: Int) {
            val (name, flag) = getItem(position)
            holder.text.text = "$name\n${flag?.let { (if (it.enabled) "Enabled: " else "Disabled: ") + it.value } ?: "Discovered name · tap to add"}"
            holder.text.setOnClickListener { edit(name) }
        }
    }
}
