package com.bytedance.douyin_friend.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.bytedance.douyin_friend.data.model.User
import com.bytedance.douyin_friend.data.repository.PaginationState
import com.bytedance.douyin_friend.data.repository.UserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


class FollowViewModel(private val repository: UserRepository) : ViewModel() {

    companion object {
        const val SORT_BY_SPECIAL = 0
        const val SORT_BY_TIME = 1
        const val SORT_BY_FOLLOW_STATUS = 2
        const val SORT_BY_UNFOLLOWED_FIRST = 3
    }

    private val _sortType = MutableLiveData(SORT_BY_SPECIAL)

    // 加载状态
    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    // 错误信息
    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    // 分页状态
    private val _paginationState = MutableLiveData<PaginationState>()
    val paginationState: LiveData<PaginationState> = _paginationState

    val followingUsers: LiveData<List<User>> = _sortType.switchMap { sortType ->
        when (sortType) {
            SORT_BY_SPECIAL -> repository.getAllFollowingUsers().asLiveData()
            SORT_BY_TIME -> repository.getAllFollowingUsersByTime().asLiveData()
            SORT_BY_FOLLOW_STATUS -> repository.getAllUsers().asLiveData()
            SORT_BY_UNFOLLOWED_FIRST -> repository.getAllUsersUnfollowedFirst().asLiveData()
            else -> repository.getAllFollowingUsers().asLiveData()
        }
    }

    // 服务端总关注数（不随本地数据变化）
    private val _totalFollowingCount = MutableLiveData(0)
    val totalFollowingCount: LiveData<Int> = _totalFollowingCount

    fun setSortType(sortType: Int) {
        _sortType.value = sortType
    }

    fun setTotalFollowingCount(count: Int) {
        _totalFollowingCount.value = count
    }

    fun initDefaultData(users: List<User>) {
        viewModelScope.launch {
            repository.insertUsers(users)
        }
    }

    fun unfollowUser(userId: String) {
        viewModelScope.launch {
            repository.unfollowUser(userId)
            _totalFollowingCount.value = (_totalFollowingCount.value ?: 0) - 1
        }
    }

    fun toggleFollow(userId: String, isFollowing: Boolean) {
        viewModelScope.launch {
            repository.toggleFollow(userId, isFollowing)
            if (isFollowing) {
                _totalFollowingCount.value = (_totalFollowingCount.value ?: 0) + 1
            } else {
                _totalFollowingCount.value = (_totalFollowingCount.value ?: 0) - 1
            }
        }
    }

    fun toggleSpecialFollow(userId: String, isSpecial: Boolean) {
        viewModelScope.launch {
            repository.setSpecialFollow(userId, isSpecial)
        }
    }

    fun setAlias(userId: String, alias: String) {
        viewModelScope.launch {
            repository.setRemark(userId, alias)
        }
    }

    // 从服务端初始化数据（仅用于首次加载）
    fun initializeFromNetwork() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                val firstPageResponse = withContext(Dispatchers.IO) {
                    repository.refreshFromNetwork()
                }

                if (firstPageResponse != null) {
                    _totalFollowingCount.value = firstPageResponse.totalCount

                    // 最少加载30条数据
                    repeat(2) {
                        withContext(Dispatchers.IO) {
                            repository.loadNextPageFromNetwork()
                        }
                    }
                } else {
                    _errorMessage.value = "初始化失败"
                }

                // 更新分页状态
                _paginationState.value = repository.getPaginationState()
            } catch (e: Exception) {
                _errorMessage.value = "网络错误：${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * 加载下一页数据
     */
    fun loadNextPage() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                val response = withContext(Dispatchers.IO) {
                    repository.loadNextPageFromNetwork()
                }

                if (response == null) {
                    _errorMessage.value = "加载失败或已无更多数据"
                } else {
                    if (_totalFollowingCount.value == 0) {
                        _totalFollowingCount.value = response.totalCount
                    }
                }

                // 更新分页状态
                _paginationState.value = repository.getPaginationState()
            } catch (e: Exception) {
                _errorMessage.value = "网络错误：${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * 检查是否需要加载更多数据
     * 当滚动到接近底部时调用
     */
    fun checkAndLoadMore(visibleItemCount: Int, totalItemCount: Int, firstVisibleItemPosition: Int) {
        val state = repository.getPaginationState()

        // 如果正在加载或没有更多数据，不处理
        if (state.isLoading || !state.hasMoreData) {
            return
        }

        // 当滚动到倒数第5个item时，触发加载
        val threshold = 5
        if (visibleItemCount + firstVisibleItemPosition >= totalItemCount - threshold) {
            loadNextPage()
        }
    }
}

class FollowViewModelFactory(private val repository: UserRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FollowViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FollowViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
