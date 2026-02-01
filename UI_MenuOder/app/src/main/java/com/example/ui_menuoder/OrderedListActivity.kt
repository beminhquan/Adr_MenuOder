package com.example.ui_menuoder

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import java.text.DecimalFormat

// Tên Class chuẩn tiếng Anh khớp với file layout activity_ordered_list
class OrderedListActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ordered_list) // Gọi đúng file giao diện tiếng Anh

        // 1. Ánh xạ View
        val layoutContent = findViewById<View>(R.id.layoutContent)
        val layoutEmpty = findViewById<View>(R.id.layoutEmpty)
        val btnOrderMore = findViewById<View>(R.id.btnOrderMore)
        val btnGoToMenu = findViewById<View>(R.id.btnGoToMenu)
        val rvOrderedItems = findViewById<RecyclerView>(R.id.rvOrderedItems)
        val tvSubTotal = findViewById<TextView>(R.id.tvSubTotal)
        val tvVat = findViewById<TextView>(R.id.tvVat)
        val tvFinalTotal = findViewById<TextView>(R.id.tvFinalTotal)
        val btnBack = findViewById<ImageButton>(R.id.btnBack)

        // 2. CHECK DỮ LIỆU ĐỂ HIỂN THỊ
        if (OrderManager.placedOrders.isEmpty()) {
            // Nếu chưa có đơn -> Hiện màn hình Rỗng
            layoutEmpty.visibility = View.VISIBLE
            layoutContent.visibility = View.GONE
            btnOrderMore.visibility = View.GONE
        } else {
            // Nếu có đơn -> Hiện danh sách
            layoutEmpty.visibility = View.GONE
            layoutContent.visibility = View.VISIBLE
            btnOrderMore.visibility = View.VISIBLE

            // Setup RecyclerView
            rvOrderedItems.layoutManager = LinearLayoutManager(this)
            rvOrderedItems.adapter = OrderedAdapter(OrderManager.placedOrders)

            // Tính tiền
            val formatter = DecimalFormat("#,###")
            val subTotal = OrderManager.subTotal()
            val vat = subTotal * 0.08
            val finalTotal = subTotal + vat

            tvSubTotal.text = "${formatter.format(subTotal)}đ"
            tvVat.text = "${formatter.format(vat)}đ"
            tvFinalTotal.text = "${formatter.format(finalTotal)}đ"
        }

        // 3. Sự kiện nút bấm
        btnBack.setOnClickListener { finish() }

        val goToMenuAction = View.OnClickListener {
            val intent = Intent(this, MenuActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }
        btnOrderMore.setOnClickListener(goToMenuAction)
        btnGoToMenu.setOnClickListener(goToMenuAction)
    }

    // --- Adapter hiển thị từng món ---
    inner class OrderedAdapter(private val list: List<OrderedItem>) : RecyclerView.Adapter<OrderedAdapter.Holder>() {
        inner class Holder(v: View) : RecyclerView.ViewHolder(v) {
            fun bind(item: OrderedItem) {
                val tvName = itemView.findViewById<TextView>(R.id.tvName)
                val tvNote = itemView.findViewById<TextView>(R.id.tvNote)
                val tvQuantity = itemView.findViewById<TextView>(R.id.tvQuantity)
                val imgFood = itemView.findViewById<ImageView>(R.id.imgFood)

                tvName.text = item.food.name
                tvQuantity.text = "x${item.quantity}"

                if (item.food.note.isNotEmpty()) {
                    tvNote.text = item.food.note
                    tvNote.visibility = View.VISIBLE
                } else {
                    tvNote.visibility = View.GONE
                }
                Glide.with(itemView.context).load(item.food.imageUrl).into(imgFood)
            }
        }
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
            Holder(LayoutInflater.from(parent.context).inflate(R.layout.item_ordered_food, parent, false))
        override fun onBindViewHolder(holder: Holder, position: Int) = holder.bind(list[position])
        override fun getItemCount() = list.size
    }
}