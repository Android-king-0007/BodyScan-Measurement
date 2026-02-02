package com.apptech.bodyscan

import android.content.Context
import android.graphics.Bitmap
import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarker
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode

class PoseAnalyzer(
    context: Context,
    private val viewModel: CameraViewModel
) : ImageAnalysis.Analyzer {

    private val landmarker: PoseLandmarker
    private val yuvConverter = YuvToRgbConverter(context)

    init {
        val options = PoseLandmarker.PoseLandmarkerOptions.builder()
            .setBaseOptions(
                BaseOptions.builder()
                    .setModelAssetPath("pose_landmarker_lite.task")
                    .build()
            )
            .setRunningMode(RunningMode.LIVE_STREAM)
            .setResultListener { result, _ ->
                result.landmarks().firstOrNull()?.let {
                    viewModel.onPoseResult(it)
                }
            }
            .build()

        landmarker = PoseLandmarker.createFromOptions(context, options)
    }

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        val image = imageProxy.image ?: run {
            imageProxy.close()
            return
        }

        val bitmap = Bitmap.createBitmap(
            image.width,
            image.height,
            Bitmap.Config.ARGB_8888
        )

        yuvConverter.toBitmap(image, bitmap)

        val mpImage = BitmapImageBuilder(bitmap).build()

        landmarker.detectAsync(mpImage, imageProxy.imageInfo.timestamp)

        imageProxy.close()
    }
}