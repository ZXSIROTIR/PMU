package com.ip312.labs.game

import com.ip312.labs.abilities.AbilitiesState
import com.ip312.labs.gold.GoldRate

enum class GameStatus { IDLE, RUNNING, FINISHED }

enum class SaveStatus { NONE, SAVING, NEW_BEST, NOT_BEST }

data class GameUiState(
    val status: GameStatus = GameStatus.IDLE,
    val score: Int = 0,
    val hits: Int = 0,
    val misses: Int = 0,
    val secondsLeft: Long = 0L,
    val bonusSecondsLeft: Long = 0L,
    val goldRate: GoldRate? = null,
    val result: GameResult? = null,
    val saveStatus: SaveStatus = SaveStatus.NONE,
    val playerName: String = "",
    val abilities: AbilitiesState = AbilitiesState(),
    val coinsEarned: Int = 0
)

sealed interface GameEvent {
    data object BonusCollected : GameEvent
    data class GoldenBugCaught(val points: Int) : GameEvent
}
