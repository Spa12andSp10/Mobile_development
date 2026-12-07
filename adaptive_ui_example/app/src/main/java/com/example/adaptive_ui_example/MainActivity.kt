package com.example.adaptive_ui_example

import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView


class MainActivity : AppCompatActivity() {
    private lateinit var myObject: View
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        myObject = findViewById(R.id.imgShape)
        updateColor(resources.configuration.orientation)

    }
    override fun onConfigurationChanged(newConfig: Configuration)
    {
        super.onConfigurationChanged(newConfig)
        updateColor(newConfig.orientation)
    }
    private fun updateColor(orientation: Int)
    {
        if(orientation == Configuration.ORIENTATION_LANDSCAPE)
        {
            myObject.setBackgroundColor(Color.BLUE)
        }
        else
        {
            myObject.setBackgroundColor(Color.YELLOW)
        }
    }
}