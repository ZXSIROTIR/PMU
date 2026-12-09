package com.ip312.labs

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.SeekBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.ip312.labs.data.SettingsRepository
import org.koin.android.ext.android.inject

class Settings : Fragment() {

    private val settings: SettingsRepository by inject()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.settings, container, false)
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val current = settings.load()

        bindSeekBar(
            view, R.id.seekSpeed, R.id.textSpeed, current.speedProgress,
            label = { p -> "Скорость игры: ${p + 1}" }
        ) { p -> settings.update { it.copy(speedProgress = p) } }

        bindSeekBar(
            view, R.id.seekCockroaches, R.id.textCockroaches, current.maxBugsProgress,
            label = { p -> "Максимум тараканов: ${p + 1}" }
        ) { p -> settings.update { it.copy(maxBugsProgress = p) } }

        bindSeekBar(
            view, R.id.seekBonus, R.id.textBonus, current.bonusProgress,
            label = { p -> "Интервал бонусов: ${p + 1} сек." }
        ) { p -> settings.update { it.copy(bonusProgress = p) } }

        bindSeekBar(
            view, R.id.seekRound, R.id.textRound, current.roundProgress,
            label = { p -> "Длительность раунда: ${p + 1} мин." }
        ) { p -> settings.update { it.copy(roundProgress = p) } }

        bindSeekBar(
            view, R.id.seekBugSize, R.id.textBugSize, current.sizeProgress,
            label = { p -> "Размер жуков: ${p + 1}" }
        ) { p -> settings.update { it.copy(sizeProgress = p) } }

        view.findViewById<CheckBox>(R.id.checkArachno).apply {
            isChecked = current.arachnophobia

            setOnCheckedChangeListener { _, checked ->
                settings.update { it.copy(arachnophobia = checked) }
            }
        }
    }

    private fun bindSeekBar(
        root: View,
        seekId: Int,
        textId: Int,
        progress: Int,
        label: (Int) -> String,
        onChange: (Int) -> Unit
    ) {
        val seek = root.findViewById<SeekBar>(seekId)
        val text = root.findViewById<TextView>(textId)

        seek.progress = progress
        text.text = label(progress)

        seek.setOnSeekBarChangeListener(
            object : SeekBar.OnSeekBarChangeListener {

                override fun onProgressChanged(
                    seekBar: SeekBar?,
                    progress: Int,
                    fromUser: Boolean
                ) {
                    text.text = label(progress)
                    onChange(progress)
                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) {
                }

                override fun onStopTrackingTouch(seekBar: SeekBar?) {
                }
            }
        )
    }
}
