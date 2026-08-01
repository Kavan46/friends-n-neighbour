package com.example.data

import com.example.model.AppNotification
import com.example.model.CartItem
import com.example.model.ChatMessage
import com.example.model.FoodItem
import com.example.model.NotificationType
import com.example.model.Order
import com.example.model.OrderStatus
import com.example.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

class Repository {

    // Sample Users
    val sampleUsers = listOf(
        User(
            id = "usr_1",
            name = "Ramesh Kumar",
            phone = "+91 98765 43210",
            village = "Rampur",
            district = "Jaipur",
            state = "Rajasthan",
            isSeller = true,
            storeName = "Ramesh Village Rasoi",
            isOnline = true,
            roleMode = com.example.model.UserRoleMode.BOTH,
            distanceKm = 0.5
        ),
        User(
            id = "usr_2",
            name = "Ananya Sharma",
            phone = "+91 98123 45678",
            village = "Rampur",
            district = "Jaipur",
            state = "Rajasthan",
            isSeller = false,
            isOnline = true,
            roleMode = com.example.model.UserRoleMode.BUYER,
            distanceKm = 1.2
        ),
        User(
            id = "usr_3",
            name = "Suresh Patel",
            phone = "+91 97654 32109",
            village = "Sundarpur",
            district = "Varanasi",
            state = "Uttar Pradesh",
            isSeller = true,
            storeName = "Sundarpur Sweets & Snacks",
            isOnline = false,
            roleMode = com.example.model.UserRoleMode.SELLER,
            distanceKm = 3.8
        ),
        User(
            id = "usr_4",
            name = "Priya Singh",
            phone = "+91 99887 76655",
            village = "Krishnanagar",
            district = "Pune",
            state = "Maharashtra",
            isSeller = false,
            isOnline = true,
            roleMode = com.example.model.UserRoleMode.BUYER,
            distanceKm = 4.5
        ),
        User(
            id = "usr_5",
            name = "Vikram Verma",
            phone = "+91 91234 56789",
            village = "Rampur",
            district = "Jaipur",
            state = "Rajasthan",
            isSeller = false,
            isOnline = false,
            roleMode = com.example.model.UserRoleMode.BUYER,
            distanceKm = 0.8
        ),
        User(
            id = "usr_6",
            name = "Sunita Devi",
            phone = "+91 93456 78901",
            village = "Sundarpur",
            district = "Varanasi",
            state = "Uttar Pradesh",
            isSeller = true,
            storeName = "Sunita Organic Foods",
            isOnline = true,
            roleMode = com.example.model.UserRoleMode.SELLER,
            distanceKm = 5.2
        )
    )

    // Current logged in user state
    private val _currentUser = MutableStateFlow(sampleUsers[0]) // Defaults to Ramesh (Seller)
    val currentUser: StateFlow<User> = _currentUser.asStateFlow()

    fun syncAllUserDataToFirestore() {
        sampleUsers.forEach { user ->
            FirestoreSyncManager.syncUserProfile(user)
        }
        _foodItems.value.forEach { food ->
            FirestoreSyncManager.syncFoodItem(food)
        }
        _orders.value.forEach { order ->
            FirestoreSyncManager.syncOrder(order)
        }
        _marketplaceItems.value.forEach { mItem ->
            FirestoreSyncManager.syncMarketplaceItem(mItem)
        }
    }

    suspend fun testAndSyncAllCollections(): FirestoreSyncManager.SyncResponse {
        return FirestoreSyncManager.testAndSyncAllCollections(
            users = sampleUsers,
            foodItems = _foodItems.value,
            orders = _orders.value,
            marketplaceItems = _marketplaceItems.value
        )
    }

    // Marketplace Items
    private val _marketplaceItems = MutableStateFlow<List<com.example.model.MarketplaceItem>>(
        listOf(
            com.example.model.MarketplaceItem(
                id = "mkt_1",
                userId = "usr_1",
                userName = "Ramesh Kumar",
                userPhone = "+91 9876543210",
                type = com.example.model.MarketplaceType.FOR_SALE,
                title = "50 Kg Organic Wheat Grain (Gehu)",
                description = "Freshly harvested organic wheat grain from my farm in Rampur. Cleaned and ready for flour mill.",
                priceOrOffer = "₹1,250",
                category = com.example.model.MarketplaceCategory.FARM_PRODUCE,
                imageUriOrUrl = "https://images.unsplash.com/photo-1574323347407-f5e1ad6d020b?w=500&auto=format&fit=crop",
                village = "Rampur",
                district = "Jaipur",
                state = "Rajasthan"
            ),
            com.example.model.MarketplaceItem(
                id = "mkt_2",
                userId = "usr_2",
                userName = "Sunita Devi",
                userPhone = "+91 9876543211",
                type = com.example.model.MarketplaceType.REQUEST,
                title = "Need 12ft Folding Aluminium Ladder",
                description = "Looking to borrow or rent an aluminum ladder for roof repair work in Rampur for 2 hours.",
                priceOrOffer = "Borrow / ₹50 Rent",
                category = com.example.model.MarketplaceCategory.TOOLS_EQUIPMENT,
                imageUriOrUrl = "https://images.unsplash.com/photo-1581092160607-ee22621dd758?w=500&auto=format&fit=crop",
                village = "Rampur",
                district = "Jaipur",
                state = "Rajasthan"
            ),
            com.example.model.MarketplaceItem(
                id = "mkt_3",
                userId = "usr_3",
                userName = "Priya Sharma",
                userPhone = "+91 9876543212",
                type = com.example.model.MarketplaceType.FOR_SALE,
                title = "Handcrafted Bamboo Storage Baskets (Set of 3)",
                description = "Handmade eco-friendly bamboo baskets woven by local artisans in Govindgarh.",
                priceOrOffer = "₹350",
                category = com.example.model.MarketplaceCategory.HOUSEHOLD,
                imageUriOrUrl = "https://images.unsplash.com/photo-1590736969955-71cc94801759?w=500&auto=format&fit=crop",
                village = "Govindgarh",
                district = "Jaipur",
                state = "Rajasthan"
            ),
            com.example.model.MarketplaceItem(
                id = "mkt_4",
                userId = "usr_4",
                userName = "Vikram Singh",
                userPhone = "+91 9876543213",
                type = com.example.model.MarketplaceType.REQUEST,
                title = "Looking for Secondhand Hero Bicycle",
                description = "Need a good condition bicycle for school student commuting in Rampur village.",
                priceOrOffer = "Will Pay ₹1,500",
                category = com.example.model.MarketplaceCategory.VEHICLES,
                imageUriOrUrl = "https://images.unsplash.com/photo-1485965120184-e220f721d03e?w=500&auto=format&fit=crop",
                village = "Rampur",
                district = "Jaipur",
                state = "Rajasthan"
            ),
            com.example.model.MarketplaceItem(
                id = "mkt_5",
                userId = "usr_5",
                userName = "Amit Patel",
                userPhone = "+91 9876543214",
                type = com.example.model.MarketplaceType.FOR_SALE,
                title = "Mahindra Tractor Field Plowing Service",
                description = "Professional tractor plowing and land levelling service available for farms across Jaipur district.",
                priceOrOffer = "₹800 / Hour",
                category = com.example.model.MarketplaceCategory.SERVICES,
                imageUriOrUrl = "https://images.unsplash.com/photo-1530267981608-bc70a27096ac?w=500&auto=format&fit=crop",
                village = "Amer",
                district = "Jaipur",
                state = "Rajasthan"
            )
        )
    )
    val marketplaceItems: StateFlow<List<com.example.model.MarketplaceItem>> = _marketplaceItems.asStateFlow()

    fun addMarketplaceItem(item: com.example.model.MarketplaceItem) {
        _marketplaceItems.value = listOf(item) + _marketplaceItems.value
        FirestoreSyncManager.syncMarketplaceItem(item)
    }

    fun deleteMarketplaceItem(itemId: String) {
        _marketplaceItems.value = _marketplaceItems.value.filterNot { it.id == itemId }
    }

    // Food Items
    private val _foodItems = MutableStateFlow<List<FoodItem>>(
        listOf(
            FoodItem(
                id = "food_1",
                sellerId = "usr_1",
                sellerName = "Ramesh Kumar",
                storeName = "Ramesh Village Rasoi",
                title = "Special Rajasthani Dal Baati Churma",
                description = "Authentic wood-cooked Dal Baati with pure ghee and sweet churma.",
                price = 180.0,
                category = "Meals",
                imageUrl = "https://images.unsplash.com/photo-1589301760014-d929f3979dbc?w=500&auto=format&fit=crop",
                rating = 4.9f,
                reviewCount = 18,
                reviews = listOf(
                    com.example.model.Review(
                        id = "rev_1",
                        foodItemId = "food_1",
                        userId = "usr_2",
                        userName = "Ananya Sharma",
                        rating = 5,
                        comment = "Best Dal Baati in Jaipur region! Ghee taste is so pure.",
                        timestamp = System.currentTimeMillis() - 86400000
                    ),
                    com.example.model.Review(
                        id = "rev_2",
                        foodItemId = "food_1",
                        userId = "usr_4",
                        userName = "Priya Singh",
                        rating = 5,
                        comment = "Fresh wood-fired flavor. Highly recommended!",
                        timestamp = System.currentTimeMillis() - 172800000
                    )
                )
            ),
            FoodItem(
                id = "food_2",
                sellerId = "usr_1",
                sellerName = "Ramesh Kumar",
                storeName = "Ramesh Village Rasoi",
                title = "Desi Kulhad Masala Chai",
                description = "Freshly brewed tea infused with cardamom, ginger, and spices.",
                price = 30.0,
                category = "Beverages",
                imageUrl = "https://images.unsplash.com/photo-1576092768241-dec231879fc3?w=500&auto=format&fit=crop",
                rating = 4.8f,
                reviewCount = 24
            ),
            FoodItem(
                id = "food_3",
                sellerId = "usr_3",
                sellerName = "Suresh Patel",
                storeName = "Sundarpur Sweets & Snacks",
                title = "Hot Samosa Chat (2 Pcs)",
                description = "Crispy samosas crushed with chickpea curry, sweet chutney & sev.",
                price = 60.0,
                category = "Snacks",
                imageUrl = "https://images.unsplash.com/photo-1601050690597-df0568f70950?w=500&auto=format&fit=crop",
                rating = 4.7f,
                reviewCount = 15
            ),
            FoodItem(
                id = "food_4",
                sellerId = "usr_3",
                sellerName = "Suresh Patel",
                storeName = "Sundarpur Sweets & Snacks",
                title = "Fresh Kesar Gulab Jamun",
                description = "Melt-in-mouth cottage cheese dumplings soaked in saffron syrup.",
                price = 90.0,
                category = "Sweets",
                imageUrl = "https://images.unsplash.com/photo-1626132647523-66f5bf380027?w=500&auto=format&fit=crop",
                rating = 4.9f,
                reviewCount = 30
            ),
            FoodItem(
                id = "food_5",
                sellerId = "usr_6",
                sellerName = "Sunita Devi",
                storeName = "Sunita Organic Foods",
                title = "Village Farm Fresh Butter Paneer",
                description = "Homemade cottage cheese cooked in creamy tomato & cashew curry.",
                price = 210.0,
                category = "Meals",
                imageUrl = "https://images.unsplash.com/photo-1631452180519-c014fe946bc7?w=500&auto=format&fit=crop",
                rating = 4.8f,
                reviewCount = 11
            )
        )
    )
    val foodItems: StateFlow<List<FoodItem>> = _foodItems.asStateFlow()

    // Cart Items
    private val _cart = MutableStateFlow<List<CartItem>>(emptyList())
    val cart: StateFlow<List<CartItem>> = _cart.asStateFlow()

    // Orders
    private val _orders = MutableStateFlow<List<Order>>(
        listOf(
            Order(
                id = "ORD-9021",
                buyerId = "usr_2",
                buyerName = "Ananya Sharma",
                buyerPhone = "+91 98123 45678",
                sellerId = "usr_1",
                storeName = "Ramesh Village Rasoi",
                items = listOf(
                    CartItem(
                        foodItem = FoodItem(
                            id = "food_1",
                            sellerId = "usr_1",
                            sellerName = "Ramesh Kumar",
                            storeName = "Ramesh Village Rasoi",
                            title = "Special Rajasthani Dal Baati Churma",
                            description = "",
                            price = 180.0,
                            category = "Meals"
                        ),
                        quantity = 2
                    )
                ),
                totalPrice = 360.0,
                status = OrderStatus.PENDING,
                createdAt = System.currentTimeMillis() - 300000,
                deliveryAddress = "House 14, Main Street",
                village = "Rampur",
                district = "Jaipur",
                state = "Rajasthan"
            ),
            Order(
                id = "ORD-8810",
                buyerId = "usr_2",
                buyerName = "Ananya Sharma",
                buyerPhone = "+91 98123 45678",
                sellerId = "usr_3",
                storeName = "Sundarpur Sweets & Snacks",
                items = listOf(
                    CartItem(
                        foodItem = FoodItem(
                            id = "food_4",
                            sellerId = "usr_3",
                            sellerName = "Suresh Patel",
                            storeName = "Sundarpur Sweets & Snacks",
                            title = "Fresh Kesar Gulab Jamun",
                            description = "",
                            price = 90.0,
                            category = "Sweets"
                        ),
                        quantity = 2
                    )
                ),
                totalPrice = 180.0,
                status = OrderStatus.DELIVERED,
                createdAt = System.currentTimeMillis() - 86400000,
                deliveryAddress = "House 14, Main Street",
                village = "Rampur",
                district = "Jaipur",
                state = "Rajasthan"
            )
        )
    )
    val orders: StateFlow<List<Order>> = _orders.asStateFlow()

    // Chat Messages
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                id = "msg_1",
                senderId = "usr_2",
                senderName = "Ananya Sharma",
                receiverId = "usr_1",
                message = "Hello Ramesh ji, please add extra chutney with the Dal Baati order!",
                timestamp = System.currentTimeMillis() - 250000,
                orderId = "ORD-9021",
                status = com.example.model.MessageStatus.READ
            ),
            ChatMessage(
                id = "msg_2",
                senderId = "usr_1",
                senderName = "Ramesh Kumar",
                receiverId = "usr_2",
                message = "Sure Ananya ji, preparing fresh hot food right now!",
                imageUrl = "https://images.unsplash.com/photo-1589301760014-d929f3979dbc?w=500&auto=format&fit=crop",
                timestamp = System.currentTimeMillis() - 180000,
                orderId = "ORD-9021",
                status = com.example.model.MessageStatus.READ
            ),
            ChatMessage(
                id = "msg_3",
                senderId = "usr_4",
                senderName = "Priya Singh",
                receiverId = "usr_2",
                message = "Hey Ananya! Are you coming to the village festival this Sunday?",
                timestamp = System.currentTimeMillis() - 3600000,
                status = com.example.model.MessageStatus.DELIVERED
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    // Current Active Seller Alert State
    private val _activeSellerAlertOrder = MutableStateFlow<Order?>(null)
    val activeSellerAlertOrder: StateFlow<Order?> = _activeSellerAlertOrder.asStateFlow()

    // App Notifications State Flow
    private val _notifications = MutableStateFlow<List<com.example.model.AppNotification>>(
        listOf(
            com.example.model.AppNotification(
                id = "notif_1",
                userId = "usr_1",
                title = "Order Status Updated",
                message = "Order ORD-9021 for Special Rajasthani Dal Baati Churma is now PREPARING.",
                type = com.example.model.NotificationType.ORDER_STATUS_CHANGED,
                timestamp = System.currentTimeMillis() - 1200000,
                isRead = false,
                relatedId = "ORD-9021"
            ),
            com.example.model.AppNotification(
                id = "notif_2",
                userId = "usr_1",
                title = "New Message from Ananya Sharma",
                message = "Hello Ramesh ji, please add extra chutney with the Dal Baati order!",
                type = com.example.model.NotificationType.NEW_MESSAGE,
                timestamp = System.currentTimeMillis() - 250000,
                isRead = true,
                relatedId = "usr_2"
            )
        )
    )
    val notifications: StateFlow<List<com.example.model.AppNotification>> = _notifications.asStateFlow()

    // Buyer Requests State Flow
    private val _buyerRequests = MutableStateFlow<List<com.example.model.BuyerRequest>>(
        listOf(
            com.example.model.BuyerRequest(
                id = "req_101",
                buyerId = "usr_2",
                buyerName = "Ananya Sharma",
                buyerPhone = "+91 98123 45678",
                buyerVillage = "Rampur",
                title = "Need 5 kg Fresh Homemade Pure Desi Ghee",
                description = "Looking for authentic cow milk desi ghee made at home in Rampur or nearby village.",
                category = "Farm Produce",
                priceOrOffer = "₹ 650 / kg",
                status = com.example.model.BuyerRequestStatus.PENDING,
                createdAt = System.currentTimeMillis() - 3600000
            ),
            com.example.model.BuyerRequest(
                id = "req_102",
                buyerId = "usr_1",
                buyerName = "Ramesh Kumar",
                buyerPhone = "+91 98765 43210",
                buyerVillage = "Rampur",
                title = "Emergency Tractor Water Pump Repair",
                description = "Need an experienced mechanic or farmer tool specialist to fix water pump.",
                category = "Services",
                priceOrOffer = "₹ 500",
                status = com.example.model.BuyerRequestStatus.ACCEPTED,
                acceptedBySellerId = "usr_3",
                acceptedBySellerName = "Suresh Patel",
                acceptedBySellerPhone = "+91 97654 32109",
                createdAt = System.currentTimeMillis() - 7200000
            )
        )
    )
    val buyerRequests: StateFlow<List<com.example.model.BuyerRequest>> = _buyerRequests.asStateFlow()

    fun createBuyerRequest(
        buyer: User,
        title: String,
        description: String,
        category: String,
        priceOrOffer: String
    ): com.example.model.BuyerRequest {
        val newReq = com.example.model.BuyerRequest(
            buyerId = buyer.id,
            buyerName = buyer.name,
            buyerPhone = buyer.phone,
            buyerVillage = buyer.village,
            title = title,
            description = description,
            category = category,
            priceOrOffer = priceOrOffer,
            status = com.example.model.BuyerRequestStatus.PENDING,
            createdAt = System.currentTimeMillis()
        )

        _buyerRequests.value = listOf(newReq) + _buyerRequests.value

        val mktCategory = try {
            com.example.model.MarketplaceCategory.valueOf(category.uppercase().replace(" ", "_"))
        } catch (e: Exception) {
            com.example.model.MarketplaceCategory.OTHER
        }
        val mktItem = com.example.model.MarketplaceItem(
            userId = buyer.id,
            userName = buyer.name,
            userPhone = buyer.phone,
            type = com.example.model.MarketplaceType.REQUEST,
            title = title,
            description = description,
            priceOrOffer = priceOrOffer,
            category = mktCategory,
            village = buyer.village,
            district = buyer.district,
            state = buyer.state
        )
        addMarketplaceItem(mktItem)

        // Broadcast notification to all sellers!
        val sellers = sampleUsers.filter { it.isSeller || it.roleMode == com.example.model.UserRoleMode.SELLER || it.roleMode == com.example.model.UserRoleMode.BOTH }
        sellers.forEach { seller ->
            addNotification(
                com.example.model.AppNotification(
                    userId = seller.id,
                    title = "📢 New Buyer Request from ${buyer.name}",
                    message = "${title}: '${description}' (Offer: ${priceOrOffer}). Tap to Accept & Chat!",
                    type = com.example.model.NotificationType.BUYER_REQUEST,
                    relatedId = newReq.id
                )
            )
        }

        // Notification for the buyer themselves
        addNotification(
            com.example.model.AppNotification(
                userId = buyer.id,
                title = "🚀 Request Shared to All Sellers!",
                message = "Your request '${title}' was broadcasted to all nearby sellers.",
                type = com.example.model.NotificationType.SYSTEM,
                relatedId = newReq.id
            )
        )

        FirestoreSyncManager.syncBuyerRequest(newReq)
        return newReq
    }

    fun acceptBuyerRequest(requestId: String, seller: User): com.example.model.BuyerRequest? {
        val currentReq = _buyerRequests.value.find { it.id == requestId } ?: return null
        val updatedReq = currentReq.copy(
            status = com.example.model.BuyerRequestStatus.ACCEPTED,
            acceptedBySellerId = seller.id,
            acceptedBySellerName = seller.name,
            acceptedBySellerPhone = seller.phone
        )

        _buyerRequests.value = _buyerRequests.value.map { if (it.id == requestId) updatedReq else it }

        // Send notification to the BUYER that their request was accepted!
        addNotification(
            com.example.model.AppNotification(
                userId = currentReq.buyerId,
                title = "🎉 Request Accepted by ${seller.name}!",
                message = "${seller.name} (${seller.storeName.ifBlank { seller.name }}) accepted your request '${currentReq.title}'. Click here to chat now!",
                type = com.example.model.NotificationType.BUYER_REQUEST,
                relatedId = currentReq.id
            )
        )

        // Send a direct chat message from seller to buyer
        sendChatMessage(
            receiverId = currentReq.buyerId,
            receiverName = currentReq.buyerName,
            text = "Hello ${currentReq.buyerName}! I accepted your request: '${currentReq.title}'. I can help provide this for you. Let's discuss details!"
        )

        FirestoreSyncManager.syncBuyerRequest(updatedReq)
        return updatedReq
    }

    fun addNotification(notification: com.example.model.AppNotification) {
        _notifications.value = listOf(notification) + _notifications.value
        FirestoreSyncManager.syncNotification(
            notifId = notification.id,
            userId = notification.userId,
            type = notification.type.name,
            message = notification.message
        )
    }

    fun markNotificationAsRead(notifId: String) {
        _notifications.value = _notifications.value.map {
            if (it.id == notifId) it.copy(isRead = true) else it
        }
    }

    fun markAllNotificationsAsRead(userId: String) {
        _notifications.value = _notifications.value.map {
            if (it.userId == userId || it.userId == "usr_1") it.copy(isRead = true) else it
        }
    }

    fun clearNotifications(userId: String) {
        _notifications.value = _notifications.value.filterNot { it.userId == userId || it.userId == "usr_1" }
    }

    fun switchUser(user: User) {
        _currentUser.value = user
    }

    fun addToCart(foodItem: FoodItem) {
        val currentCart = _cart.value.toMutableList()
        val existingIndex = currentCart.indexOfFirst { it.foodItem.id == foodItem.id }
        if (existingIndex >= 0) {
            val existing = currentCart[existingIndex]
            currentCart[existingIndex] = existing.copy(quantity = existing.quantity + 1)
        } else {
            currentCart.add(CartItem(foodItem = foodItem, quantity = 1))
        }
        _cart.value = currentCart
    }

    fun updateCartQuantity(foodId: String, delta: Int) {
        val currentCart = _cart.value.toMutableList()
        val index = currentCart.indexOfFirst { it.foodItem.id == foodId }
        if (index >= 0) {
            val item = currentCart[index]
            val newQty = item.quantity + delta
            if (newQty <= 0) {
                currentCart.removeAt(index)
            } else {
                currentCart[index] = item.copy(quantity = newQty)
            }
            _cart.value = currentCart
        }
    }

    fun clearCart() {
        _cart.value = emptyList()
    }

    fun placeOrder(
        deliveryAddress: String,
        onOrderCreated: (Order) -> Unit
    ): Order? {
        val cartItems = _cart.value
        if (cartItems.isEmpty()) return null

        val sellerId = cartItems.first().foodItem.sellerId
        val storeName = cartItems.first().foodItem.storeName
        val total = cartItems.sumOf { it.foodItem.price * it.quantity }
        val user = _currentUser.value

        val newOrder = Order(
            id = "ORD-${(1000..9999).random()}",
            buyerId = user.id,
            buyerName = user.name,
            buyerPhone = user.phone,
            sellerId = sellerId,
            storeName = storeName,
            items = cartItems,
            totalPrice = total,
            status = OrderStatus.PENDING,
            createdAt = System.currentTimeMillis(),
            deliveryAddress = deliveryAddress,
            village = user.village,
            district = user.district,
            state = user.state
        )

        _orders.value = listOf(newOrder) + _orders.value
        clearCart()

        // Trigger alert if current user is seller or alert is requested
        _activeSellerAlertOrder.value = newOrder

        // Create notification for the seller
        val sellerNotif = com.example.model.AppNotification(
            userId = sellerId,
            title = "New Food Order Received!",
            message = "New order ${newOrder.id} (₹${total.toInt()}) placed by ${user.name}.",
            type = com.example.model.NotificationType.NEW_ORDER,
            relatedId = newOrder.id
        )
        addNotification(sellerNotif)

        // Sync order to Firestore
        FirestoreSyncManager.syncOrder(newOrder)

        onOrderCreated(newOrder)
        return newOrder
    }

    fun updateOrderStatus(orderId: String, newStatus: OrderStatus) {
        var updatedTargetOrder: Order? = null
        val updatedList = _orders.value.map { order ->
            if (order.id == orderId) {
                val updatedOrder = order.copy(status = newStatus)
                FirestoreSyncManager.syncOrder(updatedOrder)
                updatedTargetOrder = updatedOrder
                updatedOrder
            } else order
        }
        _orders.value = updatedList

        updatedTargetOrder?.let { order ->
            val statusText = when (newStatus) {
                OrderStatus.PENDING -> "is pending confirmation"
                OrderStatus.PREPARING -> "is now PREPARING in the kitchen"
                OrderStatus.OUT_FOR_DELIVERY -> "is OUT FOR DELIVERY to your location"
                OrderStatus.DELIVERED -> "has been DELIVERED successfully! Enjoy your meal"
                OrderStatus.CANCELLED -> "has been CANCELLED"
            }
            val notif = com.example.model.AppNotification(
                userId = order.buyerId,
                title = "Order ${order.id} Status Changed",
                message = "Your order from ${order.storeName} $statusText.",
                type = com.example.model.NotificationType.ORDER_STATUS_CHANGED,
                relatedId = order.id
            )
            addNotification(notif)
        }
    }

    fun dismissSellerAlert() {
        _activeSellerAlertOrder.value = null
    }

    fun sendChatMessage(
        receiverId: String,
        receiverName: String,
        text: String,
        imageUrl: String? = null,
        orderId: String? = null
    ) {
        val user = _currentUser.value
        val message = ChatMessage(
            id = UUID.randomUUID().toString(),
            senderId = user.id,
            senderName = user.name,
            receiverId = receiverId,
            message = text,
            imageUrl = imageUrl,
            timestamp = System.currentTimeMillis(),
            orderId = orderId,
            status = com.example.model.MessageStatus.READ
        )
        _chatMessages.value = _chatMessages.value + message

        // Create notification for receiver
        val msgNotif = com.example.model.AppNotification(
            userId = receiverId,
            title = "New Message from ${user.name}",
            message = if (text.length > 60) text.take(57) + "..." else text,
            type = com.example.model.NotificationType.NEW_MESSAGE,
            relatedId = user.id
        )
        addNotification(msgNotif)

        // Sync chat message to Firestore
        FirestoreSyncManager.syncChatMessage(message)
    }

    fun markMessagesAsRead(senderId: String) {
        val userId = _currentUser.value.id
        val updated = _chatMessages.value.map { msg ->
            if (msg.senderId == senderId && msg.receiverId == userId && msg.status != com.example.model.MessageStatus.READ) {
                msg.copy(status = com.example.model.MessageStatus.READ)
            } else msg
        }
        _chatMessages.value = updated
    }

    fun deleteConversation(partnerId: String) {
        val userId = _currentUser.value.id
        _chatMessages.value = _chatMessages.value.filterNot { msg ->
            (msg.senderId == partnerId && msg.receiverId == userId) ||
            (msg.senderId == userId && msg.receiverId == partnerId)
        }
    }

    fun addReviewToFoodItem(foodId: String, rating: Int, comment: String) {
        val user = _currentUser.value
        val newReview = com.example.model.Review(
            id = UUID.randomUUID().toString(),
            foodItemId = foodId,
            userId = user.id,
            userName = user.name,
            rating = rating,
            comment = comment,
            timestamp = System.currentTimeMillis()
        )

        val updatedItems = _foodItems.value.map { item ->
            if (item.id == foodId) {
                val newReviews = item.reviews + newReview
                val newRating = newReviews.map { it.rating }.average().toFloat()
                val updatedFood = item.copy(
                    reviews = newReviews,
                    reviewCount = item.reviewCount + 1,
                    rating = (newRating * 10).toInt() / 10f
                )
                FirestoreSyncManager.syncFoodItem(updatedFood)
                updatedFood
            } else item
        }
        _foodItems.value = updatedItems
    }

    fun submitOrderReview(orderId: String, rating: Int, comment: String) {
        val updatedOrders = _orders.value.map { order ->
            if (order.id == orderId) {
                val updatedOrder = order.copy(
                    isReviewed = true,
                    rating = rating,
                    reviewComment = comment
                )
                FirestoreSyncManager.syncOrder(updatedOrder)
                // Add review to each food item in the order
                order.items.forEach { cartItem ->
                    addReviewToFoodItem(cartItem.foodItem.id, rating, comment)
                }
                updatedOrder
            } else order
        }
        _orders.value = updatedOrders

        val reviewedOrder = updatedOrders.find { it.id == orderId }
        addNotification(
            AppNotification(
                userId = _currentUser.value.id,
                title = "⭐ Review Posted",
                message = "Thank you! Your $rating★ rating for order #$orderId (${reviewedOrder?.storeName ?: "Store"}) has been saved.",
                type = NotificationType.SYSTEM,
                relatedId = orderId
            )
        )
    }

    fun updateUserProfile(
        name: String,
        village: String,
        language: String,
        state: String,
        district: String,
        isSeller: Boolean,
        storeName: String,
        phone: String = _currentUser.value.phone
    ) {
        val updated = _currentUser.value.copy(
            name = name,
            village = village,
            language = language,
            state = state,
            district = district,
            isSeller = isSeller,
            storeName = storeName,
            phone = phone
        )
        _currentUser.value = updated
        // Sync profile to Firestore
        FirestoreSyncManager.syncUserProfile(updated)
    }

    fun loginWithGoogle(
        email: String,
        name: String,
        googleId: String
    ) {
        val user = _currentUser.value.copy(
            email = email,
            name = name,
            googleId = googleId
        )
        _currentUser.value = user
        // Sync profile to Firestore
        FirestoreSyncManager.syncUserProfile(user)
    }

    fun switchCurrentUser(userId: String) {
        sampleUsers.find { it.id == userId }?.let { found ->
            _currentUser.value = found
        }
    }

    fun toggleUserOnlineStatus() {
        val current = _currentUser.value
        val updated = current.copy(isOnline = !current.isOnline)
        _currentUser.value = updated
        FirestoreSyncManager.syncUserProfile(updated)
    }

    fun updateUserRoleMode(roleMode: com.example.model.UserRoleMode) {
        val current = _currentUser.value
        val isSeller = roleMode == com.example.model.UserRoleMode.SELLER || roleMode == com.example.model.UserRoleMode.BOTH
        val updated = current.copy(
            roleMode = roleMode,
            isSeller = isSeller
        )
        _currentUser.value = updated
        FirestoreSyncManager.syncUserProfile(updated)
    }

    fun updateUserAvatar(avatarUrl: String) {
        val current = _currentUser.value
        val updated = current.copy(avatarUrl = avatarUrl)
        _currentUser.value = updated
        FirestoreSyncManager.syncUserProfile(updated)
    }

    fun updatePhoneNumber(newPhone: String) {
        val current = _currentUser.value
        val updated = current.copy(phone = newPhone)
        _currentUser.value = updated
        FirestoreSyncManager.syncUserProfile(updated)
    }

    fun unlinkGoogleAccount() {
        val current = _currentUser.value
        val updated = current.copy(email = "", googleId = "")
        _currentUser.value = updated
        FirestoreSyncManager.syncUserProfile(updated)
    }

    fun addFoodItem(foodItem: FoodItem) {
        _foodItems.value = listOf(foodItem) + _foodItems.value
        FirestoreSyncManager.syncFoodItem(foodItem)
    }

    init {
        syncAllUserDataToFirestore()
    }
}

