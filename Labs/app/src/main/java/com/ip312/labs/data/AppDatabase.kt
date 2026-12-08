package com.ip312.labs.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [User::class, GameRecord::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao

    abstract fun recordDao(): RecordDao
}
