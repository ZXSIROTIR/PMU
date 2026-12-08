package com.ip312.labs

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ip312.labs.data.PlayerRepository
import com.ip312.labs.data.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class MainViewModel(
    private val players: PlayerRepository
) : ViewModel() {

    private val _currentUser = MutableLiveData<User?>(null)
    val currentUser: LiveData<User?> = _currentUser

    val users: Flow<List<User>> = players.observeAll()

    init {
        viewModelScope.launch {
            _currentUser.value = players.loadSavedUser()
        }
    }

    suspend fun getAllUsers(): List<User> = players.getAll()

    fun selectUser(user: User) {
        _currentUser.value = user
        players.saveCurrentUserId(user.id)
    }

    suspend fun registerUser(user: User): User? {
        val registered = players.register(user) ?: return null

        selectUser(registered)

        return registered
    }
}
