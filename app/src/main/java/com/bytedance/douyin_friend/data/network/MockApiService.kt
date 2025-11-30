package com.bytedance.douyin_friend.data.network

import com.bytedance.douyin_friend.data.model.PagedResponse
import com.bytedance.douyin_friend.data.model.User
import kotlinx.coroutines.delay
import kotlin.random.Random

/**
 * Mock API 服务
 * 模拟服务端分页接口，每次返回10条数据
 */
class MockApiService {

    companion object {
        const val DEFAULT_PAGE_SIZE = 10
        private const val MIN_DELAY_MS = 100L
        private const val MAX_DELAY_MS = 300L
    }

    // 获取所有用户数据（模拟服务端数据源）
    private val allUsers: List<User> by lazy {
        MockDataGenerator.getMockUsers()
    }

    /**
     * 获取用户列表（分页）
     * @param page 页码
     * @param pageSize 每页大小
     * @return 分页响应数据
     */
    suspend fun getUserList(
        page: Int = 1,
        pageSize: Int = DEFAULT_PAGE_SIZE
    ): PagedResponse<User> {
        // 模拟网络延迟（100-300ms）
        val delayTime = Random.nextLong(MIN_DELAY_MS, MAX_DELAY_MS)
        delay(delayTime)

        // 模拟网络错误（5%概率）
        if (Random.nextFloat() < 0.05f) {
            throw NetworkException("Network request failed: simulated error")
        }

        // 返回分页数据
        return PagedResponse.create(
            allData = allUsers,
            page = page,
            pageSize = pageSize
        )
    }

    /**
     * 获取总用户数
     */
    suspend fun getTotalCount(): Int {
        delay(Random.nextLong(MIN_DELAY_MS, MAX_DELAY_MS))
        return allUsers.size
    }

    /**
     * 网络异常类
     */
    class NetworkException(message: String) : Exception(message)
}
