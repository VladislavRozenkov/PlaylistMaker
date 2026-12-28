package com.practicum.playlistmaker.player.presentation

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import androidx.core.graphics.drawable.toBitmap
import com.practicum.playlistmaker.R

class PlaybackButtonView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val playBitmap: Bitmap?
    private val pauseBitmap: Bitmap?
    private val buttonRect = RectF()
    private val paint = Paint(Paint.FILTER_BITMAP_FLAG)

    private var isPlaying = false

    init {
        val attributes = context.obtainStyledAttributes(
            attrs,
            R.styleable.PlaybackButtonView,
            defStyleAttr,
            0
        )

        try {
            playBitmap = attributes.getDrawable(
                R.styleable.PlaybackButtonView_playIcon
            )?.toBitmap()

            pauseBitmap = attributes.getDrawable(
                R.styleable.PlaybackButtonView_pauseIcon
            )?.toBitmap()
        } finally {
            attributes.recycle()
        }
    }

    fun setPlaybackState(isPlaying: Boolean) {
        if (this.isPlaying == isPlaying) return

        this.isPlaying = isPlaying
        contentDescription = if (isPlaying) {
            context.getString(R.string.pause)
        } else {
            context.getString(R.string.play)
        }

        invalidate()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)

        val size = minOf(w, h).toFloat()
        val left = (w - size) / 2
        val top = (h - size) / 2

        buttonRect.set(left, top, left + size, top + size)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val bitmap = if (isPlaying) pauseBitmap else playBitmap

        if (bitmap != null) {
            canvas.drawBitmap(bitmap, null, buttonRect, paint)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isEnabled) return false

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> isPressed = true

            MotionEvent.ACTION_MOVE -> {
                if (!buttonRect.contains(event.x, event.y)) {
                    isPressed = false
                }
            }

            MotionEvent.ACTION_UP -> {
                if (isPressed && buttonRect.contains(event.x, event.y)) {
                    performClick()
                }
                isPressed = false
            }

            MotionEvent.ACTION_CANCEL -> isPressed = false
        }

        return true
    }

    override fun performClick(): Boolean {
        if (!isEnabled) return false

        setPlaybackState(!isPlaying)
        super.performClick()
        return true
    }
}
