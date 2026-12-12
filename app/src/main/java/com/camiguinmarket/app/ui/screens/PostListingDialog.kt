package com.camiguinmarket.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.camiguinmarket.app.data.seed.SeedData
import com.camiguinmarket.app.state.MarketViewModel
import com.camiguinmarket.app.ui.theme.*

@Composable
fun PostListingDialog(vm: MarketViewModel) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(SeedData.categories[1].first) }
    var price by remember { mutableStateOf("") }
    var municipality by remember { mutableStateOf("Mambajao") }
    var barangay by remember { mutableStateOf("") }
    var seller by remember { mutableStateOf(vm.profile.storeName) }
    var unit by remember { mutableStateOf("") }
    var isPerishable by remember { mutableStateOf(false) }
    var expiresAt by remember { mutableStateOf("") }
    var photoPreset by remember { mutableStateOf("lanzones") }
    var description by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var catExpanded by remember { mutableStateOf(false) }
    var muniExpanded by remember { mutableStateOf(false) }
    var presetExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { vm.showPostModal = false },
        title = { Text("Post a New Listing", fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
                // category
                Box(Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { catExpanded = true }, modifier = Modifier.fillMaxWidth()) { Text("Category: $category") }
                    DropdownMenu(expanded = catExpanded, onDismissRequest = { catExpanded = false }) {
                        SeedData.categories.drop(1).forEach { (k, _) ->
                            DropdownMenuItem(text = { Text(k) }, onClick = { category = k; catExpanded = false })
                        }
                    }
                }
                OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Price (PHP)") }, modifier = Modifier.fillMaxWidth())
                // municipality
                Box(Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { muniExpanded = true }, modifier = Modifier.fillMaxWidth()) { Text("Municipality: $municipality") }
                    DropdownMenu(expanded = muniExpanded, onDismissRequest = { muniExpanded = false }) {
                        listOf("Mambajao", "Catarman", "Mahinog", "Guinsiliban", "Sagay").forEach { m ->
                            DropdownMenuItem(text = { Text(m) }, onClick = { municipality = m; muniExpanded = false })
                        }
                    }
                }
                OutlinedTextField(value = barangay, onValueChange = { barangay = it }, label = { Text("Barangay") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = seller, onValueChange = { seller = it }, label = { Text("Seller / Store name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = unit, onValueChange = { unit = it }, label = { Text("Unit (e.g. per kilo)") }, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isPerishable, onCheckedChange = { isPerishable = it })
                    Text("Perishable")
                }
                if (isPerishable) {
                    OutlinedTextField(value = expiresAt, onValueChange = { expiresAt = it }, label = { Text("Expiry ISO (e.g. 2025-...)") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(onClick = { expiresAt = java.time.Instant.now().plusSeconds(24 * 3600).toString() }) { Text("+24h") }
                        TextButton(onClick = { expiresAt = java.time.Instant.now().plusSeconds(48 * 3600).toString() }) { Text("+48h") }
                    }
                }
                // photo preset
                Box(Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { presetExpanded = true }, modifier = Modifier.fillMaxWidth()) { Text("Photo preset: $photoPreset") }
                    DropdownMenu(expanded = presetExpanded, onDismissRequest = { presetExpanded = false }) {
                        listOf("lanzones", "seafood", "kakanin", "crafts", "essentials").forEach { p ->
                            DropdownMenuItem(text = { Text(p) }, onClick = { photoPreset = p; presetExpanded = false })
                        }
                    }
                }
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                if (error != null) Text(error!!, color = Color.Red, fontSize = 12.sp)
            }
        },
        confirmButton = {
            Button(onClick = {
                val err = vm.postListing(
                    title.trim(), category, price.toIntOrNull() ?: 0, municipality, barangay.trim(),
                    seller.trim(), unit.trim(), isPerishable, expiresAt.ifBlank { null }, photoPreset, description.trim(),
                )
                if (err == null) {
                    vm.showPostModal = false
                } else {
                    error = err
                }
            }) { Text("Publish") }
        },
        dismissButton = { TextButton(onClick = { vm.showPostModal = false }) { Text("Cancel") } },
    )
}
