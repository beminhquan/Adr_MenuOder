// File: OrderManager.kt
package com.example.ui_menuoder

data class OrderedItem(
    val food: Food,
    val quantity: Int,
    var status: String = "ĐANG CHUẨN BỊ"
)

object OrderManager {
    val placedOrders = mutableListOf<OrderedItem>()

    fun addFromCart(cartItems: List<Food>) {
        for (food in cartItems) {
            val qty = CartManager.getQuantity(food)
            // Tạo đối tượng OrderedItem mới từ món trong giỏ
            placedOrders.add(OrderedItem(food, qty))
        }
    }

    fun subTotal(): Double {
        var total = 0.0
        for (item in placedOrders) {
            total += item.food.price * item.quantity
        }
        return total
    }
}