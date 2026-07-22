package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.OrderEntity
import com.example.ui.PharmaViewModel
import com.example.ui.components.MumtazFooter
import com.example.ui.components.MumtazNavBar
import com.example.ui.components.TopBarHelpline
import com.example.ui.theme.DarkText
import com.example.ui.theme.MutedText
import com.example.ui.theme.PrimaryGreen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun OrdersScreen(
    viewModel: PharmaViewModel,
    onNavigate: (String) -> Unit
) {
    val allOrders by viewModel.allOrders.collectAsState()
    val cartItems by viewModel.cartItems.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    val cartCount = cartItems.sumOf { it.quantity }

    Scaffold(
        topBar = {
            Column {
                TopBarHelpline()
                MumtazNavBar(
                    cartCount = cartCount,
                    currentRoute = "orders",
                    isAdmin = currentUser?.role == "admin",
                    onNavigate = onNavigate
                )
            }
        },
        bottomBar = {
            MumtazFooter()
        },
        modifier = Modifier.testTag("orders_screen")
    ) { paddingValues ->
        if (allOrders.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                    Icon(
                        imageVector = Icons.Default.Receipt,
                        contentDescription = "No Orders",
                        tint = MutedText,
                        modifier = Modifier.size(70.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No Orders Placed Yet",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Your placed medicine orders will appear here with live tracking.",
                        fontSize = 13.sp,
                        color = MutedText,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = { onNavigate("products") },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                        shape = RoundedCornerShape(25.dp),
                        modifier = Modifier.testTag("orders_shop_btn")
                    ) {
                        Text(text = "Order Medicines Now", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        text = "My Order History (${allOrders.size})",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )
                }

                items(allOrders, key = { it.orderId }) { order ->
                    OrderCardItem(
                        order = order,
                        onCancelOrder = {
                            viewModel.updateOrderStatus(order.orderId, "Cancelled")
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun OrderCardItem(
    order: OrderEntity,
    onCancelOrder: () -> Unit
) {
    val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    val formattedDate = dateFormat.format(Date(order.orderDate))

    val statusColor = when (order.status) {
        "Pending" -> Color(0xFFF39C12)
        "Confirmed" -> Color(0xFF2980B9)
        "Packed" -> Color(0xFF8E44AD)
        "Dispatched" -> Color(0xFF16A085)
        "Delivered" -> PrimaryGreen
        "Cancelled" -> Color(0xFFC0392B)
        else -> DarkText
    }

    val statusSteps = listOf("Pending", "Confirmed", "Packed", "Dispatched", "Delivered")
    val currentStepIndex = statusSteps.indexOf(order.status)

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().testTag("order_card_${order.orderId}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Header: Order ID & Status Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Order #${order.orderId}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )
                    Text(
                        text = formattedDate,
                        fontSize = 11.sp,
                        color = MutedText
                    )
                }

                Surface(
                    color = statusColor.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = order.status,
                        color = statusColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Items Summary
            Text(
                text = "Items: ${order.itemsSummary}",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = DarkText
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Deliver To: ${order.customerName} (${order.phone})\n${order.address}, ${order.city}",
                fontSize = 12.sp,
                color = MutedText
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Payment: ${order.paymentMethod} • Total: Rs. ${"%.2f".format(order.totalAmount)}",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryGreen
            )

            // Timeline Tracker if not cancelled
            if (order.status != "Cancelled" && currentStepIndex >= 0) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                Text(
                    text = "Live Order Progress:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    statusSteps.forEachIndexed { index, step ->
                        val isDone = index <= currentStepIndex
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .background(
                                        if (isDone) PrimaryGreen else Color(0xFFDDDDDD),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isDone) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Done",
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = step,
                                fontSize = 9.sp,
                                fontWeight = if (isDone) FontWeight.Bold else FontWeight.Normal,
                                color = if (isDone) PrimaryGreen else MutedText
                            )
                        }
                    }
                }
            }

            // Cancel button if Pending
            if (order.status == "Pending") {
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onCancelOrder,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cancel_order_btn_${order.orderId}")
                ) {
                    Text(text = "Cancel Order", fontSize = 12.sp, color = Color.Red)
                }
            }
        }
    }
}
