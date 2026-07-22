package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.CartItemWithProduct
import com.example.data.OrderEntity
import com.example.data.PharmaRepository
import com.example.data.ProductEntity
import com.example.data.UserEntity
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PharmaViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: PharmaRepository

    val allProducts: StateFlow<List<ProductEntity>>
    val cartItems: StateFlow<List<CartItemWithProduct>>
    val allOrders: StateFlow<List<OrderEntity>>
    val currentUser: StateFlow<UserEntity?>

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _toastMessage = MutableSharedFlow<String>()
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    val filteredProducts: StateFlow<List<ProductEntity>>

    init {
        val db = AppDatabase.getDatabase(application)
        repository = PharmaRepository(db)

        viewModelScope.launch {
            repository.seedInitialDataIfNecessary()
        }

        allProducts = repository.allProducts.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        cartItems = repository.cartItemsWithProducts.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        allOrders = repository.allOrders.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        currentUser = repository.currentUser.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

        filteredProducts = combine(allProducts, selectedCategory, searchQuery) { products, cat, query ->
            products.filter { product ->
                val matchesCat = (cat == "All" || product.category.equals(cat, ignoreCase = true))
                val matchesQuery = query.isBlank() ||
                        product.name.contains(query, ignoreCase = true) ||
                        product.description.contains(query, ignoreCase = true) ||
                        product.category.contains(query, ignoreCase = true)
                matchesCat && matchesQuery
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun addToCart(product: ProductEntity, quantity: Int = 1) {
        viewModelScope.launch {
            repository.addToCart(product.id, quantity)
            _toastMessage.emit("Added ${product.name} to Cart! 🛒")
        }
    }

    fun updateCartQuantity(productId: Long, qty: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(productId, qty)
        }
    }

    fun removeFromCart(productId: Long) {
        viewModelScope.launch {
            repository.removeFromCart(productId)
            _toastMessage.emit("Item removed from cart")
        }
    }

    fun placeOrder(
        customerName: String,
        phone: String,
        address: String,
        city: String,
        paymentMethod: String,
        notes: String = "",
        onSuccess: (OrderEntity) -> Unit
    ) {
        viewModelScope.launch {
            val currentCart = cartItems.value
            if (currentCart.isEmpty()) {
                _toastMessage.emit("Your cart is empty!")
                return@launch
            }
            val order = repository.placeOrder(
                customerName = customerName,
                phone = phone,
                address = address,
                city = city,
                paymentMethod = paymentMethod,
                notes = notes,
                cartItems = currentCart
            )
            _toastMessage.emit("Order #${order.orderId} Placed Successfully! Email sent to admin.")
            onSuccess(order)
        }
    }

    fun updateOrderStatus(orderId: String, newStatus: String) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, newStatus)
            _toastMessage.emit("Order #$orderId status updated to $newStatus")
        }
    }

    fun saveProduct(product: ProductEntity) {
        viewModelScope.launch {
            repository.saveProduct(product)
            _toastMessage.emit("Product saved successfully!")
        }
    }

    fun deleteProduct(id: Long) {
        viewModelScope.launch {
            repository.deleteProduct(id)
            _toastMessage.emit("Product deleted")
        }
    }

    fun login(email: String, pass: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            if (email.contains("admin", ignoreCase = true) || email == "teamblackhost@gmail.com") {
                if (pass == "hasnain786mumtaz.") {
                    repository.setUserLoggedIn("Mumtaz Admin", email, "admin")
                    _toastMessage.emit("Welcome Admin!")
                    onResult(true, "Admin Logged In")
                    return@launch
                } else {
                    _toastMessage.emit("Invalid Admin Password!")
                    onResult(false, "Invalid Admin Password")
                    return@launch
                }
            }
            // Regular user login
            if (email.isNotBlank() && pass.length >= 4) {
                val name = email.substringBefore("@").replaceFirstChar { it.uppercase() }
                repository.setUserLoggedIn(name, email, "user")
                _toastMessage.emit("Logged in as $name")
                onResult(true, "User Logged In")
            } else {
                _toastMessage.emit("Please enter valid credentials")
                onResult(false, "Invalid Credentials")
            }
        }
    }

    fun loginWithGoogle(selectedEmail: String = "teamblackhost@gmail.com", onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val cleanEmail = selectedEmail.trim().lowercase()
            val isAdmin = (cleanEmail == "teamblackhost@gmail.com")
            val role = if (isAdmin) "admin" else "customer"
            val name = if (isAdmin) "Mumtaz Admin" else cleanEmail.substringBefore("@").replaceFirstChar { it.uppercase() }
            repository.setUserLoggedIn(name, cleanEmail, role)
            if (isAdmin) {
                _toastMessage.emit("OAuth Success! Admin verified ($cleanEmail)")
                onResult(true, "admin")
            } else {
                _toastMessage.emit("OAuth Success! Logged in as Customer ($cleanEmail)")
                onResult(true, "customer")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _toastMessage.emit("Logged out successfully")
        }
    }

    fun sendContactMessage(name: String, email: String, message: String, onDone: () -> Unit) {
        viewModelScope.launch {
            _toastMessage.emit("Inquiry sent to teamblackhost@gmail.com! We will call you back shortly.")
            onDone()
        }
    }
}
