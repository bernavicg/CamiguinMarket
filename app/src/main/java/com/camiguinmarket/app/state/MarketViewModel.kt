package com.camiguinmarket.app.state

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

import androidx.lifecycle.ViewModel
import com.camiguinmarket.app.data.model.CartEntry
import com.camiguinmarket.app.data.model.Listing
import com.camiguinmarket.app.data.model.Order
import com.camiguinmarket.app.data.model.Profile
import com.camiguinmarket.app.data.model.Thread
import com.camiguinmarket.app.data.seed.SeedData
import java.time.Instant

class MarketViewModel : ViewModel() {
    var activeView by androidx.compose.runtime.mutableStateOf("home")
    val listings = androidx.compose.runtime.mutableStateListOf<Listing>().apply { addAll(SeedData.listings) }
    val cart = androidx.compose.runtime.mutableStateListOf<CartEntry>()
    val orders = androidx.compose.runtime.mutableStateListOf<Order>().apply { addAll(SeedData.orders) }
    var profile by androidx.compose.runtime.mutableStateOf(SeedData.profile.copy())
    val threads = androidx.compose.runtime.mutableStateListOf<Thread>().apply {
        addAll(SeedData.threads.map { it.copy(messages = it.messages.toMutableList()) })
    }
    var activeThreadId by androidx.compose.runtime.mutableStateOf(SeedData.threads.firstOrNull()?.id)
    var selectedCategory by androidx.compose.runtime.mutableStateOf("ALL")
    var selectedMunicipality by androidx.compose.runtime.mutableStateOf("ALL")
    var perishableOnly by androidx.compose.runtime.mutableStateOf(false)
    var searchQuery by androidx.compose.runtime.mutableStateOf("")
    var sortBy by androidx.compose.runtime.mutableStateOf("featured")

    var showDetailId by androidx.compose.runtime.mutableStateOf<String?>(null)
    var showPostModal by androidx.compose.runtime.mutableStateOf(false)
    var showMessagesModal by androidx.compose.runtime.mutableStateOf(false)
    var showCartDrawer by androidx.compose.runtime.mutableStateOf(false)

    fun switchView(view: String) {
        val valid = listOf("home", "category", "stores", "cart", "mystore", "profile")
        activeView = if (valid.contains(view)) view else "home"
    }

    fun selectCategory(id: String) { selectedCategory = id }

    fun togglePerishable() { perishableOnly = !perishableOnly }

    fun clearSearch() { searchQuery = "" }

    fun resetFilters() {
        selectedCategory = "ALL"
        selectedMunicipality = "ALL"
        perishableOnly = false
        searchQuery = ""
        sortBy = "featured"
    }

    fun filteredListings(): List<Listing> {
        val q = searchQuery.trim().lowercase()
        var filtered = listings.filter { item ->
            if (selectedCategory != "ALL" && item.category != selectedCategory) return@filter false
            if (selectedMunicipality != "ALL" && item.municipality != selectedMunicipality) return@filter false
            if (perishableOnly && !item.isPerishable) return@filter false
            if (q.isNotEmpty()) {
                val haystack = "${item.title} ${item.category} ${item.municipality} ${item.barangay} ${item.seller} ${item.description}".lowercase()
                if (!haystack.contains(q)) return@filter false
            }
            true
        }
        when (sortBy) {
            "price-asc" -> filtered = filtered.sortedBy { it.price }
            "price-desc" -> filtered = filtered.sortedByDescending { it.price }
            "expiring-soon" -> filtered = filtered.sortedBy { item ->
                if (item.isPerishable && item.expiresAt != null) {
                    runCatching { Instant.parse(item.expiresAt).toEpochMilli() }.getOrDefault(Long.MAX_VALUE)
                } else Long.MAX_VALUE
            }
        }
        return filtered
    }

    fun addToCart(listingId: String) {
        val existing = cart.find { it.listingId == listingId }
        if (existing != null) existing.quantity += 1
        else cart.add(CartEntry(listingId, 1))
    }

    fun updateCartQty(listingId: String, newQty: Int) {
        if (newQty <= 0) { removeFromCart(listingId); return }
        cart.find { it.listingId == listingId }?.quantity = newQty
    }

    fun removeFromCart(listingId: String) {
        cart.removeAll { it.listingId == listingId }
    }

    fun cartTotalItems(): Int = cart.sumOf { it.quantity }

    fun cartSubtotal(): Int = cart.sumOf { e ->
        listings.find { it.id == e.listingId }?.let { it.price * e.quantity } ?: 0
    }

    fun myStoreListings(): List<Listing> =
        listings.filter { it.isOwnStore || it.seller == profile.storeName }

    fun myStoreValue(): Int = myStoreListings().sumOf { it.price }

    fun deleteListing(id: String) {
        listings.removeAll { it.id == id }
        cart.removeAll { it.listingId == id }
    }

    fun startChat(partnerName: String, townText: String, subjectText: String) {
        val found = threads.find { it.partner == partnerName }
        val existing = if (found == null) {
            val t = Thread(
                id = "msg-" + System.currentTimeMillis(),
                partner = partnerName,
                town = townText.ifBlank { "Camiguin" },
                subject = subjectText.ifBlank { "Marketplace Inquiry" },
                unread = false,
                messages = mutableListOf(
                    com.camiguinmarket.app.data.model.ChatMessage("them", "Hi! Salamat sa pag-message regarding ${subjectText.ifBlank { "our listing" }}.", "Now")
                ),
            )
            threads.add(0, t)
            t
        } else {
            found.unread = false
            found
        }
        activeThreadId = existing.id
        showMessagesModal = true
    }

    fun selectThread(id: String) {
        activeThreadId = id
        threads.find { it.id == id }?.unread = false
    }

    fun sendMessage(text: String) {
        val active = threads.find { it.id == activeThreadId } ?: threads.firstOrNull() ?: return
        active.messages.add(com.camiguinmarket.app.data.model.ChatMessage("me", text, "Just now"))
        viewModelScope.launch {
            kotlinx.coroutines.delay(650)
            if (showMessagesModal) {
                active.messages.add(com.camiguinmarket.app.data.model.ChatMessage("them", "Got it! Noted nato diri sa Camiguin Market.", "Just now"))
            } else {
                active.unread = true
            }
        }
    }

    fun recordOrder(modeLabel: String) {
        val summaryParts = cart.map { e ->
            val item = listings.find { it.id == e.listingId }
            item?.let { "${it.title} \u00D7 ${e.quantity}" } ?: ""
        }.filter { it.isNotBlank() }
        val subtotal = cartSubtotal()
        val deliveryFee = if (modeLabel.lowercase().contains("tricycle")) 40 else 0
        orders.add(0, Order(
            id = "ORD-" + (1000 + (Math.random() * 9000).toInt()),
            date = "Just now",
            itemsSummary = summaryParts.joinToString(", "),
            total = subtotal + deliveryFee,
            mode = modeLabel,
            status = "Reserved",
        ))
        cart.clear()
    }

    fun postListing(
        title: String, category: String, price: Int, municipality: String, barangay: String,
        seller: String, unit: String, isPerishable: Boolean, expiresAt: String?, photoPreset: String, description: String,
    ): String? {
        if (title.isBlank() || barangay.isBlank() || seller.isBlank() || description.isBlank() || price <= 0) {
            return "Please fill out all required fields with a valid PHP price."
        }
        var expiresIso: String? = null
        if (isPerishable) {
            if (expiresAt.isNullOrBlank()) return "Please select a best-before / expiration timestamp for perishable items."
            expiresIso = expiresAt
        }
        val newListing = Listing(
            id = "lst-" + System.currentTimeMillis(),
            title = title,
            category = category,
            price = price,
            unit = unit.ifBlank { "per item" },
            municipality = municipality,
            barangay = barangay,
            seller = seller,
            isOwnStore = true,
            isPerishable = isPerishable,
            expiresAt = expiresIso,
            photoPreset = photoPreset,
            description = description,
        )
        listings.add(0, newListing)
        return null
    }

    fun freshnessInfo(item: Listing): Triple<String, String, String>? {
        if (!item.isPerishable || item.expiresAt == null) return null
        val expiry = runCatching { Instant.parse(item.expiresAt).toEpochMilli() }.getOrNull() ?: return null
        val diffMs = expiry - System.currentTimeMillis()
        val diffHours = diffMs / (1000.0 * 60 * 60)
        return when {
            diffMs <= 0 -> Triple("expired", "Best-before passed", "rose")
            diffHours <= 12 -> {
                val hrs = maxOf(1, kotlin.math.ceil(diffHours).toInt())
                Triple("urgent", "Fresh \u2022 ${hrs}h left", "amber")
            }
            diffHours <= 48 -> {
                val hrs = kotlin.math.round(diffHours).toInt()
                Triple("fresh", "Fresh \u2022 ~${hrs}h left", "emerald")
            }
            else -> {
                val days = kotlin.math.round(diffHours / 24).toInt()
                Triple("good", "Fresh \u2022 ${days}d left", "lagoon")
            }
        }
    }
}
