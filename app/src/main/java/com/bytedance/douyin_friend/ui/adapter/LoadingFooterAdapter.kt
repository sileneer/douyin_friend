package com.bytedance.douyin_friend.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bytedance.douyin_friend.R

/**
 * 底部加载状态适配器
 */
class LoadingFooterAdapter(
    private val onRetryClick: () -> Unit = {}
) : RecyclerView.Adapter<LoadingFooterAdapter.FooterViewHolder>() {

    companion object {
        const val STATE_LOADING = 0      // 加载中
        const val STATE_NO_MORE = 1      // 没有更多
        const val STATE_HIDDEN = 2       // 隐藏
        const val STATE_ERROR = 3        // 加载失败
    }

    private var state = STATE_HIDDEN

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FooterViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_loading_footer, parent, false)
        return FooterViewHolder(view)
    }

    override fun onBindViewHolder(holder: FooterViewHolder, position: Int) {
        holder.bind(state, onRetryClick)
    }

    override fun getItemCount(): Int {
        return if (state == STATE_HIDDEN) 0 else 1
    }

    /**
     * 更新加载状态
     */
    fun updateState(newState: Int) {
        if (state != newState) {
            val oldState = state

            // 优化刷新逻辑
            when {
                oldState == STATE_HIDDEN -> {
                    // 从隐藏到显示
                    state = newState
                    notifyItemInserted(0)
                }
                newState == STATE_HIDDEN -> {
                    // 从显示到隐藏
                    notifyItemRemoved(0)
                    state = newState
                }
                else -> {
                    // 状态改变
                    state = newState
                    notifyItemChanged(0)
                }
            }
        }
    }

    class FooterViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val container: View = itemView.findViewById(R.id.footer_container)
        private val progressBar: ProgressBar = itemView.findViewById(R.id.progress_bar)
        private val textMessage: TextView = itemView.findViewById(R.id.text_message)

        fun bind(state: Int, onRetryClick: () -> Unit) {
            when (state) {
                STATE_LOADING -> {
                    progressBar.visibility = View.VISIBLE
                    textMessage.text = "加载中..."
                    container.isClickable = false
                    container.isFocusable = false
                    container.background = null
                    container.setOnClickListener(null)
                }
                STATE_NO_MORE -> {
                    progressBar.visibility = View.GONE
                    textMessage.text = "没有更多了"
                    container.isClickable = false
                    container.isFocusable = false
                    container.background = null
                    container.setOnClickListener(null)
                }
                STATE_ERROR -> {
                    progressBar.visibility = View.GONE
                    textMessage.text = "加载失败，点击重试"
                    container.isClickable = true
                    container.isFocusable = true
                    val outValue = android.util.TypedValue()
                    container.context.theme.resolveAttribute(
                        android.R.attr.selectableItemBackground,
                        outValue,
                        true
                    )
                    container.setBackgroundResource(outValue.resourceId)
                    container.setOnClickListener {
                        onRetryClick()
                    }
                }
                else -> {

                }
            }
        }
    }
}
