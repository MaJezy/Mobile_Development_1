package com.example.nestedlayouts

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.Button
import android.widget.TextView


class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.button_increment).setOnClickListener {
            incrementTextView("text1", "text2", "text3")
            incrementTextView("text4", "text5", "text6")
            incrementTextView("text7", "text8", "text9")
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun incrementTextView(vararg ids: String) {
        var maxValue = 0
        var maxIndex = -1

        for (i in ids.indices) {
            val resId = resources.getIdentifier(ids[i], "id", packageName)
            if (resId == 0) continue
            val textView = findViewById<TextView>(resId) ?: continue
            val value = textView.text.toString().toIntOrNull() ?: 0
            if (value > maxValue) {
                maxValue = value
                maxIndex = i
            }
        }

        if (maxIndex >= 0) {
            val currentResId = resources.getIdentifier(ids[maxIndex], "id", packageName)
            val nextIndex = if (maxIndex < ids.size - 1) maxIndex + 1 else 0
            val nextResId = resources.getIdentifier(ids[nextIndex], "id", packageName)
            if (currentResId != 0 && nextResId != 0) {
                val currentTextView = findViewById<TextView>(currentResId)
                val nextTextView = findViewById<TextView>(nextResId)
                nextTextView?.text = (maxValue + 1).toString()
                currentTextView?.text = ""
            }
        }
    }
}

