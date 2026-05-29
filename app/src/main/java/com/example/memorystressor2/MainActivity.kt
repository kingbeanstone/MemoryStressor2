package com.example.memorystressor2

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private lateinit var tvStats: TextView
    private lateinit var adapter: WallpaperAdapter
    private val handler = Handler(Looper.getMainLooper())

    private val statsRunnable = object : Runnable {
        override fun run() {
            refreshStats()
            handler.postDelayed(this, 500)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvStats = findViewById(R.id.tv_stats)

        adapter = WallpaperAdapter { position ->
            // ⚠️ 누수 지점 2: 썸네일 탭 → 풀스크린 Bitmap 생성 후 leak store 보관
            val bmp = WallpaperGenerator.generateFullscreen(position)
            BitmapLeakStore.add(bmp)
            val mb = bmp.byteCount / 1024 / 1024
            Toast.makeText(this, "배경 #${position + 1} 미리보기 (+${mb} MB 누수)", Toast.LENGTH_SHORT).show()
        }

        val rv = findViewById<RecyclerView>(R.id.rv_wallpapers)
        rv.layoutManager = GridLayoutManager(this, 2)
        rv.adapter = adapter

        // 미리보기 추가: 아이템 20개 추가 → onBindViewHolder 20번 = ~14.8 MB 추가 누수
        findViewById<Button>(R.id.btn_add_more).setOnClickListener {
            adapter.addItems(20)
        }

        // 배경화면 설정: 풀스크린 12장 일괄 생성 → ~95 MB 즉시 누수
        findViewById<Button>(R.id.btn_set_wallpaper).setOnClickListener {
            repeat(12) { i ->
                BitmapLeakStore.add(WallpaperGenerator.generateFullscreen(i))
            }
            Toast.makeText(this, "배경화면 설정 완료 (약 95 MB 누수됨)", Toast.LENGTH_LONG).show()
        }

        handler.post(statsRunnable)
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(statsRunnable)
        // ⚠️ BitmapLeakStore는 static object → Activity 소멸 후에도 Bitmap 참조 유지
    }

    private fun refreshStats() {
        val count = BitmapLeakStore.count
        val leakMb = BitmapLeakStore.totalBytes / 1024.0 / 1024.0
        val rt = Runtime.getRuntime()
        val usedMb = (rt.totalMemory() - rt.freeMemory()) / 1024.0 / 1024.0
        val maxMb = rt.maxMemory() / 1024.0 / 1024.0
        tvStats.text =
            "누수 Bitmap: ${count}개   누수 크기: ${"%.1f".format(leakMb)} MB\n" +
            "힙 사용: ${"%.0f".format(usedMb)} MB / ${"%.0f".format(maxMb)} MB"
    }
}
