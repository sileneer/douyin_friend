package com.bytedance.douyin_friend.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.bytedance.douyin_friend.data.model.User
import com.bytedance.douyin_friend.data.repository.UserRepository
import kotlinx.coroutines.launch


class FollowViewModel(private val repository: UserRepository) : ViewModel() {

    companion object {
        const val SORT_BY_SPECIAL = 0
        const val SORT_BY_TIME = 1
        const val SORT_BY_FOLLOW_STATUS = 2
    }

    private val _sortType = MutableLiveData(SORT_BY_SPECIAL)

    val followingUsers: LiveData<List<User>> = _sortType.switchMap { sortType ->
        when (sortType) {
            SORT_BY_SPECIAL -> repository.getAllFollowingUsers().asLiveData()
            SORT_BY_TIME -> repository.getAllFollowingUsersByTime().asLiveData()
            SORT_BY_FOLLOW_STATUS -> repository.getAllUsers().asLiveData()
            else -> repository.getAllFollowingUsers().asLiveData()
        }
    }

    val followingCount: LiveData<Int> = repository.getFollowingCount().asLiveData()

    fun setSortType(sortType: Int) {
        _sortType.value = sortType
    }

    fun initDefaultData(users: List<User>) {
        viewModelScope.launch {
            repository.insertUsers(users)
        }
    }

    fun unfollowUser(userId: String) {
        viewModelScope.launch {
            repository.unfollowUser(userId)
        }
    }

    fun toggleFollow(userId: String, isFollowing: Boolean) {
        viewModelScope.launch {
            repository.toggleFollow(userId, isFollowing)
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
