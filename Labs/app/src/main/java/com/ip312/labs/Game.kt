package com.ip312.labs

import android.os.Bundle
import android.view.LayoutInflater
import android.view.Surface
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.ip312.labs.abilities.AbilityType
import com.ip312.labs.data.User
import com.ip312.labs.game.BugScreamPlayer
import com.ip312.labs.game.GameEvent
import com.ip312.labs.game.GameStatus
import com.ip312.labs.game.GameUiState
import com.ip312.labs.game.GameViewModel
import com.ip312.labs.game.SaveStatus
import com.ip312.labs.game.TiltSensor
import com.ip312.labs.gold.GoldRate
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.activityViewModel

class Game : Fragment() {

    private val gameViewModel: GameViewModel by activityViewModel()
    private val mainViewModel: MainViewModel by activityViewModel()

    private var currentUser: User? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.game, container, false)
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val gameView = view.findViewById<Buggame>(R.id.gameView)

        val textScore = view.findViewById<TextView>(R.id.textScore)
        val textHits = view.findViewById<TextView>(R.id.textHits)
        val textMisses = view.findViewById<TextView>(R.id.textMisses)
        val textTime = view.findViewById<TextView>(R.id.textTime)
        val textBonus = view.findViewById<TextView>(R.id.textBonus)
        val textGold = view.findViewById<TextView>(R.id.textGold)

        val resultPanel = view.findViewById<View>(R.id.resultPanel)
        val resultScore = view.findViewById<TextView>(R.id.resultScore)
        val resultHits = view.findViewById<TextView>(R.id.resultHits)
        val resultMisses = view.findViewById<TextView>(R.id.resultMisses)
        val resultAccuracy = view.findViewById<TextView>(R.id.resultAccuracy)
        val resultSaved = view.findViewById<TextView>(R.id.resultSaved)
        val buttonRestart = view.findViewById<Button>(R.id.buttonRestart)

        val startPanel = view.findViewById<View>(R.id.startPanel)
        val textStartPlayer = view.findViewById<TextView>(R.id.textStartPlayer)
        val buttonStart = view.findViewById<Button>(R.id.buttonStart)

        val textAbilities = view.findViewById<TextView>(R.id.textAbilities)

        val abilityButtons = mapOf(
            AbilityType.FREEZE to view.findViewById<Button>(R.id.buttonFreeze),
            AbilityType.BOMB to view.findViewById<Button>(R.id.buttonBomb),
            AbilityType.SLOW to view.findViewById<Button>(R.id.buttonSlow),
            AbilityType.MULTI_STRIKE to view.findViewById<Button>(R.id.buttonMulti)
        )

        for ((type, button) in abilityButtons) {
            button.setOnClickListener { gameViewModel.useAbility(type) }
        }

        gameView.attach(gameViewModel.engine)

        val tiltSensor = TiltSensor(
            context = requireContext(),
            displayRotation = { gameView.display?.rotation ?: Surface.ROTATION_0 }
        ) { gravityX, gravityY ->
            gameViewModel.engine.setTilt(gravityX, gravityY)
        }

        val screamPlayer = BugScreamPlayer(requireContext())

        viewLifecycleOwner.lifecycle.addObserver(tiltSensor)
        viewLifecycleOwner.lifecycle.addObserver(screamPlayer)

        fun startGame() {
            val user = currentUser ?: return

            gameViewModel.startGame(user)
            gameView.invalidate()
        }

        buttonStart.setOnClickListener { startGame() }
        buttonRestart.setOnClickListener { startGame() }

        fun render(state: GameUiState) {

            startPanel.visibility =
                if (state.status == GameStatus.IDLE) View.VISIBLE else View.GONE

            resultPanel.visibility =
                if (state.status == GameStatus.FINISHED) View.VISIBLE else View.GONE

            val user = currentUser

            textStartPlayer.text =
                if (user != null) "Игрок: ${user.name}"
                else "Игрок не выбран.\nЗарегистрируйтесь или выберите игрока на вкладке «Игроки»."

            buttonStart.isEnabled = user != null
            buttonRestart.isEnabled = user != null

            textScore.text = "Очки: ${state.score}"
            textHits.text = "Попадания: ${state.hits}"
            textMisses.text = "Промахи: ${state.misses}"
            textTime.text = "Время: ${state.secondsLeft}"

            textBonus.text =
                if (state.bonusSecondsLeft > 0L)
                    "Бонус: наклоняйте телефон — ${state.bonusSecondsLeft} с"
                else ""

            textGold.text = goldLine(state.goldRate)

            state.result?.let { result ->
                resultScore.text = "Очки: ${result.score}"
                resultHits.text = "Попадания: ${result.hits}"
                resultMisses.text = "Промахи: ${result.misses}"
                resultAccuracy.text = "Точность: ${result.accuracy}%"
            }

            val saveText = when (state.saveStatus) {
                SaveStatus.NONE -> ""
                SaveStatus.SAVING -> "Проверка рекорда…"
                SaveStatus.NEW_BEST ->
                    "Новый личный рекорд игрока «${state.playerName}»!\nСмотрите вкладку «Рекорды»"
                SaveStatus.NOT_BEST ->
                    "Личный рекорд игрока «${state.playerName}» не побит"
            }

            resultSaved.text =
                if (state.coinsEarned > 0) {
                    listOf(saveText, "Монеты за раунд: +${state.coinsEarned}")
                        .filter { it.isNotEmpty() }
                        .joinToString("\n")
                } else {
                    saveText
                }

            screamPlayer.setPlaying(state.bonusSecondsLeft > 0L)

            if (state.status == GameStatus.RUNNING) {
                gameView.invalidate()
            }

            renderAbilities(state, abilityButtons, textAbilities)
        }

        fun showEvent(event: GameEvent) {
            when (event) {
                GameEvent.BonusCollected -> {
                    if (!tiltSensor.isAvailable) {
                        toast("На этом устройстве нет датчика наклона")
                    }
                }

                is GameEvent.GoldenBugCaught -> {
                    val rate = gameViewModel.state.value.goldRate

                    toast(
                        if (rate != null) {
                            "Золотой таракан! +${event.points} очков (курс ЦБ ${rate.formattedRate()} ₽/г)"
                        } else {
                            "Золотой таракан! +${event.points} очков"
                        }
                    )
                }
            }
        }

        mainViewModel.currentUser.observe(viewLifecycleOwner) { user ->
            currentUser = user
            render(gameViewModel.state.value)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { gameViewModel.state.collect { render(it) } }
                launch { gameViewModel.events.collect { showEvent(it) } }
            }
        }
    }

    private fun renderAbilities(
        state: GameUiState,
        buttons: Map<AbilityType, Button>,
        hint: TextView
    ) {
        val running = state.status == GameStatus.RUNNING
        val abilities = state.abilities

        for ((type, button) in buttons) {

            val charges = abilities.charges[type] ?: 0
            val secondsLeft = abilities.activeSecondsLeft[type]
            val armed = type == AbilityType.BOMB && abilities.bombArmed

            button.text = when {
                secondsLeft != null -> "${type.title}\n$secondsLeft с"
                armed -> "${type.title}\nготова"
                else -> "${type.title}\n×$charges"
            }

            button.isEnabled =
                running && charges > 0 && secondsLeft == null && !armed
        }

        hint.text =
            if (running && abilities.bombArmed) "Бомба заряжена: нажмите на поле"
            else ""
    }

    private fun goldLine(rate: GoldRate?): String =
        if (rate != null) {
            "Золото ЦБ: ${rate.formattedRate()} ₽/г → золотой таракан = ${rate.points()} очков"
        } else {
            "Золото ЦБ: нет данных → золотой таракан = ${GoldRate.DEFAULT.points()} очков"
        }

    private fun toast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }
}
