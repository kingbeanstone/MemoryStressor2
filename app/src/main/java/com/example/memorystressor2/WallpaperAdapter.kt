package com.example.memorystressor2

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class WallpaperAdapter(
    private val onItemClick: (Int) -> Unit
) : RecyclerView.Adapter<WallpaperAdapter.ViewHolder>() {

    private var itemCount_ = 20

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imageView: ImageView = view.findViewById(R.id.iv_wallpaper)
        val label: TextView = view.findViewById(R.id.tv_label)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_wallpaper, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        // ⚠️ 누수 지점 1:
        // ViewHolder가 재활용될 때마다 새 Bitmap을 생성해 BitmapLeakStore에 추가.
        // 이전 Bitmap은 ImageView에서 교체되지만 leak store가 참조를 유지하므로 GC 불가.
        val bitmap = WallpaperGenerator.generateThumbnail(position)
        BitmapLeakStore.add(bitmap)
        holder.imageView.setImageBitmap(bitmap)
        holder.label.text = "배경 #${position + 1}"
        holder.itemView.setOnClickListener { onItemClick(position) }
    }

    override fun getItemCount(): Int = itemCount_

    fun addItems(count: Int) {
        val start = itemCount_
        itemCount_ += count
        notifyItemRangeInserted(start, count)
    }
}
