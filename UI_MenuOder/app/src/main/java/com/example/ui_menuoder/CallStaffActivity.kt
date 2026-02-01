package com.example.ui_menuoder

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class CallStaffActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_call_staff)

        // 1. Ánh xạ View
        val btnBack = findViewById<ImageButton>(R.id.btnBack)
        val btnSend = findViewById<Button>(R.id.btnSendRequest)
        val edtNote = findViewById<EditText>(R.id.edtOtherNote)

        // 2. Xử lý nút Back
        btnBack.setOnClickListener { finish() }

        // 3. Xử lý nút Gửi yêu cầu
        btnSend.setOnClickListener {
            val noteContent = edtNote.text.toString().trim()

            if (noteContent.isEmpty()) {
                // Nếu chưa nhập gì thì báo lỗi
                Toast.makeText(this, "Vui lòng nhập nội dung cần hỗ trợ!", Toast.LENGTH_SHORT).show()
            } else {
                // Giả lập gửi yêu cầu thành công
                Toast.makeText(this, "Đã gửi yêu cầu: $noteContent", Toast.LENGTH_LONG).show()

                // Đóng màn hình sau khi gửi xong
                finish()
            }
        }
    }
}