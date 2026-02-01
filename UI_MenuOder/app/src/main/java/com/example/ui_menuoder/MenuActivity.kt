package com.example.ui_menuoder

import android.content.Intent
import android.graphics.Color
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

// --- MODEL DỮ LIỆU ---
data class Category(val id: Int, val name: String)
data class Food(
    val id: Int,
    val name: String,
    val desc: String,
    val price: Double,
    val imageUrl: String,
    val categoryId: Int,
    val isAvailable: Boolean,

    // [MỚI] Thêm ghi chú (Mặc định là rỗng "" để không lỗi code cũ)
    var note: String = ""
)

class MenuActivity : AppCompatActivity() {

    private val allFoods = mutableListOf<Food>()
    private val displayFoods = mutableListOf<Food>()
    private lateinit var foodAdapter: FoodAdapter
    private lateinit var categoryAdapter: CategoryAdapter
    private var currentSelectedCatId = 0

    // View thanh giỏ hàng
    private lateinit var layoutCartBar: View
    private lateinit var tvCartTotal: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu)

        // 1. Ánh xạ View thanh giỏ hàng
        layoutCartBar = findViewById(R.id.layoutCartBar)
        tvCartTotal = findViewById(R.id.tvCartTotal)

        // Sự kiện: Bấm vào thanh giỏ hàng -> Sang màn hình Giỏ hàng
        layoutCartBar.setOnClickListener {
            // Dùng this@MenuActivity để tránh lỗi context
            val intent = Intent(this@MenuActivity, CartActivity::class.java)
            startActivity(intent)
        }

        // 2. Nút Back
        findViewById<ImageButton>(R.id.btnBackHome).setOnClickListener { finish() }

        // ==================================================================
        // 3. [MỚI] NÚT BEST SELLER (Sửa lỗi context tại đây)
        // ==================================================================
        // Lưu ý: Bạn cần có view có ID btnBestSeller trong activity_menu.xml
        // Nếu chưa có, hãy đổi R.id.btnBestSeller thành ID của nút bạn muốn bấm (ví dụ cái banner hoặc text tiêu đề)
        try {
            val btnBestSeller = findViewById<View>(R.id.tvLabelCat) // Ví dụ: Bấm vào tiêu đề "Khám phá" để mở (hoặc thay bằng ID nút của bạn)

            btnBestSeller.setOnClickListener {
                // SỬA LỖI TẠI ĐÂY: Thay 'this' bằng 'this@MenuActivity'
                val intent = Intent(this@MenuActivity, BestSellerActivity::class.java)
                startActivity(intent)
            }
        } catch (e: Exception) {
            // Bỏ qua nếu chưa có nút
        }

        // 4. Khởi tạo dữ liệu
        mockApiGetData()

        // 5. Setup Danh mục
        val rvCategories = findViewById<RecyclerView>(R.id.rvCategories)
        rvCategories.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        categoryAdapter = CategoryAdapter(getMockCategories()) { selectedCat ->
            filterFoodByCategory(selectedCat.id)
        }
        rvCategories.adapter = categoryAdapter

        // 6. Setup Món ăn
        val rvFoodMenu = findViewById<RecyclerView>(R.id.rvFoodMenu)
        rvFoodMenu.layoutManager = LinearLayoutManager(this)

        foodAdapter = FoodAdapter(displayFoods) { foodItem ->
            // Thêm vào CartManager
            CartManager.addToCart(foodItem)
            updateCartBarUI()
            Toast.makeText(this, "Đã thêm: ${foodItem.name}", Toast.LENGTH_SHORT).show()
        }
        rvFoodMenu.adapter = foodAdapter

        // Cập nhật thanh giỏ hàng lần đầu
        updateCartBarUI()
    }

    override fun onResume() {
        super.onResume()
        updateCartBarUI()
    }

    private fun updateCartBarUI() {
        val totalCount = CartManager.totalCount()
        val totalPrice = CartManager.totalPrice()

        if (totalCount > 0) {
            layoutCartBar.visibility = View.VISIBLE
            val formatter = DecimalFormat("#,###")
            val priceString = formatter.format(totalPrice)
            tvCartTotal.text = "$totalCount Món • ${priceString}đ"
        } else {
            layoutCartBar.visibility = View.GONE
        }
    }

    // --- CÁC HÀM HỖ TRỢ ---
    private fun filterFoodByCategory(catId: Int) {
        displayFoods.clear()
        if (catId == 0) displayFoods.addAll(allFoods.filter { it.isAvailable })
        else displayFoods.addAll(allFoods.filter { it.categoryId == catId && it.isAvailable })
        foodAdapter.notifyDataSetChanged()
    }

    private fun mockApiGetData() {
        allFoods.clear()
        // Dữ liệu mẫu (Giả lập API)
        allFoods.add(Food(1, "Lẩu Thái Tomyum", "Chua cay, tôm tươi", 380000.0, "https://cdn.tgdd.vn/2020/06/CookProduct/Lau-thai-1200x676.jpg", 1, true))
        allFoods.add(Food(2, "Lẩu Nấm", "Thanh đạm", 350000.0, "https://cdn.tgdd.vn/2021/10/CookDish/cach-nau-lau-nam-chay-thap-cam-thom-ngon-thanh-dam-don-gian-avt-1200x676.jpg", 1, true))
        allFoods.add(Food(3, "Bò Nướng Tảng", "Sốt tiêu đen", 450000.0, "https://cdn.tgdd.vn/2021/03/CookDish/cach-lam-bo-nuong-tang-mem-ngon-thom-lung-hap-dan-chuan-vi-avt-1200x676.jpg", 2, true))
        allFoods.add(Food(4, "Coca Cola", "Lon 330ml", 15000.0, "https://cdn.tgdd.vn/Products/Images/2443/76465/bhx/nuoc-ngot-coca-cola-vi-nguyen-ban-320ml-202409060851179720.jpg", 3, true))
        displayFoods.addAll(allFoods)
    }

    private fun getMockCategories() = listOf(
        Category(0, "Tất cả"), Category(1, "Lẩu"), Category(2, "Nướng"), Category(3, "Đồ uống")
    )

    // --- ADAPTER DANH MỤC ---
    inner class CategoryAdapter(private val list: List<Category>, private val onClick: (Category) -> Unit) : RecyclerView.Adapter<CategoryAdapter.VH>() {
        inner class VH(v: View) : RecyclerView.ViewHolder(v) {
            fun bind(item: Category) {
                val tvName = itemView.findViewById<TextView>(R.id.tvCatName)
                tvName.text = item.name
                if (item.id == currentSelectedCatId) {
                    tvName.setBackgroundResource(R.drawable.bg_chip_selected)
                    tvName.setTextColor(Color.WHITE)
                } else {
                    tvName.setBackgroundResource(R.drawable.bg_chip_unselected)
                    tvName.setTextColor(Color.DKGRAY)
                }
                itemView.setOnClickListener {
                    currentSelectedCatId = item.id
                    notifyDataSetChanged()
                    onClick(item)
                }
            }
        }
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = VH(LayoutInflater.from(parent.context).inflate(R.layout.item_category, parent, false))
        override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(list[position])
        override fun getItemCount() = list.size
    }

    // --- ADAPTER MÓN ĂN ---
    inner class FoodAdapter(
        private val list: List<Food>,
        private val onAddClick: (Food) -> Unit
    ) : RecyclerView.Adapter<FoodAdapter.FoodVH>() {

        inner class FoodVH(v: View) : RecyclerView.ViewHolder(v) {
            fun bind(item: Food) {
                itemView.findViewById<TextView>(R.id.tvFoodName).text = item.name
                itemView.findViewById<TextView>(R.id.tvFoodDesc).text = item.desc
                itemView.findViewById<TextView>(R.id.tvFoodPrice).text = "${item.price.toInt()}đ"
                val img = itemView.findViewById<ImageView>(R.id.imgFood)
                Glide.with(itemView.context).load(item.imageUrl).placeholder(R.drawable.ic_menu).into(img)

                // Click vào cả item -> Xem chi tiết NoteActivity
                itemView.setOnClickListener {
                    // Dùng itemView.context vì đang ở trong Adapter
                    val intent = Intent(itemView.context, NoteActivity::class.java)
                    intent.putExtra("name", item.name)
                    intent.putExtra("price", item.price)
                    intent.putExtra("image", item.imageUrl)
                    itemView.context.startActivity(intent)
                }

                // Click vào nút Add (+)
                itemView.findViewById<View>(R.id.btnAddCart).setOnClickListener {
                    onAddClick(item)
                }
            }
        }
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = FoodVH(LayoutInflater.from(parent.context).inflate(R.layout.item_food, parent, false))
        override fun onBindViewHolder(holder: FoodVH, position: Int) = holder.bind(list[position])
        override fun getItemCount() = list.size
    }
}