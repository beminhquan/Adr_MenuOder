package com.example.ui_menuoder

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import java.text.DecimalFormat

class QrPaymentActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_qr_payment)

        // 1. Ánh xạ View theo file XML bạn cung cấp
        val tvTotalAmount = findViewById<TextView>(R.id.tvTotalAmount)
        val imgQr = findViewById<ImageView>(R.id.imgQr)
        val tvBankName = findViewById<TextView>(R.id.tvBankName)
        val tvAccountNumber = findViewById<TextView>(R.id.tvAccountNumber)
        val btnConfirm = findViewById<Button>(R.id.btnConfirmTransferred)
        val btnBack = findViewById<ImageButton>(R.id.btnBack)

        // 2. Tính toán lại tổng tiền (Logic giống bên PaymentActivity)
        val subTotal = OrderManager.subTotal()
        val vat = subTotal * 0.08
        val finalTotal = subTotal + vat
        val finalTotalInt = finalTotal.toInt() // Đổi sang số nguyên để tạo QR

        // Hiển thị tiền
        val formatter = DecimalFormat("#,###")
        tvTotalAmount.text = "${formatter.format(finalTotal)}đ"

        // 3. Cấu hình thông tin tài khoản ngân hàng (Bạn có thể sửa lại cho đúng ý)
        val bankId = "MB" // Ngân hàng MB Bank (hoặc VCB, TCB...)
        val accountNo = "0333666999" // Số tài khoản giả lập
        val accountName = "NHA HANG DEMO" // Tên chủ tài khoản

        tvBankName.text = "MB Bank"
        tvAccountNumber.text = accountNo

        // 4. [TÍNH NĂNG HAY] Tự động tạo mã QR theo chuẩn VietQR
        // API: https://img.vietqr.io/image/[BANK]-[ACC]-[TEMPLATE].png?amount=[TIEN]&addInfo=[NOIDUNG]
        val qrUrl = "https://img.vietqr.io/image/$bankId-$accountNo-compact.png?amount=$finalTotalInt&addInfo=Thanh toan don hang&accountName=$accountName"

        // Load ảnh QR từ mạng về
        Glide.with(this)
            .load(qrUrl)
            .placeholder(R.drawable.ic_demo) // Ảnh chờ khi đang tải
            .error(R.drawable.ic_demo) // Ảnh lỗi nếu không tải được
            .into(imgQr)

        // 5. Sự kiện nút Back
        btnBack.setOnClickListener { finish() }

        // 6. Sự kiện nút Xác nhận đã chuyển
        btnConfirm.setOnClickListener {
            // Chuyển sang màn hình Thông báo thành công
            val intent = Intent(this, SuccessActivity::class.java)
            startActivity(intent)
            finish() // Đóng màn hình QR lại
        }
    }
}