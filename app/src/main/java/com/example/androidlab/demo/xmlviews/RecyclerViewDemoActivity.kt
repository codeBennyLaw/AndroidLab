package com.example.androidlab.demo.xmlviews

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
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
        setContentView(R.layout.activity_recycler_view_demo)
        title = "XML RecyclerView"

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
}
