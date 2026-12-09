package com.ip312.labs.di

import androidx.room.Room
import com.ip312.labs.game.GameViewModel
import com.ip312.labs.MainViewModel
import com.ip312.labs.RecordsViewModel
import com.ip312.labs.data.AppDatabase
import com.ip312.labs.data.PlayerRepository
import com.ip312.labs.data.SettingsRepository
import com.ip312.labs.gold.GoldRepository
import com.ip312.labs.gold.createCbrApi
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {

    single {
        Room.databaseBuilder(androidContext(), AppDatabase::class.java, "bugs.db")
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }
    single { get<AppDatabase>().userDao() }
    single { get<AppDatabase>().recordDao() }

    single { createCbrApi() }
    single { GoldRepository(get(), androidContext()) }

    single { SettingsRepository(androidContext()) }
    single { PlayerRepository(get(), androidContext()) }

    viewModelOf(::MainViewModel)
    viewModelOf(::GameViewModel)
    viewModelOf(::RecordsViewModel)
}
