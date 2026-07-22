package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.Sanitizer
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Vaccines
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.ProductEntity
import com.example.ui.PharmaViewModel
import com.example.ui.components.CategoryCardItem
import com.example.ui.components.HeroSection
import com.example.ui.components.MumtazFooter
import com.example.ui.components.MumtazNavBar
import com.example.ui.components.ProductCardItem
import com.example.ui.components.SectionTitle
import com.example.ui.components.TopBarHelpline
import com.example.ui.components.TrustSection

@Composable
fun HomeScreen(
    viewModel: PharmaViewModel,
    onNavigate: (String) -> Unit,
    onSelectProduct: (Long) -> Unit
) {
    val cartItems by viewModel.cartItems.collectAsState()
    val allProducts by viewModel.allProducts.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    val cartCount = cartItems.sumOf { it.quantity }
    val featuredProducts = allProducts.take(4)

    val categories = listOf(
        "Tablets" to Icons.Default.Healing,
        "Syrups" to Icons.Default.Sanitizer,
        "Baby Care" to Icons.Default.ChildCare,
        "Skincare" to Icons.Default.Spa,
        "Surgical" to Icons.Default.Vaccines,
        "Vitamins" to Icons.Default.SelfImprovement
    )

    Scaffold(
        topBar = {
            Column {
                TopBarHelpline()
                MumtazNavBar(
                    cartCount = cartCount,
                    currentRoute = "home",
                    isAdmin = currentUser?.role == "admin",
                    onNavigate = onNavigate
                )
            }
        },
        bottomBar = {
            MumtazFooter()
        },
        modifier = Modifier.testTag("home_screen")
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            // Hero Section
            item {
                HeroSection(
                    onOrderNowClick = { onNavigate("products") }
                )
            }

            // Categories Section
            item {
                SectionTitle(title = "Categories")
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    // Display 6 categories in 2 rows of 3
                    RowGridCategories(categories = categories) { selectedCat ->
                        viewModel.selectCategory(selectedCat)
                        onNavigate("products")
                    }
                }
            }

            // Featured Products Section
            item {
                SectionTitle(title = "Featured Products")
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    FeaturedProductsGrid(
                        products = featuredProducts,
                        onProductClick = onSelectProduct,
                        onAddToCart = { product -> viewModel.addToCart(product) }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
                TrustSection()
            }
        }
    }
}

@Composable
private fun RowGridCategories(
    categories: List<Pair<String, androidx.compose.ui.graphics.vector.ImageVector>>,
    onCategoryClick: (String) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        categories.chunked(3).forEach { rowItems ->
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowItems.forEach { (title, icon) ->
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier.weight(1f)
                    ) {
                        CategoryCardItem(
                            title = title,
                            icon = icon,
                            onClick = { onCategoryClick(title) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FeaturedProductsGrid(
    products: List<ProductEntity>,
    onProductClick: (Long) -> Unit,
    onAddToCart: (ProductEntity) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        products.chunked(2).forEach { rowProducts ->
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowProducts.forEach { product ->
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier.weight(1f)
                    ) {
                        ProductCardItem(
                            product = product,
                            onProductClick = { onProductClick(product.id) },
                            onAddToCartClick = { onAddToCart(product) }
                        )
                    }
                }
                if (rowProducts.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
