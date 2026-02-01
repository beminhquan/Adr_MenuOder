package com.example.ui_menuoder

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import java.text.DecimalFormat

class CartAdapter(
    private val items: MutableList<Food>,
    private val onUpdate: () -> Unit
) : RecyclerView.Adapter<CartAdapter.Holder>() {

    inner class Holder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        fun bind(item: Food) {
            // 1. Ánh xạ View
            val tvCartName = itemView.findViewById<TextView>(R.id.tvCartName)
            val tvCartPrice = itemView.findViewById<TextView>(R.id.tvCartPrice)
            val tvQuantity = itemView.findViewById<TextView>(R.id.tvQuantity)
            val imgCartFood = itemView.findViewById<ImageView>(R.id.imgCartFood)
            val btnDelete = itemView.findViewById<ImageButton>(R.id.btnDelete)
            val btnMinus = itemView.findViewById<ImageButton>(R.id.btnMinus)
            val btnAdd = itemView.findViewById<ImageButton>(R.id.btnAdd)
            val tvNote = itemView.findViewById<TextView>(R.id.tvNote) // Dòng ghi chú

            // 2. Hiển thị dữ liệu
            tvCartName.text = item.name
            val formatter = DecimalFormat("#,###")
            tvCartPrice.text = "${formatter.format(item.price)}đ"
            tvQuantity.text = CartManager.getQuantity(item).toString()

            Glide.with(itemView.context)
                .load(item.imageUrl)
                .placeholder(R.drawable.ic_menu)
                .centerCrop()
                .into(imgCartFood)

            // 3. Hiển thị Ghi chú (Nếu có)
            updateNoteDisplay(tvNote, item.note)

            // ========================================================
            // 4. [QUAN TRỌNG] XỬ LÝ BẤM VÀO GHI CHÚ -> HIỆN DIALOG
            // ========================================================
            tvNote.setOnClickListener {
                showNoteDialog(itemView.context, item, tvNote)
            }

            // 5. Các nút chức năng khác
            btnDelete.setOnClickListener {
                CartManager.removeFromCart(item)
                notifyDataSetChanged()
                onUpdate()
            }
            btnAdd.setOnClickListener {
                CartManager.addToCart(item)
                notifyDataSetChanged()
                onUpdate()
            }
            btnMinus.setOnClickListener {
                CartManager.decreaseQuantity(item)
                notifyDataSetChanged()
                onUpdate()
            }
        }
    }

    // Hàm hiển thị Dialog nhập ghi chú (Nổi lên trên cùng)
    private fun showNoteDialog(context: Context, item: Food, tvNote: TextView) {
        val builder = AlertDialog.Builder(context)
        builder.setTitle("Ghi chú cho món: ${item.name}")

        // Tạo ô nhập liệu trong Dialog
        val input = EditText(context)
        input.setText(item.note)
        input.hint = "Ví dụ: Không hành, ít đá..."
        input.setPadding(40, 40, 40, 40) // Căn lề cho đẹp
        input.background = null // Bỏ gạch chân mặc định
        builder.setView(input)

        // Nút Lưu
        builder.setPositiveButton("Lưu ghi chú") { dialog, _ ->
            val newNote = input.text.toString().trim()
            item.note = newNote // Cập nhật vào dữ liệu
            updateNoteDisplay(tvNote, newNote) // Cập nhật giao diện ngay
            dialog.dismiss()
        }

        // Nút Hủy
        builder.setNegativeButton("Hủy") { dialog, _ ->
            dialog.cancel()
        }

        // Hiện Dialog lên trên cùng (Sẽ không bị bàn phím che)
        val dialog = builder.create()
        dialog.show()
    }

    // Hàm phụ trợ để cập nhật màu sắc text ghi chú
    private fun updateNoteDisplay(tvNote: TextView, noteContent: String) {
        if (noteContent.isEmpty()) {
            tvNote.text = "Thêm ghi chú món ăn..."
            tvNote.alpha = 0.5f
            tvNote.setTextColor(Color.GRAY)
        } else {
            tvNote.text = noteContent
            tvNote.alpha = 1.0f
            tvNote.setTextColor(Color.parseColor("#E65100")) // Màu cam nổi bật
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_cart, parent, false)
        return Holder(view)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size
}