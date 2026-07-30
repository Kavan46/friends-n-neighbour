package com.example.model

enum class UserRoleMode {
    BUYER,
    SELLER,
    BOTH
}

enum class MessageStatus {
    SENT,
    DELIVERED,
    READ
}

data class Review(
    val id: String,
    val foodItemId: String,
    val userId: String,
    val userName: String,
    val rating: Int,
    val comment: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class User(
    val id: String,
    val name: String,
    val phone: String,
    val village: String,
    val district: String,
    val state: String,
    val language: String = "Hindi",
    val email: String = "",
    val avatarUrl: String = "",
    val isSeller: Boolean = false,
    val storeName: String = "",
    val googleId: String = "",
    val isOnline: Boolean = true,
    val roleMode: UserRoleMode = UserRoleMode.BOTH,
    val distanceKm: Double = 1.2
)

data class FoodItem(
    val id: String,
    val sellerId: String,
    val sellerName: String,
    val storeName: String,
    val title: String,
    val description: String,
    val price: Double,
    val category: String,
    val imageUrl: String = "",
    val isAvailable: Boolean = true,
    val rating: Float = 4.8f,
    val reviewCount: Int = 12,
    val reviews: List<Review> = emptyList(),
    val village: String = "Rampur",
    val district: String = "Jaipur",
    val state: String = "Rajasthan"
)

data class CartItem(
    val foodItem: FoodItem,
    var quantity: Int = 1,
    var specialInstructions: String = ""
)

enum class OrderStatus {
    PENDING,
    PREPARING,
    OUT_FOR_DELIVERY,
    DELIVERED,
    CANCELLED
}

data class Order(
    val id: String,
    val buyerId: String,
    val buyerName: String,
    val buyerPhone: String,
    val sellerId: String,
    val storeName: String,
    val items: List<CartItem>,
    val totalPrice: Double,
    val status: OrderStatus = OrderStatus.PENDING,
    val createdAt: Long = System.currentTimeMillis(),
    val deliveryAddress: String,
    val village: String,
    val district: String,
    val state: String,
    val isReviewed: Boolean = false,
    val rating: Int? = null,
    val reviewComment: String? = null
)

data class ChatMessage(
    val id: String,
    val senderId: String,
    val senderName: String,
    val receiverId: String,
    val message: String,
    val imageUrl: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val orderId: String? = null,
    val status: MessageStatus = MessageStatus.READ
)

enum class NotificationType {
    NEW_MESSAGE,
    ORDER_STATUS_CHANGED,
    NEW_ORDER,
    BUYER_REQUEST,
    SYSTEM
}

enum class BuyerRequestStatus {
    PENDING,
    ACCEPTED,
    COMPLETED,
    CANCELLED
}

data class BuyerRequest(
    val id: String = java.util.UUID.randomUUID().toString(),
    val buyerId: String,
    val buyerName: String,
    val buyerPhone: String,
    val buyerVillage: String = "Rampur",
    val title: String,
    val description: String,
    val category: String = "General",
    val priceOrOffer: String = "Open Offer",
    val status: BuyerRequestStatus = BuyerRequestStatus.PENDING,
    val acceptedBySellerId: String? = null,
    val acceptedBySellerName: String? = null,
    val acceptedBySellerPhone: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

data class AppNotification(
    val id: String = java.util.UUID.randomUUID().toString(),
    val userId: String,
    val title: String,
    val message: String,
    val type: NotificationType,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val relatedId: String? = null
)

enum class MarketplaceType {
    FOR_SALE,
    REQUEST
}

enum class MarketplaceCategory(val displayName: String, val emoji: String) {
    FARM_PRODUCE("Farm Produce", "🌾"),
    TOOLS_EQUIPMENT("Tools & Equipment", "🚜"),
    HOUSEHOLD("Household Items", "🛋️"),
    VEHICLES("Vehicles & Transport", "🚲"),
    SERVICES("Labor & Services", "🛠️"),
    OTHER("Other", "📦")
}

data class MarketplaceItem(
    val id: String = java.util.UUID.randomUUID().toString(),
    val userId: String,
    val userName: String,
    val userPhone: String,
    val type: MarketplaceType,
    val title: String,
    val description: String,
    val priceOrOffer: String,
    val category: MarketplaceCategory,
    val imageUriOrUrl: String = "",
    val village: String = "Rampur",
    val district: String = "Jaipur",
    val state: String = "Rajasthan",
    val status: String = "ACTIVE",
    val createdAt: Long = System.currentTimeMillis()
)


