package com.bytedance.douyin_friend.ui.adapter

import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bytedance.douyin_friend.R
import com.bytedance.douyin_friend.data.model.User
import java.io.IOException

class FollowAdapter(
    private val onItemClick: (User) -> Unit,
    private val onFollowClick: (User) -> Unit,
    private val onAliasClick: (User) -> Unit
) : ListAdapter<User, FollowAdapter.FollowViewHolder>(UserDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FollowViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_follow_user, parent, false)
        return FollowViewHolder(view)
    }

    override fun onBindViewHolder(holder: FollowViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    override fun onBindViewHolder(
        holder: FollowViewHolder,
        position: Int,
        payloads: MutableList<Any>
    ) {
        if (payloads.isEmpty()) {
            super.onBindViewHolder(holder, position, payloads)
        } else {
            val user = getItem(position)
            for (payload in payloads) {
                when (payload) {
                    "FOLLOW_STATUS_CHANGED" -> holder.updateFollowButton(user)
                    "ALIAS_CHANGED" -> holder.updateDisplayName(user)
                    "SPECIAL_FOLLOW_CHANGED" -> holder.updateSpecialFollowLabel(user)
                }
            }
        }
    }

    inner class FollowViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val avatarImageView: ImageView = itemView.findViewById(R.id.image_avatar)
        private val displayNameTextView: TextView =
            itemView.findViewById(R.id.text_view_shown_name)
        private val specialFollowTextView: TextView =
            itemView.findViewById(R.id.text_view_special_follow)
        private val followButton: Button = itemView.findViewById(R.id.button_follow)
        private val moreButton: ImageView = itemView.findViewById(R.id.image_more)

        fun bind(user: User) {
            try {
                val inputStream = itemView.context.assets.open(user.avatarUrl)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                avatarImageView.setImageBitmap(bitmap)
                inputStream.close()
            } catch (e: IOException) {
                e.printStackTrace()
                // placeholder if image fails to load
                avatarImageView.setImageResource(android.R.drawable.ic_menu_report_image)
            }
            updateDisplayName(user)
            updateFollowButton(user)
            updateSpecialFollowLabel(user)

            itemView.setOnClickListener {
                val currentUser = getItem(bindingAdapterPosition)
                onItemClick(currentUser)
            }

            followButton.setOnClickListener {
                val currentUser = getItem(bindingAdapterPosition)
                onFollowClick(currentUser)
            }

            moreButton.setOnClickListener {
                val currentUser = getItem(bindingAdapterPosition)
                onAliasClick(currentUser)
            }
        }

        fun updateFollowButton(user: User) {
            if (user.isFollowing) {
                followButton.text = itemView.context.getString(R.string.following)
                followButton.setTextColor(ContextCompat.getColor(itemView.context, android.R.color.black))
                followButton.setBackgroundResource(R.drawable.follow_button_bg)
            } else {
                followButton.text = itemView.context.getString(R.string.to_follow)
                followButton.setTextColor(ContextCompat.getColor(itemView.context, android.R.color.white))
                followButton.setBackgroundResource(R.drawable.to_follow_button_bg)
            }
        }

        fun updateDisplayName(user: User) {
            displayNameTextView.text = user.getDisplayName()
        }

        fun updateSpecialFollowLabel(user: User) {
            specialFollowTextView.visibility = if (user.isSpecialFollow) View.VISIBLE else View.GONE
        }
    }

    class UserDiffCallback : DiffUtil.ItemCallback<User>() {
        override fun areItemsTheSame(oldItem: User, newItem: User): Boolean {
            return oldItem.userId == newItem.userId
        }

        override fun areContentsTheSame(oldItem: User, newItem: User): Boolean {
            return oldItem.username == newItem.username &&
                    oldItem.nickname == newItem.nickname &&
                    oldItem.avatarUrl == newItem.avatarUrl &&
                    oldItem.isFollowing == newItem.isFollowing &&
                    oldItem.isSpecialFollow == newItem.isSpecialFollow &&
                    oldItem.alias == newItem.alias
        }

        override fun getChangePayload(oldItem: User, newItem: User): Any? {
            // for partial binding
            return if (oldItem.isFollowing != newItem.isFollowing) {
                "FOLLOW_STATUS_CHANGED"
            } else if (oldItem.alias != newItem.alias) {
                "ALIAS_CHANGED"
            } else if (oldItem.isSpecialFollow != newItem.isSpecialFollow) {
                "SPECIAL_FOLLOW_CHANGED"
            } else {
                null
            }
        }
    }
}
