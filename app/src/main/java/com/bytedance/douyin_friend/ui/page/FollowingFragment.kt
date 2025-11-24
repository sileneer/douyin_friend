package com.bytedance.douyin_friend.ui.page

import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.edit
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import com.bytedance.douyin_friend.R
import com.bytedance.douyin_friend.data.local.AppDatabase
import com.bytedance.douyin_friend.data.model.User
import com.bytedance.douyin_friend.data.repository.UserRepository
import com.bytedance.douyin_friend.databinding.FragmentFollowingBinding
import com.bytedance.douyin_friend.ui.adapter.FollowAdapter
import com.bytedance.douyin_friend.ui.adapter.FollowHeaderAdapter
import com.bytedance.douyin_friend.ui.viewmodel.FollowViewModel
import com.bytedance.douyin_friend.ui.viewmodel.FollowViewModelFactory
import com.google.android.material.bottomsheet.BottomSheetDialog

class FollowingFragment : Fragment() {

    private var _binding: FragmentFollowingBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: FollowViewModel
    private lateinit var adapter: FollowAdapter
    private lateinit var headerAdapter: FollowHeaderAdapter


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFollowingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupViewModel()
        setupRecyclerView()
        observeData()
    }

    private fun observeData() {
        viewModel.followingUsers.observe(viewLifecycleOwner) { users ->

            adapter.submitList(users)

            // default data initialisation only when first launch
            if (users.isEmpty() && !hasInitializedData()) {
                initDefaultData()
                setDataInitialized()
            }

            if (users.isEmpty()) {
                binding.emptyView.visibility = View.VISIBLE
                binding.recyclerView.visibility = View.GONE
            } else {
                binding.emptyView.visibility = View.GONE
                binding.recyclerView.visibility = View.VISIBLE
            }
        }

        viewModel.followingCount.observe(viewLifecycleOwner) { count ->
            headerAdapter.updateCount(count)
        }
    }

    private fun hasInitializedData(): Boolean {
        val prefs = requireContext().getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        return prefs.getBoolean("has_initialised_data", false)
    }

    private fun setDataInitialized() {
        requireContext().getSharedPreferences("app_prefs", Context.MODE_PRIVATE).edit {
                putBoolean("has_initialised_data", true)
            }
    }

    private fun setupViewModel() {
        val database = AppDatabase.getDatabase(requireContext())
        val repository = UserRepository(database.userDao())
        val factory = FollowViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[FollowViewModel::class.java]
    }

    private fun setupRecyclerView() {
        headerAdapter = FollowHeaderAdapter { sortType ->
            viewModel.setSortType(sortType)
        }

        adapter = FollowAdapter(
            onItemClick = { user ->
                Toast.makeText(
                    requireContext(), "点击了: ${user.getDisplayName()}", Toast.LENGTH_SHORT
                ).show()
            },
            onFollowClick = { user ->
                val newFollowingState = !user.isFollowing
                viewModel.toggleFollow(user.userId, newFollowingState)
                val message = if (newFollowingState) "已关注" else "已取消关注"
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
            },
            onAliasClick = { user ->
                showMoreOptionsDialog(user)
            },
        )

        val concatAdapter = ConcatAdapter(headerAdapter, adapter)
        binding.recyclerView.adapter = concatAdapter
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
    }

    private fun initDefaultData() {
        val defaultUsers = listOf(
            User("1", "zhoujielun", "周杰伦", "profile_photos/img-1.png", isFollowing = true),
            User("2", "wangyibo", "王一博", "profile_photos/img-2.png", isFollowing = true),
            User("3", "zhangyixing", "张艺兴", "profile_photos/img-3.png", isFollowing = true),
            User("4", "yifei", "刘亦菲", "profile_photos/img-4.png", isFollowing = true),
            User("5", "yangmi", "杨幂", "profile_photos/img-5.png", isFollowing = true),
            User("6", "dilireba", "迪丽热巴", "profile_photos/img-6.png", isFollowing = true),
            User("7", "zhaoliying", "赵丽颖", "profile_photos/img-7.png", isFollowing = true),
            User("8", "yangzi", "杨紫", "profile_photos/img-8.png", isFollowing = true),
            User("9", "huangxiaoming", "黄晓明", "profile_photos/img-9.png", isFollowing = true),
            User("10", "chenkun", "陈坤", "profile_photos/img-10.png", isFollowing = true),
            User("11", "liyifeng", "李易峰", "profile_photos/img-11.png", isFollowing = true),
            User("12", "williamchan", "陈伟霆", "profile_photos/img-12.png", isFollowing = true),
            User("13", "luhan", "鹿晗", "profile_photos/img-13.png", isFollowing = true),
            User("14", "kriswu", "吴亦凡", "profile_photos/img-14.png", isFollowing = true),
            User("15", "huangzitao", "黄子韬", "profile_photos/img-15.png", isFollowing = true)
        )
        viewModel.initDefaultData(defaultUsers)
    }

    private fun showMoreOptionsDialog(user: User) {
        val dialog = BottomSheetDialog(requireContext())
        val view = layoutInflater.inflate(R.layout.dialog_more_options, null)

        val userAliasTextView = view.findViewById<android.widget.TextView>(R.id.text_user_alias)
        val userNameWhenAliasTextView =
            view.findViewById<android.widget.TextView>(R.id.text_user_name_when_alias)
        val userIdTextView = view.findViewById<android.widget.TextView>(R.id.text_user_id)
        val copyImageView = view.findViewById<android.widget.ImageView>(R.id.image_copy)
        val closeButton = view.findViewById<View>(R.id.button_close)
        val setAliasButton = view.findViewById<View>(R.id.button_set_alias)
        val specialFollowSwitch =
            view.findViewById<androidx.appcompat.widget.SwitchCompat>(R.id.switch_special_follow)
        val unfollowButton = view.findViewById<View>(R.id.button_unfollow)

        // 显示名称 + 抖音号
        userAliasTextView.text = user.getDisplayName()
        userIdTextView.text = "抖音号：${user.username}"

        // 是否显示名字（如果有备注的话）
        if (user.hasAlias()) {
            userNameWhenAliasTextView.visibility = View.VISIBLE
            userNameWhenAliasTextView.text = "名字：${user.nickname} | "
        } else {
            userNameWhenAliasTextView.visibility = View.GONE

        }

        // copy button
        copyImageView.setOnClickListener {
            val clipboard =
                requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("抖音号", user.username)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(requireContext(), "已复制抖音号", Toast.LENGTH_SHORT).show()
        }

        // close button
        closeButton.setOnClickListener {
            dialog.dismiss()
        }

        // switch toggle
        specialFollowSwitch.isChecked = user.isSpecialFollow
        specialFollowSwitch.setOnCheckedChangeListener { _, isChecked ->
            viewModel.toggleSpecialFollow(user.userId, isChecked)
            val message = if (isChecked) "已设为特别关注" else "已取消特别关注"
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
        }

        setAliasButton.setOnClickListener {
            dialog.dismiss()
            showAliasDialog(user)
        }

        unfollowButton.setOnClickListener {
            dialog.dismiss()
            showUnfollowDialog(user)
        }

        dialog.setContentView(view)
        dialog.show()
    }

    private fun showAliasDialog(user: User) {
        val dialog = BottomSheetDialog(requireContext())
        val view = layoutInflater.inflate(R.layout.dialog_alias, null)

        // Find views
        val userNameWhenAliasTextView =
            view.findViewById<android.widget.TextView>(R.id.text_user_name_when_alias)
        val userIdTextView = view.findViewById<android.widget.TextView>(R.id.text_user_id)
        val aliasEditText =
            view.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.edit_alias)
        val closeButton = view.findViewById<View>(R.id.button_close)
        val confirmButton = view.findViewById<View>(R.id.button_confirm)
        val cancelButton = view.findViewById<View>(R.id.button_cancel)

        // Fill user data
        userNameWhenAliasTextView.text = "名字：${user.nickname} | "
        userIdTextView.text = "抖音号：${user.username}"
        aliasEditText.setText(user.alias)

        // Handle close button
        closeButton.setOnClickListener {
            dialog.dismiss()
        }

        // Handle cancel button
        cancelButton.setOnClickListener {
            dialog.dismiss()
        }

        // Handle confirm button
        confirmButton.setOnClickListener {
            val alias = aliasEditText.text.toString().trim()
            viewModel.setAlias(user.userId, alias)
            Toast.makeText(requireContext(), "备注设置成功", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }

        dialog.setContentView(view)
        dialog.show()
    }

    private fun showUnfollowDialog(user: User) {
        AlertDialog.Builder(requireContext()).setTitle("取消关注")
            .setMessage("确定不再关注 ${user.getDisplayName()} 吗？")
            .setPositiveButton("确定") { _, _ ->
                viewModel.unfollowUser(user.userId)
                Toast.makeText(requireContext(), "已取消关注", Toast.LENGTH_SHORT).show()
            }.setNegativeButton("取消", null).show()
    }
}
