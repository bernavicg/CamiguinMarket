package com.camiguinmarket.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.camiguinmarket.app.data.seed.SeedData
import com.camiguinmarket.app.state.MarketViewModel
import com.camiguinmarket.app.ui.theme.*

@Composable
fun MyStoreScreen(vm: MarketViewModel) {
    val mine = vm.myStoreListings()
    Column(Modifier.fillMaxSize().padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(vm.profile.storeName.ifBlank { "My Camiguin Store" }, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
        Text("${vm.profile.barangay}, ${vm.profile.town} \u2022 Active Island Seller", fontSize = 12.sp, color = Slate500)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AssistChip(onClick = {}, label = { Text("${mine.size} items") })
            AssistChip(onClick = {}, label = { Text("Inventory ${SeedData.formatPhp(vm.myStoreValue())}") })
        }
        Button(onClick = { vm.showPostModal = true }) { Text("+ Add New Item") }
        if (mine.isEmpty()) {
            Text("No items in your store yet. Click \"+ Add New Item\" to publish.", color = Slate500)
        } else {
            LazyVerticalGrid(columns = GridCells.Fixed(2), verticalArrangement = Arrangement.spacedBy(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(mine, key = { it.id }) { item ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(SeedData.formatPhp(item.price), color = Lagoon700, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(item.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 2)
                            Text(item.description, fontSize = 10.sp, color = Slate500, maxLines = 2)
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                TextButton(onClick = { vm.showDetailId = item.id }) { Text("Preview", fontSize = 11.sp) }
                                TextButton(onClick = { vm.deleteListing(item.id) }) { Text("Remove", fontSize = 11.sp, color = Color.Red) }
                            }
                        }
                    }
                }
            }
        }
    }
}
