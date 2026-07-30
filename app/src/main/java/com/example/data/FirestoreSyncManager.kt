package com.example.data

import android.util.Log
import com.example.model.ChatMessage
import com.example.model.FoodItem
import com.example.model.Order
import com.example.model.User
import com.google.gson.JsonObject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

object FirestoreSyncManager {

    private const val TAG = "FirestoreSyncManager"
    
    // Project ID from user's Firebase Console URL: kms---friends-neighbour
    var projectId: String = "kms---friends-neighbour"
    var apiKey: String = "AIzaSyDTJ1vaYN7i3ftffWophxwkzErHW1liHzI"

    private fun getBaseUrl(): String = "https://firestore.googleapis.com/v1/projects/$projectId/databases/(default)/documents"

    private val scope = CoroutineScope(Dispatchers.IO)

    private val _lastSyncStatus = MutableStateFlow<String>("Ready to sync with Cloud Firestore ('$projectId')")
    val lastSyncStatus: StateFlow<String> = _lastSyncStatus.asStateFlow()

    data class SyncResponse(val isSuccess: Boolean, val statusCode: Int, val message: String)

    fun updateConfig(newProjectId: String, newApiKey: String) {
        if (newProjectId.isNotBlank()) projectId = newProjectId.trim()
        if (newApiKey.isNotBlank()) apiKey = newApiKey.trim()
        _lastSyncStatus.value = "Updated config: Project ID '$projectId'"
    }

    fun syncUserProfile(user: User) {
        scope.launch {
            try {
                val docId = if (user.email.contains("@")) user.email.replace(".", "_") else user.id
                val urlString = "${getBaseUrl()}/users/$docId?key=$apiKey"

                val fieldsJson = JsonObject().apply {
                    add("id", createStringField(user.id))
                    add("name", createStringField(user.name))
                    add("email", createStringField(user.email))
                    add("phone", createStringField(user.phone))
                    add("village", createStringField(user.village))
                    add("district", createStringField(user.district))
                    add("state", createStringField(user.state))
                    add("language", createStringField(user.language))
                    add("isSeller", createBooleanField(user.isSeller))
                    add("storeName", createStringField(user.storeName))
                    add("googleId", createStringField(user.googleId))
                    add("isOnline", createBooleanField(user.isOnline))
                    add("roleMode", createStringField(user.roleMode.name))
                    add("distanceKm", createNumberField(user.distanceKm))
                    add("avatarUrl", createStringField(user.avatarUrl))
                    add("updatedAt", createIntegerField(System.currentTimeMillis()))
                }

                val body = JsonObject().apply {
                    add("fields", fieldsJson)
                }

                val response = sendHttpPatch(urlString, body.toString())
                if (response.isSuccess) {
                    _lastSyncStatus.value = "✅ User '${user.name}' synced to Firestore ('users/$docId')"
                } else {
                    _lastSyncStatus.value = "⚠️ User sync failed (${response.statusCode}): ${response.message}"
                }
                Log.d(TAG, "syncUserProfile result: ${response.statusCode} - ${response.message} for $docId")
            } catch (e: Exception) {
                Log.e(TAG, "Error syncing user profile to Firestore", e)
                _lastSyncStatus.value = "❌ Exception syncing user profile: ${e.localizedMessage}"
            }
        }
    }

    fun syncOrder(order: Order) {
        scope.launch {
            try {
                val urlString = "${getBaseUrl()}/orders/${order.id}?key=$apiKey"

                val fieldsJson = JsonObject().apply {
                    add("id", createStringField(order.id))
                    add("buyerId", createStringField(order.buyerId))
                    add("buyerName", createStringField(order.buyerName))
                    add("buyerPhone", createStringField(order.buyerPhone))
                    add("sellerId", createStringField(order.sellerId))
                    add("storeName", createStringField(order.storeName))
                    add("totalPrice", createNumberField(order.totalPrice))
                    add("status", createStringField(order.status.name))
                    add("deliveryAddress", createStringField(order.deliveryAddress))
                    add("village", createStringField(order.village))
                    add("district", createStringField(order.district))
                    add("state", createStringField(order.state))
                    add("createdAt", createIntegerField(order.createdAt))
                }

                val body = JsonObject().apply {
                    add("fields", fieldsJson)
                }

                val response = sendHttpPatch(urlString, body.toString())
                Log.d(TAG, "syncOrder result: ${response.statusCode} for ${order.id}")
            } catch (e: Exception) {
                Log.e(TAG, "Error syncing order to Firestore", e)
            }
        }
    }

    fun syncFoodItem(foodItem: FoodItem) {
        scope.launch {
            try {
                val urlString = "${getBaseUrl()}/food_items/${foodItem.id}?key=$apiKey"

                val fieldsJson = JsonObject().apply {
                    add("id", createStringField(foodItem.id))
                    add("sellerId", createStringField(foodItem.sellerId))
                    add("sellerName", createStringField(foodItem.sellerName))
                    add("storeName", createStringField(foodItem.storeName))
                    add("title", createStringField(foodItem.title))
                    add("description", createStringField(foodItem.description))
                    add("price", createNumberField(foodItem.price))
                    add("category", createStringField(foodItem.category))
                    add("imageUrl", createStringField(foodItem.imageUrl))
                    add("rating", createNumberField(foodItem.rating.toDouble()))
                    add("reviewCount", createIntegerField(foodItem.reviewCount.toLong()))
                }

                val body = JsonObject().apply {
                    add("fields", fieldsJson)
                }

                val response = sendHttpPatch(urlString, body.toString())
                Log.d(TAG, "syncFoodItem result: ${response.statusCode} for ${foodItem.id}")
            } catch (e: Exception) {
                Log.e(TAG, "Error syncing food item to Firestore", e)
            }
        }
    }

    fun syncChatMessage(chatMessage: ChatMessage) {
        scope.launch {
            try {
                val urlString = "${getBaseUrl()}/chat_messages/${chatMessage.id}?key=$apiKey"

                val fieldsJson = JsonObject().apply {
                    add("id", createStringField(chatMessage.id))
                    add("senderId", createStringField(chatMessage.senderId))
                    add("senderName", createStringField(chatMessage.senderName))
                    add("receiverId", createStringField(chatMessage.receiverId))
                    add("message", createStringField(chatMessage.message))
                    add("imageUrl", createStringField(chatMessage.imageUrl ?: ""))
                    add("orderId", createStringField(chatMessage.orderId ?: ""))
                    add("timestamp", createIntegerField(chatMessage.timestamp))
                }

                val body = JsonObject().apply {
                    add("fields", fieldsJson)
                }

                val response = sendHttpPatch(urlString, body.toString())
                Log.d(TAG, "syncChatMessage result: ${response.statusCode} for ${chatMessage.id}")
            } catch (e: Exception) {
                Log.e(TAG, "Error syncing chat message to Firestore", e)
            }
        }
    }

    fun syncMarketplaceItem(item: com.example.model.MarketplaceItem) {
        scope.launch {
            try {
                val urlString = "${getBaseUrl()}/marketplace/${item.id}?key=$apiKey"

                val fieldsJson = JsonObject().apply {
                    add("id", createStringField(item.id))
                    add("userId", createStringField(item.userId))
                    add("userName", createStringField(item.userName))
                    add("userPhone", createStringField(item.userPhone))
                    add("type", createStringField(item.type.name))
                    add("title", createStringField(item.title))
                    add("description", createStringField(item.description))
                    add("priceOrOffer", createStringField(item.priceOrOffer))
                    add("category", createStringField(item.category.name))
                    add("imageUriOrUrl", createStringField(item.imageUriOrUrl))
                    add("village", createStringField(item.village))
                    add("district", createStringField(item.district))
                    add("state", createStringField(item.state))
                    add("status", createStringField(item.status))
                    add("createdAt", createIntegerField(item.createdAt))
                }

                val body = JsonObject().apply {
                    add("fields", fieldsJson)
                }

                val response = sendHttpPatch(urlString, body.toString())
                Log.d(TAG, "syncMarketplaceItem result: ${response.statusCode} for ${item.id}")
            } catch (e: Exception) {
                Log.e(TAG, "Error syncing marketplace item to Firestore", e)
            }
        }
    }

    fun syncBuyerRequest(request: com.example.model.BuyerRequest) {
        scope.launch {
            try {
                val urlString = "${getBaseUrl()}/buyer_requests/${request.id}?key=$apiKey"

                val fieldsJson = JsonObject().apply {
                    add("id", createStringField(request.id))
                    add("buyerId", createStringField(request.buyerId))
                    add("buyerName", createStringField(request.buyerName))
                    add("buyerPhone", createStringField(request.buyerPhone))
                    add("buyerVillage", createStringField(request.buyerVillage))
                    add("title", createStringField(request.title))
                    add("description", createStringField(request.description))
                    add("category", createStringField(request.category))
                    add("priceOrOffer", createStringField(request.priceOrOffer))
                    add("status", createStringField(request.status.name))
                    add("acceptedBySellerId", createStringField(request.acceptedBySellerId ?: ""))
                    add("acceptedBySellerName", createStringField(request.acceptedBySellerName ?: ""))
                    add("acceptedBySellerPhone", createStringField(request.acceptedBySellerPhone ?: ""))
                    add("createdAt", createIntegerField(request.createdAt))
                }

                val body = JsonObject().apply {
                    add("fields", fieldsJson)
                }

                val response = sendHttpPatch(urlString, body.toString())
                Log.d(TAG, "syncBuyerRequest result: ${response.statusCode} for ${request.id}")
            } catch (e: Exception) {
                Log.e(TAG, "Error syncing buyer request to Firestore", e)
            }
        }
    }

    fun syncPermissions(userId: String, camera: Boolean, media: Boolean, location: Boolean, notifications: Boolean) {
        scope.launch {
            try {
                val docId = if (userId.contains("@")) userId.replace(".", "_") else userId
                val urlString = "${getBaseUrl()}/permissions/$docId?key=$apiKey"

                val fieldsJson = JsonObject().apply {
                    add("user_uid", createStringField(userId))
                    add("camera", createBooleanField(camera))
                    add("media", createBooleanField(media))
                    add("location", createBooleanField(location))
                    add("notifications", createBooleanField(notifications))
                    add("updated_at", createIntegerField(System.currentTimeMillis()))
                }

                val body = JsonObject().apply {
                    add("fields", fieldsJson)
                }

                val response = sendHttpPatch(urlString, body.toString())
                Log.d(TAG, "syncPermissions result: ${response.statusCode} for $docId")
            } catch (e: Exception) {
                Log.e(TAG, "Error syncing permissions to Firestore", e)
            }
        }
    }

    fun syncWallet(sellerId: String, totalEarned: Double) {
        scope.launch {
            try {
                val docId = if (sellerId.contains("@")) sellerId.replace(".", "_") else sellerId
                val urlString = "${getBaseUrl()}/wallet/$docId?key=$apiKey"

                val fieldsJson = JsonObject().apply {
                    add("wallet_id", createStringField("w_$docId"))
                    add("seller_uid", createStringField(sellerId))
                    add("total_earned", createNumberField(totalEarned))
                    add("updated_at", createIntegerField(System.currentTimeMillis()))
                }

                val body = JsonObject().apply {
                    add("fields", fieldsJson)
                }

                val response = sendHttpPatch(urlString, body.toString())
                Log.d(TAG, "syncWallet result: ${response.statusCode} for $docId")
            } catch (e: Exception) {
                Log.e(TAG, "Error syncing wallet to Firestore", e)
            }
        }
    }

    fun syncNotification(notifId: String, userId: String, type: String, message: String) {
        scope.launch {
            try {
                val urlString = "${getBaseUrl()}/notifications/$notifId?key=$apiKey"

                val fieldsJson = JsonObject().apply {
                    add("notif_id", createStringField(notifId))
                    add("user_uid", createStringField(userId))
                    add("type", createStringField(type))
                    add("message", createStringField(message))
                    add("timestamp", createIntegerField(System.currentTimeMillis()))
                    add("read_status", createBooleanField(false))
                }

                val body = JsonObject().apply {
                    add("fields", fieldsJson)
                }

                val response = sendHttpPatch(urlString, body.toString())
                Log.d(TAG, "syncNotification result: ${response.statusCode} for $notifId")
            } catch (e: Exception) {
                Log.e(TAG, "Error syncing notification to Firestore", e)
            }
        }
    }

    suspend fun testAndSyncAllCollections(
        users: List<User>,
        foodItems: List<FoodItem>,
        orders: List<Order>,
        marketplaceItems: List<com.example.model.MarketplaceItem>
    ): SyncResponse = withContext(Dispatchers.IO) {
        _lastSyncStatus.value = "🔄 Syncing collections to project '$projectId'..."
        var userSuccessCount = 0
        var foodSuccessCount = 0
        var orderSuccessCount = 0
        var mktSuccessCount = 0
        var lastErrorMsg = ""

        users.forEach { user ->
            val docId = if (user.email.contains("@")) user.email.replace(".", "_") else user.id
            val urlString = "${getBaseUrl()}/users/$docId?key=$apiKey"
            val fieldsJson = JsonObject().apply {
                add("id", createStringField(user.id))
                add("name", createStringField(user.name))
                add("email", createStringField(user.email))
                add("phone", createStringField(user.phone))
                add("village", createStringField(user.village))
                add("district", createStringField(user.district))
                add("state", createStringField(user.state))
                add("language", createStringField(user.language))
                add("isSeller", createBooleanField(user.isSeller))
                add("storeName", createStringField(user.storeName))
                add("googleId", createStringField(user.googleId))
                add("isOnline", createBooleanField(user.isOnline))
                add("roleMode", createStringField(user.roleMode.name))
                add("distanceKm", createNumberField(user.distanceKm))
                add("avatarUrl", createStringField(user.avatarUrl))
                add("updatedAt", createIntegerField(System.currentTimeMillis()))
            }
            val body = JsonObject().apply { add("fields", fieldsJson) }
            val res = sendHttpPatch(urlString, body.toString())
            if (res.isSuccess) userSuccessCount++ else lastErrorMsg = res.message
        }

        foodItems.forEach { food ->
            val urlString = "${getBaseUrl()}/food_items/${food.id}?key=$apiKey"
            val fieldsJson = JsonObject().apply {
                add("id", createStringField(food.id))
                add("sellerId", createStringField(food.sellerId))
                add("sellerName", createStringField(food.sellerName))
                add("storeName", createStringField(food.storeName))
                add("title", createStringField(food.title))
                add("price", createNumberField(food.price))
                add("category", createStringField(food.category))
            }
            val body = JsonObject().apply { add("fields", fieldsJson) }
            val res = sendHttpPatch(urlString, body.toString())
            if (res.isSuccess) foodSuccessCount++ else if (lastErrorMsg.isEmpty()) lastErrorMsg = res.message
        }

        orders.forEach { order ->
            val urlString = "${getBaseUrl()}/orders/${order.id}?key=$apiKey"
            val fieldsJson = JsonObject().apply {
                add("id", createStringField(order.id))
                add("buyerName", createStringField(order.buyerName))
                add("totalPrice", createNumberField(order.totalPrice))
                add("status", createStringField(order.status.name))
            }
            val body = JsonObject().apply { add("fields", fieldsJson) }
            val res = sendHttpPatch(urlString, body.toString())
            if (res.isSuccess) orderSuccessCount++ else if (lastErrorMsg.isEmpty()) lastErrorMsg = res.message
        }

        marketplaceItems.forEach { mkt ->
            val urlString = "${getBaseUrl()}/marketplace/${mkt.id}?key=$apiKey"
            val fieldsJson = JsonObject().apply {
                add("id", createStringField(mkt.id))
                add("title", createStringField(mkt.title))
                add("priceOrOffer", createStringField(mkt.priceOrOffer))
            }
            val body = JsonObject().apply { add("fields", fieldsJson) }
            val res = sendHttpPatch(urlString, body.toString())
            if (res.isSuccess) mktSuccessCount++ else if (lastErrorMsg.isEmpty()) lastErrorMsg = res.message
        }

        val totalSynced = userSuccessCount + foodSuccessCount + orderSuccessCount + mktSuccessCount
        if (totalSynced > 0) {
            val status = "✅ Synced $userSuccessCount users, $foodSuccessCount food items, $orderSuccessCount orders, $mktSuccessCount marketplace items into Cloud Firestore ('$projectId')!"
            _lastSyncStatus.value = status
            SyncResponse(true, 200, status)
        } else {
            val status = "⚠️ Sync failed. Error details: $lastErrorMsg"
            _lastSyncStatus.value = status
            SyncResponse(false, 400, status)
        }
    }

    private fun sendHttpPatch(urlString: String, jsonBody: String): SyncResponse {
        var connection: HttpURLConnection? = null
        return try {
            val url = URL(urlString)
            connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.setRequestProperty("X-HTTP-Method-Override", "PATCH")
            connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            connection.doOutput = true
            connection.connectTimeout = 8000
            connection.readTimeout = 8000

            OutputStreamWriter(connection.outputStream).use { writer ->
                writer.write(jsonBody)
                writer.flush()
            }

            val responseCode = connection.responseCode
            val isSuccess = responseCode in 200..299

            val stream = if (isSuccess) connection.inputStream else connection.errorStream
            val responseText = if (stream != null) {
                BufferedReader(InputStreamReader(stream)).use { it.readText() }
            } else {
                "No response body"
            }

            if (isSuccess) {
                SyncResponse(true, responseCode, "OK: $responseCode")
            } else {
                Log.e(TAG, "Firestore HTTP $responseCode error: $responseText")
                SyncResponse(false, responseCode, "HTTP $responseCode: $responseText")
            }
        } catch (e: Exception) {
            Log.e(TAG, "HTTP Exception during Firestore call", e)
            SyncResponse(false, 500, "Network exception: ${e.localizedMessage}")
        } finally {
            connection?.disconnect()
        }
    }

    private fun createStringField(value: String): JsonObject {
        return JsonObject().apply { addProperty("stringValue", value) }
    }

    private fun createBooleanField(value: Boolean): JsonObject {
        return JsonObject().apply { addProperty("booleanValue", value) }
    }

    private fun createIntegerField(value: Long): JsonObject {
        return JsonObject().apply { addProperty("integerValue", value.toString()) }
    }

    private fun createNumberField(value: Double): JsonObject {
        return JsonObject().apply { addProperty("doubleValue", value) }
    }
}

