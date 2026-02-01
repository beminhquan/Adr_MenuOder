package com.example.ui_menuoder

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.DecimalFormat

class CartActivity : AppCompatActivity() {

    // Lấy tham chiếu đến danh sách trong CartManager
    private val myCart = CartManager.items
    private lateinit var cartAdapter: CartAdapter

    // Khai báo các view
    private lateinit var btnConfirmOrder: Button
    private lateinit var tvAddMore: TextView
    private lateinit var btnBack: ImageButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cart)

        // 1. ÁNH XẠ VIEW
        val rvCartItems = findViewById<RecyclerView>(R.id.rvCartItems)
        btnBack = findViewById(R.id.btnBack)
        btnConfirmOrder = findViewById(R.id.btnConfirmOrder)
        tvAddMore = findViewById(R.id.tvAddMore)

        // 2. XỬ LÝ NÚT BACK
        btnBack.setOnClickListener {
            finish()
        }

        // 3. XỬ LÝ NÚT THÊM MÓN KHÁC (Quay về Menu)
        tvAddMore.setOnClickListener {
            finish()
        }

        // 4. SETUP DANH SÁCH GIỎ HÀNG
        rvCartItems.layoutManager = LinearLayoutManager(this)
        cartAdapter = CartAdapter(myCart) {
            // Callback này chạy mỗi khi số lượng thay đổi (tăng/giảm/xóa)
            updateButtonState()
        }
        rvCartItems.adapter = cartAdapter

        // 5. XỬ LÝ NÚT XÁC NHẬN ĐẶT MÓN [QUAN TRỌNG]
        btnConfirmOrder.setOnClickListener {
            if (CartManager.items.isEmpty()) {
                Toast.makeText(this, "Giỏ hàng đang trống!", Toast.LENGTH_SHORT).show()
            } else {
                // A. Chuyển dữ liệu từ Giỏ hàng sang OrderManager (Để lưu vào trang Đơn đã gọi)
                OrderManager.addFromCart(CartManager.items)

                // B. Xóa sạch giỏ hàng hiện tại
                CartManager.clearCart()

                // C. Thông báo
                Toast.makeText(this, "Đặt món thành công!", Toast.LENGTH_SHORT).show()

                // D. Chuyển sang màn hình "Đơn đã gọi"
                val intent = Intent(this, OrderedListActivity::class.java)
                startActivity(intent)

                // E. Đóng màn hình Giỏ hàng lại (để không back về được giỏ hàng cũ)
                finish()
            }
        }

        // Cập nhật giao diện lần đầu khi mở màn hình
        updateButtonState()
    }

    // Hàm cập nhật trạng thái nút (Hiện tổng tiền / Làm mờ nếu rỗng)
    private fun updateButtonState() {
        val total = CartManager.totalPrice()
        val count = CartManager.totalCount()
        val formatter = DecimalFormat("#,###")

        if (count > 0) {
            btnConfirmOrder.text = "Xác nhận đặt món • ${formatter.format(total)}đ"
            btnConfirmOrder.isEnabled = true
            btnConfirmOrder.alpha = 1.0f // Hiện rõ
        } else {
            btnConfirmOrder.text = "Xác nhận đặt món"
            btnConfirmOrder.isEnabled = false // Khóa nút
            btnConfirmOrder.alpha = 0.5f      // Làm mờ
        }
    }
}