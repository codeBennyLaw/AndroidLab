package com.example.androidlab.demo.xmlviews

import android.os.Bundle
import android.view.View
import android.widget.Toast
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
        val initialLeft = root.paddingLeft
        val initialTop = root.paddingTop
        val initialRight = root.paddingRight
        val initialBottom = root.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val safe = insets.getInsets(WindowInsetsCompat.Type.systemBars() or
                WindowInsetsCompat.Type.displayCutout() or WindowInsetsCompat.Type.ime())
            view.setPadding(initialLeft + safe.left, initialTop + safe.top,
                initialRight + safe.right, initialBottom + safe.bottom)
            insets
        }
        ViewCompat.requestApplyInsets(root)
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                (application as AndroidLabApplication).container.repository.themeMode.collect { mode ->
                    delegate.localNightMode = when (mode) {
                        ThemeMode.SYSTEM -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
                        ThemeMode.LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
                        ThemeMode.DARK -> AppCompatDelegate.MODE_NIGHT_YES
                    }
                    val dark = when (mode) {
                        ThemeMode.DARK -> true
                        ThemeMode.LIGHT -> false
                        ThemeMode.SYSTEM -> resources.configuration.uiMode and
                            android.content.res.Configuration.UI_MODE_NIGHT_MASK == android.content.res.Configuration.UI_MODE_NIGHT_YES
                    }
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT) { dark },
                        navigationBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT) { dark },
                    )
                }
            }
        }

        val input = findViewById<TextInputEditText>(R.id.item_input)
        val recyclerView = findViewById<RecyclerView>(R.id.item_list)
        adapter = LessonItemAdapter(
            items = items,
            onItemClick = { item ->
                Toast.makeText(this, "点击了：$item", Toast.LENGTH_SHORT).show()
            },
            onDeleteClick = { position ->
                items.removeAt(position)
                adapter.notifyItemRemoved(position)
            },
        )
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        findViewById<MaterialButton>(R.id.add_item_button).setOnClickListener {
            val value = input.text?.toString()?.trim().orEmpty()
            if (value.isBlank()) {
                input.error = "请输入一项内容"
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
