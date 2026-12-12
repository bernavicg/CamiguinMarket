package com.camiguinmarket.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.camiguinmarket.app.ui.theme.*

@Composable
fun ListingArtwork(preset: String, modifier: Modifier = Modifier) {
    val (bg, emoji, label, accent) = when (preset) {
        "lanzones" -> listOf(Lanzones100, "🍊", "CAMIGUIN HARVEST", Lanzones600)
        "seafood" -> listOf(Lagoon100, "🐟", "MORNING CATCH", Lagoon700)
        "kakanin" -> listOf(Color(0xFFFFEDD5), "🥮", "ISLAND BAKERY", Lanzones700)
        "crafts" -> listOf(Color(0xFFECFCCB), "🧺", "HANDCRAFTED", Color(0xFF4D7C0F))
        else -> listOf(Lagoon50, "🌿", "LOCAL ESSENTIALS", Lagoon600)
    }
    Box(
        modifier = modifier.background(bg as Color),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(emoji as String, fontSize = 48.sp)
            Spacer(Modifier.height(8.dp))
            Text(label as String, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = accent as Color)
        }
    }
}
