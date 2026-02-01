package com.example.ui_menuoder

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import java.text.DecimalFormat

class NoteActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_note)

        // 1. Ánh xạ View
        val imgDetail = findViewById<ImageView>(R.id.imgDetail)
        val tvName = findViewById<TextView>(R.id.tvDetailName)
        val tvPrice = findViewById<TextView>(R.id.tvDetailPrice)
        val btnBack = findViewById<ImageButton>(R.id.btnBack)
        val btnAddToCart = findViewById<Button>(R.id.btnAddToCart)

        // [MỚI] Ánh xạ ô nhập ghi chú
        val edtNote = findViewById<EditText>(R.id.edtNote)

        // 2. Nhận dữ liệu từ Menu gửi sang
        val name = intent.getStringExtra("name") ?: ""
        val price = intent.getDoubleExtra("price", 0.0)
        val image = intent.getStringExtra("image") ?: ""

        // 3. Hiển thị lên màn hình
        tvName.text = name
        val formatter = DecimalFormat("#,###")
        tvPrice.text = "${formatter.format(price)}đ"
        Glide.with(this).load(image).into(imgDetail)

        btnBack.setOnClickListener { finish() }

        // 4. [QUAN TRỌNG] Xử lý nút Thêm vào giỏ
        btnAddToCart.setOnClickListener {
            // Lấy nội dung khách hàng nhập
            val noteContent = edtNote.text.toString().trim()

            // Tạo món ăn mới để thêm vào giỏ
            val newItem = Food(
                id = System.currentTimeMillis().toInt(), // ID ngẫu nhiên
                name = name,
                desc = "",
                price = price,
                imageUrl = image,
                categoryId = 0,
                isAvailable = true,
                note = noteContent // <--- LƯU GHI CHÚ VÀO ĐÂY
            )

            CartManager.addToCart(newItem)
            Toast.makeText(this, "Đã thêm món kèm ghi chú!", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}