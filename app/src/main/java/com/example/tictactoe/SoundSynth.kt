package com.example.tictactoe

import android.media.AudioManager
import android.media.ToneGenerator
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

object SoundSynth {
    private var toneGenerator: ToneGenerator? = null

    init {
        try {
            toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 85)
        } catch (e: Exception) {
            Log.e("SoundSynth", "Failed to initialize ToneGenerator", e)
        }
    }

    fun playTap() {
        CoroutineScope(Dispatchers.Default).launch {
            try {
                // Short crisp click
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 70)
            } catch (e: Exception) {
                Log.e("SoundSynth", "Error playing tap tone", e)
            }
        }
    }

    fun playWin() {
        CoroutineScope(Dispatchers.Default).launch {
            try {
                // Energetic ascending game tones
                toneGenerator?.startTone(ToneGenerator.TONE_CDMA_PIP, 120)
                delay(150)
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 120)
                delay(150)
                toneGenerator?.startTone(ToneGenerator.TONE_CDMA_HIGH_L, 250)
            } catch (e: Exception) {
                Log.e("SoundSynth", "Error playing win tone", e)
            }
        }
    }

    fun playTie() {
        CoroutineScope(Dispatchers.Default).launch {
            try {
                // Soft double flat tone
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_NACK, 180)
                delay(220)
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_NACK, 180)
            } catch (e: Exception) {
                Log.e("SoundSynth", "Error playing tie tone", e)
            }
        }
    }

    fun playButton() {
        CoroutineScope(Dispatchers.Default).launch {
            try {
                // Quick transition tone
                toneGenerator?.startTone(ToneGenerator.TONE_CDMA_SOFT_ERROR_LITE, 80)
            } catch (e: Exception) {
                Log.e("SoundSynth", "Error playing button tone", e)
            }
        }
    }
}
