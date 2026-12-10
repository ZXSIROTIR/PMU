package com.ip312.labs.game

import com.ip312.labs.abilities.AbilitiesState
import com.ip312.labs.abilities.AbilityType

data class GameResult(
    val score: Int,
    val hits: Int,
    val misses: Int
) {
    val accuracy: Int
        get() {
            val total = hits + misses
            return if (total == 0) 0 else hits * 100 / total
        }
}

interface GameListener {

    fun onStatsChanged(score: Int, hits: Int, misses: Int) {}

    fun onTimeChanged(secondsLeft: Long) {}

    fun onBonusTick(secondsLeft: Long) {}

    fun onBonusCollected() {}

    fun onGoldenBugCaught(points: Int) {}

    fun onGameFinished(result: GameResult) {}

    fun onAbilitiesChanged(state: AbilitiesState) {}

    fun onAbilityUsed(type: AbilityType, chargesLeft: Int) {}
}
