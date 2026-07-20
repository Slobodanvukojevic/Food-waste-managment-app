package com.savemeal.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.savemeal.data.model.SurpriseBag
import com.savemeal.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PartnerBagsScreen(
    viewModel: MainViewModel
) {
    val surpriseBags by viewModel.surpriseBags.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }

    // Form states
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var originalPriceStr by remember { mutableStateOf("900") }
    var discountedPriceStr by remember { mutableStateOf("300") }
    var quantityStr by remember { mutableStateOf("5") }
    var pickupStart by remember { mutableStateOf("19:00") }
    var pickupEnd by remember { mutableStateOf("20:30") }

    var formError by remember { mutableStateOf<String?>(null) }

    val partnerBags = surpriseBags.filter { it.restaurantId == (currentUser?.id ?: 1) }

    LaunchedEffect(Unit) {
        viewModel.refreshData()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(18.dp)
            .testTag("partner_bags_screen")
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Upravljanje Zalihama 🏪",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Aktivni paketi za ${currentUser?.name ?: "Vaš lokal"}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                        )
                    }

                    IconButton(
                        onClick = { viewModel.refreshData() },
                        modifier = Modifier.testTag("partner_refresh_button")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        } else {
                            Icon(Icons.Default.Refresh, contentDescription = "Osveži", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        formError = null
                        name = ""
                        description = ""
                        originalPriceStr = "900"
                        discountedPriceStr = "300"
                        quantityStr = "5"
                        pickupStart = "19:00"
                        pickupEnd = "20:30"
                        showAddDialog = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("add_bag_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Dodaj Novi Paket Iznenađenja", fontWeight = FontWeight.Bold)
                }
            }

            if (partnerBags.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 64.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                "Nemate aktivnih paketa iznenađenja.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            } else {
                items(partnerBags) { bag ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("partner_bag_card_${bag.id}"),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = bag.name,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = bag.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                IconButton(
                                    onClick = { viewModel.deleteSurpriseBag(bag.id) },
                                    modifier = Modifier.testTag("delete_bag_button_${bag.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Obriši",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "${bag.discountedPrice} RSD ",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = "${bag.originalPrice} RSD",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "🕒 Vreme: ${bag.pickupStart} - ${bag.pickupEnd}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                        fontWeight = FontWeight.Medium
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .background(
                                            if (bag.quantity > 0) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer,
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "Zaliha: ${bag.quantity} kom",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = if (bag.quantity > 0) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Margin at bottom to avoid navigation bar overlapping
            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }

        // Add Bag Dialog Modal
        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text("Dodaj Paket Iznenađenja 🥐") },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (formError != null) {
                            Text(
                                text = formError!!,
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Naziv Paketa (npr. Slatki Mix)") },
                            modifier = Modifier.fillMaxWidth().testTag("input_bag_name")
                        )

                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("Opis (šta se nalazi unutra)") },
                            modifier = Modifier.fillMaxWidth().testTag("input_bag_desc")
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = originalPriceStr,
                                onValueChange = { originalPriceStr = it },
                                label = { Text("Stara cena") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f).testTag("input_bag_orig")
                            )
                            OutlinedTextField(
                                value = discountedPriceStr,
                                onValueChange = { discountedPriceStr = it },
                                label = { Text("Nova cena") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f).testTag("input_bag_disc")
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = quantityStr,
                                onValueChange = { quantityStr = it },
                                label = { Text("Količina") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f).testTag("input_bag_qty")
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = pickupStart,
                                onValueChange = { pickupStart = it },
                                label = { Text("Početak preuzimanja") },
                                modifier = Modifier.weight(1f).testTag("input_bag_start")
                            )
                            OutlinedTextField(
                                value = pickupEnd,
                                onValueChange = { pickupEnd = it },
                                label = { Text("Kraj preuzimanja") },
                                modifier = Modifier.weight(1f).testTag("input_bag_end")
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val origPrice = originalPriceStr.toIntOrNull()
                            val discPrice = discountedPriceStr.toIntOrNull()
                            val qty = quantityStr.toIntOrNull()

                            if (name.isBlank() || description.isBlank() || origPrice == null || discPrice == null || qty == null || pickupStart.isBlank() || pickupEnd.isBlank()) {
                                formError = "Molimo popunite sva polja ispravno."
                                return@Button
                            }

                            viewModel.addSurpriseBag(
                                name = name,
                                description = description,
                                originalPrice = origPrice,
                                discountedPrice = discPrice,
                                quantity = qty,
                                pickupStart = pickupStart,
                                pickupEnd = pickupEnd
                            )
                            showAddDialog = false
                        },
                        modifier = Modifier.testTag("submit_bag_button")
                    ) {
                        Text("Sačuvaj")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) {
                        Text("Otkaži")
                    }
                }
            )
        }
    }
}
