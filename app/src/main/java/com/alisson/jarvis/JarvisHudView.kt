package com.alisson.jarvis

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.view.View
import android.os.SystemClock
import kotlin.math.cos
import kotlin.math.sin

/**
 * Painel holográfico original do JARVIS: grade técnica, anéis de varredura,
 * globo esquemático e indicadores animados.
 */
class JarvisHudView(context: Context) : View(context) {
    private val cyan = 0xFF58DDFB.toInt()
    private val pale = 0xFFB9F5FF.toInt()
    private val muted = 0xFF287A9B.toInt()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val bounds = RectF()

    init {
        setLayerType(View.LAYER_TYPE_SOFTWARE, null)
        contentDescription = "Painel holográfico animado do JARVIS"
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return
        val t = SystemClock.uptimeMillis() / 1000f
        canvas.drawColor(0xFF061321.toInt())

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1f
        paint.color = 0xFF12344A.toInt()
        val step = 24f
        var x = 0f
        while (x < w) { canvas.drawLine(x, 0f, x, h, paint); x += step }
        var y = 0f
        while (y < h) { canvas.drawLine(0f, y, w, y, paint); y += step }

        paint.color = cyan
        paint.strokeWidth = 1.5f
        val cx = w * .5f
        val cy = h * .48f
        val radius = h * .30f
        canvas.drawCircle(cx, cy, radius, paint)
        canvas.drawCircle(cx, cy, radius * .78f, paint)
        canvas.drawCircle(cx, cy, radius * .48f, paint)
        canvas.drawLine(cx - radius * 1.22f, cy, cx + radius * 1.22f, cy, paint)
        canvas.drawLine(cx, cy - radius * 1.22f, cx, cy + radius * 1.22f, paint)

        paint.strokeWidth = 3f
        bounds.set(cx - radius, cy - radius, cx + radius, cy + radius)
        canvas.drawArc(bounds, t * 42f % 360f, 78f, false, paint)
        canvas.drawArc(bounds, 180f + t * -28f % 360f, 48f, false, paint)

        paint.style = Paint.Style.FILL
        paint.color = pale
        canvas.drawCircle(cx, cy, 4f, paint)
        for (i in 0 until 18) {
            val a = (i * 20f + t * 18f) * Math.PI.toFloat() / 180f
            val r = radius * (0.88f + (i % 3) * .10f)
            canvas.drawCircle(cx + cos(a) * r, cy + sin(a) * r, 2.2f, paint)
        }

        paint.color = cyan
        paint.textSize = 12f * resources.displayMetrics.scaledDensity
        paint.typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD)
        canvas.drawText("J.A.R.V.I.S  //  SISTEMA HOLOGRÁFICO", 14f, 22f, paint)
        paint.textSize = 9f * resources.displayMetrics.scaledDensity
        paint.typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.NORMAL)
        canvas.drawText("NÚCLEO VISUAL  •  INTERFACE DE CONTROLE", 14f, h - 13f, paint)
        canvas.drawText("ONLINE / AGUARDANDO", w - 145f, h - 13f, paint)

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1.5f
        paint.color = muted
        val scanY = (t * 55f) % h
        canvas.drawLine(0f, scanY, w, scanY, paint)
        val wave = Path()
        val mid = h * .84f
        wave.moveTo(14f, mid)
        for (i in 0..48) {
            val px = 14f + (w - 28f) * i / 48f
            val py = mid + sin(i * .55f + t * 4f) * (5f + (i % 4) * 2f)
            wave.lineTo(px, py)
        }
        paint.color = cyan
        paint.strokeWidth = 1.6f
        canvas.drawPath(wave, paint)
        postInvalidateDelayed(70L)
    }
}
