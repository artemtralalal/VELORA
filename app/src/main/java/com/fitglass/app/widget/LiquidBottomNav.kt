package com.fitglass.app.widget

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.VelocityTracker
import android.view.View
import android.view.animation.DecelerateInterpolator
import androidx.core.content.ContextCompat
import androidx.dynamicanimation.animation.FloatPropertyCompat
import androidx.dynamicanimation.animation.SpringAnimation
import androidx.dynamicanimation.animation.SpringForce
import com.fitglass.app.R
import kotlin.math.*

class LiquidBottomNav @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    interface OnTabSelected { fun onTabSelected(index: Int, fromUser: Boolean) }

    private val icons = intArrayOf(R.drawable.ic_home, R.drawable.ic_graph, R.drawable.ic_exercise, R.drawable.ic_rewards, R.drawable.ic_settings)
    private val labels = arrayOf("Главная", "График", "Упр.", "Награды", "Настр.")

    var onTabSelected: OnTabSelected? = null
    var selectedIndex: Int = 0
        private set

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#33FFFFFF") }
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = dp(1f); color = Color.parseColor("#66FFFFFF") }
    private val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#55FFFFFF") }
    private val pillStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = dp(1f); color = Color.parseColor("#99FFFFFF") }
    private val iconPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { colorFilter = PorterDuffColorFilter(Color.WHITE, PorterDuff.Mode.SRC_IN) }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = dp(9f); textAlign = Paint.Align.CENTER; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }

    private var pillCenterX = 0f
    private var pillWidth = 0f
    private var pillHeight = 0f
    private var dragging = false
    private var lastX = 0f
    private var velocityTracker: VelocityTracker? = null
    private var stretch = 1f
    private var squash = 1f
    private var spring: SpringAnimation? = null

    private val iconBitmaps by lazy {
        icons.map { id ->
            val d = ContextCompat.getDrawable(context, id)!!
            val bmp = Bitmap.createBitmap(dpI(24f), dpI(24f), Bitmap.Config.ARGB_8888)
            val c = Canvas(bmp)
            d.setBounds(0, 0, c.width, c.height)
            d.draw(c)
            bmp
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        pillWidth = (w - dp(24f)) / 5f - dp(4f)
        pillHeight = h - dp(16f)
        if (pillCenterX == 0f) pillCenterX = centerFor(selectedIndex)
    }

    fun setSelected(index: Int, animate: Boolean = true, fromUser: Boolean = false) {
        val clamped = index.coerceIn(0, 4)
        if (clamped == selectedIndex && !animate) return
        selectedIndex = clamped
        animatePillTo(centerFor(clamped), animate)
        onTabSelected?.onTabSelected(clamped, fromUser)
        invalidate()
    }

    private fun centerFor(index: Int): Float {
        val contentW = width - dp(24f)
        val slot = contentW / 5f
        return dp(12f) + slot * index + slot / 2f
    }

    private fun nearestIndex(x: Float): Int {
        val contentW = width - dp(24f)
        val slot = contentW / 5f
        return (((x - dp(12f)) / slot).roundToInt()).coerceIn(0, 4)
    }

    private fun animatePillTo(target: Float, animate: Boolean) {
        spring?.cancel()
        if (!animate) { pillCenterX = target; stretch = 1f; squash = 1f; invalidate(); return }
        val prop = object : FloatPropertyCompat<LiquidBottomNav>("pillX") {
            override fun getValue(obj: LiquidBottomNav): Float = obj.pillCenterX
            override fun setValue(obj: LiquidBottomNav, value: Float) { obj.pillCenterX = value; obj.invalidate() }
        }
        spring = SpringAnimation(this, prop, target).apply {
            spring = SpringForce(target).setStiffness(SpringForce.STIFFNESS_LOW).setDampingRatio(0.72f)
            addEndListener { _, _, _, _ -> animateShapeBack() }
            start()
        }
    }

    private fun animateShapeBack() {
        ValueAnimator.ofFloat(stretch, 1f).apply {
            duration = 220; interpolator = DecelerateInterpolator()
            addUpdateListener { stretch = it.animatedValue as Float; squash = 1f + (1f - stretch) * 0.25f; invalidate() }
            start()
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val desiredH = (76 * resources.displayMetrics.density).toInt()
        val h = resolveSize(desiredH, heightMeasureSpec)
        val w = resolveSize(suggestedMinimumWidth, widthMeasureSpec)
        setMeasuredDimension(w, h)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val r = height / 2f
        val bgRect = RectF(dp(4f), dp(4f), width - dp(4f), height - dp(4f))
        canvas.drawRoundRect(bgRect, r, r, bgPaint)
        canvas.drawRoundRect(bgRect, r, r, strokePaint)

        val pw = pillWidth * stretch
        val ph = pillHeight * squash
        val left = (pillCenterX - pw / 2f).coerceIn(dp(8f), width - dp(8f) - pw)
        val top = (height - ph) / 2f
        val pillRect = RectF(left, top, left + pw, top + ph)
        canvas.drawRoundRect(pillRect, ph / 2f, ph / 2f, pillPaint)
        canvas.drawRoundRect(pillRect, ph / 2f, ph / 2f, pillStroke)

        val contentW = width - dp(24f)
        val slot = contentW / 5f
        for (i in 0 until 5) {
            val cx = dp(12f) + slot * i + slot / 2f
            val bmp = iconBitmaps[i]
            val iconTop = height / 2f - dp(16f)
            val alpha = if (i == selectedIndex) 255 else 170
            iconPaint.alpha = alpha
            canvas.drawBitmap(bmp, cx - bmp.width / 2f, iconTop, iconPaint)
            textPaint.alpha = alpha
            canvas.drawText(labels[i], cx, height / 2f + dp(14f), textPaint)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                velocityTracker?.recycle()
                velocityTracker = VelocityTracker.obtain()
                velocityTracker?.addMovement(event)
                dragging = abs(event.x - pillCenterX) < pillWidth * 0.7f || event.y in dp(0f)..height.toFloat()
                lastX = event.x
                spring?.cancel()
                parent?.requestDisallowInterceptTouchEvent(true)
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                velocityTracker?.addMovement(event)
                val dx = event.x - lastX
                lastX = event.x
                pillCenterX = (pillCenterX + dx).coerceIn(dp(40f), width - dp(40f))
                velocityTracker?.computeCurrentVelocity(1000)
                val vx = abs(velocityTracker?.xVelocity ?: 0f)
                val t = (vx / 3500f).coerceIn(0f, 1f)
                stretch = 1f + 0.28f * t
                squash = 1f - 0.10f * t
                invalidate()
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                velocityTracker?.addMovement(event)
                velocityTracker?.computeCurrentVelocity(1000)
                val vx = velocityTracker?.xVelocity ?: 0f
                val projected = pillCenterX + vx * 0.06f
                val idx = nearestIndex(projected)
                setSelected(idx, animate = true, fromUser = true)
                velocityTracker?.recycle(); velocityTracker = null
                dragging = false
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    private fun dp(v: Float) = v * resources.displayMetrics.density
    private fun dpI(v: Float) = dp(v).roundToInt()
}
