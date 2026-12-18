package com.example.androidlab.demo.xmlviews

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.androidlab.R
import com.google.android.material.button.MaterialButton

class LessonItemAdapter(
    private val items: MutableList<String>,
    private val onItemClick: (String) -> Unit,
    private val onDeleteClick: (Int) -> Unit,
) : RecyclerView.Adapter<LessonItemAdapter.ItemViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_recycler_demo, parent, false)
        return ItemViewHolder(view)
    }

    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class ItemViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val title: TextView = view.findViewById(R.id.item_title)
        private val delete: MaterialButton = view.findViewById(R.id.delete_item_button)

        fun bind(item: String) {
            title.text = item
            itemView.setOnClickListener { onItemClick(item) }
            delete.setOnClickListener {
                val currentPosition = bindingAdapterPosition
                if (currentPosition != RecyclerView.NO_POSITION) onDeleteClick(currentPosition)
            }
        }
    }
}
