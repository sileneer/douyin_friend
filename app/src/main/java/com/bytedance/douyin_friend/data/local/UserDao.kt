package com.bytedance.douyin_friend.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.bytedance.douyin_friend.data.model.User
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {

    @Query("SELECT * FROM users WHERE isFollowing = 1 ORDER BY isSpecialFollow DESC, followTime DESC")
    fun getAllFollowingUsers(): Flow<List<User>>

    @Query("SELECT * FROM users WHERE isFollowing = 1 ORDER BY followTime DESC")
    fun getAllFollowingUsersByTime(): Flow<List<User>>

    @Query("SELECT * FROM users ORDER BY isSpecialFollow DESC, isFollowing DESC, followTime DESC")
    fun getAllUsers(): Flow<List<User>>

    @Query("SELECT * FROM users ORDER BY isFollowing ASC, followTime DESC")
    fun getAllUsersUnfollowedFirst(): Flow<List<User>>

    @Query("SELECT COUNT(*) FROM users WHERE isFollowing = 1")
    fun getFollowingCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM users")
    suspend fun getAllUsersCount(): Int

    @Query("SELECT * FROM users WHERE userId = :userId")
    suspend fun getUserById(userId: String): User?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsers(users: List<User>)

    @Update
    suspend fun updateUser(user: User)

    @Delete
    suspend fun deleteUser(user: User)

    @Query("UPDATE users SET isFollowing = 0, followTime = :updateTime, updateTime = :updateTime WHERE userId = :userId")
    suspend fun unfollowUser(userId: String, updateTime: Long = System.currentTimeMillis())

    @Query("UPDATE users SET isFollowing = 1, followTime = :updateTime, updateTime = :updateTime WHERE userId = :userId")
    suspend fun followUser(userId: String, updateTime: Long = System.currentTimeMillis())

    @Query("UPDATE users SET isSpecialFollow = :isSpecial, updateTime = :updateTime WHERE userId = :userId")
    suspend fun setSpecialFollow(userId: String, isSpecial: Boolean, updateTime: Long = System.currentTimeMillis())

    @Query("UPDATE users SET alias = :alias, updateTime = :updateTime WHERE userId = :userId")
    suspend fun setRemark(userId: String, alias: String, updateTime: Long = System.currentTimeMillis())

    @Query("DELETE FROM users")
    suspend fun deleteAll()
}