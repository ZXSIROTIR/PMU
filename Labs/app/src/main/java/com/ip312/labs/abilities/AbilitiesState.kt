package com.ip312.labs.abilities

data class AbilitiesState(
    val charges: Map<AbilityType, Int> = emptyMap(),
    val activeSecondsLeft: Map<AbilityType, Long> = emptyMap(),
    val bombArmed: Boolean = false
)

data class AbilityProfile(
    val coins: Int,
    val charges: Map<AbilityType, Int>
)
