package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.SwipeLeft
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.ChatMessage
import com.example.model.MessageStatus
import com.example.model.User
import com.example.ui.MainViewModel
import com.example.ui.theme.PrimaryOrange
import com.example.ui.theme.SecondaryTeal
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val activeChatPartner by viewModel.activeChatPartner.collectAsState()
    val chatMessages by viewModel.chatMessages.collectAsState()

    val searchQuery by viewModel.searchFriendQuery.collectAsState()
    val selectedVillage by viewModel.selectedVillageFilter.collectAsState()
    val selectedDistrict by viewModel.selectedDistrictFilter.collectAsState()
    val selectedState by viewModel.selectedStateFilter.collectAsState()

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var messageInputText by remember { mutableStateOf("") }
    var showPhotoPicker by remember { mutableStateOf(false) }
    var customPhotoUrlInput by remember { mutableStateOf("") }

    val cameraPermissionGranted by viewModel.cameraPermissionGranted.collectAsState()
    val mediaPermissionGranted by viewModel.mediaPermissionGranted.collectAsState()

    val quickReplies = listOf(
        "On my way! 🏃",
        "Is it ready? 🍲",
        "Yes, fresh and hot! 🔥",
        "Please bring exact change 💵",
        "Will be there in 5 mins ⏰",
        "Where is the pickup point? 📍",
        "Thank you so much! 🙏",
        "Order confirmed! ✅",
        "I'm waiting outside 🚪",
        "Can I customize the spice? 🌶️"
    )

    val samplePhotos = listOf(
        "https://images.unsplash.com/photo-1589301760014-d929f3979dbc?w=500&auto=format&fit=crop" to "Dal Baati Dish",
        "https://images.unsplash.com/photo-1576092768241-dec231879fc3?w=500&auto=format&fit=crop" to "Hot Chai",
        "https://images.unsplash.com/photo-1601050690597-df0568f70950?w=500&auto=format&fit=crop" to "Samosa",
        "https://images.unsplash.com/photo-1626132647523-66f5bf380027?w=500&auto=format&fit=crop" to "Gulab Jamun",
        "https://images.unsplash.com/photo-1546833999-b9f581a1996d?w=500&auto=format&fit=crop" to "Thali Meal"
    )

    val allUsers = viewModel.repository.sampleUsers.filter { it.id != currentUser.id }

    val villages = listOf("All Villages") + allUsers.map { it.village }.distinct()
    val districts = listOf("All Districts") + allUsers.map { it.district }.distinct()
    val states = listOf("All States") + allUsers.map { it.state }.distinct()

    val filteredUsers = allUsers.filter { user ->
        val matchesSearch = searchQuery.isBlank() ||
                user.name.contains(searchQuery, ignoreCase = true) ||
                user.village.contains(searchQuery, ignoreCase = true) ||
                user.district.contains(searchQuery, ignoreCase = true) ||
                user.state.contains(searchQuery, ignoreCase = true)

        val matchesVillage = selectedVillage == "All Villages" || user.village.equals(selectedVillage, ignoreCase = true)
        val matchesDistrict = selectedDistrict == "All Districts" || user.district.equals(selectedDistrict, ignoreCase = true)
        val matchesState = selectedState == "All States" || user.state.equals(selectedState, ignoreCase = true)

        matchesSearch && matchesVillage && matchesDistrict && matchesState
    }

    if (activeChatPartner != null) {
        // Individual Live Chat Window
        val partner = activeChatPartner!!
        val partnerMessages = chatMessages.filter {
            (it.senderId == currentUser.id && it.receiverId == partner.id) ||
                    (it.senderId == partner.id && it.receiverId == currentUser.id)
        }

        val listState = rememberLazyListState()

        LaunchedEffect(partner.id, partnerMessages.size) {
            viewModel.markMessagesAsRead(partner.id)
            if (partnerMessages.isNotEmpty()) {
                listState.animateScrollToItem(partnerMessages.size - 1)
            }
        }

        Column(modifier = modifier.fillMaxSize()) {
            // Chat Header
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(12.dp)
                ) {
                    IconButton(onClick = { viewModel.selectChatPartner(null) }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }

                    Box {
                        Surface(
                            shape = CircleShape,
                            color = SecondaryTeal,
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = partner.name.take(1).uppercase(),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                            }
                        }

                        // Online / Offline Status Indicator
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .background(
                                    color = if (partner.isOnline) Color(0xFF4CAF50) else Color(0xFFF44336),
                                    shape = CircleShape
                                )
                                .border(2.dp, Color.White, CircleShape)
                                .align(Alignment.BottomEnd)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = partner.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                color = if (partner.isOnline) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = if (partner.isOnline) "ONLINE" else "OFFLINE",
                                    color = if (partner.isOnline) Color(0xFF2E7D32) else Color(0xFFC62828),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = "Location",
                                tint = PrimaryOrange,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${partner.village} • ${partner.district} • ${partner.distanceKm} km away",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(
                        onClick = { viewModel.deleteConversation(partner.id) },
                        modifier = Modifier.testTag("delete_active_chat_header_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Delete Chat",
                            tint = Color(0xFFD32F2F)
                        )
                    }
                }
            }

            // Chat Messages List
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                items(partnerMessages, key = { it.id }) { msg ->
                    val isMine = msg.senderId == currentUser.id
                    AnimatedVisibility(
                        visible = true,
                        enter = slideInHorizontally(initialOffsetX = { fullWidth -> if (isMine) fullWidth else -fullWidth }) + fadeIn()
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = if (isMine) Alignment.CenterEnd else Alignment.CenterStart
                        ) {
                        Surface(
                            color = if (isMine) PrimaryOrange else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (isMine) Color.White else MaterialTheme.colorScheme.onSurface,
                            shape = RoundedCornerShape(
                                topStart = 16.dp,
                                topEnd = 16.dp,
                                bottomStart = if (isMine) 16.dp else 4.dp,
                                bottomEnd = if (isMine) 4.dp else 16.dp
                            ),
                            modifier = Modifier.fillMaxWidth(0.8f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                if (msg.orderId != null) {
                                    Text(
                                        text = "ORDER #${msg.orderId}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isMine) Color.White.copy(alpha = 0.8f) else PrimaryOrange
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                }

                                if (!msg.imageUrl.isNullOrBlank()) {
                                    AsyncImage(
                                        model = msg.imageUrl,
                                        contentDescription = "Chat Photo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(180.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                }

                                if (msg.message.isNotBlank()) {
                                    Text(
                                        text = msg.message,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                Row(
                                    modifier = Modifier.align(Alignment.End),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val timeStr = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(msg.timestamp))
                                    Text(
                                        text = timeStr,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 10.sp,
                                        color = if (isMine) Color.White.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    if (isMine) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        when (msg.status) {
                                            MessageStatus.SENT, MessageStatus.DELIVERED -> Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "Delivered (1 Tick)",
                                                tint = Color.White.copy(alpha = 0.8f),
                                                modifier = Modifier.size(14.dp)
                                            )
                                            MessageStatus.READ -> Icon(
                                                imageVector = Icons.Default.DoneAll,
                                                contentDescription = "Read (2 Ticks)",
                                                tint = Color(0xFF00E5FF), // Cyan double tick for viewed
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            }

            // Message Input Bar & Quick Replies
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    // Suggested Quick-Replies Horizontal Scrollable Chips Bar
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .padding(top = 8.dp, bottom = 4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "QUICK REPLIES",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryOrange
                            )
                        }

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(quickReplies) { reply ->
                                Surface(
                                    color = PrimaryOrange.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(16.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryOrange.copy(alpha = 0.35f)),
                                    modifier = Modifier
                                        .testTag("quick_reply_chip_${reply.take(5)}")
                                        .clickable {
                                            viewModel.sendChatMessage(
                                                receiverId = partner.id,
                                                receiverName = partner.name,
                                                text = reply
                                            )
                                        }
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Chat,
                                            contentDescription = null,
                                            tint = PrimaryOrange,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = reply,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Text Input Row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        IconButton(
                            onClick = { showPhotoPicker = true },
                            modifier = Modifier.testTag("chat_attach_photo_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddPhotoAlternate,
                                contentDescription = "Attach Photo",
                                tint = PrimaryOrange
                            )
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        OutlinedTextField(
                            value = messageInputText,
                            onValueChange = { messageInputText = it },
                            placeholder = { Text("Type message...") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("chat_input_field"),
                            shape = RoundedCornerShape(24.dp),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        IconButton(
                            onClick = {
                                if (messageInputText.isNotBlank()) {
                                    viewModel.sendChatMessage(
                                        receiverId = partner.id,
                                        receiverName = partner.name,
                                        text = messageInputText
                                    )
                                    messageInputText = ""
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .background(PrimaryOrange, CircleShape)
                                .testTag("send_message_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Send,
                                contentDescription = "Send",
                                tint = Color.White
                            )
                        }
                    }
                }
            }
        }

        // Photo Attachment Picker Dialog with Camera Capture & Gallery
        if (showPhotoPicker) {
            var selectedPickerTab by remember { mutableIntStateOf(0) } // 0 = Camera Snap, 1 = Media Gallery, 2 = Custom URL

            AlertDialog(
                onDismissRequest = { showPhotoPicker = false },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.CameraAlt, contentDescription = null, tint = PrimaryOrange)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Capture / Select Item Photo", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                },
                text = {
                    Column {
                        // Device Permission Status Banner
                        if (!cameraPermissionGranted || !mediaPermissionGranted) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = PrimaryOrange, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Camera & Storage Permission", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Grant permissions to capture live item photos or browse device media gallery.", fontSize = 11.sp)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(
                                        onClick = {
                                            viewModel.requestPermission("CAMERA")
                                            viewModel.requestPermission("MEDIA")
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.fillMaxWidth().testTag("grant_chat_permissions_button")
                                    ) {
                                        Text("GRANT CAMERA & STORAGE PERMISSIONS", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        // Picker Mode Selector Tabs
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(10.dp))
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(
                                color = if (selectedPickerTab == 0) PrimaryOrange else Color.Transparent,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { selectedPickerTab = 0 }
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CameraAlt,
                                        contentDescription = null,
                                        tint = if (selectedPickerTab == 0) Color.White else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        "Camera",
                                        color = if (selectedPickerTab == 0) Color.White else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            Surface(
                                color = if (selectedPickerTab == 1) PrimaryOrange else Color.Transparent,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { selectedPickerTab = 1 }
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PhotoLibrary,
                                        contentDescription = null,
                                        tint = if (selectedPickerTab == 1) Color.White else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        "Gallery",
                                        color = if (selectedPickerTab == 1) Color.White else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            Surface(
                                color = if (selectedPickerTab == 2) PrimaryOrange else Color.Transparent,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { selectedPickerTab = 2 }
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                ) {
                                    Text(
                                        "URL Link",
                                        color = if (selectedPickerTab == 2) Color.White else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        when (selectedPickerTab) {
                            0 -> {
                                // Camera Viewfinder Frame with Shutter Button
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color.Black),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                ) {
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        AsyncImage(
                                            model = "https://images.unsplash.com/photo-1546833999-b9f581a1996d?w=500&auto=format&fit=crop",
                                            contentDescription = "Live Camera Viewfinder",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(RoundedCornerShape(12.dp))
                                        )

                                        // Camera Overlay Grid & Shutter
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(Color.Black.copy(alpha = 0.25f))
                                        ) {
                                            Text(
                                                text = "📷 LIVE CAMERA VIEW",
                                                color = Color.White,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier
                                                    .align(Alignment.TopStart)
                                                    .padding(8.dp)
                                                    .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            )

                                            // Shutter Button
                                            Button(
                                                onClick = {
                                                    viewModel.sendChatMessage(
                                                        receiverId = partner.id,
                                                        receiverName = partner.name,
                                                        text = "📸 Captured actual item photo",
                                                        imageUrl = samplePhotos.random().first
                                                    )
                                                    showPhotoPicker = false
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                                                shape = CircleShape,
                                                modifier = Modifier
                                                    .align(Alignment.BottomCenter)
                                                    .padding(bottom = 12.dp)
                                                    .testTag("camera_shutter_button")
                                            ) {
                                                Icon(imageVector = Icons.Default.CameraAlt, contentDescription = "Snap", tint = Color.White)
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("SNAP ITEM PHOTO", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                            }
                                        }
                                    }
                                }
                            }
                            1 -> {
                                // Device Media Gallery Thumbnails
                                Column {
                                    Text("Select from media gallery:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(8.dp))

                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        items(samplePhotos) { (url, label) ->
                                            Card(
                                                modifier = Modifier
                                                    .size(90.dp)
                                                    .clickable {
                                                        viewModel.sendChatMessage(
                                                            receiverId = partner.id,
                                                            receiverName = partner.name,
                                                            text = "Shared item: $label",
                                                            imageUrl = url
                                                        )
                                                        showPhotoPicker = false
                                                    },
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Box {
                                                    AsyncImage(
                                                        model = url,
                                                        contentDescription = label,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                    Surface(
                                                        color = Color.Black.copy(alpha = 0.6f),
                                                        modifier = Modifier
                                                            .align(Alignment.BottomCenter)
                                                            .fillMaxWidth()
                                                    ) {
                                                        Text(
                                                            text = label,
                                                            color = Color.White,
                                                            fontSize = 9.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            modifier = Modifier.padding(2.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            else -> {
                                // Custom Image URL
                                Column {
                                    OutlinedTextField(
                                        value = customPhotoUrlInput,
                                        onValueChange = { customPhotoUrlInput = it },
                                        label = { Text("Image URL") },
                                        placeholder = { Text("https://example.com/item.jpg") },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (customPhotoUrlInput.isNotBlank()) {
                                viewModel.sendChatMessage(
                                    receiverId = partner.id,
                                    receiverName = partner.name,
                                    text = "Item photo shared",
                                    imageUrl = customPhotoUrlInput
                                )
                                customPhotoUrlInput = ""
                                showPhotoPicker = false
                            }
                        }
                    ) {
                        Text("Attach Photo")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showPhotoPicker = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    } else {

        // Friend Directory & Search Main Screen
        Column(modifier = modifier.fillMaxSize()) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Friend Chat & Location Search",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Search input
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.setSearchFriendQuery(it) },
                        placeholder = { Text("Search by Name, Village, District, State...") },
                        leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "Search") },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.setSearchFriendQuery("") }) {
                                    Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("friend_search_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Location Filter Dropdowns
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterDropdown(
                            label = "Village",
                            selectedOption = selectedVillage,
                            options = villages,
                            onOptionSelected = { viewModel.setSelectedVillageFilter(it) },
                            modifier = Modifier.weight(1f)
                        )

                        FilterDropdown(
                            label = "District",
                            selectedOption = selectedDistrict,
                            options = districts,
                            onOptionSelected = { viewModel.setSelectedDistrictFilter(it) },
                            modifier = Modifier.weight(1f)
                        )

                        FilterDropdown(
                            label = "State",
                            selectedOption = selectedState,
                            options = states,
                            onOptionSelected = { viewModel.setSelectedStateFilter(it) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Tab Row (People Nearby vs Active Chats)
            PrimaryTabRow(selectedTabIndex = selectedTabIndex) {
                Tab(
                    selected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0 },
                    text = { Text("Directory (${filteredUsers.size})") }
                )
                Tab(
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 },
                    text = { Text("Active Messages") }
                )
            }

            if (selectedTabIndex == 0) {
                // Filtered Users List
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredUsers) { user ->
                        UserCard(
                            user = user,
                            onStartChat = { viewModel.selectChatPartner(user) }
                        )
                    }
                }
            } else {
                // Active Conversations
                val activePartners = allUsers.filter { user ->
                    chatMessages.any { (it.senderId == user.id || it.receiverId == user.id) }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    if (activePartners.isNotEmpty()) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFD32F2F).copy(alpha = 0.25f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SwipeLeft,
                                    contentDescription = null,
                                    tint = Color(0xFFD32F2F),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Swipe any conversation left or right to delete it",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No active conversations yet.\nStart messaging friends from the Directory!",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(activePartners, key = { it.id }) { partner ->
                            val lastMessage = chatMessages.lastOrNull {
                                (it.senderId == partner.id && it.receiverId == currentUser.id) ||
                                        (it.senderId == currentUser.id && it.receiverId == partner.id)
                            }

                            val dismissState = rememberSwipeToDismissBoxState(
                                confirmValueChange = { dismissValue ->
                                    if (dismissValue == SwipeToDismissBoxValue.EndToStart || dismissValue == SwipeToDismissBoxValue.StartToEnd) {
                                        viewModel.deleteConversation(partner.id)
                                        true
                                    } else {
                                        false
                                    }
                                }
                            )

                            SwipeToDismissBox(
                                state = dismissState,
                                backgroundContent = {
                                    val isSwiping = dismissState.targetValue != SwipeToDismissBoxValue.Settled
                                    val color = if (isSwiping) Color(0xFFD32F2F) else Color.Transparent
                                    val alignment = if (dismissState.dismissDirection == SwipeToDismissBoxValue.StartToEnd) {
                                        Alignment.CenterStart
                                    } else {
                                        Alignment.CenterEnd
                                    }

                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(color, shape = RoundedCornerShape(12.dp))
                                            .padding(horizontal = 20.dp),
                                        contentAlignment = alignment
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Delete Conversation",
                                                tint = Color.White
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "DELETE CHAT",
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp
                                            )
                                        }
                                    }
                                },
                                enableDismissFromStartToEnd = true,
                                enableDismissFromEndToStart = true,
                                modifier = Modifier.testTag("swipe_chat_${partner.id}")
                            ) {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { viewModel.selectChatPartner(partner) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = PrimaryOrange,
                                            modifier = Modifier.size(46.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = partner.name.take(1).uppercase(),
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(16.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = partner.name,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = lastMessage?.message ?: "Tap to message...",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1
                                            )
                                        }

                                        IconButton(
                                            onClick = { viewModel.deleteConversation(partner.id) },
                                            modifier = Modifier.testTag("delete_conversation_button_${partner.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.DeleteOutline,
                                                contentDescription = "Delete Conversation",
                                                tint = Color(0xFFC62828)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterDropdown(
    label: String,
    selectedOption: String,
    options: List<String>,
    onOptionSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selectedOption,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor(),
            shape = RoundedCornerShape(8.dp),
            singleLine = true
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onOptionSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun UserCard(
    user: User,
    onStartChat: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box {
                Surface(
                    shape = CircleShape,
                    color = SecondaryTeal,
                    modifier = Modifier.size(52.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = user.name.take(1).uppercase(),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        )
                    }
                }

                // Online Dot
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .background(
                            color = if (user.isOnline) Color(0xFF4CAF50) else Color(0xFFF44336),
                            shape = CircleShape
                        )
                        .border(2.dp, Color.White, CircleShape)
                        .align(Alignment.BottomEnd)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = user.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (user.isOnline) "• Online" else "• Offline",
                        color = if (user.isOnline) Color(0xFF2E7D32) else Color(0xFFC62828),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (user.isSeller) {
                    Text(
                        text = "Store: ${user.storeName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = PrimaryOrange,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "Location",
                            tint = PrimaryOrange,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${user.village} • ${user.district} • ${user.distanceKm} km away",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Button(
                onClick = onStartChat,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Chat,
                    contentDescription = "Chat",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Chat")
            }
        }
    }
}
