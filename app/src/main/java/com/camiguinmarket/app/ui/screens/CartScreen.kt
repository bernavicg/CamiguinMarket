package com.camiguinmarket.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.camiguinmarket.app.data.seed.SeedData
import com.camiguinmarket.app.state.MarketViewModel
import com.camiguinmarket.app.ui.components.ListingArtwork
import com.camiguinmarket.app.ui.theme.*

@Composable
fun CartScreen(vm: MarketViewModel) {
    var pickupMode by remember { mutableStateOf("pickup") }

    if (vm.cart.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("\uD83D\uDED2", fontSize = 40.sp)
                Text("Your cart has no items yet", fontWeight = FontWeight.Bold)
                Text("Explore Camiguin listings to add fresh produce, seafood, bakery items, or crafts.", fontSize = 12.sp, color = Slate500)
                Button(onClick = { vm.switchView("home") }) { Text("Browse Listings") }
            }
        }
        return
    }

    Column(Modifier.fillMaxSize()) {
        LazyColumn(Modifier.weight(1f).padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(vm.cart, key = { it.listingId }) { entry ->
                val item = vm.listings.find { it.id == entry.listingId } ?: return@items
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ListingArtwork(item.photoPreset, Modifier.size(64.dp))
                        Column(Modifier.weight(1f)) {
                            Text(item.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("\uD83D\uDCCD ${item.municipality}, ${item.barangay} \u2022 ${item.seller}", fontSize = 10.sp, color = Slate500)
                            Text("${SeedData.formatPhp(item.price)} each", fontSize = 11.sp, color = Lagoon700, fontWeight = FontWeight.Bold)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                IconButton(onClick = { vm.updateCartQty(item.id, entry.quantity - 1) }, modifier = Modifier.size(28.dp)) { Text("\u2212") }
                                Text(entry.quantity.toString(), fontWeight = FontWeight.Bold)
                                IconButton(onClick = { vm.updateCartQty(item.id, entry.quantity + 1) }, modifier = Modifier.size(28.dp)) {
                                    Text("+")
                                }
                                Spacer(Modifier.weight(1f))
                                Text(SeedData.formatPhp(item.price * entry.quantity), fontWeight = FontWeight.ExtraBold)
                                TextButton(onClick = { vm.removeFromCart(item.id) }, contentPadding = PaddingValues(0.dp)) { Text("Remove", color = Color.Red, fontSize = 11.sp) }
                            }
                        }
                    }
                }
            }
        }
        // Totals
        val subtotal = vm.cartSubtotal()
        val delivery = if (pickupMode == "tricycle") 40 else 0
        Card(Modifier.fillMaxWidth().padding(8.dp)) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Subtotal"); Text(SeedData.formatPhp(subtotal))
                }
                // pickup mode
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = pickupMode == "pickup", onClick = { pickupMode = "pickup" }, label = { Text("Direct Seller Pickup") })
                    FilterChip(selected = pickupMode == "tricycle", onClick = { pickupMode = "tricycle" }, label = { Text("Local Tricycle Drop-off") })
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Delivery"); Text(SeedData.formatPhp(delivery))
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total", fontWeight = FontWeight.Bold); Text(SeedData.formatPhp(subtotal + delivery), fontWeight = FontWeight.ExtraBold, color = Lagoon800)
                }
                Button(
                    onClick = {
                        val label = if (pickupMode == "tricycle") "Local Tricycle Drop-off" else "Direct Seller Pickup"
                        vm.recordOrder(label)
                        vm.switchView("profile")
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Confirm Order") }
            }
        }
    }
}
