package com.example.memorystressor2

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader

object WallpaperGenerator {

    private val GRADIENTS = arrayOf(
        intArrayOf(0xFF6C63FF.toInt(), 0xFF3F3D56.toInt()),
        intArrayOf(0xFFFF6584.toInt(), 0xFFFFB347.toInt()),
        intArrayOf(0xFF43C6AC.toInt(), 0xFF191654.toInt()),
        intArrayOf(0xFFF7971E.toInt(), 0xFFFFD200.toInt()),
        intArrayOf(0xFF4776E6.toInt(), 0xFF8E54E9.toInt()),
        intArrayOf(0xFFf953c6.toInt(), 0xFFb91d73.toInt()),
        intArrayOf(0xFF56ab2f.toInt(), 0xFFa8e063.toInt()),
        intArrayOf(0xFFFC5C7D.toInt(), 0xFF6A3093.toInt()),
        intArrayOf(0xFF2196F3.toInt(), 0xFF00BCD4.toInt()),
        intArrayOf(0xFFFF5722.toInt(), 0xFFFF9800.toInt()),
        intArrayOf(0xFF9C27B0.toInt(), 0xFFE91E63.toInt()),
        intArrayOf(0xFF00897B.toInt(), 0xFF00ACC1.toInt()),
    )

    // 썸네일 크기: 360 × 540 × 4 bytes ≈ 0.74 MB/장
    fun generateThumbnail(index: Int, width: Int = 360, height: Int = 540): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val g = GRADIENTS[index % GRADIENTS.size]

        val gradientPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                g[0], g[1], Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), gradientPaint)

        val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x25FFFFFF
            style = Paint.Style.FILL
        }
        val r = width * 0.18f
        for (i in 0..4) {
            canvas.drawCircle(
                width * (0.15f + 0.18f * i),
                height * (0.25f + 0.12f * i),
                r, circlePaint
            )
        }

        // ⚠️ 반환된 Bitmap은 호출자가 BitmapLeakStore에 저장하며 recycle되지 않음
        return bitmap
    }

    // 풀스크린: 1080 × 1920 × 4 bytes ≈ 7.9 MB/장
    fun generateFullscreen(index: Int): Bitmap = generateThumbnail(index, 1080, 1920)
}
