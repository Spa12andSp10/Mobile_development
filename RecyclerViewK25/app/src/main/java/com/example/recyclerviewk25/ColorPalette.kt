package com.example.recyclerviewk25

import android.graphics.Color
import androidx.core.graphics.ColorUtils

object ColorPalette {

    private val BASE_COLORS = intArrayOf(
        0xFFF44336.toInt(), // red
        0xFFE91E63.toInt(), // pink
        0xFF9C27B0.toInt(), // purple
        0xFF673AB7.toInt(), // deep purple
        0xFF3F51B5.toInt(), // indigo
        0xFF2196F3.toInt(), // blue
        0xFF03A9F4.toInt(), // light blue
        0xFF00BCD4.toInt(), // cyan
        0xFF009688.toInt(), // teal
        0xFF4CAF50.toInt(), // green
        0xFF8BC34A.toInt(), // light green
        0xFFCDDC39.toInt(), // lime
        0xFFFFEB3B.toInt(), // yellow
        0xFFFFC107.toInt(), // amber
        0xFFFF9800.toInt(), // orange
        0xFFFF5722.toInt(), // deep orange
        0xFF795548.toInt(), // brown
        0xFF607D8B.toInt(), // blue grey
    )

    fun generate(shades: Int = 5): List<Int> {
        require(shades >= 1) { "shades must be >= 1" }

        val steps: FloatArray = if (shades == 1) {
            floatArrayOf(0f)
        } else {
            FloatArray(shades) { i -> -0.6f + 1.2f * i / (shades - 1f) }
        }

        return buildList(BASE_COLORS.size * shades) {
            BASE_COLORS.forEach { base ->
                steps.forEach { amount ->
                    add(
                        if (amount < 0f) {
                            ColorUtils.blendARGB(base, Color.WHITE, -amount)
                        } else {
                            ColorUtils.blendARGB(base, Color.BLACK, amount)
                        }
                    )
                }
            }
        }
    }
}
