package com.example.apk_ghichu

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import yuku.ambilwarna.AmbilWarnaDialog

class SettingsActivity : AppCompatActivity() {

    private lateinit var sharedPref: SharedPreferences
    private lateinit var tvTitleExample: TextView
    private lateinit var btnChangeTitleColor: Button
    private lateinit var btnChangeBackgroundColor: Button
    private lateinit var btnChangeFabColor: Button

    private var titleColor: Int = Color.BLACK
    private var backgroundColor: Int = Color.WHITE
    private var fabColor: Int = 0xFFF9B233.toInt() // màu vàng mặc định

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        sharedPref = getSharedPreferences("SettingsPrefs", Context.MODE_PRIVATE)
        tvTitleExample = findViewById(R.id.tvTitleExample)
        btnChangeTitleColor = findViewById(R.id.btnChangeTitleColor)
        btnChangeBackgroundColor = findViewById(R.id.btnChangeBackgroundColor)
        btnChangeFabColor = findViewById(R.id.btnChangeFabColor)

        // Load màu đã lưu
        titleColor = sharedPref.getInt("title_color", Color.BLACK)
        backgroundColor = sharedPref.getInt("background_color", Color.WHITE)
        fabColor = sharedPref.getInt("fab_color", 0xFFF9B233.toInt())

        // Áp dụng màu lên ví dụ
        tvTitleExample.setTextColor(titleColor)
        findViewById<androidx.constraintlayout.widget.ConstraintLayout>(R.id.rootLayout)?.setBackgroundColor(backgroundColor)
        btnChangeFabColor.setBackgroundColor(fabColor)

        btnChangeTitleColor.setOnClickListener {
            showColorPicker(titleColor) { color ->
                titleColor = color
                tvTitleExample.setTextColor(color)
                saveColor("title_color", color)
            }
        }

        btnChangeBackgroundColor.setOnClickListener {
            showColorPicker(backgroundColor) { color ->
                backgroundColor = color
                findViewById<androidx.constraintlayout.widget.ConstraintLayout>(R.id.rootLayout)?.setBackgroundColor(color)
                saveColor("background_color", color)
            }
        }

        btnChangeFabColor.setOnClickListener {
            showColorPicker(fabColor) { color ->
                fabColor = color
                btnChangeFabColor.setBackgroundColor(color)
                saveColor("fab_color", color)
            }
        }
    }

    private fun saveColor(key: String, color: Int) {
        sharedPref.edit().putInt(key, color).apply()
    }

    private fun showColorPicker(currentColor: Int, onColorSelected: (Int) -> Unit) {
        val colorPicker = AmbilWarnaDialog(this, currentColor, object : AmbilWarnaDialog.OnAmbilWarnaListener {
            override fun onOk(dialog: AmbilWarnaDialog?, color: Int) {
                onColorSelected(color)
            }

            override fun onCancel(dialog: AmbilWarnaDialog?) {}
        })
        colorPicker.show()
    }
}
