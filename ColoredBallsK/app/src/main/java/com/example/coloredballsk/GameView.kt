package com.example.coloredballsk

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import android.view.View
import kotlin.math.hypot
import kotlin.random.Random

class GameView(ctx: Context) : View(ctx) {
    var h = 1000
    var w = 1000

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val density = resources.displayMetrics.density
    private val ballRadius = 30f * density
    private val boxWidth = 130f * density
    private val boxHeight = 90f * density
    private val box = RectF()
    private val colors = intArrayOf(
        Color.RED,
        Color.YELLOW,
        Color.rgb(0, 128, 0),
        Color.BLUE,
        Color.BLACK,
        Color.WHITE
    )

    class Circle(var x: Float, var y: Float, var r: Float, val color: Int) {
        fun contains(px: Float, py: Float): Boolean {
            val dx = px - x
            val dy = py - y
            return dx * dx + dy * dy <= r * r
        }
    }

    private val circles = ArrayList<Circle>()
    private var targetColor = colors[0]
    private var dragged: Circle? = null
    private var dragDx = 0f
    private var dragDy = 0f
    private var lastW = 0
    private var lastH = 0
    private var gameOver = false

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        super.onLayout(changed, left, top, right, bottom)
        h = bottom - top
        w = right - left

        val margin = 20f * density
        box.set(w - boxWidth - margin, h - boxHeight - margin, w - margin, h - margin)

        if (w != lastW || h != lastH) {
            lastW = w
            lastH = h
            startGame()
        }
    }

    private fun startGame() {
        circles.clear()
        dragged = null
        gameOver = false

        val safeBox = RectF(box)
        safeBox.inset(-ballRadius, -ballRadius)

        var attempts = 0
        while (circles.size < colors.size && attempts < 5000) {
            attempts++
            val x = ballRadius + Random.nextFloat() * (w - 2 * ballRadius)
            val y = ballRadius + Random.nextFloat() * (h - 2 * ballRadius)

            if (safeBox.contains(x, y)) continue

            var overlaps = false
            for (c in circles) {
                if (hypot(x - c.x, y - c.y) < 2 * ballRadius + 5f * density) {
                    overlaps = true
                    break
                }
            }
            if (overlaps) continue

            circles.add(Circle(x, y, ballRadius, colors[circles.size]))
        }

        if (circles.isEmpty()) {
            gameOver = true
            return
        }
        targetColor = circles[Random.nextInt(circles.size)].color
    }

    private fun updateTarget() {
        gameOver = true
        for (color in colors) {
            for (c in circles) {
                if (c.color == color) {
                    targetColor = color
                    gameOver = false
                    return
                }
            }
        }
    }

    private fun drawBall(canvas: Canvas, c: Circle) {
        paint.color = c.color
        canvas.drawCircle(c.x, c.y, c.r, paint)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(Color.GREEN)

        paint.style = Paint.Style.FILL
        paint.color = targetColor
        canvas.drawRect(box, paint)

        for (c in circles) {
            if (c != dragged) drawBall(canvas, c)
        }
        val current = dragged
        if (current != null) drawBall(canvas, current)

        paint.textAlign = Paint.Align.LEFT
        paint.color = Color.WHITE
        paint.textSize = 22f * density
        canvas.drawText("Осталось: ${circles.size}", 20f * density, 30f * density, paint)

        if (gameOver) {
            paint.textAlign = Paint.Align.CENTER
            paint.textSize = 34f * density
            canvas.drawText("Игра закончена", w / 2f, h / 2f, paint)
            paint.textSize = 18f * density
            canvas.drawText("Коснитесь экрана, чтобы начать заново", w / 2f, h / 2f + 40f * density, paint)
            paint.textAlign = Paint.Align.LEFT
        }
    }

    override fun onTouchEvent(event: MotionEvent?): Boolean {
        if (event == null) return false

        if (gameOver) {
            if (event.action == MotionEvent.ACTION_UP) startGame()
            invalidate()
            return true
        }

        if (event.action == MotionEvent.ACTION_DOWN) {
            dragged = null
            for (i in circles.size - 1 downTo 0) {
                if (circles[i].contains(event.x, event.y)) {
                    dragged = circles[i]
                    dragDx = event.x - circles[i].x
                    dragDy = event.y - circles[i].y
                    break
                }
            }
        } else if (event.action == MotionEvent.ACTION_MOVE) {
            val c = dragged
            if (c != null) {
                c.x = (event.x - dragDx).coerceIn(c.r, w - c.r)
                c.y = (event.y - dragDy).coerceIn(c.r, h - c.r)
                invalidate()
            }
        } else if (event.action == MotionEvent.ACTION_UP || event.action == MotionEvent.ACTION_CANCEL) {
            val c = dragged
            if (c != null) {
                if (c.color == targetColor && box.contains(c.x, c.y)) {
                    circles.remove(c)
                    updateTarget()
                }
                dragged = null
                invalidate()
            }
        }

        return true
    }
}
