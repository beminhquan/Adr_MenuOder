package com.example.ui_menuoder

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 1. Ánh xạ View (Dùng đúng ID trong file XML bạn gửi)
        val btnDonDaGoi = findViewById<View>(R.id.btnDonDaGoi)
        val btnBestSeller = findViewById<View>(R.id.btnBestSeller)
        val btnThanhToan = findViewById<View>(R.id.btnThanhToan)
        val btnNhanVien = findViewById<View>(R.id.btnNhanVien)
        val btnXemMenu = findViewById<View>(R.id.btnXemMenu)

        // 2. Gán sự kiện chuyển trang cho từng nút

        // Nút: Đơn đã gọi
        btnDonDaGoi.setOnClickListener {
            val intent = Intent(this, OrderedListActivity::class.java)
            startActivity(intent)
        }

        // Nút: Món Hot
        btnBestSeller.setOnClickListener {
            val intent = Intent(this, BestSellerActivity::class.java)
            startActivity(intent)
        }

        // Nút: Thanh toán (Sẽ chuyển sang PaymentActivity để chọn phương thức)
        btnThanhToan.setOnClickListener {
            val intent = Intent(this, PaymentActivity::class.java)
            startActivity(intent)
        }

        // Nút: Gọi nhân viên
        btnNhanVien.setOnClickListener {
            val intent = Intent(this, CallStaffActivity::class.java)
            startActivity(intent)
        }

        // Nút: Xem Menu
        btnXemMenu.setOnClickListener {
            val intent = Intent(this, MenuActivity::class.java)
            startActivity(intent)
        }
    }
}