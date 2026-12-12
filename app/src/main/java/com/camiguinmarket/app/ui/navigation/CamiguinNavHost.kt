package com.camiguinmarket.app.ui.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.camiguinmarket.app.state.MarketViewModel
import com.camiguinmarket.app.ui.screens.CartScreen
import com.camiguinmarket.app.ui.screens.HomeScreen
import com.camiguinmarket.app.ui.screens.MessagesDialog
import com.camiguinmarket.app.ui.screens.MyStoreScreen
import com.camiguinmarket.app.ui.screens.PostListingDialog
import com.camiguinmarket.app.ui.screens.ProfileScreen
import com.camiguinmarket.app.ui.screens.StoresScreen
import com.camiguinmarket.app.ui.screens.DetailDialog
import com.camiguinmarket.app.ui.screens.CartDrawer
import com.camiguinmarket.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CamiguinNavHost(vm: MarketViewModel) {
    val views = listOf("home" to "Home", "category" to "Category", "stores" to "Stores", "cart" to "Cart", "mystore" to "My Store", "profile" to "Profile")

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Camiguin", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = Volcanic900)
                            Text(" Market", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Lagoon700)
                        }
                    },
                    actions = {
                        IconButton(onClick = { vm.showMessagesModal = true }) {
                            BadgedBox(badge = {
                                if (vm.threads.count { it.unread } > 0) {
                                    Badge { Text(vm.threads.count { it.unread }.toString()) }
                                }
                            }) { Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = "Messages") }
                        }
                        IconButton(onClick = { vm.showPostModal = true }) {
                            Icon(Icons.Default.Add, contentDescription = "Post")
                        }
                        IconButton(onClick = { vm.showCartDrawer = true }) {
                            BadgedBox(badge = { Badge { Text(vm.cartTotalItems().toString()) } }) {
                                Icon(Icons.Default.ShoppingCart, contentDescription = "Cart")
                            }
                        }
                    }
                )
                OutlinedTextField(
                    value = vm.searchQuery,
                    onValueChange = { vm.searchQuery = it },
                    placeholder = { Text("Search lanzones, pastel, danggit...") },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                    singleLine = true,
                    trailingIcon = {
                        if (vm.searchQuery.isNotBlank()) {
                            IconButton(onClick = { vm.clearSearch() }) { Icon(Icons.Default.Close, null) }
                        }
                    }
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    views.forEach { (key, label) ->
                        val active = vm.activeView == key
                        FilterChip(
                            selected = active,
                            onClick = { vm.switchView(key) },
                            label = { Text(label) },
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            when (vm.activeView) {
                "stores" -> StoresScreen(vm)
                "cart" -> CartScreen(vm)
                "mystore" -> MyStoreScreen(vm)
                "profile" -> ProfileScreen(vm)
                else -> HomeScreen(vm)
            }
        }
    }

    if (vm.showDetailId != null) {
        DetailDialog(vm)
    }
    if (vm.showPostModal) {
        PostListingDialog(vm)
    }
    if (vm.showMessagesModal) {
        MessagesDialog(vm)
    }
    if (vm.showCartDrawer) {
        CartDrawer(vm)
    }
}
