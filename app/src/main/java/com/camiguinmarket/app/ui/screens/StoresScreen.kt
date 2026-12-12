package com.camiguinmarket.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.camiguinmarket.app.data.model.Listing
import com.camiguinmarket.app.state.MarketViewModel
import com.camiguinmarket.app.ui.theme.*

@Composable
fun StoresScreen(vm: MarketViewModel) {
    val storeMap = linkedMapOf<String, MutableList<Listing>>()
    vm.listings.forEach { item ->
        storeMap.getOrPut(item.seller) { mutableListOf() }.add(item)
    }
    val stores = storeMap.entries.toList()

    LazyColumn(
        Modifier.fillMaxSize().padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(stores) { (name, items) ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Surface(color = Lanzones50, shape = MaterialTheme.shapes.small) {
                            Text("\uD83D\uDCCD ${items.first().municipality}, ${items.first().barangay}", fontSize = 11.sp, color = Lanzones700, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                        Text("${items.size} ${if (items.size == 1) "item" else "items"}", fontSize = 11.sp, color = Lagoon700, fontWeight = FontWeight.Bold)
                    }
                    Text(name, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    Text("Featured: ${items.map { it.title }.take(2).joinToString(" \u2022 ")}", fontSize = 11.sp, color = Slate500)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = {
                            vm.searchQuery = name
                            vm.switchView("home")
                        }, modifier = Modifier.weight(1f)) { Text("View Items") }
                        Button(onClick = { vm.startChat(name, "${items.first().barangay}, ${items.first().municipality}", "Store Inquiry") }, modifier = Modifier.weight(1f)) {
                            Text("\uD83D\uDCAC Message Store")
                        }
                    }
                }
            }
        }
    }
}
