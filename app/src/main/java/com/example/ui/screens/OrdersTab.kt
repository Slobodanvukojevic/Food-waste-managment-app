package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Order
import com.example.ui.viewmodel.OrderViewModel
import com.example.ui.viewmodel.UserViewModel
import com.example.ui.theme.AlertOrange
import kotlinx.coroutines.delay

@Composable
fun OrdersTab(
    orderViewModel: OrderViewModel,
    userViewModel: UserViewModel,
    onNavigateToProfile: () -> Unit
) {
    val currentUser by userViewModel.currentUser.collectAsStateWithLifecycle()
    val orderHistory by orderViewModel.orderHistory.collectAsStateWithLifecycle()
    val activeOrders by orderViewModel.activeOrders.collectAsStateWithLifecycle()

    val userActiveOrders = remember(activeOrders, currentUser) {
        if (currentUser != null) {
            activeOrders.filter { it.userId == currentUser!!.id }
        } else {
            emptyList()
        }
    }

    val userOrderHistory = remember(orderHistory, currentUser) {
        if (currentUser != null) {
            orderHistory.filter { it.userId == currentUser!!.id }
        } else {
            emptyList()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text(
            text = "Moje Porudžbine",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (currentUser == null) {
            EmptyStateView(
                icon = Icons.Outlined.ReceiptLong,
                title = "Potrebna je prijava",
                description = "Morate biti prijavljeni na svoj nalog da biste videli i upravljali porudžbinama."
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onNavigateToProfile,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("orders_go_to_login_btn"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Prijavi se na profil", fontWeight = FontWeight.Bold)
            }
        } else {
            if (userActiveOrders.isNotEmpty()) {
                Text(
                    text = "Aktivna rezervacija",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(userActiveOrders, key = { it.id }) { order ->
                        ActiveOrderCard(
                            order = order,
                            onCancel = { orderViewModel.cancelOrder(order.id) },
                            onComplete = { orderViewModel.completePickup(order.id) }
                        )
                    }

                    if (userOrderHistory.isNotEmpty()) {
                        item {
                            Text(
                                text = "Istorija kupovine",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                            )
                        }

                        val pastOrders = userOrderHistory.filter { it.status == "COMPLETED" || it.status == "CANCELLED" }
                        items(pastOrders, key = { it.id }) { order ->
                            PastOrderCard(order = order)
                        }
                    }
                }
            } else {
                if (userOrderHistory.isEmpty()) {
                    EmptyStateView(
                        icon = Icons.Outlined.ReceiptLong,
                        title = "Nema rezervacija",
                        description = "Rezervišite hranu na tabu pretrage da biste započeli."
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(userOrderHistory, key = { it.id }) { order ->
                            PastOrderCard(order = order)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ActiveOrderCard(
    order: Order,
    onCancel: () -> Unit,
    onComplete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                shape = RoundedCornerShape(20.dp)
            )
            .testTag("active_order_card_${order.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = order.restaurantName,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = order.surpriseBagName,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Active countdown timer for reservation pickup window
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(AlertOrange.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.Timer,
                            contentDescription = null,
                            tint = AlertOrange,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        CountdownText()
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Progress status visualizer
            StatusTracker(status = order.status)

            Spacer(modifier = Modifier.height(16.dp))

            BarcodeCard(code = order.pickupCode)

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onCancel,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("cancel_order_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Otkaži", fontWeight = FontWeight.SemiBold)
                }

                Button(
                    onClick = onComplete,
                    modifier = Modifier
                        .weight(1.5f)
                        .testTag("complete_pickup_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Potvrdi Preuzimanje", fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                }
            }
        }
    }
}

@Composable
fun CountdownText() {
    var secondsLeft by remember { mutableStateOf(582) } // ~9 mins 42s
    LaunchedEffect(key1 = true) {
        while (secondsLeft > 0) {
            delay(1000)
            secondsLeft--
        }
    }
    val mins = secondsLeft / 60
    val secs = secondsLeft % 60
    Text(
        text = String.format("%02d:%02d", mins, secs),
        color = AlertOrange,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold
    )
}

@Composable
fun StatusTracker(status: String) {
    val steps = listOf("Rezervisano", "Potvrđeno", "Spremno")
    val currentStepIndex = when (status) {
        "PENDING" -> 0
        "CONFIRMED" -> 1
        "READY" -> 2
        else -> 3
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        steps.forEachIndexed { index, label ->
            val isActive = index <= currentStepIndex
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(
                            if (isActive) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (index < currentStepIndex) {
                        Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(14.dp))
                    } else {
                        Text(
                            text = (index + 1).toString(),
                            color = if (isActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = label,
                    fontSize = 11.sp,
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                    color = if (isActive) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (index < steps.size - 1) {
                Box(
                    modifier = Modifier
                        .weight(0.5f)
                        .height(2.dp)
                        .background(
                            if (index < currentStepIndex) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                )
            }
        }
    }
}

@Composable
fun PastOrderCard(order: Order) {
    val isCompleted = order.status == "COMPLETED"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                shape = RoundedCornerShape(12.dp)
            ),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = order.restaurantName,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${order.surpriseBagName} • Količina: ${order.quantity}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = order.reservationTime.replace("T", " "),
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                        if (isCompleted) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                        else Color.Red.copy(alpha = 0.1f)
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = if (isCompleted) "Preuzeto" else "Otkazano",
                    color = if (isCompleted) MaterialTheme.colorScheme.primary else Color.Red,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun EmptyStateView(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = Color.LightGray,
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = title,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = description,
            fontSize = 13.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
    }
}
