package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first

class PharmaRepository(private val db: AppDatabase) {
    val productDao = db.productDao()
    val cartDao = db.cartDao()
    val orderDao = db.orderDao()
    val userDao = db.userDao()

    val allProducts: Flow<List<ProductEntity>> = productDao.getAllProducts()

    val cartItemsWithProducts: Flow<List<CartItemWithProduct>> = combine(
        cartDao.getCartItems(),
        productDao.getAllProducts()
    ) { cartItems, products ->
        val productMap = products.associateBy { it.id }
        cartItems.mapNotNull { item ->
            productMap[item.productId]?.let { product ->
                CartItemWithProduct(product = product, quantity = item.quantity)
            }
        }
    }

    val allOrders: Flow<List<OrderEntity>> = orderDao.getAllOrders()
    val currentUser: Flow<UserEntity?> = userDao.getCurrentUser()

    suspend fun seedInitialDataIfNecessary() {
        if (productDao.getProductCount() == 0) {
            val sampleProducts = listOf(
                ProductEntity(
                    name = "Panadol Extra",
                    price = 120.00,
                    category = "Tablets",
                    badge = "OTC",
                    description = "Fast relief for headache, body aches, and fever. Contains Paracetamol 500mg and Caffeine 65mg for maximum efficacy.",
                    stock = 250,
                    iconType = "pills"
                ),
                ProductEntity(
                    name = "Augmentin 625mg",
                    price = 450.00,
                    category = "Tablets",
                    badge = "Rx",
                    description = "Broad spectrum antibiotic containing Amoxicillin and Clavulanic acid. Prescription required.",
                    stock = 80,
                    iconType = "syringe"
                ),
                ProductEntity(
                    name = "Calpol Syrup",
                    price = 180.00,
                    category = "Syrups",
                    badge = "OTC",
                    description = "Gentle and effective pain and fever relief for children. Pleasant strawberry flavor.",
                    stock = 150,
                    iconType = "prescription-bottle"
                ),
                ProductEntity(
                    name = "Vitamin C 1000mg",
                    price = 650.00,
                    category = "Vitamins",
                    badge = "OTC",
                    description = "Effervescent immunity booster tablets. Enhances daily vitality and antioxidant defense.",
                    stock = 120,
                    iconType = "leaf"
                ),
                ProductEntity(
                    name = "Johnson Baby Lotion 200ml",
                    price = 380.00,
                    category = "Baby Care",
                    badge = "OTC",
                    description = "Clinically proven mild lotion for delicate baby skin. 24-hour moisture lock.",
                    stock = 90,
                    iconType = "baby"
                ),
                ProductEntity(
                    name = "Nivea Hydrating Skin Cream",
                    price = 520.00,
                    category = "Skincare",
                    badge = "OTC",
                    description = "Rich moisturizing cream for smooth, nourished skin. Dermatologically tested.",
                    stock = 65,
                    iconType = "spa"
                ),
                ProductEntity(
                    name = "Sterile Surgical Gloves",
                    price = 95.00,
                    category = "Surgical",
                    badge = "OTC",
                    description = "High density powder-free latex surgical gloves. Box of 10 pairs.",
                    stock = 300,
                    iconType = "syringe"
                ),
                ProductEntity(
                    name = "Brufen 400mg Tablets",
                    price = 150.00,
                    category = "Tablets",
                    badge = "OTC",
                    description = "Ibuprofen pain killer for muscle inflammation, backaches, and toothache.",
                    stock = 200,
                    iconType = "pills"
                ),
                ProductEntity(
                    name = "Hydryllin Cough Syrup",
                    price = 165.00,
                    category = "Syrups",
                    badge = "OTC",
                    description = "Soothing formula for dry cough, bronchial irritation, and throat congestion.",
                    stock = 110,
                    iconType = "prescription-bottle"
                )
            )
            productDao.insertAllProducts(sampleProducts)
        }

        // Default admin account
        if (userDao.getUserByEmail("teamblackhost@gmail.com") == null) {
            userDao.insertUser(
                UserEntity(
                    name = "Mumtaz Admin",
                    email = "teamblackhost@gmail.com",
                    role = "admin",
                    isLoggedIn = true
                )
            )
        }
    }

    suspend fun addToCart(productId: Long, qty: Int = 1) {
        val existingItems = cartDao.getCartItems().first()
        val existing = existingItems.find { it.productId == productId }
        val newQty = (existing?.quantity ?: 0) + qty
        cartDao.insertOrUpdateCartItem(CartItemEntity(productId = productId, quantity = newQty))
    }

    suspend fun updateCartQuantity(productId: Long, qty: Int) {
        if (qty <= 0) {
            cartDao.deleteCartItem(productId)
        } else {
            cartDao.insertOrUpdateCartItem(CartItemEntity(productId = productId, quantity = qty))
        }
    }

    suspend fun removeFromCart(productId: Long) {
        cartDao.deleteCartItem(productId)
    }

    suspend fun clearCart() {
        cartDao.clearCart()
    }

    suspend fun placeOrder(
        customerName: String,
        phone: String,
        address: String,
        city: String,
        paymentMethod: String,
        notes: String = "",
        cartItems: List<CartItemWithProduct>
    ): OrderEntity {
        val subtotal = cartItems.sumOf { it.totalAmount }
        val deliveryFee = if (subtotal >= 1000.0) 0.0 else 150.0
        val total = subtotal + deliveryFee

        val itemsSummary = cartItems.joinToString(", ") { "${it.product.name} (x${it.quantity})" }
        val orderId = "MP-" + (100000..999999).random()

        val order = OrderEntity(
            orderId = orderId,
            customerName = customerName,
            phone = phone,
            address = address,
            city = city,
            paymentMethod = paymentMethod,
            notes = notes,
            subtotal = subtotal,
            deliveryFee = deliveryFee,
            totalAmount = total,
            status = "Pending",
            orderDate = System.currentTimeMillis(),
            itemsSummary = itemsSummary
        )

        orderDao.insertOrder(order)
        clearCart()
        return order
    }

    suspend fun updateOrderStatus(orderId: String, newStatus: String) {
        orderDao.updateOrderStatus(orderId, newStatus)
    }

    suspend fun saveProduct(product: ProductEntity) {
        if (product.id == 0L) {
            productDao.insertProduct(product)
        } else {
            productDao.updateProduct(product)
        }
    }

    suspend fun deleteProduct(id: Long) {
        productDao.deleteProductById(id)
    }

    suspend fun setUserLoggedIn(name: String, email: String, role: String) {
        userDao.logoutAll()
        userDao.insertUser(UserEntity(name = name, email = email, role = role, isLoggedIn = true))
    }

    suspend fun logout() {
        userDao.logoutAll()
    }
}
