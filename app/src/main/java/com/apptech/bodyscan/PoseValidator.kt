package com.apptech.bodyscan

import com.google.mediapipe.formats.proto.LandmarkProto

object PoseValidator {

    fun isPoseValid(landmarks: List<LandmarkProto.NormalizedLandmark>): Boolean {
        val required = listOf(
            TTSManager.PoseIndex.NOSE,
            TTSManager.PoseIndex.LEFT_SHOULDER,
            TTSManager.PoseIndex.RIGHT_SHOULDER,
            TTSManager.PoseIndex.LEFT_HIP,
            TTSManager.PoseIndex.RIGHT_HIP,
            TTSManager.PoseIndex.LEFT_ANKLE,
            TTSManager.PoseIndex.RIGHT_ANKLE
        )

        return required.all { index ->
            landmarks[index].visibility > 0.6f
        }
    }
}