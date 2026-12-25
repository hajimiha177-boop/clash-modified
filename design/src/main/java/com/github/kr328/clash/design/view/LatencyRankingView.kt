package com.github.kr328.clash.design.view

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.util.AttributeSet
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import com.github.kr328.clash.core.model.Proxy
import com.github.kr328.clash.design.R
import com.github.kr328.clash.design.util.resolveThemedColor
import com.google.android.material.R as MaterialR
import kotlin.math.roundToInt

class LatencyRankingView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : LinearLayout(context, attrs) {
    private val normalColor = context.resolveThemedColor(MaterialR.attr.colorControlNormal)
    private val accentColor = context.resolveThemedColor(MaterialR.attr.colorPrimary)

    init {
        orientation = VERTICAL
        setNodes(emptyList())
    }

    fun setNodes(nodes: List<Proxy>) {
        removeAllViews()
        val top = nodes.take(10)
        if (top.isEmpty()) {
            addView(TextView(context).apply {
                text = context.getString(R.string.latency_empty)
                setTextColor(withAlpha(normalColor, 165))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(2), dp(9), dp(2), dp(9))
            }, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
            return
        }

        top.forEachIndexed { index, proxy ->
            val row = LinearLayout(context).apply {
                orientation = HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            val rank = TextView(context).apply {
                text = (index + 1).toString().padStart(2, '0')
                setTextColor(accentColor)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
                typeface = Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER
                background = GradientDrawable().apply {
                    cornerRadius = dp(9).toFloat()
                    setColor(withAlpha(accentColor, 36))
                }
            }
            row.addView(rank, LayoutParams(dp(30), dp(28)))

            val labels = LinearLayout(context).apply {
                orientation = VERTICAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(11), 0, dp(8), 0)
            }
            val title = TextView(context).apply {
                text = proxy.title.ifBlank { proxy.name }
                setTextColor(normalColor)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
                typeface = Typeface.DEFAULT_BOLD
                maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
            }
            val subtitle = TextView(context).apply {
                text = proxy.subtitle.ifBlank { proxy.type }
                setTextColor(withAlpha(normalColor, 155))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
                maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
            }
            labels.addView(title, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
            labels.addView(subtitle, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
            row.addView(labels, LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f))

            val latencyColor = if (proxy.delay <= 250) Color.rgb(21, 151, 112) else Color.rgb(205, 132, 29)
            val latency = TextView(context).apply {
                text = context.getString(R.string.format_latency, proxy.delay)
                setTextColor(latencyColor)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                typeface = Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER
                background = GradientDrawable().apply {
                    cornerRadius = dp(20).toFloat()
                    setColor(withAlpha(latencyColor, 30))
                }
                setPadding(dp(10), dp(6), dp(10), dp(6))
            }
            row.addView(latency, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT))
            addView(row, LayoutParams(LayoutParams.MATCH_PARENT, dp(48)))

            if (index < top.lastIndex) {
                addView(View(context).apply {
                    setBackgroundColor(withAlpha(normalColor, 30))
                }, LayoutParams(LayoutParams.MATCH_PARENT, dp(1)))
            }
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).roundToInt()

    private fun withAlpha(color: Int, alpha: Int): Int =
        (color and 0x00FFFFFF) or (alpha.coerceIn(0, 255) shl 24)
}
