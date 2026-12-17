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
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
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
    private var density = 1f
    private val prefs get() = Prefs.open(requireContext()) ?: requireContext().getSharedPreferences(Prefs.FILE, Context.MODE_PRIVATE)
    private fun raw() = prefs.getString(Prefs.FLAGS, "").orEmpty()
    private fun dp(value: Int) = (value * density).toInt()

    override fun onCreateDialog(state: Bundle?): Dialog {
        query = state?.getString("query").orEmpty()
        namespace = state?.getString("namespace") ?: namespace
        savedOnly = state?.getBoolean("savedOnly") ?: false
        val dialog = super.onCreateDialog(state)
        val context = requireContext()
        density = context.resources.displayMetrics.density
        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(12), dp(16), dp(24))
        }
        val heading = TextView(context).apply { setText(R.string.section_flags); textSize = 22f }
        root.addView(heading)
        val showHelp = context.resources.configuration.screenHeightDp >= 480
        val help = TextView(context).apply {
            setText(R.string.flag_panel_help)
            visibility = if (showHelp) View.VISIBLE else View.GONE
        }
        root.addView(help)
        val searchBox = TextInputLayout(context).apply {
            hint = getString(R.string.flag_search)
            endIconMode = TextInputLayout.END_ICON_CLEAR_TEXT
        }
        searchBox.addView(TextInputEditText(context).apply {
            id = R.id.flag_search
            setSingleLine(); setText(query)
            imeOptions = android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH or
                android.view.inputmethod.EditorInfo.IME_FLAG_NO_FULLSCREEN or
                android.view.inputmethod.EditorInfo.IME_FLAG_NO_EXTRACT_UI
            setOnEditorActionListener { view, action, _ ->
                if (action == android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH) {
                    view.context.getSystemService(android.view.inputmethod.InputMethodManager::class.java)
                        ?.hideSoftInputFromWindow(view.windowToken, 0)
                    view.clearFocus()
                    true
                } else false
            }
            doAfterTextChanged {
                query = it.toString()
                // Use the fragment handler, not View.getHandler(), which is null
                // while Android restores text before the input is attached.
                this@FlagPanel.handler.removeCallbacks(filter)
                this@FlagPanel.handler.postDelayed(filter, 150)
            }
        })
        root.addView(searchBox)
        namespaces = Spinner(context)
        val filters = LinearLayout(context)
        root.addView(filters)
        filters.addView(namespaces, LinearLayout.LayoutParams(0, dp(48), 1.15f))
        namespaces.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                namespace = namespaces.selectedItem.toString(); refresh()
            }
        }
        filters.addView(MaterialCheckBox(context).apply {
            setText(R.string.flag_saved_only); isChecked = savedOnly
            setOnCheckedChangeListener { _, checked -> savedOnly = checked; refresh() }
        }, LinearLayout.LayoutParams(0, -2, .85f))
        val actions = LinearLayout(context)
        listOf(R.string.flag_add to { edit(null) }, R.string.flag_refresh to { scan(true) }, R.string.flag_advanced to { rawEditor() }).forEach { (label, action) ->
            actions.addView(MaterialButton(context, null, com.google.android.material.R.attr.materialButtonOutlinedStyle).apply {
                setText(label); setOnClickListener { action() }; insetLeft = 0; insetRight = 0
                setPaddingRelative(dp(8), paddingTop, dp(8), paddingBottom)
                maxLines = 1
            }, LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = dp(4); marginEnd = dp(4) })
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
        var ime = 0
        var shortIme = false
        fun fitKeyboard() {
            if (!isAdded || !root.isLaidOut) return
            val location = IntArray(2)
            root.getLocationOnScreen(location)
            val screenBottom = if (android.os.Build.VERSION.SDK_INT >= 30)
                context.getSystemService(android.view.WindowManager::class.java).currentWindowMetrics.bounds.bottom
            else context.resources.displayMetrics.heightPixels
            // BottomSheetDialog may already resize its content for the IME.
            // Pad only the remaining physical overlap, not the IME a second time.
            val overlap = if (ime > 0) (location[1] + root.height - (screenBottom - ime)).coerceAtLeast(0) else 0
            root.setPadding(dp(16), dp(if (shortIme) 4 else 12), dp(16), dp(if (shortIme) 4 else 24) + overlap)
        }
        root.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> fitKeyboard() }
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            ime = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom
            shortIme = ime > 0 && !showHelp
            heading.visibility = if (ime > 0) View.GONE else View.VISIBLE
            help.visibility = if (ime == 0 && showHelp) View.VISIBLE else View.GONE
            filters.visibility = if (shortIme) View.GONE else View.VISIBLE
            actions.visibility = if (shortIme) View.GONE else View.VISIBLE
            status.visibility = if (shortIme) View.GONE else View.VISIBLE
            view.post { fitKeyboard() }
            insets
        }
        dialog.setContentView(root)
        dialog.setOnShowListener {
            if (!isAdded || isRemoving) return@setOnShowListener
            val sheet = dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
            sheet?.layoutParams = sheet?.layoutParams?.apply { height = (context.resources.displayMetrics.heightPixels * .92).toInt() }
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
        if (!isAdded || !::namespaces.isInitialized) return
        // Keep a restored selection while the asynchronous catalogue is loading.
        val restored = if (namespace == "All namespaces") emptyList() else listOf(namespace)
        val items = listOf("All namespaces") + ((discovered + FlagOverrides.parse(raw()).keys)
            .map { it.substringBefore("__") } + restored).distinct().sorted()
        namespaces.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, items)
        namespaces.setSelection(items.indexOf(namespace).coerceAtLeast(0))
    }
    private fun refresh() {
        if (!isAdded || !::adapter.isInitialized) return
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
                // Cached scans can finish before Dialog.show(), especially on rotation.
                // The views already exist; dropping this callback would leave the
                // progress indicator spinning and discard the restored catalogue.
                if (isAdded && !isRemoving && generation == current) {
                    scanning = false; progress.isVisible = false
                    result.onSuccess { discovered = it; updateNamespaces(); refresh() }
                        .onFailure { discovered = emptySet(); scanNote = getString(R.string.flag_scan_unavailable); updateNamespaces(); refresh() }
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
