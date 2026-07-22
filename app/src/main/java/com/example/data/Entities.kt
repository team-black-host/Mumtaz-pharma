package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val price: Double,
    val category: String, // "Tablets", "Syrups", "Baby Care", "Skincare", "Surgical", "Vitamins"
    val badge: String, // "OTC", "Rx"
    val description: String,
    val stock: Int = 100,
    val iconType: String = "pills", // "pills", "syringe", "prescription-bottle", "leaf", "baby", "spa", "tablets"
    val imageUrl: String = ""
)

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val productId: Long,
    val quantity: Int
)

data class CartItemWithProduct(
    val product: ProductEntity,
    val quantity: Int
) {
    val totalAmount: Double get() = product.price * quantity
}

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val orderId: String,
    val customerName: String,
    val phone: String,
    val address: String,
    val city: String,
    val paymentMethod: String, // "COD", "JazzCash"
    val notes: String = "",
    val subtotal: Double,
    val deliveryFee: Double,
    val totalAmount: Double,
    val status: String, // "Pending", "Confirmed", "Packed", "Dispatched", "Delivered", "Cancelled"
    val orderDate: Long,
    val itemsSummary: String // e.g. "Panadol Extra (x2), Augmentin (x1)"
)

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val email: String,
    val role: String = "user", // "user" or "admin"
    val isLoggedIn: Boolean = false
)
