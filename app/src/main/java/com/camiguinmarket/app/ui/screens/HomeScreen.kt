package com.camiguinmarket.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.camiguinmarket.app.data.model.Listing
import com.camiguinmarket.app.data.seed.SeedData
import com.camiguinmarket.app.state.MarketViewModel
import com.camiguinmarket.app.ui.components.ListingArtwork
import com.camiguinmarket.app.ui.theme.*

@Composable
fun HomeScreen(vm: MarketViewModel) {
    val items = vm.filteredListings()
    val storesCount = vm.listings.map { it.seller }.distinct().size

    Column(Modifier.fillMaxSize()) {
        // Hero-ish stats row
        Row(
            Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AssistChip(onClick = {}, label = { Text("${vm.listings.size} active listings") })
            AssistChip(onClick = {}, label = { Text("$storesCount Stores") })
        }

        // Category pills
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            // horizontal scroll
        }
        androidx.compose.foundation.lazy.LazyRow(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            items(SeedData.categories) { (id, label) ->
                val active = vm.selectedCategory == id
                FilterChip(
                    selected = active,
                    onClick = { vm.selectCategory(id) },
                    label = { Text("${SeedData.categoryIcons[id] ?: ""} $label") },
                )
            }
        }

        // Filters row
        Row(
            Modifier.fillMaxWidth().padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Municipality dropdown
            var expanded by remember { mutableStateOf(false) }
            Box {
                OutlinedButton(onClick = { expanded = true }) {
                    Text(if (vm.selectedMunicipality == "ALL") "All towns" else vm.selectedMunicipality)
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    SeedData.municipalities.forEach { m ->
                        DropdownMenuItem(text = { Text(if (m == "ALL") "All municipalities" else m) }, onClick = {
                            vm.selectedMunicipality = m
                            expanded = false
                        })
                    }
                }
            }
            // Sort
            var sortExpanded by remember { mutableStateOf(false) }
            Box {
                OutlinedButton(onClick = { sortExpanded = true }) {
                    Text(when (vm.sortBy) {
                        "price-asc" -> "Price: Low to High"
                        "price-desc" -> "Price: High to Low"
                        "expiring-soon" -> "Expiring soon"
                        else -> "Featured"
                    })
                }
                DropdownMenu(expanded = sortExpanded, onDismissRequest = { sortExpanded = false }) {
                    listOf("featured" to "Featured", "price-asc" to "Price: Low to High", "price-desc" to "Price: High to Low", "expiring-soon" to "Expiring soon").forEach { (k, v) ->
                        DropdownMenuItem(text = { Text(v) }, onClick = { vm.sortBy = k; sortExpanded = false })
                    }
                }
            }
            // Perishable toggle
            FilterChip(
                selected = vm.perishableOnly,
                onClick = { vm.togglePerishable() },
                label = { Text("Perishable only") },
            )
            Spacer(Modifier.weight(1f))
            Text("${items.size} ${if (items.size == 1) "listing" else "listings"}", fontSize = 12.sp, color = Slate500)
        }

        if (items.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🧺", fontSize = 40.sp)
                    Text("No listings match your filters.", fontWeight = FontWeight.Bold)
                    TextButton(onClick = { vm.resetFilters() }) { Text("Reset filters") }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(items, key = { it.id }) { item ->
                    ListingCard(vm, item)
                }
            }
        }
    }
}

@Composable
fun ListingCard(vm: MarketViewModel, item: Listing) {
    val freshness = vm.freshnessInfo(item)
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column {
            Box(Modifier.aspectRatio(3f / 2f)) {
                ListingArtwork(item.photoPreset, Modifier.fillMaxSize())
                // category badge
                Surface(
                    modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
                    color = Color.White.copy(alpha = 0.9f),
                    shape = MaterialTheme.shapes.small,
                ) { Text(item.category, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)) }
                if (freshness != null) {
                    val (status, label, colorName) = freshness
                    val badgeColor = when (colorName) {
                        "rose" -> Color(0xFFFECDD3)
                        "amber" -> Color(0xFFFDE68A)
                        "emerald" -> Color(0xFFA7F3D0)
                        else -> Lagoon100
                    }
                    Surface(
                        modifier = Modifier.align(Alignment.BottomStart).padding(8.dp),
                        color = badgeColor,
                        shape = MaterialTheme.shapes.small,
                    ) { Text("$label", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)) }
                }
            }
            Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                    Text(SeedData.formatPhp(item.price), fontWeight = FontWeight.ExtraBold, color = Lagoon800, fontSize = 16.sp)
                    if (item.unit.isNotBlank()) Text(item.unit, fontSize = 9.sp, color = Slate400)
                }
                Text(item.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 2)
                Text(item.description, fontSize = 11.sp, color = Slate500, maxLines = 2)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Surface(color = Lanzones50, shape = MaterialTheme.shapes.small) {
                        Text("\uD83D\uDCCD ${item.municipality} \u2022 ${item.barangay}", fontSize = 10.sp, color = Lanzones700, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                    TextButton(onClick = { vm.startChat(item.seller, "${item.barangay}, ${item.municipality}", item.title) }, contentPadding = PaddingValues(0.dp)) {
                        Text(item.seller, fontSize = 10.sp, color = Lagoon700)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(onClick = { vm.showDetailId = item.id }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(4.dp)) {
                        Text("Details", fontSize = 11.sp)
                    }
                    Button(onClick = { vm.addToCart(item.id) }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(4.dp)) {
                        Text("+ Add", fontSize = 11.sp)
                    }
                }
            }
        }
    }
}
