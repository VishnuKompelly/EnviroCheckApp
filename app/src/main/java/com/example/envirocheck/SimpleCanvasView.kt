package com.example.envirocheck

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View

class SimpleCanvasView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 36f
        textAlign = Paint.Align.CENTER
    }
    private var numericLux = 0f
    private var isNearObject = false
    private var haloColor = Color.rgb(40, 50, 75)

    fun updateVisuals(luxString: String, proximityString: String) {
        numericLux = luxString.trim().substringBefore(" ").toFloatOrNull()
            ?.takeIf { it.isFinite() && it >= 0f } ?: 0f
        isNearObject = proximityString.equals("Near Objects", ignoreCase = true)
        haloColor = when {
            numericLux > 600f -> Color.rgb(255, 180, 0)
            numericLux > 250f -> Color.rgb(255, 220, 90)
            numericLux > 50f -> Color.rgb(90, 160, 220)
            else -> Color.rgb(40, 50, 75)
        }
        contentDescription = "${numericLux.toInt()} lux. " +
            if (isNearObject) "Obstacle detected" else "Zone clear"
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.save()
        canvas.translate(width / 2f, height / 2f)

        val scale = minOf(resources.displayMetrics.density / 2.625f, width / 620f, height / 700f)
        canvas.scale(scale, scale)
        strokePaint.color = Color.argb(60, 255, 255, 255)
        strokePaint.strokeWidth = 2f
        canvas.drawLine(-280f, 0f, 280f, 0f, strokePaint)
        canvas.drawLine(0f, -280f, 0f, 280f, strokePaint)
        if (isNearObject) {
            strokePaint.color = Color.rgb(235, 77, 75)
            strokePaint.strokeWidth = 6f
            canvas.drawCircle(0f, 0f, 260f, strokePaint)
            strokePaint.strokeWidth = 3f
            canvas.drawCircle(0f, 0f, 210f, strokePaint)
        } else {
            strokePaint.color = Color.rgb(0, 200, 60)
            strokePaint.strokeWidth = 4f
            canvas.drawCircle(0f, 0f, 200f, strokePaint)
        }
        val glowRadius = (100f + numericLux / 1000f * 70f).coerceIn(100f, 170f)
        fillPaint.color = Color.argb(70, Color.red(haloColor), Color.green(haloColor), Color.blue(haloColor))
        canvas.drawCircle(0f, 0f, glowRadius, fillPaint)
        fillPaint.color = haloColor
        canvas.drawCircle(0f, 0f, 75f, fillPaint)
        textPaint.color = if (numericLux > 250f) Color.BLACK else Color.WHITE
        canvas.drawText("${numericLux.toInt()} lx", 0f, 12f, textPaint)
        textPaint.color = if (isNearObject) Color.rgb(235, 77, 75) else Color.rgb(0, 200, 60)
        canvas.drawText(if (isNearObject) "OBSTACLE DETECTED" else "ZONE CLEAR", 0f, 320f, textPaint)
        canvas.restore()
    }
}
