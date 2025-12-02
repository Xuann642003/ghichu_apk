package com.example.apk_ghichu

import android.content.Intent
import android.os.Bundle
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val box1 = findViewById<FrameLayout>(R.id.box1)
        val box2 = findViewById<FrameLayout>(R.id.box2)
        val box3 = findViewById<FrameLayout>(R.id.box3)
        val box4 = findViewById<FrameLayout>(R.id.box4)

        box1.setOnClickListener {
            startActivity(Intent(this, NoteActivity::class.java))
        }

        box2.setOnClickListener {
            startActivity(Intent(this, CalendarActivity::class.java))
        }

        box3.setOnClickListener {
            startActivity(Intent(this, ReminderActivity::class.java))
        }

        box4.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
    }
}
