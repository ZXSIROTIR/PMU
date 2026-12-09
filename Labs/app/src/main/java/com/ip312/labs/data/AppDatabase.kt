package com.ip312.labs.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        User::class,
        GameRecord::class,
        Wallet::class,
        AbilityStock::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao

    abstract fun recordDao(): RecordDao

    abstract fun abilityDao(): AbilityDao

    companion object {

        val MIGRATION_2_3 = object : Migration(2, 3) {

            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `wallets` (" +
                            "`userId` INTEGER NOT NULL, " +
                            "`coins` INTEGER NOT NULL, " +
                            "PRIMARY KEY(`userId`), " +
                            "FOREIGN KEY(`userId`) REFERENCES `users`(`id`) " +
                            "ON UPDATE NO ACTION ON DELETE CASCADE )"
                )

                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `ability_stock` (" +
                            "`userId` INTEGER NOT NULL, " +
                            "`abilityId` TEXT NOT NULL, " +
                            "`charges` INTEGER NOT NULL, " +
                            "PRIMARY KEY(`userId`, `abilityId`), " +
                            "FOREIGN KEY(`userId`) REFERENCES `users`(`id`) " +
                            "ON UPDATE NO ACTION ON DELETE CASCADE )"
                )
            }
        }
    }
}
