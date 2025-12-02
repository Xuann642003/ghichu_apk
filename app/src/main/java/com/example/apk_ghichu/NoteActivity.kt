package com.example.apk_ghichu

import android.Manifest
import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

class NoteActivity : AppCompatActivity() {

    private lateinit var noteContainer: LinearLayout
    private val notes = mutableListOf<Note>()
    private val gson = Gson()

    private var selectedBackgroundUri: Uri? = null

    // Launcher chọn ảnh từ gallery
    private val pickImageLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            if (uri != null) setBackgroundFromUri(uri)
        }

    // Launcher xin quyền truy cập ảnh (Android 13+)
    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) pickImageFromGallery()
            else Toast.makeText(this, "Không thể truy cập ảnh!", Toast.LENGTH_SHORT).show()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.ghichu)

        noteContainer = findViewById(R.id.noteContainer)
        val btnAdd = findViewById<FloatingActionButton>(R.id.btnAddNote)

        loadNotes()
        updateUI()

        btnAdd.setOnClickListener { showAddNoteDialog() }

        val btnSetting = findViewById<ImageView>(R.id.btnSetting)
        btnSetting.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        // ⭐ Nút trái tim chọn ảnh nền
        val btnHeart = findViewById<ImageView>(R.id.btnHeart)
        btnHeart.setOnClickListener { requestGalleryPermission() }
    }

    // 🔹 Xin quyền truy cập ảnh
    private fun requestGalleryPermission() {
        if (Build.VERSION.SDK_INT >= 33) {
            val permission = Manifest.permission.READ_MEDIA_IMAGES
            when {
                ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED ->
                    pickImageFromGallery()

                else -> permissionLauncher.launch(permission)
            }
        } else {
            val permission = Manifest.permission.READ_EXTERNAL_STORAGE
            when {
                ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED ->
                    pickImageFromGallery()

                else -> permissionLauncher.launch(permission)
            }
        }
    }

    // 🔹 Mở gallery
    private fun pickImageFromGallery() {
        pickImageLauncher.launch("image/*")
    }

    // 🔹 Đặt ảnh nền cho noteContainer
    private fun setBackgroundFromUri(uri: Uri) {
        try {
            val input = contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(input)

            val bgImage = findViewById<ImageView>(R.id.imgBackground)
            bgImage.setImageBitmap(bitmap)
            bgImage.visibility = View.VISIBLE

            selectedBackgroundUri = uri
        } catch (e: Exception) {
            Toast.makeText(this, "Không tải được ảnh!", Toast.LENGTH_SHORT).show()
        }
    }

    // ========== DIALOG THÊM GHI CHÚ ==========

    private fun showAddNoteDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_note, null)

        val edtTitle = dialogView.findViewById<EditText>(R.id.edtTitle)
        val edtContent = dialogView.findViewById<EditText>(R.id.edtContent)
        val edtAmount = dialogView.findViewById<EditText>(R.id.edtAmount)
        val txtDateTime = dialogView.findViewById<TextView>(R.id.txtDateTime)
        val btnPickDate = dialogView.findViewById<ImageView>(R.id.btnPickDate)

        val calendar = Calendar.getInstance()
        val sdf = SimpleDateFormat("dd 'tháng' MM, HH:mm", Locale("vi"))
        txtDateTime.text = sdf.format(calendar.time)

        btnPickDate.setOnClickListener {
            DatePickerDialog(
                this,
                { _, y, m, d ->
                    calendar.set(y, m, d)
                    txtDateTime.text = sdf.format(calendar.time)
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        val dialog = AlertDialog.Builder(this, R.style.RoundedDialog)
            .setView(dialogView)
            .create()

        dialogView.findViewById<ImageButton>(R.id.btnSave).setOnClickListener {

            val note = Note(
                txtDateTime.text.toString(),
                edtTitle.text.toString(),
                edtContent.text.toString(),
                edtAmount.text.toString()
            )

            if (note.content.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập nội dung", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            notes.add(note)
            addNoteToLayout(note)
            saveNotes()
            dialog.dismiss()
        }

        dialogView.findViewById<ImageView>(R.id.imgClose).setOnClickListener { dialog.dismiss() }
        dialog.show()
    }

    // ========== HIỂN THỊ GHI CHÚ ==========

    private fun addNoteToLayout(note: Note) {
        val noteView =
            LayoutInflater.from(this).inflate(R.layout.item_note, noteContainer, false)

        noteView.findViewById<TextView>(R.id.txtTitle).text =
            note.title.ifEmpty { "Không có tiêu đề" }
        noteView.findViewById<TextView>(R.id.txtContent).text = note.content
        noteView.findViewById<TextView>(R.id.txtAmount).text = formatCurrency(note.amount)
        noteView.findViewById<TextView>(R.id.txtDate).text = note.date

        noteContainer.addView(noteView)
    }

    private fun formatCurrency(input: String): String {
        val clean = input.replace("[^0-9]".toRegex(), "")
        return if (clean.isNotEmpty()) "%,d đ".format(clean.toLong()) else input
    }

    // ========== LƯU & TẢI GHI CHÚ ==========

    private fun saveNotes() {
        val json = gson.toJson(notes)
        val pref = getSharedPreferences("MyNotes", Context.MODE_PRIVATE)

        pref.edit().putString("notes_data", json).apply()

        // lưu luôn background nếu có
        selectedBackgroundUri?.let {
            pref.edit().putString("bg_uri", it.toString()).apply()
        }
    }

    private fun loadNotes() {
        val pref = getSharedPreferences("MyNotes", Context.MODE_PRIVATE)

        val json = pref.getString("notes_data", null)
        if (json != null) {
            val type = object : TypeToken<List<Note>>() {}.type
            notes.clear()
            notes.addAll(gson.fromJson(json, type))
        }

        // load background nếu có
        pref.getString("bg_uri", null)?.let {
            setBackgroundFromUri(Uri.parse(it))
        }
    }

    private fun updateUI() {
        noteContainer.removeAllViews()
        notes.forEach { addNoteToLayout(it) }
    }

}
