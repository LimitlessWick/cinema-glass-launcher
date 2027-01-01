package com.cinemaglass.launcher.ui.horizon

import android.content.Context
import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.drawable.Drawable
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class HorizonIconKind {
    SEARCH,
    APPS_GRID,
    HDMI,
    SETTINGS,
    MIC,
    PLAY,
    PAUSE,
    NEXT,
    PREV,
    VOLUME,
    VOLUME_MUTE,
    WIFI,
    BLUETOOTH,
    DISPLAY,
    LIVE_TV,
    CHEVRON_RIGHT,
    SCREENSAVER,
    REORDER,
    BACK
}

/**
 * Razor-sharp procedural 4K vector icons with zero external icon-pack bloat.
 * All geometry is normalized to a 24x24 virtual grid and scaled to bounds cleanly.
 */
class HorizonIconDrawable(
    private val kind: HorizonIconKind,
    color: Int,
    private val strokeDp: Float = 1.65f,
    private val ctx: Context
) : Drawable() {

    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        this.color = color
    }

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        this.color = color
    }

    private val path = Path()
    private val rect = RectF()

    fun setTintColor(color: Int) {
        if (strokePaint.color != color) {
            strokePaint.color = color
            fillPaint.color = color
            invalidateSelf()
        }
    }

    override fun draw(canvas: Canvas) {
        val b = bounds
        if (b.width() <= 0 || b.height() <= 0) return
        val s = minOf(b.width(), b.height()) / 24f
        val dx = b.left + (b.width() - 24f * s) / 2f
        val dy = b.top + (b.height() - 24f * s) / 2f

        strokePaint.strokeWidth = HorizonTheme.dpF(ctx, strokeDp) / s

        canvas.save()
        canvas.translate(dx, dy)
        canvas.scale(s, s)

        when (kind) {
            HorizonIconKind.SEARCH -> {
                canvas.drawCircle(10.5f, 10.5f, 6.2f, strokePaint)
                canvas.drawLine(15.2f, 15.2f, 20f, 20f, strokePaint)
            }

            HorizonIconKind.APPS_GRID -> {
                val coords = floatArrayOf(6f, 12f, 18f)
                for (cy in coords) {
                    for (cx in coords) {
                        canvas.drawCircle(cx, cy, 1.55f, fillPaint)
                    }
                }
            }

            HorizonIconKind.HDMI -> {
                path.reset()
                path.moveTo(4f, 8.5f)
                path.lineTo(20f, 8.5f)
                path.lineTo(20f, 13.5f)
                path.lineTo(17.5f, 16f)
                path.lineTo(6.5f, 16f)
                path.lineTo(4f, 13.5f)
                path.close()
                canvas.drawPath(path, strokePaint)
                canvas.drawLine(8f, 12.2f, 16f, 12.2f, strokePaint)
            }

            HorizonIconKind.SETTINGS -> {
                canvas.drawCircle(12f, 12f, 3.2f, strokePaint)
                canvas.drawCircle(12f, 12f, 6.8f, strokePaint)
                for (i in 0 until 8) {
                    val a = i * (PI / 4.0)
                    val x1 = 12f + (6.8f * cos(a)).toFloat()
                    val y1 = 12f + (6.8f * sin(a)).toFloat()
                    val x2 = 12f + (9.2f * cos(a)).toFloat()
                    val y2 = 12f + (9.2f * sin(a)).toFloat()
                    canvas.drawLine(x1, y1, x2, y2, strokePaint)
                }
            }

            HorizonIconKind.MIC -> {
                rect.set(9f, 4f, 15f, 13.5f)
                canvas.drawRoundRect(rect, 3f, 3f, strokePaint)
                rect.set(6.5f, 8.5f, 17.5f, 17f)
                canvas.drawArc(rect, 0f, 180f, false, strokePaint)
                canvas.drawLine(12f, 17f, 12f, 20.5f, strokePaint)
                canvas.drawLine(9f, 20.5f, 15f, 20.5f, strokePaint)
            }

            HorizonIconKind.PLAY -> {
                path.reset()
                path.moveTo(8f, 5.5f)
                path.lineTo(18.5f, 12f)
                path.lineTo(8f, 18.5f)
                path.close()
                canvas.drawPath(path, fillPaint)
            }

            HorizonIconKind.PAUSE -> {
                rect.set(7f, 5.5f, 10.2f, 18.5f)
                canvas.drawRoundRect(rect, 1.2f, 1.2f, fillPaint)
                rect.set(13.8f, 5.5f, 17f, 18.5f)
                canvas.drawRoundRect(rect, 1.2f, 1.2f, fillPaint)
            }

            HorizonIconKind.NEXT -> {
                path.reset()
                path.moveTo(6f, 6.5f)
                path.lineTo(14.5f, 12f)
                path.lineTo(6f, 17.5f)
                path.close()
                canvas.drawPath(path, fillPaint)
                rect.set(16.2f, 6.5f, 18.4f, 17.5f)
                canvas.drawRoundRect(rect, 1f, 1f, fillPaint)
            }

            HorizonIconKind.PREV -> {
                path.reset()
                path.moveTo(18f, 6.5f)
                path.lineTo(9.5f, 12f)
                path.lineTo(18f, 17.5f)
                path.close()
                canvas.drawPath(path, fillPaint)
                rect.set(5.6f, 6.5f, 7.8f, 17.5f)
                canvas.drawRoundRect(rect, 1f, 1f, fillPaint)
            }

            HorizonIconKind.VOLUME -> {
                path.reset()
                path.moveTo(4.5f, 9.5f)
                path.lineTo(8.5f, 9.5f)
                path.lineTo(13.2f, 5.8f)
                path.lineTo(13.2f, 18.2f)
                path.lineTo(8.5f, 14.5f)
                path.lineTo(4.5f, 14.5f)
                path.close()
                canvas.drawPath(path, strokePaint)
                rect.set(13.5f, 8.5f, 17.8f, 15.5f)
                canvas.drawArc(rect, -48f, 96f, false, strokePaint)
                rect.set(15.2f, 6f, 20.5f, 18f)
                canvas.drawArc(rect, -52f, 104f, false, strokePaint)
            }

            HorizonIconKind.VOLUME_MUTE -> {
                path.reset()
                path.moveTo(4.5f, 9.5f)
                path.lineTo(8.5f, 9.5f)
                path.lineTo(13.2f, 5.8f)
                path.lineTo(13.2f, 18.2f)
                path.lineTo(8.5f, 14.5f)
                path.lineTo(4.5f, 14.5f)
                path.close()
                canvas.drawPath(path, strokePaint)
                canvas.drawLine(16f, 9.5f, 20.5f, 14.5f, strokePaint)
                canvas.drawLine(20.5f, 9.5f, 16f, 14.5f, strokePaint)
            }

            HorizonIconKind.WIFI -> {
                rect.set(3.5f, 7f, 20.5f, 24f)
                canvas.drawArc(rect, -132f, 84f, false, strokePaint)
                rect.set(7f, 10.8f, 17f, 20.8f)
                canvas.drawArc(rect, -132f, 84f, false, strokePaint)
                canvas.drawCircle(12f, 17.8f, 1.4f, fillPaint)
            }

            HorizonIconKind.BLUETOOTH -> {
                path.reset()
                path.moveTo(7.5f, 8f)
                path.lineTo(16.5f, 16f)
                path.lineTo(12f, 20f)
                path.lineTo(12f, 4f)
                path.lineTo(16.5f, 8f)
                path.lineTo(7.5f, 16f)
                canvas.drawPath(path, strokePaint)
            }

            HorizonIconKind.DISPLAY -> {
                rect.set(3.5f, 5.5f, 20.5f, 16.5f)
                canvas.drawRoundRect(rect, 2f, 2f, strokePaint)
                canvas.drawLine(8.5f, 19.5f, 15.5f, 19.5f, strokePaint)
                canvas.drawLine(12f, 16.5f, 12f, 19.5f, strokePaint)
            }

            HorizonIconKind.LIVE_TV -> {
                canvas.drawCircle(12f, 13f, 2f, fillPaint)
                rect.set(7.2f, 8.2f, 16.8f, 17.8f)
                canvas.drawArc(rect, -45f, 90f, false, strokePaint)
                canvas.drawArc(rect, 135f, 90f, false, strokePaint)
                rect.set(3.8f, 4.8f, 20.2f, 21.2f)
                canvas.drawArc(rect, -45f, 90f, false, strokePaint)
                canvas.drawArc(rect, 135f, 90f, false, strokePaint)
                canvas.drawLine(12f, 15.5f, 12f, 20.5f, strokePaint)
            }

            HorizonIconKind.CHEVRON_RIGHT -> {
                path.reset()
                path.moveTo(9.5f, 6.5f)
                path.lineTo(15f, 12f)
                path.lineTo(9.5f, 17.5f)
                canvas.drawPath(path, strokePaint)
            }

            HorizonIconKind.SCREENSAVER -> {
                rect.set(5f, 5f, 19f, 19f)
                canvas.drawArc(rect, -60f, 250f, false, strokePaint)
                canvas.drawCircle(15.5f, 8.5f, 1.1f, fillPaint)
            }

            HorizonIconKind.REORDER -> {
                canvas.drawLine(4.5f, 12f, 19.5f, 12f, strokePaint)
                path.reset()
                path.moveTo(8f, 8.5f)
                path.lineTo(4.5f, 12f)
                path.lineTo(8f, 15.5f)
                path.moveTo(16f, 8.5f)
                path.lineTo(19.5f, 12f)
                path.lineTo(16f, 15.5f)
                canvas.drawPath(path, strokePaint)
            }

            HorizonIconKind.BACK -> {
                path.reset()
                path.moveTo(14.5f, 6.5f)
                path.lineTo(9f, 12f)
                path.lineTo(14.5f, 17.5f)
                canvas.drawPath(path, strokePaint)
            }
        }

        canvas.restore()
    }

    override fun setAlpha(alpha: Int) {
        strokePaint.alpha = alpha
        fillPaint.alpha = alpha
    }

    override fun setColorFilter(colorFilter: ColorFilter?) {
        strokePaint.colorFilter = colorFilter
        fillPaint.colorFilter = colorFilter
    }

    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}
