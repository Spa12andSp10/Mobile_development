package com.example.recyclerviewk25

import android.graphics.Color
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.core.graphics.ColorUtils
import androidx.recyclerview.widget.RecyclerView

class ColorViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    val tv = itemView.findViewById<TextView>(R.id.color)

    private var color: Int = Color.TRANSPARENT

    init {
        itemView.setOnClickListener {
            Toast.makeText(
                itemView.context,
                itemView.context.getString(R.string.template, color),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun bindTo(color: Int) {
        this.color = color
        tv.setBackgroundColor(color)
        tv.text = itemView.context.getString(R.string.template, color)
        tv.setTextColor(
            if (ColorUtils.calculateLuminance(color) > 0.5) Color.BLACK else Color.WHITE
        )
    }
}
