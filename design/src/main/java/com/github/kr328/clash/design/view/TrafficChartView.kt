package com.github.kr328.clash.design.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View
import kotlin.math.max
import kotlin.math.pow

/** A compact rolling 60-second chart for the live Clash upload/download rates. */
class TrafficChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : View(context, attrs) {
    private data class Sample(val upload: Float, val download: Float)

    private val samples = ArrayDeque<Sample>(60)
    private val density = resources.displayMetrics.density
    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(32, 120, 135, 160)
        strokeWidth = 1f * density
    }
    private val downloadPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(91, 128, 255)
        strokeWidth = 2.5f * density
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        style = Paint.Style.STROKE
    }
    private val uploadPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(28, 201, 170)
        strokeWidth = 2.5f * density
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        style = Paint.Style.STROKE
    }
    private val downloadFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(28, 91, 128, 255)
        style = Paint.Style.FILL
    }
    private val uploadFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(24, 28, 201, 170)
        style = Paint.Style.FILL
    }

    fun addSample(encodedRates: Long) {
        val upload = decodeRate(encodedRates ushr 32)
        val download = decodeRate(encodedRates and 0xFFFFFFFFL)
        synchronized(samples) {
            samples.addLast(Sample(upload, download))
            while (samples.size > 60) samples.removeFirst()
        }
        postInvalidateOnAnimation()
    }

    fun clearSamples() {
        synchronized(samples) { samples.clear() }
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val left = 2f * density
        val right = width - 2f * density
        val top = 8f * density
        val bottom = height - 7f * density
        if (right <= left || bottom <= top) return

        for (line in 0..3) {
            val y = top + (bottom - top) * line / 3f
            canvas.drawLine(left, y, right, y, gridPaint)
        }

        val snapshot = synchronized(samples) { samples.toList() }
        if (snapshot.isEmpty()) return
        val maxRate = max(
            1024f,
            snapshot.maxOf { max(it.upload, it.download) } * 1.18f,
        )
        val downloadPath = makePath(snapshot, left, right, top, bottom, maxRate) { it.download }
        val uploadPath = makePath(snapshot, left, right, top, bottom, maxRate) { it.upload }

        val downloadArea = Path(downloadPath).apply {
            lineTo(right, bottom)
            lineTo(left, bottom)
            close()
        }
        val uploadArea = Path(uploadPath).apply {
            lineTo(right, bottom)
            lineTo(left, bottom)
            close()
        }
        canvas.drawPath(downloadArea, downloadFillPaint)
        canvas.drawPath(uploadArea, uploadFillPaint)
        canvas.drawPath(downloadPath, downloadPaint)
        canvas.drawPath(uploadPath, uploadPaint)
    }

    private fun makePath(
        values: List<Sample>,
        left: Float,
        right: Float,
        top: Float,
        bottom: Float,
        maxRate: Float,
        value: (Sample) -> Float,
    ): Path = Path().apply {
        val denominator = max(1, values.size - 1)
        values.forEachIndexed { index, sample ->
            val x = left + (right - left) * index / denominator
            val y = bottom - (bottom - top) * (value(sample) / maxRate).coerceIn(0f, 1f)
            if (index == 0) moveTo(x, y) else lineTo(x, y)
        }
    }

    private fun decodeRate(packed: Long): Float {
        val unit = ((packed ushr 30) and 0x3).toInt()
        val mantissa = packed and 0x3FFFFFFFL
        return (mantissa.toDouble() * 1024.0.pow(unit)).toFloat()
    }
}
