package com.example.apk_ghichu

import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

class NoteActivity : AppCompatActivity() {

    private lateinit var noteContainer: LinearLayout
    private val notes = mutableListOf<Note>()
    private val gson = Gson()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.ghichu)

        noteContainer = findViewById(R.id.noteContainer)
        val btnAdd = findViewById<FloatingActionButton>(R.id.btnAddNote)

        // 🔹 Load ghi chú đã lưu
        loadNotes()
        updateUI()

        btnAdd.setOnClickListener {
            showAddNoteDialog()
        }

        val btnSetting = findViewById<ImageView>(R.id.btnSetting)
        btnSetting.setOnClickListener {
            val intent = Intent(this, SettingsActivity::class.java)
            startActivity(intent)
        }
    }

    // 🟢 Hiển thị dialog thêm ghi chú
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
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val spinnerDialog = DatePickerDialog(
                this,
                android.R.style.Theme_Holo_Light_Dialog_NoActionBar,
                { _, y, m, d ->
                    calendar.set(y, m, d)
                    txtDateTime.text = sdf.format(calendar.time)
                },
                year, month, day
            )

// 🔹 Bắt buộc set mode spinner
            spinnerDialog.datePicker.calendarViewShown = false
            spinnerDialog.datePicker.spinnersShown = true
            spinnerDialog.show()
        }

        val dialog = AlertDialog.Builder(this, R.style.RoundedDialog)
            .setView(dialogView)
            .create()

        dialogView.findViewById<ImageButton>(R.id.btnSave).setOnClickListener {
            val date = txtDateTime.text.toString()
            val title = edtTitle.text.toString().trim()
            val content = edtContent.text.toString().trim()
            val amount = edtAmount.text.toString().trim()

            if (content.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập nội dung", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val note = Note(date, title, content, amount)
            notes.add(note)
            addNoteToLayout(note)
            saveNotes()

            dialog.dismiss()
        }

        val imgClose = dialogView.findViewById<ImageView>(R.id.imgClose)
        imgClose.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    // 🟢 Hiển thị ghi chú trong layout
    private fun addNoteToLayout(note: Note) {
        val noteView = LayoutInflater.from(this).inflate(R.layout.item_note, noteContainer, false)

        val txtTitle = noteView.findViewById<TextView>(R.id.txtTitle)
        val txtContent = noteView.findViewById<TextView>(R.id.txtContent)
        val txtAmount = noteView.findViewById<TextView>(R.id.txtAmount)
        val txtDate = noteView.findViewById<TextView>(R.id.txtDate)

        txtTitle.text = note.title.ifEmpty { "Không có tiêu đề" }
        txtContent.text = note.content
        txtAmount.text = formatCurrency(note.amount)
        txtDate.text = note.date

        noteView.setOnClickListener {
            showEditNoteDialog(noteView, note)
        }

        noteContainer.addView(noteView)
    }

    private fun formatCurrency(input: String): String {
        val clean = input.replace("[^0-9]".toRegex(), "")
        return if (clean.isNotEmpty()) "%,d".format(clean.toLong()) + " đ" else input
    }

    // 🟡 Chỉnh sửa ghi chú
    private fun showEditNoteDialog(noteView: View, note: Note) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_note, null)

        val edtTitle = dialogView.findViewById<EditText>(R.id.edtTitle)
        val edtContent = dialogView.findViewById<EditText>(R.id.edtContent)
        val edtAmount = dialogView.findViewById<EditText>(R.id.edtAmount)
        val txtDateTime = dialogView.findViewById<TextView>(R.id.txtDateTime)
        val btnPickDate = dialogView.findViewById<ImageView>(R.id.btnPickDate)
        val btnSave = dialogView.findViewById<ImageButton>(R.id.btnSave)
        val btnDelete = dialogView.findViewById<ImageButton>(R.id.btnDelete)

        edtTitle.setText(note.title)
        edtContent.setText(note.content)
        edtAmount.setText(note.amount)
        txtDateTime.text = note.date

        val calendar = Calendar.getInstance()
        val sdf = SimpleDateFormat("dd 'tháng' MM yyyy", Locale("vi"))

        btnPickDate.setOnClickListener {
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            DatePickerDialog(this, { _, y, m, d ->
                calendar.set(y, m, d)
                txtDateTime.text = sdf.format(calendar.time)
            }, year, month, day).show()
        }

        val dialog = AlertDialog.Builder(this, R.style.RoundedDialog)
            .setView(dialogView)
            .create()

        btnDelete.setOnClickListener {
            notes.remove(note)
            noteContainer.removeView(noteView)
            saveNotes()
            dialog.dismiss()
            Toast.makeText(this, "Đã xóa ghi chú", Toast.LENGTH_SHORT).show()
        }

        btnSave.setOnClickListener {
            val updatedNote = Note(
                txtDateTime.text.toString(),
                edtTitle.text.toString().trim(),
                edtContent.text.toString().trim(),
                edtAmount.text.toString().trim()
            )

            val index = notes.indexOf(note)
            if (index != -1) notes[index] = updatedNote

            noteView.findViewById<TextView>(R.id.txtTitle).text =
                updatedNote.title.ifEmpty { "Không có tiêu đề" }
            noteView.findViewById<TextView>(R.id.txtContent).text = updatedNote.content
            noteView.findViewById<TextView>(R.id.txtAmount).text =
                formatCurrency(updatedNote.amount)
            noteView.findViewById<TextView>(R.id.txtDate).text = updatedNote.date

            saveNotes()
            dialog.dismiss()
            Toast.makeText(this, "Đã lưu thay đổi", Toast.LENGTH_SHORT).show()
        }

        dialog.show()
    }

    // 🔸 Lưu danh sách ghi chú vào SharedPreferences
    private fun saveNotes() {
        val json = gson.toJson(notes)
        getSharedPreferences("MyNotes", Context.MODE_PRIVATE)
            .edit()
            .putString("notes_data", json)
            .apply()
    }

    // 🔸 Tải danh sách ghi chú
    private fun loadNotes() {
        val json = getSharedPreferences("MyNotes", Context.MODE_PRIVATE)
            .getString("notes_data", null)
        if (json != null) {
            val type = object : TypeToken<List<Note>>() {}.type
            val savedNotes: List<Note> = gson.fromJson(json, type)
            notes.clear()
            notes.addAll(savedNotes)
        }
    }

    // 🔸 Hiển thị toàn bộ ghi chú đã lưu
    private fun updateUI() {
        noteContainer.removeAllViews()
        for (note in notes) {
            addNoteToLayout(note)
        }
    }
}
