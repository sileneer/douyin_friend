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
import androidx.recyclerview.widget.RecyclerView
import com.bytedance.douyin_friend.R
import com.bytedance.douyin_friend.data.local.AppDatabase
import com.bytedance.douyin_friend.data.model.User
import com.bytedance.douyin_friend.data.repository.UserRepository
import com.bytedance.douyin_friend.databinding.FragmentFollowingBinding
import com.bytedance.douyin_friend.ui.adapter.FollowAdapter
import com.bytedance.douyin_friend.ui.adapter.FollowHeaderAdapter
import com.bytedance.douyin_friend.ui.adapter.LoadingFooterAdapter
import com.bytedance.douyin_friend.ui.viewmodel.FollowViewModel
import com.bytedance.douyin_friend.ui.viewmodel.FollowViewModelFactory
import com.bytedance.douyin_friend.utils.ImageLoader
import com.google.android.material.bottomsheet.BottomSheetDialog

/**
 * 关注列表页面
 *
 * 数据流程说明：
 * 1. 首次启动：从服务端加载初始数据（1000个用户），保存到本地数据库
 * 2. 用户编辑（关注/取消关注/备注）：直接更新本地数据库，LiveData 自动刷新 UI
 * 3. 下拉刷新：仅刷新 UI 显示，不重新加载数据（保留用户编辑）
 * 4. 滚动分页：从服务端加载更多数据（如果本地数据不足）
 * 5. 重启 App：从本地数据库恢复数据（包含所有用户编辑）
 *
 * 注意：用户的所有编辑（关注状态、备注等）都会持久化到本地数据库
 */
class FollowingFragment : Fragment() {

    private var _binding: FragmentFollowingBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: FollowViewModel
    private lateinit var adapter: FollowAdapter
    private lateinit var headerAdapter: FollowHeaderAdapter
    private lateinit var footerAdapter: LoadingFooterAdapter
    private var hasError = false

    // cache SharedPreferences instance to improve performance
    private val prefs by lazy {
        requireContext().getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    }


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
        setupSwipeRefresh()
        observeData()
    }

    private fun observeData() {
        viewModel.followingUsers.observe(viewLifecycleOwner) { users ->
            adapter.submitList(users)

            // default data initialisation only when first launch
            if (users.isEmpty() && !hasInitializedData()) {
                loadDataFromNetwork()
                setDataInitialized()
            } else if (users.isNotEmpty() && viewModel.totalFollowingCount.value == 0) {
                val savedTotalCount = getSavedTotalCount()
                if (savedTotalCount > 0) {
                    viewModel.setTotalFollowingCount(savedTotalCount)
                }
            }

            if (users.isEmpty()) {
                binding.emptyView.visibility = View.VISIBLE
                binding.recyclerView.visibility = View.GONE
            } else {
                binding.emptyView.visibility = View.GONE
                binding.recyclerView.visibility = View.VISIBLE
            }
        }

        viewModel.totalFollowingCount.observe(viewLifecycleOwner) { totalCount ->
            headerAdapter.updateCount(totalCount)
            if (totalCount > 0) {
                saveTotalCount(totalCount)
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.loadingIndicator.visibility = if (isLoading) View.VISIBLE else View.GONE
            if (!isLoading) {
                binding.swipeRefresh.isRefreshing = false
            }
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { errorMessage ->
            errorMessage?.let {
                if (it.isNotEmpty()) {
                    hasError = true
                    Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                    footerAdapter.updateState(LoadingFooterAdapter.STATE_ERROR)
                }
            }
        }

        viewModel.paginationState.observe(viewLifecycleOwner) { paginationState ->
            paginationState?.let {
                if (hasError) {
                    hasError = false
                    return@observe
                }

                when {
                    it.isLoading -> {
                        footerAdapter.updateState(LoadingFooterAdapter.STATE_LOADING)
                    }
                    !it.hasMoreData -> {
                        footerAdapter.updateState(LoadingFooterAdapter.STATE_NO_MORE)
                    }
                    else -> {
                        footerAdapter.updateState(LoadingFooterAdapter.STATE_HIDDEN)
                    }
                }
            }
        }
    }

    private fun hasInitializedData(): Boolean {
        return prefs.getBoolean("has_initialised_data", false)
    }

    private fun setDataInitialized() {
        prefs.edit {
            putBoolean("has_initialised_data", true)
        }
    }

    /**
     * 保存服务端总关注数到 SharedPreferences
     */
    private fun saveTotalCount(totalCount: Int) {
        prefs.edit {
            putInt("server_total_following_count", totalCount)
        }
    }

    /**
     * 从 SharedPreferences 读取服务端总关注数
     */
    private fun getSavedTotalCount(): Int {
        return prefs.getInt("server_total_following_count", 0)
    }

    private fun setupViewModel() {
        val database = AppDatabase.getDatabase(requireContext())
        val repository = UserRepository(database.userDao())
        val factory = FollowViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[FollowViewModel::class.java]
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setColorSchemeResources(
            android.R.color.holo_blue_bright,
            android.R.color.holo_green_light,
            android.R.color.holo_orange_light,
            android.R.color.holo_red_light
        )

        binding.swipeRefresh.setOnRefreshListener {
            Toast.makeText(requireContext(), "刷新完成", Toast.LENGTH_SHORT).show()
            binding.swipeRefresh.isRefreshing = false
        }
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

        footerAdapter = LoadingFooterAdapter(
            onRetryClick = {
                viewModel.loadNextPage()
            }
        )

        val concatAdapter = ConcatAdapter(headerAdapter, adapter, footerAdapter)
        val layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = concatAdapter
        binding.recyclerView.layoutManager = layoutManager

        // 性能优化：固定大小，增加缓存
        binding.recyclerView.setHasFixedSize(true)
        binding.recyclerView.setItemViewCacheSize(20)

        // 设置 RecycledViewPool 大小，提升滚动性能
        val recycledViewPool = RecyclerView.RecycledViewPool()
        recycledViewPool.setMaxRecycledViews(0, 20) // viewType 0 的最大缓存数
        binding.recyclerView.setRecycledViewPool(recycledViewPool)

        // 禁用所有 item 动画，防止分页加载时 item 插入到中间
        // 保持列表稳定性，提升用户体验
        binding.recyclerView.itemAnimator?.apply {
            changeDuration = 0
            addDuration = 0
            removeDuration = 0
            moveDuration = 0
        }

        // 实现分页加载和图片加载优化
        binding.recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)

                // 滚动时暂停图片加载，停止时恢复（显著提升滑动流畅度）
                when (newState) {
                    RecyclerView.SCROLL_STATE_IDLE -> {
                        // 停止滑动，恢复图片加载
                        ImageLoader.resumeRequests(requireContext())
                    }
                    RecyclerView.SCROLL_STATE_DRAGGING,
                    RecyclerView.SCROLL_STATE_SETTLING -> {
                        // 正在滑动，暂停图片加载
                        ImageLoader.pauseRequests(requireContext())
                    }
                }
            }

            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)

                val visibleItemCount = layoutManager.childCount
                val totalItemCount = layoutManager.itemCount
                val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()

                // 向下滚动时检查是否需要加载更多
                if (dy > 0) {
                    viewModel.checkAndLoadMore(
                        visibleItemCount,
                        totalItemCount,
                        firstVisibleItemPosition
                    )
                }
            }
        })
    }

    // initialisation from web server
    private fun loadDataFromNetwork() {
        Toast.makeText(requireContext(), "正在初始化数据...", Toast.LENGTH_SHORT).show()
        viewModel.initializeFromNetwork()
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
