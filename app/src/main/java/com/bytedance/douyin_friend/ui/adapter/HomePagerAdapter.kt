package com.bytedance.douyin_friend.ui.adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.bytedance.douyin_friend.ui.page.FollowersFragment
import com.bytedance.douyin_friend.ui.page.FollowingFragment
import com.bytedance.douyin_friend.ui.page.FriendsFragment
import com.bytedance.douyin_friend.ui.page.MutualFragment

class HomePagerAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {

    override fun getItemCount() = 4

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> MutualFragment()
            1 -> FollowingFragment()
            2 -> FollowersFragment()
            3 -> FriendsFragment()
            else -> FollowingFragment()
        }
    }
}