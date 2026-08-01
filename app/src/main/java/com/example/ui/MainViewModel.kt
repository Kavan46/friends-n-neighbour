package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FirestoreSyncManager
import com.example.data.Repository
import com.example.model.CartItem
import com.example.model.ChatMessage
import com.example.model.FoodItem
import com.example.model.Order
import com.example.model.OrderStatus
import com.example.model.User
import com.example.utils.SoundManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    val repository = Repository()
    val soundManager = SoundManager(application)

    // Repository Flows
    val currentUser: StateFlow<User> = repository.currentUser
    val foodItems: StateFlow<List<FoodItem>> = repository.foodItems
    val cart: StateFlow<List<CartItem>> = repository.cart
    val orders: StateFlow<List<Order>> = repository.orders
    val chatMessages: StateFlow<List<ChatMessage>> = repository.chatMessages
    val activeSellerAlertOrder: StateFlow<Order?> = repository.activeSellerAlertOrder
    val notifications: StateFlow<List<com.example.model.AppNotification>> = repository.notifications

    // In-App Notification Banner State
    private val _latestBannerNotification = MutableStateFlow<com.example.model.AppNotification?>(null)
    val latestBannerNotification: StateFlow<com.example.model.AppNotification?> = _latestBannerNotification.asStateFlow()

    // Notification Dialog Visible State
    private val _showNotificationCenter = MutableStateFlow(false)
    val showNotificationCenter: StateFlow<Boolean> = _showNotificationCenter.asStateFlow()

    // Marketplace State
    val marketplaceItems: StateFlow<List<com.example.model.MarketplaceItem>> = repository.marketplaceItems

    // Buyer Requests State
    val buyerRequests: StateFlow<List<com.example.model.BuyerRequest>> = repository.buyerRequests

    fun addMarketplaceItem(item: com.example.model.MarketplaceItem) {
        repository.addMarketplaceItem(item)
        val notif = com.example.model.AppNotification(
            userId = currentUser.value.id,
            title = if (item.type == com.example.model.MarketplaceType.FOR_SALE) "🛍️ Item Listed in Marketplace" else "📢 Neighbor Request Posted",
            message = "'${item.title}' has been published and synced with neighbours!",
            type = com.example.model.NotificationType.SYSTEM
        )
        repository.addNotification(notif)
        triggerInAppNotificationBanner(notif)
    }

    fun deleteMarketplaceItem(itemId: String) {
        repository.deleteMarketplaceItem(itemId)
    }
    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    fun refreshHomeFeed() {
        viewModelScope.launch {
            _isRefreshing.value = true
            kotlinx.coroutines.delay(1200)
            _isRefreshing.value = false
            val refreshNotif = com.example.model.AppNotification(
                userId = currentUser.value.id,
                title = "🔄 Home Feed Refreshed",
                message = "Updated latest home rasoi menu & nearby neighbor listings.",
                type = com.example.model.NotificationType.SYSTEM
            )
            repository.addNotification(refreshNotif)
            triggerInAppNotificationBanner(refreshNotif)
        }
    }

    private val _selectedFoodCategory = MutableStateFlow("All")
    val selectedFoodCategory: StateFlow<String> = _selectedFoodCategory.asStateFlow()

    private val _searchFoodQuery = MutableStateFlow("")
    val searchFoodQuery: StateFlow<String> = _searchFoodQuery.asStateFlow()

    private val _searchFriendQuery = MutableStateFlow("")
    val searchFriendQuery: StateFlow<String> = _searchFriendQuery.asStateFlow()

    private val _selectedVillageFilter = MutableStateFlow("All Villages")
    val selectedVillageFilter: StateFlow<String> = _selectedVillageFilter.asStateFlow()

    private val _selectedDistrictFilter = MutableStateFlow("All Districts")
    val selectedDistrictFilter: StateFlow<String> = _selectedDistrictFilter.asStateFlow()

    private val _selectedStateFilter = MutableStateFlow("All States")
    val selectedStateFilter: StateFlow<String> = _selectedStateFilter.asStateFlow()

    private val _activeChatPartner = MutableStateFlow<User?>(null)
    val activeChatPartner: StateFlow<User?> = _activeChatPartner.asStateFlow()

    // Alert Sound Status
    private val _alertRemainingSeconds = MutableStateFlow(10)
    val alertRemainingSeconds: StateFlow<Int> = _alertRemainingSeconds.asStateFlow()

    private val _isAlertPlaying = MutableStateFlow(false)
    val isAlertPlaying: StateFlow<Boolean> = _isAlertPlaying.asStateFlow()

    // Theme State
    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    // Firestore Sync Status
    val firestoreSyncStatus: StateFlow<String> = FirestoreSyncManager.lastSyncStatus

    fun toggleDarkMode() {
        _isDarkMode.value = !_isDarkMode.value
    }

    fun setDarkMode(enabled: Boolean) {
        _isDarkMode.value = enabled
    }

    // Navigation Tab State
    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    // Onboarding State
    private val _isOnboardingCompleted = MutableStateFlow(false)
    val isOnboardingCompleted: StateFlow<Boolean> = _isOnboardingCompleted.asStateFlow()

    fun completeOnboarding() {
        _isOnboardingCompleted.value = true
    }

    fun resetOnboarding() {
        _isOnboardingCompleted.value = false
    }

    // Permission States
    private val _cameraPermissionGranted = MutableStateFlow(false)
    val cameraPermissionGranted: StateFlow<Boolean> = _cameraPermissionGranted.asStateFlow()

    private val _mediaPermissionGranted = MutableStateFlow(false)
    val mediaPermissionGranted: StateFlow<Boolean> = _mediaPermissionGranted.asStateFlow()

    private val _locationPermissionGranted = MutableStateFlow(false)
    val locationPermissionGranted: StateFlow<Boolean> = _locationPermissionGranted.asStateFlow()

    private val _notificationPermissionGranted = MutableStateFlow(true)
    val notificationPermissionGranted: StateFlow<Boolean> = _notificationPermissionGranted.asStateFlow()

    fun setSelectedTab(tabIndex: Int) {
        _selectedTab.value = tabIndex
    }

    fun requestPermission(permissionType: String) {
        when (permissionType) {
            "CAMERA" -> _cameraPermissionGranted.value = true
            "MEDIA" -> _mediaPermissionGranted.value = true
            "LOCATION" -> _locationPermissionGranted.value = true
            "NOTIFICATION" -> _notificationPermissionGranted.value = true
        }
        val user = currentUser.value
        FirestoreSyncManager.syncPermissions(
            userId = if (user.email.isNotBlank()) user.email else user.id,
            camera = _cameraPermissionGranted.value,
            media = _mediaPermissionGranted.value,
            location = _locationPermissionGranted.value,
            notifications = _notificationPermissionGranted.value
        )
    }

    fun updateFirestoreConfig(projectId: String, apiKey: String) {
        FirestoreSyncManager.updateConfig(projectId, apiKey)
    }

    fun syncAllUserDataToFirestore() {
        viewModelScope.launch {
            val response = repository.testAndSyncAllCollections()
            val notif = com.example.model.AppNotification(
                userId = currentUser.value.id,
                title = if (response.isSuccess) "🔥 Firestore Data Synced" else "⚠️ Firestore Sync Alert",
                message = response.message,
                type = com.example.model.NotificationType.SYSTEM
            )
            repository.addNotification(notif)
            triggerInAppNotificationBanner(notif)
        }
    }

    fun switchUser(user: com.example.model.User) {
        repository.switchCurrentUser(user.id)
    }

    fun toggleUserOnlineStatus() {
        repository.toggleUserOnlineStatus()
    }

    fun updateUserRoleMode(roleMode: com.example.model.UserRoleMode) {
        repository.updateUserRoleMode(roleMode)
    }

    fun updateUserAvatar(avatarUrl: String) {
        repository.updateUserAvatar(avatarUrl)
    }

    fun updatePhoneNumber(newPhone: String) {
        repository.updatePhoneNumber(newPhone)
    }

    fun unlinkGoogleAccount() {
        repository.unlinkGoogleAccount()
    }

    fun openChatWithUserAndNavigate(userId: String, userName: String) {
        openChatWithUser(userId, userName)
        _selectedTab.value = 3 // Navigate to Friend Chat tab
    }

    fun submitBuyerRequest(title: String, description: String, category: String, priceOrOffer: String) {
        val newReq = repository.createBuyerRequest(currentUser.value, title, description, category, priceOrOffer)
        val notif = com.example.model.AppNotification(
            userId = currentUser.value.id,
            title = "📢 Buyer Request Sent",
            message = "Your request '${newReq.title}' has been shared with all nearby sellers!",
            type = com.example.model.NotificationType.BUYER_REQUEST,
            relatedId = newReq.id
        )
        triggerInAppNotificationBanner(notif)
    }

    fun acceptBuyerRequest(requestId: String) {
        val acceptedReq = repository.acceptBuyerRequest(requestId, currentUser.value)
        if (acceptedReq != null) {
            val notif = com.example.model.AppNotification(
                userId = currentUser.value.id,
                title = "🤝 Request Accepted!",
                message = "You accepted request '${acceptedReq.title}'. Opening chat with ${acceptedReq.buyerName}...",
                type = com.example.model.NotificationType.BUYER_REQUEST,
                relatedId = acceptedReq.id
            )
            triggerInAppNotificationBanner(notif)
            openChatWithUserAndNavigate(acceptedReq.buyerId, acceptedReq.buyerName)
        }
    }

    fun setSelectedFoodCategory(category: String) {
        _selectedFoodCategory.value = category
    }

    fun setSearchFoodQuery(query: String) {
        _searchFoodQuery.value = query
    }

    fun setSearchFriendQuery(query: String) {
        _searchFriendQuery.value = query
    }

    fun setSelectedVillageFilter(village: String) {
        _selectedVillageFilter.value = village
    }

    fun setSelectedDistrictFilter(district: String) {
        _selectedDistrictFilter.value = district
    }

    fun setSelectedStateFilter(state: String) {
        _selectedStateFilter.value = state
    }

    fun selectChatPartner(user: User?) {
        _activeChatPartner.value = user
    }

    fun deleteConversation(partnerId: String) {
        repository.deleteConversation(partnerId)
        if (_activeChatPartner.value?.id == partnerId) {
            _activeChatPartner.value = null
        }
    }

    fun addToCart(foodItem: FoodItem) {
        repository.addToCart(foodItem)
    }

    fun updateCartQuantity(foodId: String, delta: Int) {
        repository.updateCartQuantity(foodId, delta)
    }

    fun clearCart() {
        repository.clearCart()
    }

    fun placeOrder(deliveryAddress: String) {
        val createdOrder = repository.placeOrder(deliveryAddress) { order ->
            // Trigger 10-second alert sound for the seller order purchase event!
            triggerSellerOrderAlertSound(order)
        }
    }

    fun triggerSellerOrderAlertSound(order: Order? = null) {
        _isAlertPlaying.value = true
        _alertRemainingSeconds.value = 10

        soundManager.playContinuousSellerAlert(
            durationMs = 10000L,
            onProgress = { secondsLeft ->
                _alertRemainingSeconds.value = secondsLeft
            },
            onFinished = {
                _isAlertPlaying.value = false
            }
        )
    }

    fun stopSellerAlertSound() {
        soundManager.stopAlertSound()
        _isAlertPlaying.value = false
        repository.dismissSellerAlert()
    }

    fun setShowNotificationCenter(show: Boolean) {
        _showNotificationCenter.value = show
    }

    fun dismissBannerNotification() {
        _latestBannerNotification.value = null
    }

    fun triggerInAppNotificationBanner(notification: com.example.model.AppNotification) {
        _latestBannerNotification.value = notification
        soundManager.playNotificationBeep()
        viewModelScope.launch {
            delay(4500L)
            if (_latestBannerNotification.value?.id == notification.id) {
                _latestBannerNotification.value = null
            }
        }
    }

    fun markNotificationAsRead(notifId: String) {
        repository.markNotificationAsRead(notifId)
    }

    fun markAllNotificationsAsRead() {
        repository.markAllNotificationsAsRead(currentUser.value.id)
    }

    fun clearNotifications() {
        repository.clearNotifications(currentUser.value.id)
    }

    fun simulateTestNotification(type: com.example.model.NotificationType = com.example.model.NotificationType.ORDER_STATUS_CHANGED) {
        val notif = when (type) {
            com.example.model.NotificationType.NEW_MESSAGE -> com.example.model.AppNotification(
                userId = currentUser.value.id,
                title = "New Message from Ananya Sharma",
                message = "Namaste! Is the Dal Baati order ready for pickup?",
                type = com.example.model.NotificationType.NEW_MESSAGE,
                relatedId = "usr_2"
            )
            com.example.model.NotificationType.ORDER_STATUS_CHANGED -> com.example.model.AppNotification(
                userId = currentUser.value.id,
                title = "Order ORD-9021 Update",
                message = "Your food order from Ramesh Village Rasoi is now OUT FOR DELIVERY!",
                type = com.example.model.NotificationType.ORDER_STATUS_CHANGED,
                relatedId = "ORD-9021"
            )
            com.example.model.NotificationType.NEW_ORDER -> com.example.model.AppNotification(
                userId = currentUser.value.id,
                title = "New Order Received!",
                message = "Order ORD-9921 (₹210) placed by Vikram Verma from Rampur.",
                type = com.example.model.NotificationType.NEW_ORDER,
                relatedId = "ORD-9921"
            )
            com.example.model.NotificationType.BUYER_REQUEST -> com.example.model.AppNotification(
                userId = currentUser.value.id,
                title = "📢 New Request: Need 5kg Pure Ghee",
                message = "Ananya Sharma from Rampur village requested 5kg Pure Desi Ghee (Offer: ₹650/kg). Tap to Accept & Chat!",
                type = com.example.model.NotificationType.BUYER_REQUEST,
                relatedId = "req_101"
            )
            com.example.model.NotificationType.SYSTEM -> com.example.model.AppNotification(
                userId = currentUser.value.id,
                title = "Village Market Update",
                message = "3 new home-cooked food items added near Rampur village today!",
                type = com.example.model.NotificationType.SYSTEM
            )
        }
        repository.addNotification(notif)
        triggerInAppNotificationBanner(notif)
    }

    fun updateOrderStatus(orderId: String, newStatus: OrderStatus) {
        repository.updateOrderStatus(orderId, newStatus)
        val statusText = when (newStatus) {
            OrderStatus.PENDING -> "is pending confirmation"
            OrderStatus.PREPARING -> "is now PREPARING"
            OrderStatus.OUT_FOR_DELIVERY -> "is OUT FOR DELIVERY"
            OrderStatus.DELIVERED -> "has been DELIVERED"
            OrderStatus.CANCELLED -> "has been CANCELLED"
        }
        val notif = com.example.model.AppNotification(
            userId = currentUser.value.id,
            title = "Order $orderId Updated",
            message = "Food order status changed: $statusText.",
            type = com.example.model.NotificationType.ORDER_STATUS_CHANGED,
            relatedId = orderId
        )
        triggerInAppNotificationBanner(notif)
    }

    fun sendChatMessage(
        receiverId: String,
        receiverName: String,
        text: String,
        imageUrl: String? = null,
        orderId: String? = null
    ) {
        repository.sendChatMessage(receiverId, receiverName, text, imageUrl, orderId)

        // Schedule simulated reply for testing real-time message notification
        viewModelScope.launch {
            delay(2500L)
            val replyText = when {
                text.contains("hello", ignoreCase = true) || text.contains("namaste", ignoreCase = true) -> "Namaste ${currentUser.value.name}! Happy to connect with you."
                text.contains("food", ignoreCase = true) || text.contains("order", ignoreCase = true) -> "Yes, fresh hot food is being prepared with pure village ingredients!"
                else -> "Received your message! I will update you shortly."
            }
            
            val replyMsg = ChatMessage(
                id = java.util.UUID.randomUUID().toString(),
                senderId = receiverId,
                senderName = receiverName,
                receiverId = currentUser.value.id,
                message = replyText,
                timestamp = System.currentTimeMillis()
            )
            // Add message directly to repository state for current user view
            repository.sendChatMessage(
                receiverId = currentUser.value.id,
                receiverName = currentUser.value.name,
                text = replyText,
                orderId = orderId
            )

            // Trigger notification banner
            val notif = com.example.model.AppNotification(
                userId = currentUser.value.id,
                title = "New Message from $receiverName",
                message = replyText,
                type = com.example.model.NotificationType.NEW_MESSAGE,
                relatedId = receiverId
            )
            repository.addNotification(notif)
            triggerInAppNotificationBanner(notif)
        }
    }

    fun markMessagesAsRead(senderId: String) {
        repository.markMessagesAsRead(senderId)
    }

    fun addReviewToFoodItem(foodId: String, rating: Int, comment: String) {
        repository.addReviewToFoodItem(foodId, rating, comment)
    }

    fun submitOrderReview(orderId: String, rating: Int, comment: String) {
        repository.submitOrderReview(orderId, rating, comment)
    }

    fun updateUserProfile(
        name: String,
        village: String,
        language: String,
        state: String,
        district: String,
        isSeller: Boolean = currentUser.value.isSeller,
        storeName: String = currentUser.value.storeName,
        phone: String = currentUser.value.phone
    ) {
        repository.updateUserProfile(
            name = name,
            village = village,
            language = language,
            state = state,
            district = district,
            isSeller = isSeller,
            storeName = storeName,
            phone = phone
        )
    }

    fun loginWithGoogle(
        email: String,
        name: String,
        googleId: String
    ) {
        repository.loginWithGoogle(email, name, googleId)
    }

    fun openChatWithUser(userId: String, userName: String) {
        val partner = repository.sampleUsers.find { it.id == userId }
            ?: User(
                id = userId,
                name = userName,
                phone = "+91 90000 00000",
                village = currentUser.value.village,
                district = currentUser.value.district,
                state = currentUser.value.state
            )
        selectChatPartner(partner)
    }

    fun addNewFoodItem(
        title: String,
        description: String,
        price: Double,
        category: String,
        imageUrl: String
    ) {

        val user = currentUser.value
        val newItem = FoodItem(
            id = "food_${System.currentTimeMillis()}",
            sellerId = user.id,
            sellerName = user.name,
            storeName = if (user.storeName.isNotBlank()) user.storeName else "${user.name}'s Kitchen",
            title = title,
            description = description,
            price = price,
            category = category,
            imageUrl = if (imageUrl.isNotBlank()) imageUrl else "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=500&auto=format&fit=crop"
        )
        repository.addFoodItem(newItem)
    }

    override fun onCleared() {
        super.onCleared()
        soundManager.release()
    }
}
