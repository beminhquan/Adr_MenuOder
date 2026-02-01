package com.example.ui_menuoder

object CartManager {
    // Danh sách món ăn hiển thị trong giỏ (Chứa các món duy nhất)
    val items = mutableListOf<Food>()

    // Map để lưu số lượng từng món: (ID món -> Số lượng)
    private val quantities = mutableMapOf<Int, Int>()

    // 1. Hàm thêm vào giỏ (Hoặc tăng số lượng nếu đã có)
    fun addToCart(food: Food) {
        if (quantities.containsKey(food.id)) {
            // Nếu món này (cùng ID) đã có -> Tăng số lượng lên
            val currentQty = quantities[food.id]!!
            quantities[food.id] = currentQty + 1
        } else {
            // Nếu là món mới -> Thêm vào danh sách và set số lượng là 1
            items.add(food)
            quantities[food.id] = 1
        }
    }

    // 2. Hàm xóa hẳn món khỏi giỏ (Nút thùng rác)
    fun removeFromCart(food: Food) {
        items.remove(food)
        quantities.remove(food.id)
    }

    // 3. Hàm giảm số lượng (Nút trừ)
    fun decreaseQuantity(food: Food) {
        if (quantities.containsKey(food.id)) {
            val currentQty = quantities[food.id]!!
            if (currentQty > 1) {
                // Nếu đang > 1 thì giảm đi 1
                quantities[food.id] = currentQty - 1
            } else {
                // Nếu đang là 1 mà giảm nữa -> Xóa luôn món đó
                removeFromCart(food)
            }
        }
    }

    // 4. Hàm lấy số lượng của một món (Để hiển thị ra màn hình)
    fun getQuantity(food: Food): Int {
        return quantities[food.id] ?: 0
    }

    // 5. Tính tổng tiền toàn bộ giỏ hàng
    fun totalPrice(): Double {
        var total = 0.0
        for (item in items) {
            val qty = getQuantity(item)
            total += item.price * qty
        }
        return total
    }

    // 6. Tính tổng số lượng món (Để hiện trên nút xác nhận)
    fun totalCount(): Int {
        var count = 0
        for (qty in quantities.values) {
            count += qty
        }
        return count
    }

    // Hàm xóa sạch giỏ hàng (Dùng khi đặt món thành công)
    fun clearCart() {
        items.clear()
        quantities.clear()
    }
}