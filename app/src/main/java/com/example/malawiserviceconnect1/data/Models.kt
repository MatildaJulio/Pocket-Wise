package com.example.malawiserviceconnect1.data

import androidx.compose.ui.graphics.vector.ImageVector

enum class AppRole {
    CLIENT, SERVICE_PROVIDER, ADMIN
}

data class UserProfile(
    val id: String = "",
    val name: String = "",
    val username: String = "",
    val email: String = "",
    val phone: String = "",
    val district: String = "",
    val role: AppRole = AppRole.CLIENT,
    val isBanned: Boolean = false,
    val reportsCount: Int = 0,
    val isFirstVisit: Boolean = true,
    val trade: String = "",
    val verificationStatus: String = "Pending", // Pending / Verified / Denied
    val ratingSum: Double = 0.0,
    val ratingCount: Int = 0
)

data class ServiceCategoryItem(
    val title: String,
    val count: String,
    val icon: ImageVector
)

data class BookingItem(
    val id: String = "",
    val customerUid: String = "",
    val customerName: String = "",
    val providerUid: String = "",
    val providerName: String = "",
    val serviceId: String = "",
    val serviceName: String = "",
    val price: String = "",
    val district: String = "",
    val locationNote: String = "",
    val scheduledTime: String = "",
    var status: String = "Pending", // Pending / Accepted / Declined / Completed / Cancelled
    var customerReviewed: Boolean = false,
    var providerReviewed: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class ProviderCatalogService(
    val id: String = "",
    val providerUid: String = "",
    val providerName: String = "",
    val trade: String = "",
    var name: String = "",
    var desc: String = "",
    var price: String = "",
    var estTime: String = ""
)

data class PendingVettingProvider(
    val id: String = "",
    val name: String = "",
    val username: String = "",
    val trade: String = "",
    val district: String = "",
    val tevetaCertId: String = "",
    val nationalId: String = "",
    var status: String = "Pending"
)

data class AdminUserAccount(
    val id: String = "",
    val name: String = "",
    val username: String = "",
    val role: String = "",
    val district: String = "",
    val email: String = "",
    val trade: String = "",
    var reportsCount: Int = 0,
    var isBanned: Boolean = false,
    val verificationStatus: String = "Pending",
    val ratingSum: Double = 0.0,
    val ratingCount: Int = 0
)

data class ReviewItem(
    val id: String = "",
    val bookingId: String = "",
    val fromUid: String = "",
    val toUid: String = "",
    val rating: Int = 5,
    val comment: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class ReportItem(
    val id: String = "",
    val bookingId: String = "",
    val reporterUid: String = "",
    val reportedUid: String = "",
    val reason: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class NotificationItem(
    val id: String = "",
    val toUid: String = "",
    val type: String = "", // MESSAGE, BOOKING
    val title: String = "",
    val body: String = "",
    val targetId: String = "",
    var read: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class ChatMessage(
    val id: String = "",
    val conversationId: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val text: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

data class Conversation(
    val id: String = "",
    val customerUid: String = "",
    val customerName: String = "",
    val providerUid: String = "",
    val providerName: String = "",
    val bookingId: String = "",
    val lastMessage: String = "",
    val lastMessageTimestamp: Long = System.currentTimeMillis(),
    val lastMessageSenderUid: String = "",
    val unreadCountCustomer: Int = 0,
    val unreadCountProvider: Int = 0
)

val malawiDistricts = listOf(
    "Blantyre", "Lilongwe", "Mzuzu", "Zomba", "Kasungu", 
    "Mangochi", "Salima", "Karonga", "Nkhotakota", "Thyolo"
)

val malawiLanguages = listOf("English", "Chichewa", "Tumbuka", "Yao", "Lomwe")
