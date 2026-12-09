package com.ip312.labs.game

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.ip312.labs.R

class BugScreamPlayer(
    private val context: Context
) : DefaultLifecycleObserver {

    private var pool: SoundPool? = null
    private var soundId = 0
    private var streamId = 0

    private var loaded = false
    private var active = false
    private var wanted = false

    override fun onCreate(owner: LifecycleOwner) {

        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val soundPool = SoundPool.Builder()
            .setMaxStreams(2)
            .setAudioAttributes(attributes)
            .build()

        soundPool.setOnLoadCompleteListener { _, _, status ->
            loaded = (status == 0)
            apply()
        }

        soundId = soundPool.load(context, R.raw.bug_scream, 1)
        pool = soundPool
    }

    override fun onResume(owner: LifecycleOwner) {
        active = true
        apply()
    }

    override fun onPause(owner: LifecycleOwner) {
        active = false
        apply()
    }

    override fun onDestroy(owner: LifecycleOwner) {
        stop()
        pool?.release()
        pool = null
        loaded = false
    }

    fun setPlaying(play: Boolean) {
        wanted = play
        apply()
    }

    private fun apply() {
        if (wanted && active && loaded) {
            start()
        } else {
            stop()
        }
    }

    private fun start() {
        if (streamId == 0) {
            streamId = pool?.play(soundId, 0.9f, 0.9f, 1, -1, 1f) ?: 0
        }
    }

    private fun stop() {
        if (streamId != 0) {
            pool?.stop(streamId)
            streamId = 0
        }
    }
}
