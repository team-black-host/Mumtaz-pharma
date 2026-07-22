package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.OrderEntity
import com.example.data.ProductEntity
import com.example.ui.PharmaViewModel
import com.example.ui.components.MumtazFooter
import com.example.ui.components.MumtazNavBar
import com.example.ui.components.TopBarHelpline
import com.example.ui.components.getProductIcon
import com.example.ui.theme.DarkText
import com.example.ui.theme.LightGreen
import com.example.ui.theme.MutedText
import com.example.ui.theme.PrimaryGreen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    viewModel: PharmaViewModel,
    onNavigate: (String) -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val allProducts by viewModel.allProducts.collectAsState()
    val allOrders by viewModel.allOrders.collectAsState()
    val cartItems by viewModel.cartItems.collectAsState()

    val cartCount = cartItems.sumOf { it.quantity }
    val isAdmin = currentUser?.role == "admin"

    var selectedTabIndex by remember { mutableIntStateOf(0) } // 0: Dashboard, 1: Orders, 2: Products

    var showProductDialog by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<ProductEntity?>(null) }

    Scaffold(
        topBar = {
            Column {
                TopBarHelpline()
                MumtazNavBar(
                    cartCount = cartCount,
                    currentRoute = "admin",
                    isAdmin = isAdmin,
                    onNavigate = onNavigate
                )
            }
        },
        bottomBar = {
            MumtazFooter()
        },
        modifier = Modifier.testTag("admin_panel_screen")
    ) { paddingValues ->
        if (!isAdmin) {
            // Protected Access Notice
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                    Icon(imageVector = Icons.Default.Lock, contentDescription = "Protected", tint = Color.Red, modifier = Modifier.size(60.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = "Protected Admin Area", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = DarkText)
                    Text(text = "Please log in with Admin credentials (e.g. teamblackhost@gmail.com).", fontSize = 13.sp, color = MutedText)
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = { onNavigate("login") },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                        modifier = Modifier.testTag("admin_login_prompt_btn")
                    ) {
                        Text(text = "Go to Admin Login")
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // Admin Header Bar
                Surface(
                    color = Color(0xFFE9FBEE),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.AdminPanelSettings, contentDescription = "Admin", tint = PrimaryGreen)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Mumtaz Pharma Admin Dashboard", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = DarkText)
                        }

                        IconButton(
                            onClick = {
                                viewModel.logout()
                                onNavigate("login")
                            }
                        ) {
                            Icon(imageVector = Icons.Default.Logout, contentDescription = "Logout", tint = Color.Red)
                        }
                    }
                }

                // Tabs: Dashboard | Orders | Products
                TabRow(
                    selectedTabIndex = selectedTabIndex,
                    containerColor = Color.White,
                    contentColor = PrimaryGreen,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                            color = PrimaryGreen
                        )
                    }
                ) {
                    Tab(
                        selected = selectedTabIndex == 0,
                        onClick = { selectedTabIndex = 0 },
                        text = { Text("Dashboard", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                        modifier = Modifier.testTag("admin_tab_dashboard")
                    )
                    Tab(
                        selected = selectedTabIndex == 1,
                        onClick = { selectedTabIndex = 1 },
                        text = { Text("Orders (${allOrders.size})", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                        modifier = Modifier.testTag("admin_tab_orders")
                    )
                    Tab(
                        selected = selectedTabIndex == 2,
                        onClick = { selectedTabIndex = 2 },
                        text = { Text("Products (${allProducts.size})", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                        modifier = Modifier.testTag("admin_tab_products")
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    when (selectedTabIndex) {
                        0 -> AdminDashboardView(allProducts, allOrders)
                        1 -> AdminOrdersView(allOrders, viewModel)
                        2 -> AdminProductsView(
                            products = allProducts,
                            onAddProduct = {
                                editingProduct = null
                                showProductDialog = true
                            },
                            onEditProduct = { prod ->
                                editingProduct = prod
                                showProductDialog = true
                            },
                            onDeleteProduct = { id ->
                                viewModel.deleteProduct(id)
                            }
                        )
                    }
                }
            }
        }
    }

    // Product Add/Edit Dialog
    if (showProductDialog) {
        ProductDialog(
            product = editingProduct,
            onDismiss = { showProductDialog = false },
            onSave = { prod ->
                viewModel.saveProduct(prod)
                showProductDialog = false
            }
        )
    }
}

@Composable
private fun AdminDashboardView(
    products: List<ProductEntity>,
    orders: List<OrderEntity>
) {
    val totalSales = orders.filter { it.status != "Cancelled" }.sumOf { it.totalAmount }
    val totalOrders = orders.size
    val totalProducts = products.size
    val lowStockCount = products.count { it.stock < 100 }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(text = "Overview Metrics", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DarkText)

        // 4 Stat Cards in 2x2 grid
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(modifier = Modifier.weight(1f)) {
                StatCard(title = "Total Sales", value = "Rs. ${"%.0f".format(totalSales)}", icon = Icons.Default.MonetizationOn, color = PrimaryGreen)
            }
            Box(modifier = Modifier.weight(1f)) {
                StatCard(title = "Total Orders", value = totalOrders.toString(), icon = Icons.Default.ReceiptLong, color = LightGreen)
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(modifier = Modifier.weight(1f)) {
                StatCard(title = "Total Products", value = totalProducts.toString(), icon = Icons.Default.Inventory, color = Color(0xFF2980B9))
            }
            Box(modifier = Modifier.weight(1f)) {
                StatCard(title = "Low Stock Items", value = lowStockCount.toString(), icon = Icons.Default.Warning, color = Color(0xFFE67E22))
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(text = "Recent Orders Summary", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DarkText)

        orders.take(3).forEach { order ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "Order #${order.orderId}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(text = "${order.customerName} • ${order.phone}", fontSize = 12.sp, color = MutedText)
                    }
                    Text(text = "Rs. ${"%.2f".format(order.totalAmount)}", fontWeight = FontWeight.Bold, color = PrimaryGreen)
                }
            }
        }
    }
}

@Composable
private fun StatCard(title: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        shape = RoundedCornerShape(15.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Icon(imageVector = icon, contentDescription = title, tint = color, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = title, fontSize = 12.sp, color = MutedText)
            Text(text = value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DarkText)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminOrdersView(
    orders: List<OrderEntity>,
    viewModel: PharmaViewModel
) {
    val statusOptions = listOf("Pending", "Confirmed", "Packed", "Dispatched", "Delivered", "Cancelled")

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(text = "Customer Orders Management", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DarkText)

        if (orders.isEmpty()) {
            Text(text = "No orders found.", fontSize = 13.sp, color = MutedText)
        } else {
            orders.forEach { order ->
                var isDropdownExpanded by remember { mutableStateOf(false) }

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    shape = RoundedCornerShape(15.dp),
                    modifier = Modifier.fillMaxWidth().testTag("admin_order_${order.orderId}")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Order #${order.orderId}", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = PrimaryGreen)
                            Text(text = "Rs. ${"%.2f".format(order.totalAmount)}", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "Customer: ${order.customerName} (${order.phone})", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                color = if (order.paymentMethod == "JazzCash") Color(0xFFFFF3CD) else Color(0xFFE9FBEE),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = order.paymentMethod,
                                    color = if (order.paymentMethod == "JazzCash") Color(0xFF856404) else PrimaryGreen,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(text = "Address: ${order.address}, ${order.city}", fontSize = 12.sp, color = MutedText)
                        Text(text = "Items: ${order.itemsSummary}", fontSize = 12.sp, color = DarkText)

                        if (order.notes.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(
                                color = Color(0xFFF8F9FA),
                                shape = RoundedCornerShape(6.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE0E0E0)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Notes / TxID: ${order.notes}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = DarkText,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Status Flow Dropdown & Email Alert Simulation
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Status: ", fontSize = 13.sp, fontWeight = FontWeight.Bold)

                            ExposedDropdownMenuBox(
                                expanded = isDropdownExpanded,
                                onExpandedChange = { isDropdownExpanded = !isDropdownExpanded }
                            ) {
                                Surface(
                                    color = Color(0xFFE9FBEE),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .menuAnchor()
                                        .testTag("order_status_dropdown_${order.orderId}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(text = order.status, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryGreen)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = isDropdownExpanded)
                                    }
                                }

                                ExposedDropdownMenu(
                                    expanded = isDropdownExpanded,
                                    onDismissRequest = { isDropdownExpanded = false }
                                ) {
                                    statusOptions.forEach { status ->
                                        DropdownMenuItem(
                                            text = { Text(status) },
                                            onClick = {
                                                viewModel.updateOrderStatus(order.orderId, status)
                                                isDropdownExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminProductsView(
    products: List<ProductEntity>,
    onAddProduct: () -> Unit,
    onEditProduct: (ProductEntity) -> Unit,
    onDeleteProduct: (Long) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Inventory Management", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DarkText)

            Button(
                onClick = onAddProduct,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.testTag("admin_add_product_btn")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add", tint = Color.White)
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "Add Product", fontSize = 12.sp)
            }
        }

        products.forEach { product ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("admin_product_item_${product.id}")
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Small Product Image Thumbnail
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFE9FBEE)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (product.imageUrl.isNotBlank()) {
                            AsyncImage(
                                model = product.imageUrl,
                                contentDescription = product.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = getProductIcon(product.iconType),
                                contentDescription = product.name,
                                tint = LightGreen,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = product.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                color = if (product.badge == "Rx") Color.Red.copy(alpha = 0.1f) else PrimaryGreen.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = product.badge,
                                    color = if (product.badge == "Rx") Color.Red else PrimaryGreen,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(text = "Category: ${product.category} • Price: Rs. ${"%.2f".format(product.price)}", fontSize = 12.sp, color = MutedText)
                    }

                    Row {
                        IconButton(onClick = { onEditProduct(product) }) {
                            Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit", tint = PrimaryGreen)
                        }
                        IconButton(onClick = { onDeleteProduct(product.id) }) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductDialog(
    product: ProductEntity?,
    onDismiss: () -> Unit,
    onSave: (ProductEntity) -> Unit
) {
    var name by remember { mutableStateOf(product?.name ?: "") }
    var priceStr by remember { mutableStateOf(product?.price?.toString() ?: "") }
    var category by remember { mutableStateOf(product?.category ?: "Tablets") }
    var badge by remember { mutableStateOf(product?.badge ?: "OTC") }
    var description by remember { mutableStateOf(product?.description ?: "") }
    var imageUrl by remember { mutableStateOf(product?.imageUrl ?: "") }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            imageUrl = it.toString()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = if (product == null) "Add New Product" else "Edit Product", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Product Image Preview & Gallery Upload Button
                Text(text = "Product Image", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PrimaryGreen)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF2F4F7)),
                    contentAlignment = Alignment.Center
                ) {
                    if (imageUrl.isNotBlank()) {
                        AsyncImage(
                            model = imageUrl,
                            contentDescription = "Image Preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(imageVector = Icons.Default.Image, contentDescription = "No Image", tint = MutedText, modifier = Modifier.size(36.dp))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "No Image Selected", fontSize = 12.sp, color = MutedText)
                        }
                    }
                }

                OutlinedButton(
                    onClick = { galleryLauncher.launch("image/*") },
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("gallery_upload_btn")
                ) {
                    Icon(imageVector = Icons.Default.PhotoLibrary, contentDescription = "Gallery", tint = PrimaryGreen)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Select Image from Gallery", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }

                OutlinedTextField(
                    value = imageUrl,
                    onValueChange = { imageUrl = it },
                    label = { Text("Or Image URL / Path") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryGreen),
                    modifier = Modifier.fillMaxWidth().testTag("dialog_product_image_url")
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Product Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("dialog_product_name")
                )
                OutlinedTextField(
                    value = priceStr,
                    onValueChange = { priceStr = it },
                    label = { Text("Price (Rs)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("dialog_product_price")
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category (e.g. Tablets, Syrups, Baby Care)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("dialog_product_category")
                )
                OutlinedTextField(
                    value = badge,
                    onValueChange = { badge = it },
                    label = { Text("Badge (OTC or Rx)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("dialog_product_badge")
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth().testTag("dialog_product_desc")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val price = priceStr.toDoubleOrNull() ?: 0.0
                    val newProduct = ProductEntity(
                        id = product?.id ?: 0L,
                        name = name,
                        price = price,
                        category = category,
                        badge = badge,
                        description = description,
                        stock = 100,
                        imageUrl = imageUrl
                    )
                    onSave(newProduct)
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
