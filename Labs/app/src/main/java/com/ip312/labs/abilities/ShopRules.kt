package com.ip312.labs.abilities

sealed interface PurchaseResult {

    data class Success(val coins: Int, val charges: Int) : PurchaseResult

    data class NotEnoughCoins(val missing: Int) : PurchaseResult

    data object LimitReached : PurchaseResult
}

object ShopRules {

    fun purchase(coins: Int, owned: Int, type: AbilityType): PurchaseResult =
        when {
            owned >= Economy.MAX_CHARGES -> PurchaseResult.LimitReached
            coins < type.price -> PurchaseResult.NotEnoughCoins(type.price - coins)
            else -> PurchaseResult.Success(coins - type.price, owned + 1)
        }
}
