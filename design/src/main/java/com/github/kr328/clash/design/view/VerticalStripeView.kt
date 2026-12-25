package com.github.kr328.clash.design.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View

class VerticalStripeView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : View(context, attrs) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stripeWidth = 2f * resources.displayMetrics.density

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        var x = 0f
        var index = 0
        while (x < width) {
            paint.color = if (index % 2 == 0) Color.BLACK else Color.WHITE
            canvas.drawRect(x, 0f, (x + stripeWidth).coerceAtMost(width.toFloat()), height.toFloat(), paint)
            x += stripeWidth
            index++
        }
    }
}
