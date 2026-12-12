package com.camiguinmarket.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.camiguinmarket.app.data.seed.SeedData
import com.camiguinmarket.app.state.MarketViewModel
import com.camiguinmarket.app.ui.components.ListingArtwork
import com.camiguinmarket.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartDrawer(vm: MarketViewModel) {
    var pickupMode by remember { mutableStateOf("pickup") }
    ModalBottomSheet(onDismissRequest = { vm.showCartDrawer = false }) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Your Basket", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
            if (vm.cart.isEmpty()) {
                Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("\uD83E\uDDFA", fontSize = 32.sp)
                        Text("Your basket is empty")
                    }
                }
            } else {
                LazyColumn(Modifier.heightIn(max = 300.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(vm.cart, key = { it.listingId }) { entry ->
                        val item = vm.listings.find { it.id == entry.listingId } ?: return@items
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            ListingArtwork(item.photoPreset, Modifier.size(48.dp))
                            Column(Modifier.weight(1f)) {
                                Text(item.title, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                                Text("\uD83D\uDCCD ${item.municipality} \u2022 ${SeedData.formatPhp(item.price)} ea", fontSize = 10.sp, color = Slate500)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { vm.updateCartQty(item.id, entry.quantity - 1) }, modifier = Modifier.size(28.dp)) { Text("\u2212") }
                                    Text(entry.quantity.toString(), fontSize = 12.sp)
                                    IconButton(onClick = { vm.updateCartQty(item.id, entry.quantity + 1) }, modifier = Modifier.size(28.dp)) { Text("+") }
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(SeedData.formatPhp(item.price * entry.quantity), fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                                TextButton(onClick = { vm.removeFromCart(item.id) }, contentPadding = PaddingValues(0.dp)) { Text("✕", fontSize = 10.sp) }
                            }
                        }
                    }
                }
                val subtotal = vm.cartSubtotal()
                val delivery = if (pickupMode == "tricycle") 40 else 0
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Subtotal"); Text(SeedData.formatPhp(subtotal)) }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = pickupMode == "pickup", onClick = { pickupMode = "pickup" }, label = { Text("Direct Pickup") })
                    FilterChip(selected = pickupMode == "tricycle", onClick = { pickupMode = "tricycle" }, label = { Text("Tricycle Drop-off") })
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Delivery"); Text(SeedData.formatPhp(delivery)) }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total", fontWeight = FontWeight.Bold); Text(SeedData.formatPhp(subtotal + delivery), fontWeight = FontWeight.ExtraBold, color = Lagoon800)
                }
                Button(
                    onClick = {
                        val label = if (pickupMode == "tricycle") "Local Tricycle Drop-off" else "Direct Seller Pickup"
                        vm.recordOrder(label)
                        vm.showCartDrawer = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = vm.cart.isNotEmpty(),
                ) { Text("Place Order") }
            }
        }
    }
}
