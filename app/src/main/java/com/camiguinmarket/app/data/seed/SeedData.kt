package com.camiguinmarket.app.data.seed

import com.camiguinmarket.app.data.model.ChatMessage
import com.camiguinmarket.app.data.model.Listing
import com.camiguinmarket.app.data.model.Order
import com.camiguinmarket.app.data.model.Profile
import com.camiguinmarket.app.data.model.Thread
import java.time.Instant

object SeedData {
    private fun hoursFromNow(hours: Int): String =
        Instant.now().plusSeconds(hours * 3600L).toString()

    val listings: List<Listing> = listOf(
        Listing("lst-1", "Sweet Camiguin Lanzones (3 kg Basket)", "Lanzones & Fresh Produce", 240, "per 3 kg basket", "Mambajao", "Poblacion", "Aling Rosa Orchard", false, true, hoursFromNow(36), "lanzones", "Thin-skinned, juicy, and sweet lanzones harvested this morning near the foothills of Mt. Hibok-Hibok."),
        Listing("lst-2", "Fresh Lapu-Lapu & Tangigue Catch", "Fresh Catch & Seafood", 380, "per kilo", "Catarman", "Bonbon", "Kuya Boyong Fishing", false, true, hoursFromNow(9), "seafood", "Line-caught this early morning off Catarman waters. Cleaned and iced for immediate cooking or kinilaw."),
        Listing("lst-3", "Warm Yema Pastel Box (12 pcs)", "Bakery & Kakanin", 210, "per box of 12", "Mambajao", "Yumbing", "Tita Elena\u2019s Oven", false, true, hoursFromNow(54), "kakanin", "Soft golden buns filled with rich homemade custard yema. Baked fresh in small batches daily."),
        Listing("lst-4", "Handwoven Rattan Market Bayong", "Local Crafts & Souvenirs", 450, "each", "Mahinog", "Hubangon", "Mahinog Weavers Guild", true, false, null, "crafts", "Sturdy hand-plaited rattan and abaca tote crafted by local artisans. Great for market runs or White Island trips."),
        Listing("lst-5", "Buko Pie & Kalamay Trio Pack", "Bakery & Kakanin", 295, "per bundle", "Guinsiliban", "Cantaan", "Guinsiliban Sweets", false, true, hoursFromNow(18), "kakanin", "Creamy young coconut pie paired with traditional sticky coconut kakanin wrapped in banana leaves."),
        Listing("lst-6", "Organic Island Bananas & Calamansi", "Lanzones & Fresh Produce", 130, "per bundle + bag", "Sagay", "Poblacion", "Sagay Farmstead", true, true, hoursFromNow(68), "lanzones", "Naturally ripened saba/lakatan bananas plus fragrant freshly picked calamansi from upland farms."),
        Listing("lst-7", "Dried Danggit & Pusit Pasalubong Pack", "Fresh Catch & Seafood", 320, "per 500g pack", "Guinsiliban", "Poblacion", "Seaside Dry Goods", false, false, null, "seafood", "Sun-dried lightly salted rabbitfish and squid sealed for easy travel across Mindanao and beyond."),
        Listing("lst-8", "Gently Used Rechargeable Desk Fan", "Pre-loved / Essentials", 650, "1 unit + charger", "Mambajao", "Agoho", "Marco D.", false, false, null, "essentials", "Clean, well-maintained 12-inch rechargeable fan with 2 speed settings and strong battery backup."),
    )

    val threads: List<Thread> = listOf(
        Thread("msg-1", "Aling Rosa Orchard", "Poblacion, Mambajao", "Sweet Camiguin Lanzones (3 kg Basket)", true, mutableListOf(
            ChatMessage("them", "Maayong adlaw! Freshly harvested ang lanzones karon buntag sa Poblacion.", "9:15 AM"),
            ChatMessage("me", "Available pa 2 baskets for pickup later afternoon?", "9:20 AM"),
        )),
        Thread("msg-2", "Kuya Boyong Fishing", "Bonbon, Catarman", "Fresh Lapu-Lapu & Tangigue Catch", true, mutableListOf(
            ChatMessage("them", "Naa pay 3 kilos lapu-lapu naka-ice na. Pwede tricycle drop-off.", "10:05 AM"),
        )),
        Thread("msg-3", "Tita Elena\u2019s Oven", "Yumbing, Mambajao", "Warm Yema Pastel Box (12 pcs)", false, mutableListOf(
            ChatMessage("me", "Thank you sa pastel ganina, lami kaayo!", "Yesterday"),
            ChatMessage("them", "Salamat kaayo! Message lang anytime if magpa-reserve ka.", "Yesterday"),
        )),
    )

    val orders: List<Order> = listOf(
        Order("ORD-2041", "Today", "Warm Yema Pastel Box (12 pcs) \u00D7 1", 210, "Direct Seller Pickup", "Completed"),
    )

    val profile: Profile = Profile(
        "Jessa Mae Reyes",
        "Hibok-Hibok Pantry & Crafts",
        "Mambajao",
        "Poblacion",
        "Buying fresh Camiguin produce and selling woven bayong & upland harvest.",
    )

    val municipalities: List<String> = listOf("ALL", "Mambajao", "Catarman", "Mahinog", "Guinsiliban", "Sagay")

    val categories: List<Pair<String, String>> = listOf(
        "ALL" to "All Items",
        "Lanzones & Fresh Produce" to "Lanzones & Fresh Produce",
        "Fresh Catch & Seafood" to "Fresh Catch & Seafood",
        "Local Crafts & Souvenirs" to "Local Crafts & Souvenirs",
        "Bakery & Kakanin" to "Bakery & Kakanin",
        "Pre-loved / Essentials" to "Pre-loved / Essentials",
    )

    val categoryIcons: Map<String, String> = mapOf(
        "ALL" to "\uD83C\uDF3A",
        "Lanzones & Fresh Produce" to "\uD83C\uDF4A",
        "Fresh Catch & Seafood" to "\uD83D\uDC1F",
        "Local Crafts & Souvenirs" to "\uD83E\uDDFA",
        "Bakery & Kakanin" to "\uD83E\uDD50",
        "Pre-loved / Essentials" to "\uD83D\uDCE6",
    )

    fun formatPhp(amount: Number): String {
        val num = amount.toDouble()
        val isInt = num == kotlin.math.floor(num)
        val formatted = if (isInt) "%,d".format(num.toLong()) else "%,.2f".format(num)
        return "\u20B1" + formatted
    }
}
