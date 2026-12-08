package com.ip312.labs.data

import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PlayerRepository(
    private val userDao: UserDao,
    context: Context
) {

    private val prefs = context.applicationContext
        .getSharedPreferences("session", Context.MODE_PRIVATE)

    fun observeAll(): Flow<List<User>> =
        userDao.observeAll().map { sortByName(it) }

    suspend fun getAll(): List<User> = sortByName(userDao.getAll())

    suspend fun loadSavedUser(): User? {
        val id = prefs.getLong(KEY_USER_ID, NO_USER)
        return if (id == NO_USER) null else userDao.getById(id)
    }

    fun saveCurrentUserId(id: Long) {
        prefs.edit().putLong(KEY_USER_ID, id).apply()
    }

    suspend fun register(user: User): User? {
        if (userDao.findByName(user.name) != null) {
            return null
        }

        return try {
            user.copy(id = userDao.insert(user))
        } catch (e: SQLiteConstraintException) {
            null
        }
    }

    private fun sortByName(list: List<User>): List<User> =
        list.sortedBy { it.name.lowercase() }

    private companion object {
        const val KEY_USER_ID = "current_user_id"
        const val NO_USER = -1L
    }
}
