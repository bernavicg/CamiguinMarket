package com.camiguinmarket.app.ui.screens

import androidx.compose.foundation.layout.*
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

@Composable
fun DetailDialog(vm: MarketViewModel) {
    val id = vm.showDetailId ?: return
    val item = vm.listings.find { it.id == id } ?: run { vm.showDetailId = null; return }
    val freshness = vm.freshnessInfo(item)
    AlertDialog(
        onDismissRequest = { vm.showDetailId = null },
        title = { Text(item.title, fontWeight = FontWeight.ExtraBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ListingArtwork(item.photoPreset, Modifier.fillMaxWidth().height(160.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AssistChip(onClick = {}, label = { Text(item.category) })
                    if (freshness != null) {
                        val (_, label, _) = freshness
                        AssistChip(onClick = {}, label = { Text(label) })
                    }
                }
                Text(SeedData.formatPhp(item.price), fontWeight = FontWeight.ExtraBold, color = Lagoon700, fontSize = 20.sp)
                if (item.unit.isNotBlank()) Text(item.unit, fontSize = 11.sp, color = Slate400)
                Text(item.description, fontSize = 13.sp)
                Card {
                    Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Location: \uD83D\uDCCD ${item.municipality}, ${item.barangay}", fontSize = 12.sp)
                        Text("Seller: ${item.seller}", fontSize = 12.sp)
                        if (item.isPerishable && item.expiresAt != null) {
                            Text("Best Before: ${item.expiresAt}", fontSize = 12.sp, color = Lanzones700)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TextButton(onClick = { vm.showDetailId = null; vm.startChat(item.seller, "${item.barangay}, ${item.municipality}", item.title) }) { Text("\uD83D\uDCAC Chat") }
                Button(onClick = { vm.addToCart(item.id); vm.showDetailId = null }) { Text("Add to Basket") }
            }
        },
        dismissButton = { TextButton(onClick = { vm.showDetailId = null }) { Text("Close") } },
    )
}
