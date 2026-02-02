package com.apptech.bodyscan

import androidx.lifecycle.ViewModel
import com.google.mediapipe.formats.proto.LandmarkProto
import kotlinx.coroutines.flow.MutableStateFlow

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.google.mediapipe.tasks.components.containers.NormalizedLandmark

class CameraViewModel : ViewModel() {

    // 🔹 Pose landmarks
    private val _poseLandmarks = MutableLiveData<List<NormalizedLandmark>>()
    val poseLandmarks: LiveData<List<NormalizedLandmark>> = _poseLandmarks

    // 🔹 Pose validity (RED / GREEN)
    private val _poseValid = MutableLiveData(false)
    val poseValid: LiveData<Boolean> = _poseValid

    // 🔹 Rotation progress (0–100)
    private val _rotationProgress = MutableLiveData(0)
    val rotationProgress: LiveData<Int> = _rotationProgress

    // 🔹 Instruction text (voice sync)
    private val _instructionText =
        MutableLiveData("Stand straight and face the camera")
    val instructionText: LiveData<String> = _instructionText

    /**
     * Called from PoseAnalyzer when MediaPipe returns landmarks
     */
    fun onPoseResult(landmarks: List<NormalizedLandmark>) {
        _poseLandmarks.postValue(landmarks)

        val valid = validatePose(landmarks)
        _poseValid.postValue(valid)

        if (valid) {
            _instructionText.postValue("Slowly rotate your body")
            updateRotation(landmarks)
        } else {
            _instructionText.postValue("Adjust your position")
            _rotationProgress.postValue(0)
        }
    }

    /**
     * Basic pose validation (MVP)
     */
    private fun validatePose(lm: List<NormalizedLandmark>): Boolean {
        if (lm.size < 33) return false

        val leftShoulder = lm[11]
        val rightShoulder = lm[12]
        val leftHip = lm[23]
        val rightHip = lm[24]

        // Shoulders & hips should be visible and roughly level
        val shoulderDiff = kotlin.math.abs(leftShoulder.y() - rightShoulder.y())
        val hipDiff = kotlin.math.abs(leftHip.y() - rightHip.y())

        return shoulderDiff < 0.05f && hipDiff < 0.05f
    }

    /**
     * Rotation progress (very basic version)
     */
    private fun updateRotation(lm: List<NormalizedLandmark>) {
        val leftShoulder = lm[11]
        val rightShoulder = lm[12]

        val diff = kotlin.math.abs(leftShoulder.x() - rightShoulder.x())
        val progress = (diff * 100).coerceIn(0f, 100f).toInt()
        _rotationProgress.postValue(progress)
    }
}