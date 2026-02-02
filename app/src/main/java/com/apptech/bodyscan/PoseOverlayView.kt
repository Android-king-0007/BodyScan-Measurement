package com.apptech.bodyscan

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import com.google.mediapipe.tasks.components.containers.NormalizedLandmark

class PoseOverlayView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private var landmarks: List<NormalizedLandmark>? = null
    private var poseValid: Boolean = false

    private val pointPaint = Paint().apply {
        style = Paint.Style.FILL
        strokeWidth = 8f
        isAntiAlias = true
    }

    private val linePaint = Paint().apply {
        style = Paint.Style.STROKE
        strokeWidth = 5f
        isAntiAlias = true
    }

    fun setPose(
        landmarks: List<NormalizedLandmark>,
        isValid: Boolean
    ) {
        this.landmarks = landmarks
        this.poseValid = isValid
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val lm = landmarks ?: return

        val color = if (poseValid) Color.GREEN else Color.RED
        pointPaint.color = color
        linePaint.color = color

        drawConnections(canvas, lm)
        drawPoints(canvas, lm)
    }

    private fun drawPoints(canvas: Canvas, lm: List<NormalizedLandmark>) {
        lm.forEach {
            val x = it.x() * width
            val y = it.y() * height
            canvas.drawCircle(x, y, 8f, pointPaint)
        }
    }

    private fun drawConnections(canvas: Canvas, lm: List<NormalizedLandmark>) {
        val connections = listOf(
            11 to 13, 13 to 15, // Left arm
            12 to 14, 14 to 16, // Right arm
            11 to 12,           // Shoulders
            11 to 23, 12 to 24, // Torso
            23 to 24,           // Hips
            23 to 25, 25 to 27, // Left leg
            24 to 26, 26 to 28  // Right leg
        )

        connections.forEach { (start, end) ->
            val s = lm[start]
            val e = lm[end]

            canvas.drawLine(
                s.x() * width,
                s.y() * height,
                e.x() * width,
                e.y() * height,
                linePaint
            )
        }
    }
}