package com.example.ui_menuoder

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import java.text.DecimalFormat

class BestSellerActivity : AppCompatActivity() {

    private val bestSellerList = mutableListOf<Food>()
    private lateinit var adapter: BestSellerAdapter

    // View thanh giỏ hàng
    private lateinit var layoutCartBar: View
    private lateinit var tvCartTotal: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_best_seller)

        // 1. Ánh xạ View
        layoutCartBar = findViewById(R.id.layoutCartBar)
        tvCartTotal = findViewById(R.id.tvCartTotal)
        val btnBack = findViewById<ImageButton>(R.id.btnBack)
        val rvBestSeller = findViewById<RecyclerView>(R.id.rvBestSeller)

        // 2. Xử lý sự kiện nút Back và Thanh giỏ hàng
        btnBack.setOnClickListener { finish() }

        layoutCartBar.setOnClickListener {
            startActivity(Intent(this@BestSellerActivity, CartActivity::class.java))
        }

        // 3. Tạo dữ liệu món Best Seller
        createBestSellerData()

        // 4. Cài đặt RecyclerView DẠNG DỌC (Giống hệt MenuActivity)
        rvBestSeller.layoutManager = LinearLayoutManager(this)

        adapter = BestSellerAdapter(bestSellerList) { foodItem ->
            // Logic thêm vào giỏ hàng
            CartManager.addToCart(foodItem)
            updateCartBarUI()
            Toast.makeText(this, "Đã thêm: ${foodItem.name}", Toast.LENGTH_SHORT).show()
        }
        rvBestSeller.adapter = adapter

        // Cập nhật giao diện lần đầu
        updateCartBarUI()
    }

    override fun onResume() {
        super.onResume()
        updateCartBarUI() // Cập nhật lại tiền khi quay lại từ trang Giỏ hàng
    }

    private fun updateCartBarUI() {
        val count = CartManager.totalCount()
        val price = CartManager.totalPrice()
        if (count > 0) {
            layoutCartBar.visibility = View.VISIBLE
            val formatter = DecimalFormat("#,###")
            tvCartTotal.text = "$count Món • ${formatter.format(price)}đ"
        } else {
            layoutCartBar.visibility = View.GONE
        }
    }

    // --- DỮ LIỆU RIÊNG CHO BEST SELLER ---
    private fun createBestSellerData() {
        bestSellerList.clear()
        // Thêm những món "đắt hàng" nhất vào đây
        bestSellerList.add(Food(101, "Combo Lẩu Thái Đặc Biệt", "Nồi lẩu khổng lồ cho 4 người", 599000.0, "https://cdn.tgdd.vn/2020/06/CookProduct/Lau-thai-1200x676.jpg", 1, true))
        bestSellerList.add(Food(102, "Bò Wagyu Dát Vàng", "Sang chảnh, mềm tan trong miệng", 1200000.0, "https://cdn.tgdd.vn/2021/03/CookDish/cach-lam-bo-nuong-tang-mem-ngon-thom-lung-hap-dan-chuan-vi-avt-1200x676.jpg", 2, true))
        bestSellerList.add(Food(103, "Thuyền Sashimi 50 Miếng", "Cá hồi, cá ngừ, bạch tuộc tươi sống", 850000.0, "https://cdn.tgdd.vn/Files/2019/12/26/1228464/sashimi-la-gi-cach-an-sashimi-dung-chuan-nhat-ban-202201201037563143.jpg", 1, true))
        bestSellerList.add(Food(104, "Gà Nướng Lu", "Da giòn thịt dai, chấm muối ớt xanh", 250000.0, "https://cdn.tgdd.vn/2021/10/CookDish/cach-lam-met-ga-7-mon-ngon-hap-dan-dep-mat-dai-tiec-ca-nha-avt-1200x676.jpg", 2, true))
    }

    // --- ADAPTER TÁI SỬ DỤNG LAYOUT ITEM_FOOD CỦA MENU ---
    inner class BestSellerAdapter(
        private val list: List<Food>,
        private val onAddClick: (Food) -> Unit
    ) : RecyclerView.Adapter<BestSellerAdapter.Holder>() {

        inner class Holder(v: View) : RecyclerView.ViewHolder(v) {
            fun bind(item: Food) {
                // Tái sử dụng các ID trong layout item_food.xml cũ
                val tvName = itemView.findViewById<TextView>(R.id.tvFoodName)
                val tvDesc = itemView.findViewById<TextView>(R.id.tvFoodDesc)
                val tvPrice = itemView.findViewById<TextView>(R.id.tvFoodPrice)
                val img = itemView.findViewById<ImageView>(R.id.imgFood)
                val btnAdd = itemView.findViewById<View>(R.id.btnAddCart)

                tvName.text = item.name
                tvDesc.text = item.desc
                val formatter = DecimalFormat("#,###")
                tvPrice.text = "${formatter.format(item.price)}đ"

                Glide.with(itemView.context)
                    .load(item.imageUrl)
                    .placeholder(R.drawable.ic_menu)
                    .centerCrop()
                    .into(img)

                // Click vào xem chi tiết
                itemView.setOnClickListener {
                    val intent = Intent(itemView.context, NoteActivity::class.java)
                    intent.putExtra("name", item.name)
                    intent.putExtra("price", item.price)
                    intent.putExtra("image", item.imageUrl)
                    itemView.context.startActivity(intent)
                }

                // Click thêm vào giỏ
                btnAdd.setOnClickListener {
                    onAddClick(item)
                }
            }
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
            // QUAN TRỌNG: Gọi lại layout item_food của trang Menu
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_food, parent, false)
            return Holder(view)
        }

        override fun onBindViewHolder(holder: Holder, position: Int) = holder.bind(list[position])
        override fun getItemCount() = list.size
    }
}