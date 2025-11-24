package com.bytedance.douyin_friend.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey
    val userId: String,
    val username: String,
    val nickname: String,
    val avatarUrl: String,
    var isFollowing: Boolean = true,
    var isSpecialFollow: Boolean = false,
    var alias: String = "",
    val followTime: Long = System.currentTimeMillis(),
    var updateTime: Long = System.currentTimeMillis()
) {
    fun getDisplayName(): String {
        return alias.ifEmpty { nickname }
    }

    fun hasAlias(): Boolean {
        return alias.isNotEmpty()
    }

    fun copyWithUpdate(): User {
        return this.copy(updateTime = System.currentTimeMillis())
    }
}