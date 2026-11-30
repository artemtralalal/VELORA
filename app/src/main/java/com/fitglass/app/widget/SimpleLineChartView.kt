package com.fitglass.app.widget

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import com.fitglass.app.data.WeightEntry
import kotlin.math.max
import kotlin.math.min

class SimpleLineChartView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {
    private var entries: List<WeightEntry> = emptyList()
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFFFA45B"); strokeWidth = dp(3f); style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND }
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val pointPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; style = Paint.Style.FILL }
    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#33FFFFFF"); strokeWidth = dp(1f) }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#CCFFFFFF"); textSize = dp(10f) }

    fun setEntries(list: List<WeightEntry>) { entries = list.sortedBy { it.timestamp }; invalidate() }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val desiredH = (220 * resources.displayMetrics.density).toInt()
        setMeasuredDimension(resolveSize(suggestedMinimumWidth, widthMeasureSpec), resolveSize(desiredH, heightMeasureSpec))
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val padL = dp(36f); val padR = dp(16f); val padT = dp(16f); val padB = dp(28f)
        val w = width - padL - padR
        val h = height - padT - padB
        if (w <= 0 || h <= 0) return

        for (i in 0..3) {
            val y = padT + h * i / 3f
            canvas.drawLine(padL, y, padL + w, y, gridPaint)
        }

        if (entries.isEmpty()) {
            textPaint.textAlign = Paint.Align.CENTER
            canvas.drawText("Нет данных", width / 2f, height / 2f, textPaint)
            return
        }
        val minW = entries.minOf { it.weightKg }
        val maxW = entries.maxOf { it.weightKg }
        val span = max(1f, maxW - minW)
        val minYv = minW - span * 0.2f
        val maxYv = maxW + span * 0.2f
        val range = max(1f, maxYv - minYv)

        fun x(i: Int): Float = padL + if (entries.size == 1) w / 2f else w * i / (entries.size - 1).toFloat()
        fun y(v: Float): Float = padT + h - (v - minYv) / range * h

        val path = Path()
        entries.forEachIndexed { i, e ->
            val px = x(i); val py = y(e.weightKg)
            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        val fill = Path(path)
        fill.lineTo(x(entries.lastIndex), padT + h)
        fill.lineTo(x(0), padT + h)
        fill.close()
        fillPaint.shader = LinearGradient(0f, padT, 0f, padT + h, Color.parseColor("#66FFA45B"), Color.TRANSPARENT, Shader.TileMode.CLAMP)
        canvas.drawPath(fill, fillPaint)
        canvas.drawPath(path, linePaint)
        entries.forEachIndexed { i, e ->
            canvas.drawCircle(x(i), y(e.weightKg), dp(4f), pointPaint)
        }
        textPaint.textAlign = Paint.Align.LEFT
        canvas.drawText(String.format("%.1f", maxYv), 2f, padT + dp(4f), textPaint)
        canvas.drawText(String.format("%.1f", minYv), 2f, padT + h, textPaint)
    }

    private fun dp(v: Float) = v * resources.displayMetrics.density
}
