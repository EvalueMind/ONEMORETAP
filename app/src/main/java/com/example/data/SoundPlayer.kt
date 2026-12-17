package com.example.audio

import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Handler
import android.os.Looper

class SoundPlayer(private val soundEnabledProvider: () -> Boolean) {
    // Lower volume (40 instead of 80) for a soft, calming, ambient feel
    private val toneGenerator = try {
        ToneGenerator(AudioManager.STREAM_MUSIC, 40)
    } catch (e: Exception) {
        null
    }

    // Soft pentatonic tones for gentle marimba/kalimba-like feedback
    private val notes = arrayOf(
        ToneGenerator.TONE_PROP_BEEP,
        ToneGenerator.TONE_DTMF_2,
        ToneGenerator.TONE_DTMF_4,
        ToneGenerator.TONE_DTMF_5,
        ToneGenerator.TONE_DTMF_7
    )

    private val handler = Handler(Looper.getMainLooper())

    fun playTapSound(index: Int) {
        if (!soundEnabledProvider()) return
        try {
            val note = notes[index % notes.size]
            // Very short duration (35ms) for a delicate wooden tap
            toneGenerator?.startTone(note, 35)
        } catch (e: Exception) {
            // Ignore if tone generator fails
        }
    }

    fun playWinChord() {
        if (!soundEnabledProvider()) return
        try {
            // Soft, warm resolving arpeggio
            toneGenerator?.startTone(ToneGenerator.TONE_DTMF_2, 80)
            handler.postDelayed({ toneGenerator?.startTone(ToneGenerator.TONE_DTMF_4, 90) }, 120)
            handler.postDelayed({ toneGenerator?.startTone(ToneGenerator.TONE_DTMF_7, 120) }, 240)
            handler.postDelayed({ toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 200) }, 380)
        } catch (e: Exception) {
            // Ignore
        }
    }

    fun release() {
        try {
            toneGenerator?.release()
        } catch (e: Exception) {
            // Ignore
        }
    }
}
