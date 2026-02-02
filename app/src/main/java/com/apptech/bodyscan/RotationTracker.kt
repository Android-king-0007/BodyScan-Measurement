package com.apptech.bodyscan

import android.content.Context
import android.speech.tts.TextToSpeech
import com.google.mediapipe.formats.proto.LandmarkProto
import java.util.Locale

class RotationTracker {
    private var lastX: Float? = null
    private var progress = 0f


    fun update(currentX: Float): Float {
        lastX?.let { progress += kotlin.math.abs(currentX - it) }
        lastX = currentX
        return (progress / 0.6f).coerceIn(0f, 1f)
    }
}


// =====================================
// CalibrationEngine.kt
// =====================================


object CalibrationEngine {
    fun scale(userHeightCm: Float, head: Float, ankle: Float): Float {
        return userHeightCm / kotlin.math.abs(head - ankle)
    }
}


// =====================================
// MeasurementEngine.kt
// =====================================


object MeasurementEngine {
    fun distance(a: LandmarkProto.NormalizedLandmark, b: LandmarkProto.NormalizedLandmark): Float {
        val dx = a.x - b.x
        val dy = a.y - b.y
        return kotlin.math.sqrt(dx * dx + dy * dy)
    }
}


// =====================================
// TTSManager.kt
// =====================================


class TTSManager(context: Context) : TextToSpeech.OnInitListener {
    private val tts = TextToSpeech(context, this)
    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts.language = Locale.US
        }
    }
    fun speak(text: String) {
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, text)
    }

    object PoseIndex {
        const val NOSE = 0

        const val LEFT_SHOULDER = 11
        const val RIGHT_SHOULDER = 12

        const val LEFT_ELBOW = 13
        const val RIGHT_ELBOW = 14

        const val LEFT_WRIST = 15
        const val RIGHT_WRIST = 16

        const val LEFT_HIP = 23
        const val RIGHT_HIP = 24

        const val LEFT_KNEE = 25
        const val RIGHT_KNEE = 26

        const val LEFT_ANKLE = 27
        const val RIGHT_ANKLE = 28
    }
}