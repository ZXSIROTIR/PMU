package com.ip312.labs.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
abstract class AbilityDao {

    @Query("SELECT * FROM wallets WHERE userId = :userId")
    abstract fun observeWallet(userId: Long): Flow<Wallet?>

    @Query("SELECT * FROM wallets WHERE userId = :userId")
    abstract suspend fun getWallet(userId: Long): Wallet?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun createWallet(wallet: Wallet): Long

    @Query("UPDATE wallets SET coins = coins + :delta WHERE userId = :userId")
    abstract suspend fun addCoins(userId: Long, delta: Int)

    @Query("UPDATE wallets SET coins = :coins WHERE userId = :userId")
    abstract suspend fun setCoins(userId: Long, coins: Int)

    @Query("SELECT * FROM ability_stock WHERE userId = :userId")
    abstract fun observeStock(userId: Long): Flow<List<AbilityStock>>

    @Query("SELECT * FROM ability_stock WHERE userId = :userId")
    abstract suspend fun getStock(userId: Long): List<AbilityStock>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun saveStock(stock: AbilityStock)

    @Transaction
    open suspend fun applyPurchase(
        userId: Long,
        coins: Int,
        abilityId: String,
        charges: Int
    ) {
        setCoins(userId, coins)
        saveStock(AbilityStock(userId, abilityId, charges))
    }
}
