package com.bytedance.douyin_friend.data.network

import com.bytedance.douyin_friend.data.model.User

/**
 * Mock data generator
 * 用于生成1000个模拟用户数据
 */
object MockDataGenerator {

    private val lastNames = listOf(
        "王", "李", "张", "刘", "陈", "杨", "黄", "赵", "周", "吴",
        "徐", "孙", "马", "朱", "胡", "郭", "何", "高", "林", "罗",
        "郑", "梁", "谢", "宋", "唐", "许", "邓", "冯", "韩", "曹",
        "曾", "彭", "萧", "蔡", "潘", "田", "董", "袁", "于", "余",
        "叶", "蒋", "杜", "苏", "魏", "程", "吕", "丁", "沈", "任"
    )

    private val firstNames = listOf(
        "伟", "芳", "娜", "秀英", "敏", "静", "丽", "强", "磊", "军",
        "洋", "勇", "艳", "杰", "涛", "明", "超", "秀兰", "霞", "平",
        "刚", "桂英", "浩", "欢", "欣", "雨", "晨", "宇", "婷", "帅",
        "思", "凡", "悦", "佳", "怡", "然", "彤", "昊", "子", "轩",
        "梦", "琪", "萌", "蕾", "瑶", "雪", "慧", "颖", "娟", "晓",
        "博", "文", "宁", "安", "乐", "馨", "嘉", "睿", "涵", "瑞",
        "晴", "薇", "菲", "诗", "语", "璇", "琳", "珊", "莹", "洁"
    )

    private val usernamePrefix = listOf(
        "cool", "super", "happy", "sunny", "star", "moon", "sky", "ocean",
        "fire", "ice", "wind", "rain", "snow", "cloud", "light", "dark",
        "king", "queen", "prince", "angel", "devil", "hero", "master", "boss",
        "dream", "hope", "love", "peace", "joy", "smile", "dance", "sing",
        "fly", "run", "jump", "swim", "play", "work", "study", "read",
        "write", "draw", "paint", "music", "art", "food", "coffee", "tea"
    )

    private var cachedUsers: List<User>? = null

    /**
     * 获取所有 Mock 用户数据（1000个）
     * 使用缓存机制，避免重复生成
     */
    fun getMockUsers(): List<User> {
        if (cachedUsers == null) {
            cachedUsers = generateMockUsers()
        }
        return cachedUsers!!
    }

    /**
     * 生成1000个模拟用户
     */
    private fun generateMockUsers(): List<User> {
        val users = mutableListOf<User>()
        val currentTime = System.currentTimeMillis()

        val timeInterval = 60L * 60 * 1000 // 1 hour

        for (i in 1..1000) {
            val userId = String.format("user_%04d", i)
            val username = generateUsername(i)
            val nickname = generateNickname(i)
            val avatarUrl = generateAvatarUrl(i)

            // 按顺序生成关注时间：index 越小，关注时间越晚
            // user_0001 最晚（最近关注），user_1000 最早（很久前关注）
            val followTime = currentTime - (i * timeInterval)

            users.add(
                User(
                    userId = userId,
                    username = username,
                    nickname = nickname,
                    avatarUrl = avatarUrl,
                    isFollowing = true,
                    isSpecialFollow = false,
                    alias = "",
                    followTime = followTime,
                    updateTime = currentTime
                )
            )
        }

        return users
    }

    /**
     * 生成用户名（抖音号）
     */
    private fun generateUsername(index: Int): String {
        val prefix = usernamePrefix[index % usernamePrefix.size]
        return "${prefix}_${String.format("%04d", index)}"
    }

    /**
     * 生成昵称
     */
    private fun generateNickname(index: Int): String {
        val lastName = lastNames[index % lastNames.size]
        val firstName = firstNames[(index / lastNames.size) % firstNames.size]
        val suffix = if (index > 70) "_${index}" else ""
        return "$lastName$firstName$suffix"
    }

    /**
     * 生成头像 URL
     */
    private fun generateAvatarUrl(index: Int): String {
        return "https://picsum.photos/seed/user$index/200/200"
    }

    /**
     * 清除缓存（用于测试）
     */
    fun clearCache() {
        cachedUsers = null
    }
}
