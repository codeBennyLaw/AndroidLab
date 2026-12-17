package com.example.androidlab.demo.xmlviews

import android.os.Bundle
import android.view.View
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.flow.distinctUntilChanged
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.Lifecycle
import androidx.appcompat.app.AppCompatDelegate
import com.example.androidlab.AndroidLabApplication
import com.example.androidlab.data.ThemeMode
import com.google.android.material.appbar.MaterialToolbar
import kotlinx.coroutines.launch
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.androidlab.R
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class RecyclerViewDemoActivity : AppCompatActivity() {
    private val items = mutableListOf("ViewHolder 负责一行", "Adapter 绑定数据", "RecyclerView 负责复用")
    private lateinit var adapter: LessonItemAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_recycler_view_demo)
        savedInstanceState?.getStringArrayList(ITEMS_KEY)?.let { restored ->
            items.clear()
            items.addAll(restored)
        }
        findViewById<MaterialToolbar>(R.id.xml_toolbar).setNavigationOnClickListener { finish() }
        val root = findViewById<View>(R.id.xml_demo_root)
        val appBar = findViewById<View>(R.id.xml_app_bar)
        val list = findViewById<RecyclerView>(R.id.item_list)
        val baseBottom = list.paddingBottom
        fun applyListInsets(insets: WindowInsetsCompat) {
            val bottom = insets.getInsets(WindowInsetsCompat.Type.navigationBars() or WindowInsetsCompat.Type.ime()).bottom
            list.setPadding(list.paddingLeft, list.paddingTop, list.paddingRight, baseBottom + bottom)
        }
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val sides = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            view.setPadding(sides.left, 0, sides.right, 0)
            appBar.setPadding(0, sides.top, 0, 0)
            applyListInsets(insets)
            insets
        }
        ViewCompat.setWindowInsetsAnimationCallback(root, object : androidx.core.view.WindowInsetsAnimationCompat.Callback(DISPATCH_MODE_CONTINUE_ON_SUBTREE) {
            override fun onProgress(insets: WindowInsetsCompat, runningAnimations: MutableList<androidx.core.view.WindowInsetsAnimationCompat>): WindowInsetsCompat {
                applyListInsets(insets)
                return insets
            }
        })
        ViewCompat.requestApplyInsets(root)
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                (application as AndroidLabApplication).container.repository.themeMode.distinctUntilChanged().collect { mode ->
                    val target = when (mode) {
                        ThemeMode.SYSTEM -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
                        ThemeMode.LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
                        ThemeMode.DARK -> AppCompatDelegate.MODE_NIGHT_YES
                    }
                    if (delegate.localNightMode != target) delegate.localNightMode = target
                    val dark = when (mode) {
                        ThemeMode.DARK -> true
                        ThemeMode.LIGHT -> false
                        ThemeMode.SYSTEM -> resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK == android.content.res.Configuration.UI_MODE_NIGHT_YES
                    }
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT) { dark },
                        navigationBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT) { dark })
                    if (android.os.Build.VERSION.SDK_INT >= 29) window.isNavigationBarContrastEnforced = false
                }
            }
        }

        fun message(text: String, duration: Int): Snackbar {
            val bar = Snackbar.make(root, text, duration).setGestureInsetBottomIgnored(true)
            val margins = bar.view.layoutParams as android.view.ViewGroup.MarginLayoutParams
            val baseMargin = margins.bottomMargin
            // Replace the default nav-only inset listener: account for IME without counting nav twice.
            ViewCompat.setOnApplyWindowInsetsListener(bar.view) { view, insets ->
                val bottom = insets.getInsets(WindowInsetsCompat.Type.navigationBars() or WindowInsetsCompat.Type.ime()).bottom
                val params = view.layoutParams as android.view.ViewGroup.MarginLayoutParams
                if (params.bottomMargin != baseMargin + bottom) {
                    params.bottomMargin = baseMargin + bottom
                    view.layoutParams = params
                }
                insets
            }
            return bar
        }
        val input = findViewById<TextInputEditText>(R.id.item_input)
        val recyclerView = list
        adapter = LessonItemAdapter(
            items = items,
            onItemClick = { item ->
                message(getString(R.string.xml_clicked, item), Snackbar.LENGTH_SHORT).show()
            },
            onDeleteClick = { position ->
                val removed = items.removeAt(position)
                adapter.notifyItemRemoved(position)
                root.performHapticFeedback(android.view.HapticFeedbackConstants.CONTEXT_CLICK)
                message(getString(R.string.xml_deleted, removed), Snackbar.LENGTH_LONG)
                    .setAction(R.string.undo) {
                        val restoredPosition = position.coerceAtMost(items.size)
                        items.add(restoredPosition, removed)
                        adapter.notifyItemInserted(restoredPosition)
                        root.performHapticFeedback(android.view.HapticFeedbackConstants.CONTEXT_CLICK)
                    }.show()
            },
        )
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        findViewById<MaterialButton>(R.id.add_item_button).setOnClickListener {
            val value = input.text?.toString()?.trim().orEmpty()
            if (value.isBlank()) {
                input.error = getString(R.string.xml_input_error)
                return@setOnClickListener
            }
            items.add(value)
            adapter.notifyItemInserted(items.lastIndex)
            input.text?.clear()
            recyclerView.smoothScrollToPosition(items.lastIndex)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putStringArrayList(ITEMS_KEY, ArrayList(items))
        super.onSaveInstanceState(outState)
    }

    private companion object { const val ITEMS_KEY = "demo-items" }
}
