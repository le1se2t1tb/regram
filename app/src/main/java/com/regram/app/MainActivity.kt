package com.regram.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.view.View
import android.view.MotionEvent

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = 0xFFFFFFFF.toInt()
        window.navigationBarColor = 0xFFFFFFFF.toInt()
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        setContentView(ReGramView())
    }
}

private class ReGramView : View {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val ink = 0xFF17171B.toInt()
    private val muted = 0xFF85858E.toInt()
    private val line = 0xFFF0F0F3.toInt()
    private val purple = 0xFF8D55E9.toInt()
    private val names = listOf("Ваша история", "mila.sun", "artem.jpg", "lera_daily", "denis.wave")
    private val posts = listOf(
        Post("mila.sun", "Санкт-Петербург", "Маленькие моменты, из которых складывается большое лето ✨", "Питер, Россия", 248),
        Post("artem.jpg", "Карелия", "Уехал за тишиной — нашёл вот такой вид 🌿", "Ладожское озеро", 136)
    )
    private var liked = mutableSetOf<Int>()
    private var selectedTab = 0
    private var scrollY = 0f
    private var downY = 0f
    private var downX = 0f
    private var startScroll = 0f
    private var moved = false
    private var feedTop = 0f
    private var feedBottom = 0f
    private var postRects = mutableListOf<RectF>()
    private var likeRects = mutableListOf<RectF>()
    private var tabRects = mutableListOf<RectF>()

    constructor(activity: Activity) : super(activity)
    constructor() : super(null)

    private fun text(c: Canvas, value: String, x: Float, baseline: Float, size: Float, color: Int, bold: Boolean = false) {
        p.color = color
        p.textSize = size
        p.typeface = if (bold) Typeface.create("sans-serif", Typeface.BOLD) else Typeface.create("sans-serif", Typeface.NORMAL)
        c.drawText(value, x, baseline, p)
    }

    private fun circle(c: Canvas, x: Float, y: Float, r: Float, color: Int) {
        p.color = color
        c.drawCircle(x, y, r, p)
    }

    private fun round(c: Canvas, rect: RectF, radius: Float, color: Int) {
        p.color = color
        c.drawRoundRect(rect, radius, radius, p)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val c = canvas
        c.drawColor(0xFFFFFFFF.toInt())
        val w = width.toFloat()
        val density = resources.displayMetrics.density
        c.save()
        c.scale(density, density)
        val dpW = w / density
        val h = height / density
        p.strokeWidth = 1f
        text(c, "ReGram", 18f, 37f, 27f, ink, true)
        text(c, "＋", dpW - 83f, 36f, 27f, ink)
        text(c, "♡", dpW - 45f, 37f, 27f, ink)
        p.color = line
        c.drawLine(0f, 52f, dpW, 52f, p)

        val storyY = 99f
        val centers = floatArrayOf(42f, 112f, 182f, 252f, 322f)
        for (i in names.indices) {
            val cx = if (i == 0) centers[i] else centers[i] + (dpW - 350f).coerceAtLeast(0f) / 4f
            if (i == 0) {
                circle(c, cx, storyY, 29f, 0xFFF2F2F5.toInt())
                text(c, "+", cx - 8f, storyY + 10f, 25f, muted)
            } else {
                circle(c, cx, storyY, 31f, purple)
                circle(c, cx, storyY, 27f, 0xFFFFD58C.toInt())
                circle(c, cx, storyY, 24f, intArrayOf(0xFFBD6E9B.toInt(), 0xFF72A4A0.toInt(), 0xFFEDAA73.toInt(), 0xFF7777B5.toInt())[i - 1])
                text(c, listOf("М", "А", "Л", "Д")[i - 1], cx - 8f, storyY + 8f, 19f, 0xFFFFFFFF.toInt(), true)
            }
            val label = if (i == 0) "Ваша истор…" else names[i]
            p.textSize = 10f
            val tw = p.measureText(label)
            text(c, label, cx - tw / 2f, 141f, 10f, if (i == 0) muted else ink)
        }
        p.color = line
        c.drawLine(0f, 153f, dpW, 153f, p)

        feedTop = 153f
        feedBottom = h - 58f
        postRects.clear()
        likeRects.clear()
        tabRects.clear()
        c.save()
        c.clipRect(0f, feedTop, dpW, feedBottom)
        var y = feedTop - scrollY
        for (i in posts.indices) {
            val post = posts[i]
            val top = y
            postRects.add(RectF(0f, top, dpW, top + 450f))
            circle(c, 37f, y + 27f, 18f, purple)
            circle(c, 37f, y + 27f, 15f, if (i == 0) 0xFFD58792.toInt() else 0xFF76A8A0.toInt())
            text(c, if (i == 0) "М" else "А", 31f, y + 33f, 16f, 0xFFFFFFFF.toInt(), true)
            text(c, post.name, 64f, y + 25f, 14f, ink, true)
            text(c, "⌖  ${post.location}", 64f, y + 42f, 11f, muted)
            text(c, "⋯", dpW - 34f, y + 33f, 23f, ink)
            y += 53f

            val imgH = (dpW * 0.92f).coerceAtMost(390f)
            val image = RectF(0f, y, dpW, y + imgH)
            val bg = if (i == 0) 0xFFDBB7AE.toInt() else 0xFF9DB6A0.toInt()
            round(c, image, 0f, bg)
            if (i == 0) {
                round(c, RectF(0f, y + imgH * .55f, dpW, y + imgH), 0f, 0xFF899F9A.toInt())
                p.color = 0xFFF0D5BE.toInt()
                c.drawCircle(dpW * .75f, y + imgH * .23f, 34f, p)
                p.color = 0xFF627C70.toInt()
                c.drawPath(android.graphics.Path().apply {
                    moveTo(0f, y + imgH * .75f); lineTo(dpW * .28f, y + imgH * .32f); lineTo(dpW * .56f, y + imgH * .75f); close()
                }, p)
                p.color = 0xFF738B7C.toInt()
                c.drawPath(android.graphics.Path().apply {
                    moveTo(dpW * .35f, y + imgH * .76f); lineTo(dpW * .69f, y + imgH * .38f); lineTo(dpW, y + imgH * .76f); close()
                }, p)
            } else {
                round(c, RectF(0f, y + imgH * .58f, dpW, y + imgH), 0f, 0xFF577A63.toInt())
                p.color = 0xFF4D6656.toInt()
                for (j in 0..5) {
                    val tx = j * dpW / 5f
                    c.drawPath(android.graphics.Path().apply {
                        moveTo(tx - 42f, y + imgH * .67f); lineTo(tx, y + imgH * .17f + (j % 3) * 15f); lineTo(tx + 44f, y + imgH * .67f); close()
                    }, p)
                }
                p.color = 0xFFB9CEBF.toInt()
                c.drawRect(0f, y + imgH * .53f, dpW, y + imgH * .57f, p)
            }
            text(c, "${i + 1} / 6", dpW - 52f, y + 27f, 11f, 0xFFFFFFFF.toInt())
            y += imgH + 10f

            val heartTop = y
            likeRects.add(RectF(0f, heartTop - 7f, 55f, heartTop + 35f))
            text(c, if (liked.contains(i)) "♥" else "♡", 15f, y + 20f, 27f, if (liked.contains(i)) 0xFFE55374.toInt() else ink)
            text(c, "▢", 56f, y + 18f, 23f, ink)
            text(c, "➤", 96f, y + 18f, 21f, ink)
            text(c, "⌑", dpW - 35f, y + 19f, 24f, ink)
            y += 42f
            text(c, "${post.likes + if (liked.contains(i)) 1 else 0} отметок «Нравится»", 15f, y + 2f, 13f, ink, true)
            y += 23f
            text(c, post.name, 15f, y, 13f, ink, true)
            text(c, post.caption, 15f, y + 19f, 12f, ink)
            y += 42f
            text(c, "Посмотреть все комментарии", 15f, y, 12f, muted)
            y += 28f
            p.color = line
            c.drawLine(0f, y, dpW, y, p)
            y += 5f
        }
        c.restore()

        p.color = 0xFFFFFFFF.toInt()
        c.drawRect(0f, h - 58f, dpW, h, p)
        p.color = line
        c.drawLine(0f, h - 58f, dpW, h - 58f, p)
        val icons = listOf("⌂", "⌕", "＋", "▣", "●")
        val labels = listOf("Главная", "Поиск", "Создать", "Видео", "Профиль")
        for (i in icons.indices) {
            val cx = dpW * (i + .5f) / 5f
            tabRects.add(RectF(cx - dpW / 10f, h - 58f, cx + dpW / 10f, h))
            text(c, icons[i], cx - 10f, h - 27f, 24f, if (i == selectedTab) purple else ink, true)
            if (i == selectedTab) {
                p.color = purple
                c.drawRoundRect(cx - 14f, h - 4f, cx + 14f, h - 2f, 2f, 2f, p)
            }
        }
        c.restore()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val density = resources.displayMetrics.density
        val x = event.x / density
        val y = event.y / density
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                downY = y; downX = x; startScroll = scrollY; moved = false
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                if (kotlin.math.abs(y - downY) > 5f) moved = true
                if (downY in feedTop..feedBottom) {
                    val maxScroll = (posts.size * 500f - (feedBottom - feedTop)).coerceAtLeast(0f)
                    scrollY = (startScroll + downY - y).coerceIn(0f, maxScroll)
                    invalidate()
                }
                return true
            }
            MotionEvent.ACTION_UP -> {
                if (!moved && y > height / resources.displayMetrics.density - 58f) {
                    val index = (x / (width / resources.displayMetrics.density / 5f)).toInt().coerceIn(0, 4)
                    selectedTab = index
                    invalidate()
                } else if (!moved && y in feedTop..feedBottom) {
                    val index = likeRects.indexOfFirst { it.contains(x, y + scrollY) }
                    if (index >= 0 && index < posts.size) {
                        if (liked.contains(index)) liked.remove(index) else liked.add(index)
                        invalidate()
                    }
                }
                return true
            }
        }
        return true
    }

    private data class Post(val name: String, val location: String, val caption: String, val place: String, val likes: Int)
}
