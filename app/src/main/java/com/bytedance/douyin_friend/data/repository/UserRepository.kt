package com.bytedance.douyin_friend.data.repository

import com.bytedance.douyin_friend.data.local.UserDao
import com.bytedance.douyin_friend.data.model.User
import kotlinx.coroutines.flow.Flow

class UserRepository(private val userDao: UserDao) {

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
}
