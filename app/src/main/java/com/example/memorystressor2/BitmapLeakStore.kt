package com.example.memorystressor2

import android.graphics.Bitmap

object BitmapLeakStore {
    // 정적 목록 — 앱이 살아있는 한 절대 비워지지 않음 → 메모리 누수 핵심
    private val leaked = mutableListOf<Bitmap>()

    val count: Int get() = leaked.size
    val totalBytes: Long get() = leaked.sumOf { it.byteCount.toLong() }

    fun add(bitmap: Bitmap) {
        leaked.add(bitmap)
        // recycle() 호출 없음
        // clear() 호출 없음
        // 참조가 유지되므로 GC 대상이 되지 않음
    }
}
