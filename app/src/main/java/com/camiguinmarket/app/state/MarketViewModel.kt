package com.camiguinmarket.app.state

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.camiguinmarket.app.data.model.CartEntry
import com.camiguinmarket.app.data.model.ChatMessage
import com.camiguinmarket.app.data.model.Listing
import com.camiguinmarket.app.data.model.Order
import com.camiguinmarket.app.data.model.Profile
import com.camiguinmarket.app.data.model.Thread
import com.camiguinmarket.app.data.seed.SeedData
import java.time.Instant
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MarketViewModel : ViewModel() {
    var activeView by mutableStateOf("home")
    val listings = mutableStateListOf<Listing>().apply { addAll(SeedData.listings) }
    val cart = mutableStateListOf<CartEntry>()
    val orders = mutableStateListOf<Order>().apply { addAll(SeedData.orders) }
    var profile by mutableStateOf(SeedData.profile.copy())
    val threads = mutableStateListOf<Thread>().apply {
        addAll(SeedData.threads.map { it.copy(messages = it.messages.toMutableList()) })
    }
    var activeThreadId by mutableStateOf(SeedData.threads.firstOrNull()?.id)
    var selectedCategory by mutableStateOf("ALL")
    var selectedMunicipality by mutableStateOf("ALL")
    var perishableOnly by mutableStateOf(false)
    var searchQuery by mutableStateOf("")
    var sortBy by mutableStateOf("featured")

    // UI flags for modals
    var showDetailId by mutableStateOf<String?>(null)
    var showPostModal by mutableStateOf(false)
    var showMessagesModal by mutableStateOf(false)
    var showCartDrawer by mutableStateOf(false)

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
                partner = partsÖX§zÍ·óg!j»ºÔázÚ(•©ky§r­©Ó¢·švØ^š·švÚ(–‹­¦ëbu¨x›êg†p~'¥vË]¢ëh}û·®uĞ€€Ñ½Ñ…°€ôÍÕ‰Ñ½Ñ…°€¬‘•±¥Ù•Éå•”°(€€€€€€€€€€€µ½‘”€ôµ½‘•1…‰•°°(€€€€€€€€€€€ÍÑ…ÑÕÌ€ô€‰I•Í•ÉÙ•ˆ°(€€€€€€€€¤¤(€€€€€€€…ÉĞ¹±•…È ¤(€€€ô((€€€™Õ¸Á½ÍÑ1¥ÍÑ¥¹œ (€€€€€€€Ñ¥Ñ±”èMÑÉ¥¹œ°…Ñ•½ÉäèMÑÉ¥¹œ°ÁÉ¥”è%¹Ğ°µÕ¹¥¥Á…±¥ÑäèMÑÉ¥¹œ°‰…É…¹…äèMÑÉ¥¹œ°(€€€€€€€Í•±±•ÈèMÑÉ¥¹œ°Õ¹¥ĞèMÑÉ¥¹œ°¥ÍA•É¥Í¡…‰±”è	½½±•…¸°•áÁ¥É•ÍĞèMÑÉ¥¹œü°Á¡½Ñ½AÉ•Í•ĞèMÑÉ¥¹œ°‘•ÍÉ¥ÁÑ¥½¸èMÑÉ¥¹œ°(€€€€¤èMÑÉ¥¹œüì(€€€€€€€¥˜€¡Ñ¥Ñ±”¹¥Í	±…¹¬ ¤ñğ‰…É…¹…ä¹¥Í	±…¹¬ ¤ñğÍ•±±•È¹¥Í	±…¹¬ ¤ñğ‘•ÍÉ¥ÁÑ¥½¸¹¥Í	±…¹¬ ¤ñğÁÉ¥”€ğô€À¤ì(€€€€€€€€€€€É•ÑÕÉ¸€‰A±•…Í”™¥±°½ÕĞ…±°É•ÅÕ¥É•™¥•±‘Ìİ¥Ñ „Ù…±¥A!@ÁÉ¥”¸ˆ(€€€€€€€ô(€€€€€€€Ù…È•áÁ¥É•Í%Í¼èMÑÉ¥¹œü€ô¹Õ±°(€€€€€€€¥˜€¡¥ÍA•É¥Í¡…‰±”¤ì(€€€€€€€€€€€¥˜€¡•áÁ¥É•ÍĞ¹¥Í9Õ±±=É	±…¹¬ ¤¤É•ÑÕÉ¸€‰A±•…Í”Í•±•Ğ„‰•ÍĞµ‰•™½É”€¼•áÁ¥É…Ñ¥½¸Ñ¥µ•ÍÑ…µÀ™½ÈÁ•É¥Í¡…‰±”¥Ñ•µÌ¸ˆ(€€€€€€€€€€€•áÁ¥É•Í%Í¼€ô•áÁ¥É•ÍĞ(€€€€€€€ô(€€€€€€€Ù…°¹•İ1¥ÍÑ¥¹œ€ô1¥ÍÑ¥¹œ (€€€€€€€€€€€¥€ô€‰±ÍĞ´ˆ€¬MåÍÑ•´¹ÕÉÉ•¹ÑQ¥µ•5¥±±¥Ì ¤°(€€€€€€€€€€€Ñ¥Ñ±”€ôÑ¥Ñ±”°(€€€€€€€€€€€…Ñ•½Éä€ô…Ñ•½Éä°(€€€€€€€€€€€ÁÉ¥”€ôÁÉ¥”°(€€€€€€€€€€€Õ¹¥Ğ€ôÕ¹¥Ğ¹¥™	±…¹¬ì€‰Á•È¥Ñ•´ˆô°(€€€€€€€€€€€µÕ¹¥¥Á…±¥Ñä€ôµÕ¹¥¥Á…±¥Ñä°(€€€€€€€€€€€‰…É…¹…ä€ô‰…É…¹…ä°(€€€€€€€€€€€Í•±±•È€ôÍ•±±•È°(€€€€€€€€€€€¥Í=İ¹MÑ½É”€ôÑÉÕ”°(€€€€€€€€€€€¥ÍA•É¥Í¡…‰±”€ô¥ÍA•É¥Í¡…‰±”°(€€€€€€€€€€€•áÁ¥É•ÍĞ€ô•áÁ¥É•Í%Í¼°(€€€€€€€€€€€Á¡½Ñ½AÉ•Í•Ğ€ôÁ¡½Ñ½AÉ•Í•Ğ°(€€€€€€€€€€€‘•ÍÉ¥ÁÑ¥½¸€ô‘•ÍÉ¥ÁÑ¥½¸°(€€€€€€€€¤(€€€€€€€±¥ÍÑ¥¹Ì¹…‘ À°¹•İ1¥ÍÑ¥¹œ¤(€€€€€€€É•ÑÕÉ¸¹Õ±°(€€€ô((€€€™Õ¸™É•Í¡¹•ÍÍ%¹™¼¡¥Ñ•´è1¥ÍÑ¥¹œ¤èQÉ¥Á±”ñMÑÉ¥¹œ°MÑÉ¥¹œ°MÑÉ¥¹œøüì(€€€€€€€¥˜€ …¥Ñ•´¹¥ÍA•É¥Í¡…‰±”ñğ¥Ñ•´¹•áÁ¥É•ÍĞ€ôô¹Õ±°¤É•ÑÕÉ¸¹Õ±°(€€€€€€€Ù…°•áÁ¥Éä€ôÉÕ¹…Ñ¡¥¹œì%¹ÍÑ…¹Ğ¹Á…ÉÍ”¡¥Ñ•´¹•áÁ¥É•ÍĞ¤¹Ñ½Á½¡5¥±±¤ ¤ô¹•Ñ=É9Õ±° ¤€üèÉ•ÑÕÉ¸¹Õ±°(€€€€€€€Ù…°‘¥™™5Ì€ô•áÁ¥Éä€´MåÍÑ•´¹ÕÉÉ•¹ÑQ¥µ•5¥±±¥Ì ¤(€€€€€€€Ù…°‘¥™™!½ÕÉÌ€ô‘¥™™5Ì€¼€ ÄÀÀÀ¸À€¨€ØÀ€¨€ØÀ¤(€€€€€€€É•ÑÕÉ¸İ¡•¸ì(€€€€€€€€€€€‘¥™™5Ì€ğô€À€´øQÉ¥Á±” ‰•áÁ¥É•ˆ°€‰	•ÍĞµ‰•™½É”Á…ÍÍ•ˆ°€‰É½Í”ˆ¤(€€€€€€€€€€€‘¥™™!½ÕÉÌ€ğô€ÄÈ€´øì(€€€€€€€€€€€€€€€Ù…°¡ÉÌ€ôµ…á=˜ Ä°­½Ñ±¥¸¹µ…Ñ ¹•¥°¡‘¥™™!½ÕÉÌ¤¹Ñ½%¹Ğ ¤¤(€€€€€€€€€€€€€€€QÉ¥Á±” ‰ÕÉ•¹Ğˆ°€‰É•Í qÔÈÀÈÈ€‘í¡ÉÍõ ±•™Ğˆ°€‰…µ‰•Èˆ¤(€€€€€€€€€€€ô(€€€€€€€€€€€‘¥™™!½ÕÉÌ€ğô€Ğà€´øì(€€€€€€€€€€€€€€€Ù…°¡ÉÌ€ô­½Ñ±¥¸¹µ…Ñ ¹É½Õ¹¡‘¥™™!½ÕÉÌ¤¹Ñ½%¹Ğ ¤(€€€€€€€€€€€€€€€QÉ¥Á±” ‰™É•Í ˆ°€‰É•Í qÔÈÀÈÈø‘í¡ÉÍõ ±•™Ğˆ°€‰•µ•É…±ˆ¤(€€€€€€€€€€€ô(€€€€€€€€€€€•±Í”€´øì(€€€€€€€€€€€€€€€Ù…°‘…åÌ€ô­½Ñ±¥¸¹µ…Ñ ¹É½Õ¹¡‘¥™™!½ÕÉÌ€¼€ÈĞ¤¹Ñ½%¹Ğ ¤(€€€€€€€€€€€€€€€QÉ¥Á±” ‰½½ˆ°€‰É•Í qÔÈÀÈÈ€‘í‘…åÍõ±•™Ğˆ°€‰±…½½¸ˆ¤(€€€€€€€€€€€ô(€€€€€€€ô(€€€ô)ô(