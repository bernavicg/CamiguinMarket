package com.camiguinmarket.app.data.model

data class Listing(
    val id: String,
    val title: String,
    val category: String,
    val price: Int,
    val unit: String,
    val municipality: String,
    val barangay: String,
    val seller: String,
    val isOwnStore: Boolean,
    val isPerishable: Boolean,
    val expiresAt: String?, // ISO string or null
    val photoPreset: String,
    val description: String,
)

data class CartEntry(
    val listingId: String,
    var quantity: Int,
)

data class Order(
    val id: String,
    val date: String,
    val itemsSummary: String,
    val total: Int,
    val mode: String,
    val status: String,
)

data class Profile(
    val fullName: String,
    val storeName: String,
    val town: String,
    val barangay: String,
    val bio: String,
)

data class ChatMessage(
    val sender: String, // "me" or "them"
    val text: String,
    val time: String,
)

data class Thread(
    val id: String,
    val partner: String,
    val town: String,
    val subject: String,
    var unread: Boolean,
    val messages: MutableList<ChatMessage>,
)
