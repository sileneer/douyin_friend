package com.bytedance.douyin_friend.ui

import android.os.Bundle
import android.widget.ImageButton
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.viewpager2.widget.ViewPager2
import com.bytedance.douyin_friend.ui.adapter.HomePagerAdapter
import com.bytedance.douyin_friend.R
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Handle window insets for the title bar
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.linear_layout_title_bar)) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(
                systemBars.left,
                systemBars.top,  // Add top padding for status bar
                systemBars.right,
                0 // immersive navigation bar
            )
            insets
        }

        val tabLayout = findViewById<TabLayout>(R.id.tab_layout)
        val viewPager = findViewById<ViewPager2>(R.id.view_pager)

        viewPager.adapter = HomePagerAdapter(this)

        TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            tab.text = when (position) {
                0 -> getString(R.string.tab_mutual)
                1 -> getString(R.string.tab_following)
                2 -> getString(R.string.tab_followers)
                3 -> getString(R.string.tab_friends)
                else -> ""
            }
        }.attach()

        // default to following tab
        viewPager.setCurrentItem(1, false)

        findViewById<ImageButton>(R.id.button_back).setOnClickListener {
            finish()
        }
    }
}