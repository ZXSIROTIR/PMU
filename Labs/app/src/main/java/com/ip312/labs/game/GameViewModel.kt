package com.ip312.labs.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ip312.labs.data.GameRecord
import com.ip312.labs.data.RecordDao
import com.ip312.labs.data.SettingsRepository
import com.ip312.labs.data.User
import com.ip312.labs.gold.GoldRate
import com.ip312.labs.gold.GoldRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameViewModel(
    private val settingsRepository: SettingsRepository,
    private val recordDao: RecordDao,
    private val goldRepository: GoldRepository
) : ViewModel(), GameListener {

    val engine = GameEngine().also { it.listener = this }

    private val _state = MutableStateFlow(
        GameUiState(goldRate = goldRepository.cached())
    )
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<GameEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<GameEvent> = _events.asSharedFlow()

    private var activePlayer: User? = null
    private var roundMinutes = 1

    init {
        refreshGoldRate()
    }

    fun startGame(player: User) {

        val settings = settingsRepository.load()

        activePlayer = player
        roundMinutes = settings.roundMinutes

        val config = GameConfig(
            durationMs = roundMinutes * 60_000L,
            maxBugs = settings.maxBugs,
            speedMultiplier = settings.speedMultiplier,
            sizeMultiplier = settings.sizeMultiplier,
            bonusIntervalMs = settings.bonusIntervalSeconds * 1000L,
            goldPoints = currentGoldPoints(),
            useSkins = !settings.arachnophobia
        )

        _state.update {
            it.copy(
                status = GameStatus.RUNNING,
                score = 0,
                hits = 0,
                misses = 0,
                secondsLeft = config.durationMs / 1000L,
                bonusSecondsLeft = 0L,
                result = null,
                saveStatus = SaveStatus.NONE,
                playerName = player.name
            )
        }

        engine.start(config)

        refreshGoldRate()
    }

    private fun currentGoldPoints(): Int =
        (_state.value.goldRate ?: GoldRate.DEFAULT).points()

    private fun refreshGoldRate() {
        viewModelScope.launch {
            val fresh = goldRepository.refresh() ?: return@launch

            _state.update { it.copy(goldRate = fresh) }

            engine.setGoldPoints(fresh.points())
        }
    }

    override fun onStatsChanged(score: Int, hits: Int, misses: Int) {
        _state.update { it.copy(score = score, hits = hits, misses = misses) }
    }

    override fun onTimeChanged(secondsLeft: Long) {
        _state.update { it.copy(secondsLeft = secondsLeft) }
    }

    override fun onBonusTick(secondsLeft: Long) {
        _state.update { it.copy(bonusSecondsLeft = secondsLeft) }
    }

    override fun onBonusCollected() {
        _events.tryEmit(GameEvent.BonusCollected)
    }

    override fun onGoldenBugCaught(points: Int) {
        _events.tryEmit(GameEvent.GoldenBugCaught(points))
    }

    override fun onGameFinished(result: GameResult) {

        val player = activePlayer

        _state.update {
            it.copy(
                status = GameStatus.FINISHED,
                secondsLeft = 0L,
                bonusSecondsLeft = 0L,
                result = result,
                saveStatus = if (player != null) SaveStatus.SAVING else SaveStatus.NONE
            )
        }

        if (player == null) {
            return
        }

        val record = GameRecord(
            userId = player.id,
            score = result.score,
            hits = result.hits,
            misses = result.misses,
            difficulty = player.difficulty,
            roundMinutes = roundMinutes,
            playedAt = System.currentTimeMillis()
        )

        viewModelScope.launch {
            val isNewBest = recordDao.saveIfBetter(record)

            _state.update {
                it.copy(
                    saveStatus =
                        if (isNewBest) SaveStatus.NEW_BEST else SaveStatus.NOT_BEST
                )
            }
        }
    }
}
