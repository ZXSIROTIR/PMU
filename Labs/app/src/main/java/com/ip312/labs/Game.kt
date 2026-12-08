package com.ip312.labs

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.ip312.labs.data.GameRecord
import com.ip312.labs.data.RecordDao
import com.ip312.labs.data.User
import com.ip312.labs.gold.GoldRate
import com.ip312.labs.gold.GoldRepository
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.activityViewModel

class Game : Fragment(),
    GameListener,
    SensorEventListener {

    private val viewModel: MainViewModel by activityViewModel()
    private val recordDao: RecordDao by inject()
    private val goldRepository: GoldRepository by inject()

    private lateinit var gameView: Buggame
    private lateinit var textScore: TextView
    private lateinit var textHits: TextView
    private lateinit var textMisses: TextView
    private lateinit var textTime: TextView
    private lateinit var textBonus: TextView
    private lateinit var textGold: TextView

    private lateinit var resultPanel: View
    private lateinit var resultScore: TextView
    private lateinit var resultHits: TextView
    private lateinit var resultMisses: TextView
    private lateinit var resultAccuracy: TextView
    private lateinit var resultSaved: TextView
    private lateinit var buttonRestart: Button

    private lateinit var startPanel: View
    private lateinit var textStartPlayer: TextView
    private lateinit var buttonStart: Button

    private var sensorManager: SensorManager? = null
    private var accelerometer: Sensor? = null
    private var gravityX = 0f
    private var gravityY = 0f

    private var soundPool: SoundPool? = null
    private var screamSoundId = 0
    private var screamStreamId = 0
    private var screamLoaded = false

    private var goldRate: GoldRate? = null

    private var score = 0
    private var hits = 0
    private var misses = 0

    private var activePlayer: User? = null
    private var roundMinutes = 1

    private val prefs by lazy {
        requireContext().getSharedPreferences(
            "game_settings",
            Context.MODE_PRIVATE
        )
    }

    private companion object {
        const val DEFAULT_GOLD_RATE = 10_000.0
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.game,
            container,
            false
        )
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {

        gameView = view.findViewById(R.id.gameView)
        textScore = view.findViewById(R.id.textScore)
        textHits = view.findViewById(R.id.textHits)
        textMisses = view.findViewById(R.id.textMisses)
        textTime = view.findViewById(R.id.textTime)
        textBonus = view.findViewById(R.id.textBonus)
        textGold = view.findViewById(R.id.textGold)

        sensorManager = requireContext()
            .getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer =
            sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        initSound()

        resultPanel = view.findViewById(R.id.resultPanel)
        resultScore = view.findViewById(R.id.resultScore)
        resultHits = view.findViewById(R.id.resultHits)
        resultMisses = view.findViewById(R.id.resultMisses)
        resultAccuracy = view.findViewById(R.id.resultAccuracy)
        resultSaved = view.findViewById(R.id.resultSaved)
        buttonRestart = view.findViewById(R.id.buttonRestart)

        startPanel = view.findViewById(R.id.startPanel)
        textStartPlayer = view.findViewById(R.id.textStartPlayer)
        buttonStart = view.findViewById(R.id.buttonStart)

        gameView.listener = this

        loadGoldRate()

        viewModel.currentUser.observe(viewLifecycleOwner) { user ->
            if (user == null) {
                textStartPlayer.text =
                    "Игрок не выбран.\nЗарегистрируйтесь или выберите игрока на вкладке «Игроки»."
                buttonStart.isEnabled = false
            } else {
                textStartPlayer.text = "Игрок: ${user.name}"
                buttonStart.isEnabled = true
            }
        }

        buttonStart.setOnClickListener {
            if (startGame()) {
                startPanel.visibility = View.GONE
            }
        }

        buttonRestart.setOnClickListener {
            startGame()
        }
    }

    private fun loadGoldRate() {
        val repository = goldRepository

        goldRate = repository.cached()
        showGold()

        viewLifecycleOwner.lifecycleScope.launch {
            val fresh = repository.refresh()

            if (fresh != null) {
                goldRate = fresh

                gameView.setGoldPoints(goldPointsFor(fresh))
            }

            showGold()
        }
    }

    private fun goldPointsFor(rate: GoldRate?): Int =
        (rate ?: GoldRate(DEFAULT_GOLD_RATE, "")).points()

    private fun showGold() {
        val rate = goldRate

        textGold.text =
            if (rate != null) {
                "Золото ЦБ: ${rate.formattedRate()} ₽/г → " +
                        "золотой таракан = ${rate.points()} очков"
            } else {
                "Золото ЦБ: нет данных → " +
                        "золотой таракан = ${goldPointsFor(null)} очков"
            }
    }

    private fun startGame(): Boolean {

        val player = viewModel.currentUser.value ?: return false

        activePlayer = player

        resultPanel.visibility = View.GONE
        resultSaved.text = ""

        score = 0
        hits = 0
        misses = 0

        updateStatistics()

        val speedLevel = prefs.getInt("speed", 1) + 1
        val maxBugs = prefs.getInt("cockroaches", 4) + 1
        roundMinutes = prefs.getInt("round", 4) + 1
        val sizeLevel = prefs.getInt("bugSize", 4) + 1
        val bonusSeconds = prefs.getInt("bonus", 14) + 1
        val arachnophobia = prefs.getBoolean("arachnophobia", false)

        val speedMultiplier = 0.5f + speedLevel * 0.15f
        val sizeMultiplier = 0.5f + sizeLevel * 0.1f

        gameView.startGame(
            durationMs = roundMinutes * 60_000L,
            maxBugs = maxBugs,
            speedMultiplier = speedMultiplier,
            sizeMultiplier = sizeMultiplier,
            bonusIntervalMs = bonusSeconds * 1000L,
            useSkins = !arachnophobia,
            goldPoints = goldPointsFor(goldRate)
        )

        loadGoldRate()

        return true
    }

    private fun updateStatistics() {
        textScore.text = "Очки: $score"
        textHits.text = "Попадания: $hits"
        textMisses.text = "Промахи: $misses"
    }

    override fun onBugHit(points: Int) {
        score += points
        hits++
        updateStatistics()
    }

    override fun onMiss(penalty: Int) {
        score -= penalty
        misses++
        updateStatistics()
    }

    override fun onTimeChanged(seconds: Long) {
        textTime.text = "Время: $seconds"
    }

    private fun initSound() {

        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val pool = SoundPool.Builder()
            .setMaxStreams(2)
            .setAudioAttributes(attributes)
            .build()

        pool.setOnLoadCompleteListener { _, _, status ->
            screamLoaded = (status == 0)
        }

        screamSoundId = pool.load(requireContext(), R.raw.bug_scream, 1)
        soundPool = pool
    }

    private fun startScream() {
        val pool = soundPool ?: return

        if (!screamLoaded || screamStreamId != 0) {
            return
        }

        screamStreamId = pool.play(screamSoundId, 0.9f, 0.9f, 1, -1, 1f)
    }

    private fun stopScream() {
        if (screamStreamId != 0) {
            soundPool?.stop(screamStreamId)
            screamStreamId = 0
        }
    }

    override fun onBonusCollected() {
        startScream()

        if (accelerometer == null) {
            Toast.makeText(
                requireContext(),
                "На этом устройстве нет датчика наклона",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onBonusTick(secondsLeft: Long) {
        textBonus.text =
            if (secondsLeft > 0L) "Бонус: наклоняйте телефон — $secondsLeft с"
            else ""

        if (secondsLeft <= 0L) {
            stopScream()
        }
    }

    override fun onResume() {
        super.onResume()

        accelerometer?.let {
            sensorManager?.registerListener(
                this,
                it,
                SensorManager.SENSOR_DELAY_GAME
            )
        }
    }

    override fun onPause() {
        sensorManager?.unregisterListener(this)
        stopScream()
        super.onPause()
    }

    override fun onSensorChanged(event: SensorEvent) {

        if (event.sensor.type != Sensor.TYPE_ACCELEROMETER) {
            return
        }

        val alpha = 0.15f

        gravityX += alpha * (-event.values[0] - gravityX)
        gravityY += alpha * (event.values[1] - gravityY)

        gameView.setTilt(gravityX, gravityY)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
    }

    override fun onGoldenBugCaught(points: Int) {
        Toast.makeText(
            requireContext(),
            goldRate.let { rate ->
                if (rate != null) {
                    "Золотой таракан! +$points очков (курс ЦБ ${rate.formattedRate()} ₽/г)"
                } else {
                    "Золотой таракан! +$points очков"
                }
            },
            Toast.LENGTH_SHORT
        ).show()
    }

    override fun onGameFinished() {
        textTime.text = "Время: 0"
        stopScream()

        val totalTaps = hits + misses
        val accuracy =
            if (totalTaps == 0) 0
            else hits * 100 / totalTaps

        resultScore.text = "Очки: $score"
        resultHits.text = "Попадания: $hits"
        resultMisses.text = "Промахи: $misses"
        resultAccuracy.text = "Точность: $accuracy%"

        resultPanel.visibility = View.VISIBLE

        saveRecord()
    }

    private fun saveRecord() {
        val player = activePlayer ?: return

        val record = GameRecord(
            userId = player.id,
            score = score,
            hits = hits,
            misses = misses,
            difficulty = player.difficulty,
            roundMinutes = roundMinutes,
            playedAt = System.currentTimeMillis()
        )

        val dao = recordDao

        resultSaved.text = "Проверка рекорда…"

        lifecycleScope.launch {
            val isNewBest = dao.saveIfBetter(record)

            resultSaved.text =
                if (isNewBest) {
                    "Новый личный рекорд игрока «${player.name}»!\nСмотрите вкладку «Рекорды»"
                } else {
                    "Личный рекорд игрока «${player.name}» не побит"
                }
        }
    }

    override fun onDestroyView() {
        gameView.stopGame()
        stopScream()
        soundPool?.release()
        soundPool = null
        screamLoaded = false
        super.onDestroyView()
    }
}
