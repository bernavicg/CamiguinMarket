package com.camiguinmarket.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
fun ProfileScreen(vm: MarketViewModel) {
    val p = vm.profile
    var fullName by remember(p) { mutableStateOf(p.fullName) }
    var storeName by remember(p) { mutableStateOf(p.storeName) }
    var town by remember(p) { mutableStateOf(p.town) }
    var barangay by remember(p) { mutableStateOf(p.barangay) }
    var bio by remember(p) { mutableStateOf(p.bio) }

    LazyColumn(Modifier.fillMaxSize().padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Text("My Profile", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
            OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Full name") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = storeName, onValueChange = { storeName = it }, label = { Text("Store name") }, modifier = Modifier.fillMaxWidth())
            // town dropdown
            var townExpanded by remember { mutableStateOf(false) }
            Box(Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { townExpanded = true }, modifier = Modifier.fillMaxWidth()) { Text("Town: $town") }
                DropdownMenu(expanded = townExpanded, onDismissRequest = { townExpanded = false }) {
                    listOf("Mambajao", "Catarman", "Mahinog", "Guinsiliban", "Sagay").forEach { t ->
                        DropdownMenuItem(text = { Text(t) }, onClick = { town = t; townExpanded = false })
                    }
                }
            }
            OutlinedTextField(value = barangay, onValueChange = { barangay = it }, label = { Text("Barangay") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Bio") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
            Button(onClick = {
                vm.profile = vm.profile.copy(fullName = fullName, storeName = storeName, town = town, barangay = barangay, bio = bio)
            }) { Text("Save Profile") }
        }
        item {
            Text("Order History", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
        items(vm.orders) { ord ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(ord.id, fontWeight = FontWeight.Bold)
                        Text(SeedData.formatPhp(ord.total), color = Lagoon700, fontWeight = FontWeight.Bold)
                    }
                    Text(ord.itemsSummary, fontSize = 12.sp, color = Slate500)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(ord.mode, fontSize = 10.sp, color = Slate400)
                        Text(ord.status, fontSize = 10.sp, color = Color(0xFF059669), fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
