package com.bytedance.douyin_friend.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bytedance.douyin_friend.R

class FollowHeaderAdapter(
    private val onSortChanged: (Int) -> Unit
) : RecyclerView.Adapter<FollowHeaderAdapter.HeaderViewHolder>() {

    private var count: Int = 0
    private var currentSortType: Int = 0

    fun updateCount(newCount: Int) {
        count = newCount
        notifyItemChanged(0)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HeaderViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_follow_header, parent, false)
        return HeaderViewHolder(view)
    }

    override fun onBindViewHolder(holder: HeaderViewHolder, position: Int) {
        holder.bind(count, currentSortType)
    }

    override fun getItemCount(): Int = 1

    inner class HeaderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textFollowCount: TextView = itemView.findViewById(R.id.text_follow_count)
        private val spinnerSort: Spinner = itemView.findViewById(R.id.spinner_sort)
        private var isInitializing = true

        init {
            // Setup spinner
            ArrayAdapter.createFromResource(
                itemView.context,
                R.array.sort_options,
                R.layout.spinner_item_sort
            ).also { adapter ->
                adapter.setDropDownViewResource(R.layout.spinner_dropdown_item_sort)
                this.spinnerSort.adapter = adapter
            }

            spinnerSort.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                    if (!isInitializing) {
                        currentSortType = position
                        onSortChanged(position)
                    }
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {

                }
            }
        }

        fun bind(count: Int, sortType: Int) {
            textFollowCount.text = itemView.context.getString(R.string.my_following_count, count)

            // Restore spinner selection without triggering callback
            isInitializing = true
            spinnerSort.setSelection(sortType)
            isInitializing = false
        }
    }
}
