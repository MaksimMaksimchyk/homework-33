package com.example.homework_33

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator
import androidx.core.graphics.toColorInt

class MyProgressBar(context: Context, attr: AttributeSet) : View(context, attr) {

    private val paint = Paint()
    private var progress = 0
    private val strokeWidth = 20f
    private val rectF = RectF()

    fun setProgress(newProgress: Int) {
        val animator: ValueAnimator = ValueAnimator.ofInt(progress, newProgress)
        animator.duration = 1000
        animator.interpolator = DecelerateInterpolator()
        animator.addUpdateListener { animation ->
            progress = animation.animatedValue as Int
            invalidate()
        }
        animator.start()
    }

    fun resize(view: View, newSizePx: Int) {
        val startSize = view.width
        val animator = ValueAnimator.ofInt(startSize, newSizePx)
        animator.duration = 1000
        animator.addUpdateListener { animation ->
            val animatedValue = animation.animatedValue as Int
            view.layoutParams.width = animatedValue
            view.layoutParams.height = animatedValue
            view.requestLayout()

        }
        animator.start()
    }

    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.LTGRAY
    }

    private val progressPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val width = width.toFloat()
        val height = height.toFloat()
        val size = Math.min(width, height) - strokeWidth

        rectF.set(
            (width - size) / 2,
            (height - size) / 2,
            (width + size) / 2,
            (height + size) / 2
        )

        canvas.drawOval(rectF, backgroundPaint)

        progressPaint.color = when {
            progress < 30 -> Color.RED
            progress < 70 -> "#FFA500".toColorInt()
            else -> Color.GREEN
        }

        val sweepAngle = (progress.toFloat() / 100f) * 360f
        canvas.drawArc(rectF, -90f, sweepAngle, true, progressPaint)
    }
}