package com.example.ui_menuoder

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.RadioButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import java.text.DecimalFormat

class PaymentActivity : AppCompatActivity() {

    // Biến để theo dõi trạng thái chọn: Mặc định là QR (true)
    private var isQrPayment = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_payment)

        // 1. Ánh xạ View
        val btnBack = findViewById<ImageButton>(R.id.btnBack)
        val btnPayNow = findViewById<Button>(R.id.btnPayNow)

        // Các thành phần chọn phương thức
        val cardQr = findViewById<CardView>(R.id.cardQr)
        val radioQr = findViewById<RadioButton>(R.id.radioQr)
        val cardCash = findViewById<CardView>(R.id.cardCash)
        val radioCash = findViewById<RadioButton>(R.id.radioCash)

        // Các thành phần hiển thị tiền (để hiển thị cho đẹp)
        val tvSubTotal = findViewById<TextView>(R.id.tvSubTotal)
        val tvVat = findViewById<TextView>(R.id.tvVat)
        val tvTotal = findViewById<TextView>(R.id.tvTotal)

        // 2. Hiển thị dữ liệu tiền (Lấy từ OrderManager)
        val formatter = DecimalFormat("#,###")
        val subTotal = OrderManager.subTotal()
        val vat = subTotal * 0.08
        val total = subTotal + vat

        tvSubTotal.text = "${formatter.format(subTotal)}đ"
        tvVat.text = "${formatter.format(vat)}đ"
        tvTotal.text = "${formatter.format(total)}đ"

        // 3. Xử lý logic chọn phương thức thanh toán
        // Mặc định ban đầu theo XML là QR đang check
        updateSelectionUI(radioQr, radioCash)

        // Sự kiện khi bấm vào khung QR
        cardQr.setOnClickListener {
            isQrPayment = true
            updateSelectionUI(radioQr, radioCash)
        }

        // Sự kiện khi bấm vào khung Tiền mặt
        cardCash.setOnClickListener {
            isQrPayment = false
            updateSelectionUI(radioQr, radioCash)
        }

        // 4. Xử lý nút Back
        btnBack.setOnClickListener { finish() }

        // 5. Xử lý nút "Thanh toán ngay" - KHẮC PHỤC LỖI VĂNG TẠI ĐÂY
        btnPayNow.setOnClickListener {
            if (isQrPayment) {
                // Nếu đang chọn QR -> Chuyển sang màn hình QrPaymentActivity
                val intent = Intent(this, QrPaymentActivity::class.java)
                startActivity(intent)
            } else {
                // Nếu đang chọn Tiền mặt -> Chuyển sang màn hình CashPaymentActivity
                val intent = Intent(this, CashPaymentActivity::class.java)
                startActivity(intent)
            }
        }
    }

    // Hàm phụ trợ để cập nhật giao diện RadioButton
    private fun updateSelectionUI(radioQr: RadioButton, radioCash: RadioButton) {
        radioQr.isChecked = isQrPayment
        radioCash.isChecked = !isQrPayment
    }
}