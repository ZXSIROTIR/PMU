package com.ip312.labs

import com.ip312.labs.abilities.AbilityType

data class ShopUiState(
    val hasPlayer: Boolean = false,
    val coins: Int = 0,
    val charges: Map<AbilityType, Int> = emptyMap()
)

sealed interface ShopEvent {
    data class Bought(val type: AbilityType) : ShopEvent
    data class NotEnoughCoins(val missing: Int) : ShopEvent
    data object LimitReached : ShopEvent
}
