package com.bytedance.douyin_friend.data.repository

import com.bytedance.douyin_friend.data.local.UserDao
import com.bytedance.douyin_friend.data.model.PagedResponse
import com.bytedance.douyin_friend.data.model.User
import com.bytedance.douyin_friend.data.network.MockApiService
import com.bytedance.douyin_friend.data.network.NetworkManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class UserRepository(private val userDao: UserDao) {

    // mock API service
    private val apiService = NetworkManager.mockApiService

    // 分页状态管理
    private var currentPage = 0
    private var hasMoreData = true
    private var isLoading = false
    private var isInitialized = false

    // 线程安全的互斥锁
    private val loadMutex = Mutex()

    /**
     * 获取所有关注用户列表（特别关注排在前面）
     */
    fun getAllFollowingUsers(): Flow<List<User>> {
        return userDao.getAllFollowingUsers()
    }

    /**
     * 按关注时间排序获取用户列表
     */
    fun getAllFollowingUsersByTime(): Flow<List<User>> {
        return userDao.getAllFollowingUsersByTime()
    }

    /**
     * 获取所有用户列表（已关注排在前面）
     */
    fun getAllUsers(): Flow<List<User>> {
        return userDao.getAllUsers()
    }

    /**
     * 获取所有用户列表（未关注排在前面）
     */
    fun getAllUsersUnfollowedFirst(): Flow<List<User>> {
        return userDao.getAllUsersUnfollowedFirst()
    }

    /**
     * 获取关注用户数量
     */
    fun getFollowingCount(): Flow<Int> {
        return userDao.getFollowingCount()
    }

    /**
     * 根据ID获取用户
     */
    suspend fun getUserById(userId: String): User? {
        return userDao.getUserById(userId)
    }

    /**
     * 插入单个用户
     */
    suspend fun insertUser(user: User) {
        userDao.insertUser(user)
    }

    /**
     * 批量插入用户
     */
    suspend fun insertUsers(users: List<User>) {
        userDao.insertUsers(users)
    }

    /**
     * 更新用户信息
     */
    suspend fun updateUser(user: User) {
        userDao.updateUser(user.copyWithUpdate())
    }

    /**
     * 取消关注
     */
    suspend fun unfollowUser(userId: String) {
        userDao.unfollowUser(userId)
    }

    /**
     * 关注用户
     */
    suspend fun followUser(userId: String) {
        userDao.followUser(userId)
    }

    /**
     * 切换关注状态
     */
    suspend fun toggleFollow(userId: String, isFollowing: Boolean) {
        if (isFollowing) {
            userDao.followUser(userId)
        } else {
            userDao.unfollowUser(userId)
        }
    }

    /**
     * 设置/取消特别关注
     */
    suspend fun setSpecialFollow(userId: String, isSpecial: Boolean) {
        userDao.setSpecialFollow(userId, isSpecial)
    }

    /**
     * 设置备注
     */
    suspend fun setRemark(userId: String, remark: String) {
        userDao.setRemark(userId, remark)
    }

    /**
     * 删除所有数据
     */
    suspend fun deleteAll() {
        userDao.deleteAll()
    }

    /**
     * 初始化分页状态
     * 根据数据库中已有的用户数量，计算当前应该在第几页
     */
    private suspend fun initializePaginationState() {
        if (!isInitialized) {
            val totalUsersInDb = userDao.getAllUsersCount()

            currentPage = totalUsersInDb / MockApiService.DEFAULT_PAGE_SIZE

            hasMoreData = totalUsersInDb < 1000

            isInitialized = true
        }
    }

    /**
     * 从网络加载下一页数据
     * @return 加载结果（成功返回数据，失败返回null）
     */
    suspend fun loadNextPageFromNetwork(): PagedResponse<User>? = loadMutex.withLock {
        initializePaginationState()

        if (isLoading || !hasMoreData) {
            return null
        }

        isLoading = true

        return try {
            val nextPage = currentPage + 1

            val response = apiService.getUserList(page = nextPage)

            currentPage = response.currentPage
            hasMoreData = response.hasMore

            syncUsersToLocal(response.data)

            response
        } catch (e: Exception) {
            null
        } finally {
            isLoading = false
        }
    }

    /**
     * 将网络数据同步到本地数据库
     */
    private suspend fun syncUsersToLocal(users: List<User>) {
        userDao.insertUsers(users)
    }

    /**
     * 重置分页状态（用于刷新数据）
     */
    fun resetPagination() {
        currentPage = 0
        hasMoreData = true
        isLoading = false
        isInitialized = false
    }

    /**
     * 获取分页状态
     */
    fun getPaginationState(): PaginationState {
        return PaginationState(
            currentPage = currentPage,
            hasMoreData = hasMoreData,
            isLoading = isLoading
        )
    }

    /**
     * 从网络加载所有数据并清空本地数据（用于初始化或刷新）
     */
    suspend fun refreshFromNetwork(): PagedResponse<User>? {
        return try {
            resetPagination()

            deleteAll()

            loadNextPageFromNetwork()
        } catch (e: Exception) {
            null
        }
    }
}

/**
 * 分页状态数据类
 */
data class PaginationState(
    val currentPage: Int,
    val hasMoreData: Boolean,
    val isLoading: Boolean
)
