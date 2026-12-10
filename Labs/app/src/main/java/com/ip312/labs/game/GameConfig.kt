package com.ip312.labs.game

import com.ip312.labs.abilities.AbilityType

data class GameConfig(
    val durationMs: Long = 60_000L,
    val maxBugs: Int = 5,
    val speedMultiplier: Float = 1f,
    val sizeMultiplier: Float = 1f,
    val bonusIntervalMs: Long = 15_000L,
    val goldPoints: Int = 100,
    val useSkins: Boolean = true,
    val abilityCharges: Map<AbilityType, Int> = emptyMap()
)
