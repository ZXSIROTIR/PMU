package com.ip312.labs.data

import com.ip312.labs.abilities.AbilityProfile
import com.ip312.labs.abilities.AbilityType
import com.ip312.labs.abilities.Economy
import com.ip312.labs.abilities.PurchaseResult
import com.ip312.labs.abilities.ShopRules
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class AbilityRepository(
    private val dao: AbilityDao
) {

    suspend fun ensureWallet(userId: Long) {
        dao.createWallet(Wallet(userId, Economy.STARTING_COINS))
    }

    fun observeProfile(userId: Long): Flow<AbilityProfile> =
        combine(
            dao.observeWallet(userId),
            dao.observeStock(userId)
        ) { wallet, stock ->
            AbilityProfile(wallet?.coins ?: 0, toChargesMap(stock))
        }

    suspend fun getProfile(userId: Long): AbilityProfile {
        ensureWallet(userId)

        return AbilityProfile(
            coins = dao.getWallet(userId)?.coins ?: 0,
            charges = toChargesMap(dao.getStock(userId))
        )
    }

    suspend fun buy(userId: Long, type: AbilityType): PurchaseResult {
        val profile = getProfile(userId)

        val result = ShopRules.purchase(
            coins = profile.coins,
            owned = profile.charges[type] ?: 0,
            type = type
        )

        if (result is PurchaseResult.Success) {
            dao.applyPurchase(userId, result.coins, type.id, result.charges)
        }

        return result
    }

    suspend fun setCharges(userId: Long, type: AbilityType, charges: Int) {
        dao.saveStock(AbilityStock(userId, type.id, charges))
    }

    suspend fun addCoins(userId: Long, delta: Int) {
        ensureWallet(userId)
        dao.addCoins(userId, delta)
    }

    private fun toChargesMap(stock: List<AbilityStock>): Map<AbilityType, Int> {
        val saved = stock
            .mapNotNull { row ->
                AbilityType.fromId(row.abilityId)?.let { it to row.charges }
            }
            .toMap()

        return AbilityType.entries.associateWith { saved[it] ?: 0 }
    }
}
