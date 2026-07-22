package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalAtm
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PinDrop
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.PharmaViewModel
import com.example.ui.components.MumtazFooter
import com.example.ui.components.MumtazNavBar
import com.example.ui.components.TopBarHelpline
import com.example.ui.theme.DarkText
import com.example.ui.theme.LightGreen
import com.example.ui.theme.MutedText
import com.example.ui.theme.PrimaryGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    viewModel: PharmaViewModel,
    onNavigate: (String) -> Unit
) {
    val cartItems by viewModel.cartItems.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    val cartCount = cartItems.sumOf { it.quantity }
    val subtotal = cartItems.sumOf { it.totalAmount }
    val isFreeDelivery = subtotal >= 1000.0
    val deliveryFee = if (isFreeDelivery || subtotal == 0.0) 0.0 else 150.0
    val total = subtotal + deliveryFee

    var customerName by remember { mutableStateOf(currentUser?.name ?: "") }
    var phone by remember { mutableStateOf("0300-1234567") }
    var address by remember { mutableStateOf("House 12, Street 4, Sector G-8/1") }
    var city by remember { mutableStateOf("Islamabad") }
    var isCityExpanded by remember { mutableStateOf(false) }
    val cities = listOf("Islamabad", "Rawalpindi", "Lahore", "Karachi", "Faisalabad", "Multan", "Peshawar", "Quetta", "Gujranwala", "Sialkot")

    var paymentMethod by remember { mutableStateOf("Cash on Delivery") }
    var orderNotes by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            Column {
                TopBarHelpline()
                MumtazNavBar(
                    cartCount = cartCount,
                    currentRoute = "checkout",
                    isAdmin = currentUser?.role == "admin",
                    onNavigate = onNavigate
                )
            }
        },
        bottomBar = {
            MumtazFooter()
        },
        modifier = Modifier.testTag("checkout_screen")
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onNavigate("cart") }
                    .padding(vertical = 8.dp)
                    .testTag("checkout_back_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = PrimaryGreen
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Back to Cart",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryGreen
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Checkout & Shipping Details",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = DarkText
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Form Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                shape = RoundedCornerShape(15.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "1. Customer Information",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Name
                    OutlinedTextField(
                        value = customerName,
                        onValueChange = { customerName = it },
                        label = { Text("Full Name") },
                        leadingIcon = { Icon(imageVector = Icons.Default.Person, contentDescription = "Name", tint = PrimaryGreen) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryGreen),
                        modifier = Modifier.fillMaxWidth().testTag("checkout_name_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Phone
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Phone Number") },
                        leadingIcon = { Icon(imageVector = Icons.Default.Phone, contentDescription = "Phone", tint = PrimaryGreen) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryGreen),
                        modifier = Modifier.fillMaxWidth().testTag("checkout_phone_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Address
                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("Shipping Address") },
                        leadingIcon = { Icon(imageVector = Icons.Default.Home, contentDescription = "Address", tint = PrimaryGreen) },
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryGreen),
                        modifier = Modifier.fillMaxWidth().testTag("checkout_address_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // City Dropdown
                    ExposedDropdownMenuBox(
                        expanded = isCityExpanded,
                        onExpandedChange = { isCityExpanded = !isCityExpanded }
                    ) {
                        OutlinedTextField(
                            value = city,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("City") },
                            leadingIcon = { Icon(imageVector = Icons.Default.PinDrop, contentDescription = "City", tint = PrimaryGreen) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isCityExpanded) },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryGreen),
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                                .testTag("checkout_city_dropdown")
                        )

                        ExposedDropdownMenu(
                            expanded = isCityExpanded,
                            onDismissRequest = { isCityExpanded = false }
                        ) {
                            cities.forEach { itemCity ->
                                DropdownMenuItem(
                                    text = { Text(itemCity) },
                                    onClick = {
                                        city = itemCity
                                        isCityExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "2. Payment Method",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Option A: Cash on Delivery
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (paymentMethod == "Cash on Delivery" || paymentMethod == "COD") Color(0xFFE9FBEE) else Color.Transparent)
                            .clickable { paymentMethod = "Cash on Delivery" }
                            .padding(8.dp)
                            .testTag("pay_cod_radio")
                    ) {
                        RadioButton(
                            selected = paymentMethod == "Cash on Delivery" || paymentMethod == "COD",
                            onClick = { paymentMethod = "Cash on Delivery" },
                            colors = RadioButtonDefaults.colors(selectedColor = PrimaryGreen)
                        )
                        Icon(imageVector = Icons.Default.LocalAtm, contentDescription = "COD", tint = PrimaryGreen)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Cash on Delivery (COD)", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = DarkText)
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Option B: JazzCash
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (paymentMethod == "JazzCash") Color(0xFFE9FBEE) else Color.Transparent)
                            .clickable { paymentMethod = "JazzCash" }
                            .padding(8.dp)
                            .testTag("pay_jazzcash_radio")
                    ) {
                        RadioButton(
                            selected = paymentMethod == "JazzCash",
                            onClick = { paymentMethod = "JazzCash" },
                            colors = RadioButtonDefaults.colors(selectedColor = PrimaryGreen)
                        )
                        Icon(imageVector = Icons.Default.CreditCard, contentDescription = "JazzCash", tint = LightGreen)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "JazzCash", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = DarkText)
                    }

                    // If JazzCash selected, display payment instruction
                    if (paymentMethod == "JazzCash") {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            color = Color(0xFFFFF8E7),
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFC107)),
                            modifier = Modifier.fillMaxWidth().testTag("jazzcash_info_banner")
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "Send payment to JazzCash Number: 0300-6831490. Upload screenshot in notes.",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF856404)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Order Notes Field
                    Text(
                        text = "3. Order Notes / JazzCash Details",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = orderNotes,
                        onValueChange = { orderNotes = it },
                        label = { Text("Order Notes / Transaction ID") },
                        placeholder = { Text("Enter JazzCash Transaction ID, screenshot details or special delivery instructions...") },
                        minLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("checkout_order_notes_input")
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Order Summary & Place Order
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                shape = RoundedCornerShape(15.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(text = "3. Review & Submit", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PrimaryGreen)
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "Subtotal", fontSize = 13.sp, color = MutedText)
                        Text(text = "Rs. ${"%.2f".format(subtotal)}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DarkText)
                    }
                    Spacer(modifier = Modifier.height(4.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "Delivery Fee", fontSize = 13.sp, color = MutedText)
                        Text(
                            text = if (isFreeDelivery) "FREE" else "Rs. ${"%.2f".format(deliveryFee)}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isFreeDelivery) PrimaryGreen else DarkText
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "Grand Total", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DarkText)
                        Text(text = "Rs. ${"%.2f".format(total)}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PrimaryGreen)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            if (customerName.isBlank() || phone.isBlank() || address.isBlank()) {
                                return@Button
                            }
                            viewModel.placeOrder(
                                customerName = customerName,
                                phone = phone,
                                address = address,
                                city = city,
                                paymentMethod = if (paymentMethod == "JazzCash") "JazzCash" else "COD",
                                notes = orderNotes,
                                onSuccess = {
                                    onNavigate("orders")
                                }
                            )
                        },
                        enabled = customerName.isNotBlank() && phone.isNotBlank() && address.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                        shape = RoundedCornerShape(25.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("place_order_btn")
                    ) {
                        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Submit", tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Abhi Order Karein (Place Order)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
