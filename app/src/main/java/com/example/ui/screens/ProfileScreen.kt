package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Sync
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.example.R
import coil.compose.AsyncImage
import com.example.model.Order
import com.example.model.OrderStatus
import com.example.model.UserRoleMode
import com.example.ui.MainViewModel
import com.example.ui.components.OrderRatingDialog
import com.example.ui.theme.PrimaryOrange
import com.example.ui.theme.SecondaryTeal
import com.example.ui.theme.SuccessGreen
import com.example.utils.DevicePermission
import com.example.utils.rememberPermissionLauncher
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val allUsers = viewModel.repository.sampleUsers
    val allOrders by viewModel.orders.collectAsState()

    var orderToRate by remember { mutableStateOf<Order?>(null) }

    val cameraPermissionGranted by viewModel.cameraPermissionGranted.collectAsState()
    val mediaPermissionGranted by viewModel.mediaPermissionGranted.collectAsState()
    val locationPermissionGranted by viewModel.locationPermissionGranted.collectAsState()
    val notificationPermissionGranted by viewModel.notificationPermissionGranted.collectAsState()

    // System Permission Launchers
    val launchLocationPermission = rememberPermissionLauncher(DevicePermission.LOCATION) { granted ->
        viewModel.requestPermission("LOCATION")
    }
    val launchCameraPermission = rememberPermissionLauncher(DevicePermission.CAMERA) { granted ->
        viewModel.requestPermission("CAMERA")
    }
    val launchMediaPermission = rememberPermissionLauncher(DevicePermission.MEDIA_STORAGE) { granted ->
        viewModel.requestPermission("MEDIA")
    }
    val launchNotificationPermission = rememberPermissionLauncher(DevicePermission.NOTIFICATIONS) { granted ->
        viewModel.requestPermission("NOTIFICATION")
    }

    val firestoreSyncStatus by viewModel.firestoreSyncStatus.collectAsState()
    val buyerRequests by viewModel.buyerRequests.collectAsState()
    var customProjectId by remember { mutableStateOf(com.example.data.FirestoreSyncManager.projectId) }
    var showFirestoreConfigDialog by remember { mutableStateOf(false) }
    var isUserSectionExpanded by remember { mutableStateOf(true) }
    var isRequestsExpanded by remember { mutableStateOf(true) }
    var isHistoryExpanded by remember { mutableStateOf(false) }
    var isPermissionsExpanded by remember { mutableStateOf(false) }
    var isThemeExpanded by remember { mutableStateOf(false) }
    var showPrivacyPolicyDialog by remember { mutableStateOf(false) }
    var showAboutAppDialog by remember { mutableStateOf(false) }

    var showGoogleConnectDialog by remember { mutableStateOf(false) }
    var showAvatarPickerModal by remember { mutableStateOf(false) }
    var showUpdatePhoneDialog by remember { mutableStateOf(false) }
    var quickPhoneInput by remember(currentUser) { mutableStateOf(currentUser.phone) }
    var showUnlinkGoogleConfirmDialog by remember { mutableStateOf(false) }

    var syncOrderNotifs by remember { mutableStateOf(true) }
    var syncChatCloud by remember { mutableStateOf(true) }
    var autoFillContact by remember { mutableStateOf(true) }

    // Selected tab for Order History: 0 = Bought (Purchased), 1 = Sold (Store)
    var selectedOrderTab by remember { mutableIntStateOf(0) }

    // Google Connect Question States
    var nameInput by remember(currentUser) { mutableStateOf(currentUser.name) }
    var phoneInput by remember(currentUser) { mutableStateOf(currentUser.phone) }
    var villageInput by remember(currentUser) { mutableStateOf(currentUser.village) }
    var languageInput by remember(currentUser) { mutableStateOf(currentUser.language) }
    var stateInput by remember(currentUser) { mutableStateOf(currentUser.state) }
    var districtInput by remember(currentUser) { mutableStateOf(currentUser.district) }
    var storeNameInput by remember(currentUser) { mutableStateOf(currentUser.storeName) }
    var selectedRoleMode by remember(currentUser) { mutableStateOf(currentUser.roleMode) }

    // Dropdown expanded states
    var langExpanded by remember { mutableStateOf(false) }
    var stateExpanded by remember { mutableStateOf(false) }
    var districtExpanded by remember { mutableStateOf(false) }

    val languages = listOf("Hindi", "English", "Punjabi", "Gujarati", "Bengali", "Marathi", "Telugu", "Tamil", "Kannada", "Malayalam", "Odia")
    val states = listOf("Punjab", "Haryana", "Rajasthan", "Gujarat", "Maharashtra", "Uttar Pradesh", "Bihar", "West Bengal", "Madhya Pradesh", "Kerala", "Tamil Nadu", "Karnataka")
    val districtsMap = mapOf(
        "Punjab" to listOf("Amritsar", "Ludhiana", "Jalandhar", "Patiala", "Gurdaspur"),
        "Haryana" to listOf("Gurugram", "Faridabad", "Hisar", "Ambala", "Karnal"),
        "Rajasthan" to listOf("Jaipur", "Udaipur", "Jodhpur", "Kota", "Ajmer"),
        "Gujarat" to listOf("Ahmedabad", "Surat", "Vadodara", "Rajkot"),
        "Maharashtra" to listOf("Mumbai", "Pune", "Nagpur", "Nashik"),
        "Uttar Pradesh" to listOf("Varanasi", "Lucknow", "Kanpur", "Agra")
    )
    val availableDistricts = districtsMap[stateInput] ?: listOf("Amritsar", "District HQ", "Central", "North", "South")

    val avatarOptions = listOf(
        "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=500&auto=format&fit=crop" to "Profile Photo 1",
        "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=500&auto=format&fit=crop" to "Profile Photo 2",
        "https://images.unsplash.com/photo-1517841905240-472988babdf9?w=500&auto=format&fit=crop" to "Profile Photo 3",
        "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?w=500&auto=format&fit=crop" to "Profile Photo 4"
    )

    // Filter orders
    val boughtOrders = allOrders.filter { it.buyerId == currentUser.id || it.buyerName == currentUser.name }
    val soldOrders = allOrders.filter { it.sellerId == currentUser.id || (currentUser.isSeller && currentUser.storeName.isNotBlank() && it.storeName == currentUser.storeName) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier.fillMaxSize()
    ) {
        // SECTION 1: Google Account & User Profile Details (Collapsible)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Header Row with Arrow Toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isUserSectionExpanded = !isUserSectionExpanded },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = PrimaryOrange.copy(alpha = 0.15f),
                                shape = CircleShape,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.AccountCircle,
                                        contentDescription = "User Profile",
                                        tint = PrimaryOrange,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "1. Google Account & User Profile",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isUserSectionExpanded) "Tap arrow to minimize user profile" else "${currentUser.name} • ${currentUser.village}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        IconButton(
                            onClick = { isUserSectionExpanded = !isUserSectionExpanded },
                            modifier = Modifier.testTag("toggle_user_section_button")
                        ) {
                            Icon(
                                imageVector = if (isUserSectionExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = if (isUserSectionExpanded) "Minimize Section" else "Expand Section",
                                tint = PrimaryOrange,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    // Collapsed Summary View
                    AnimatedVisibility(
                        visible = !isUserSectionExpanded,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                                .padding(12.dp)
                                .clickable { isUserSectionExpanded = true },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (currentUser.avatarUrl.isNotBlank()) {
                                AsyncImage(
                                    model = currentUser.avatarUrl,
                                    contentDescription = "Profile Photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .border(1.5.dp, PrimaryOrange, CircleShape)
                                )
                            } else {
                                Surface(
                                    shape = CircleShape,
                                    color = PrimaryOrange,
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = currentUser.name.take(1).uppercase(),
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 20.sp
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = currentUser.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Language: ${currentUser.language} • ${currentUser.roleMode.name}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Surface(
                                color = PrimaryOrange.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "EXPAND",
                                    color = PrimaryOrange,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    // Expanded Details View
                    AnimatedVisibility(
                        visible = isUserSectionExpanded,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Spacer(modifier = Modifier.height(16.dp))

                            // Avatar with Photo Select Camera Icon
                            Box(modifier = Modifier.clickable { showAvatarPickerModal = true }) {
                                if (currentUser.avatarUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = currentUser.avatarUrl,
                                        contentDescription = "Profile Photo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(80.dp)
                                            .clip(CircleShape)
                                            .border(2.dp, PrimaryOrange, CircleShape)
                                    )
                                } else {
                                    Surface(
                                        shape = CircleShape,
                                        color = PrimaryOrange,
                                        modifier = Modifier.size(80.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = currentUser.name.take(1).uppercase(),
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 36.sp
                                            )
                                        }
                                    }
                                }

                                Surface(
                                    shape = CircleShape,
                                    color = SecondaryTeal,
                                    shadowElevation = 4.dp,
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .size(28.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.CameraAlt,
                                            contentDescription = "Change Photo",
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = currentUser.name,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "🌐 Language: ${currentUser.language}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SecondaryTeal,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Online Status Switch Row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .background(
                                                color = if (currentUser.isOnline) Color(0xFF4CAF50) else Color(0xFFF44336),
                                                shape = CircleShape
                                            )
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (currentUser.isOnline) "ONLINE & ACTIVE" else "OFFLINE MODE",
                                        color = if (currentUser.isOnline) Color(0xFF2E7D32) else Color(0xFFC62828),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }

                                Switch(
                                    checked = currentUser.isOnline,
                                    onCheckedChange = { viewModel.toggleUserOnlineStatus() },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = Color(0xFF4CAF50),
                                        uncheckedThumbColor = Color.White,
                                        uncheckedTrackColor = Color(0xFFF44336)
                                    )
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Role Switcher Mode Chips
                            Text(
                                text = "ACCOUNT ROLE SWITCHER",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                UserRoleMode.values().forEach { mode ->
                                    val isSelected = currentUser.roleMode == mode
                                    Surface(
                                        color = if (isSelected) PrimaryOrange else MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(20.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { viewModel.updateUserRoleMode(mode) }
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(vertical = 8.dp)
                                        ) {
                                            Text(
                                                text = mode.name,
                                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }

                            if (currentUser.isSeller) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "🏪 Store: ${if (currentUser.storeName.isNotBlank()) currentUser.storeName else "${currentUser.name}'s Kitchen"}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PrimaryOrange,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // --- STORED INFORMATION CARD ---
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "📋 STORED USER INFORMATION",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = PrimaryOrange
                                    )

                                    // Phone Number Row with Edit Button
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Surface(
                                                shape = CircleShape,
                                                color = PrimaryOrange.copy(alpha = 0.15f),
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = Icons.Default.Phone,
                                                        contentDescription = "Phone",
                                                        tint = PrimaryOrange,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text("Phone Number", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                Text(
                                                    text = if (currentUser.phone.isNotBlank()) currentUser.phone else "+91 98765 43210",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }

                                        Button(
                                            onClick = {
                                                quickPhoneInput = currentUser.phone
                                                showUpdatePhoneDialog = true
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            modifier = Modifier.testTag("quick_edit_phone_button")
                                        ) {
                                            Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit Phone", modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("UPDATE PHONE", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }

                                    // Linked Email Row
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = Color(0xFF4285F4).copy(alpha = 0.15f),
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Default.Email,
                                                    contentDescription = "Email",
                                                    tint = Color(0xFF4285F4),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Google / Gmail Account", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text(
                                                text = if (currentUser.email.isNotBlank()) currentUser.email else "Not Linked",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (currentUser.email.isNotBlank()) Color(0xFF1565C0) else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (currentUser.email.isNotBlank()) {
                                            Surface(
                                                color = Color(0xFFE8F5E9),
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text(
                                                    text = "LINKED",
                                                    color = Color(0xFF2E7D32),
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }

                                    // Location Row
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = SecondaryTeal.copy(alpha = 0.15f),
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Default.LocationOn,
                                                    contentDescription = "Location",
                                                    tint = SecondaryTeal,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text("Village & Region", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text(
                                                text = "${currentUser.village}, ${currentUser.district}, ${currentUser.state}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    // Language Row
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = Color(0xFF9C27B0).copy(alpha = 0.15f),
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Default.Language,
                                                    contentDescription = "Language",
                                                    tint = Color(0xFF9C27B0),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text("Preferred Language", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text(
                                                text = currentUser.language,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // --- LINKED ACCOUNT PREFERENCES CARD ---
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color(0xFF4285F4).copy(alpha = 0.3f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.Link,
                                                contentDescription = "Linked Account",
                                                tint = Color(0xFF4285F4),
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "LINKED ACCOUNT PREFERENCES",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color(0xFF4285F4)
                                            )
                                        }
                                    }

                                    // Preference Switches
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Auto-Sync Order Status Updates", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                            Text("Send updates to linked account", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Switch(
                                            checked = syncOrderNotifs,
                                            onCheckedChange = { syncOrderNotifs = it },
                                            modifier = Modifier.testTag("sync_order_notifs_switch")
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Backup Chat & Orders to Cloud", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                            Text("Keep chat history safe across logins", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Switch(
                                            checked = syncChatCloud,
                                            onCheckedChange = { syncChatCloud = it },
                                            modifier = Modifier.testTag("sync_chat_cloud_switch")
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Auto-fill Phone & Address on Checkout", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                            Text("Use saved details for fast order placement", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Switch(
                                            checked = autoFillContact,
                                            onCheckedChange = { autoFillContact = it },
                                            modifier = Modifier.testTag("auto_fill_contact_switch")
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    // Account Management Buttons
                                    Button(
                                        onClick = { showGoogleConnectDialog = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = SecondaryTeal),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("google_auth_connect_button")
                                    ) {
                                        Icon(imageVector = Icons.Default.AccountCircle, contentDescription = "Google")
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (currentUser.email.isNotBlank()) "EDIT PROFILE & LINKED DETAILS" else "CONNECT WITH GOOGLE AUTH",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }

                                    if (currentUser.email.isNotBlank()) {
                                        OutlinedButton(
                                            onClick = { showUnlinkGoogleConfirmDialog = true },
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFD32F2F)),
                                            border = BorderStroke(1.dp, Color(0xFFD32F2F)),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("unlink_google_button")
                                        ) {
                                            Icon(imageVector = Icons.Default.LinkOff, contentDescription = "Unlink", modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("UNLINK GOOGLE ACCOUNT (${currentUser.email})", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedButton(
                                onClick = { viewModel.resetOnboarding() },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("reopen_onboarding_button")
                            ) {
                                Text("RE-OPEN ONBOARDING WALKTHROUGH & QUESTIONS", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = PrimaryOrange)
                            }
                        }
                    }
                }
            }
        }

        // SECTION 1B: My Requests (Share to All Sellers)
        item {
            com.example.ui.components.MyRequestsSection(
                currentUser = currentUser,
                buyerRequests = buyerRequests,
                onSubmitRequest = { title, desc, category, price ->
                    viewModel.submitBuyerRequest(title, desc, category, price)
                },
                onChatWithSeller = { sellerId, sellerName ->
                    viewModel.openChatWithUserAndNavigate(sellerId, sellerName)
                },
                isExpanded = isRequestsExpanded,
                onToggleExpanded = { isRequestsExpanded = !isRequestsExpanded }
            )
        }

        // SECTION 2: Order History with Buyed & Selled (Collapsible)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Header Row with Arrow Toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isHistoryExpanded = !isHistoryExpanded },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = PrimaryOrange.copy(alpha = 0.15f),
                                shape = CircleShape,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.ReceiptLong,
                                        contentDescription = "Order History",
                                        tint = PrimaryOrange,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "2. Order History (Buyed & Selled)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Purchased (${boughtOrders.size}) • Sales (${soldOrders.size})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        IconButton(
                            onClick = { isHistoryExpanded = !isHistoryExpanded },
                            modifier = Modifier.testTag("toggle_history_section_button")
                        ) {
                            Icon(
                                imageVector = if (isHistoryExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = if (isHistoryExpanded) "Minimize Section" else "Expand Section",
                                tint = PrimaryOrange,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    // Expandable Order History Details
                    AnimatedVisibility(
                        visible = isHistoryExpanded,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Column(modifier = Modifier.padding(top = 16.dp)) {
                            // Tab Selector for Bought vs Sold
                            TabRow(
                                selectedTabIndex = selectedOrderTab,
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = PrimaryOrange,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp)),
                                indicator = { tabPositions ->
                                    TabRowDefaults.SecondaryIndicator(
                                        Modifier.tabIndicatorOffset(tabPositions[selectedOrderTab]),
                                        color = PrimaryOrange
                                    )
                                }
                            ) {
                                Tab(
                                    selected = selectedOrderTab == 0,
                                    onClick = { selectedOrderTab = 0 },
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(imageVector = Icons.Default.ShoppingBag, contentDescription = "Bought", modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Buyed (${boughtOrders.size})", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        }
                                    },
                                    selectedContentColor = PrimaryOrange,
                                    unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Tab(
                                    selected = selectedOrderTab == 1,
                                    onClick = { selectedOrderTab = 1 },
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(imageVector = Icons.Default.Storefront, contentDescription = "Sold", modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Selled (${soldOrders.size})", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        }
                                    },
                                    selectedContentColor = PrimaryOrange,
                                    unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            val activeOrdersList = if (selectedOrderTab == 0) boughtOrders else soldOrders

                            if (activeOrdersList.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 20.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            imageVector = if (selectedOrderTab == 0) Icons.Default.ShoppingBag else Icons.Default.Storefront,
                                            contentDescription = "Empty",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                            modifier = Modifier.size(36.dp)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = if (selectedOrderTab == 0) "No purchased (buyed) food orders yet." else "No store sales (selled) orders yet.",
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    activeOrdersList.forEach { order ->
                                        OrderDetailCard(
                                            order = order,
                                            isBuyerTab = selectedOrderTab == 0,
                                            allUsers = allUsers,
                                            onChatClick = { partnerId, partnerName ->
                                                val partner = allUsers.find { it.id == partnerId || it.name == partnerName } ?: allUsers.firstOrNull()
                                                viewModel.selectChatPartner(partner)
                                                viewModel.setSelectedTab(2) // Switch to Chat tab
                                            },
                                            onRateOrder = { orderToRate = it }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // SECTION 3: Device Permissions (Collapsible)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Header Row with Arrow Toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isPermissionsExpanded = !isPermissionsExpanded },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = SecondaryTeal.copy(alpha = 0.15f),
                                shape = CircleShape,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Permissions",
                                        tint = SecondaryTeal,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "3. Device Permissions",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Media, Camera, Location & Notification",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        IconButton(
                            onClick = { isPermissionsExpanded = !isPermissionsExpanded },
                            modifier = Modifier.testTag("toggle_permissions_section_button")
                        ) {
                            Icon(
                                imageVector = if (isPermissionsExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = if (isPermissionsExpanded) "Minimize Section" else "Expand Section",
                                tint = SecondaryTeal,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    // Expandable Permission Details
                    AnimatedVisibility(
                        visible = isPermissionsExpanded,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Column(modifier = Modifier.padding(top = 16.dp)) {
                            // Grant All Button
                            Button(
                                onClick = {
                                    launchLocationPermission()
                                    launchCameraPermission()
                                    launchMediaPermission()
                                    launchNotificationPermission()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("grant_all_permissions_button")
                            ) {
                                Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Grant All")
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("GRANT ALL DEVICE PERMISSIONS", fontWeight = FontWeight.Bold)
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Location Permission Item
                            PermissionRow(
                                title = "Location Permission",
                                usage = "To find nearby village sellers & friends within 5km",
                                isGranted = locationPermissionGranted,
                                icon = Icons.Default.LocationOn,
                                onRequest = { launchLocationPermission() }
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // Camera Permission Item
                            PermissionRow(
                                title = "Camera Permission",
                                usage = "To capture food photos for listings and profile picture",
                                isGranted = cameraPermissionGranted,
                                icon = Icons.Default.CameraAlt,
                                onRequest = { launchCameraPermission() }
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // Media Storage Permission Item
                            PermissionRow(
                                title = "Media & Storage Permission",
                                usage = "To attach food dish photos in buyer/seller chats",
                                isGranted = mediaPermissionGranted,
                                icon = Icons.Default.PhotoLibrary,
                                onRequest = { launchMediaPermission() }
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // Notifications Permission Item
                            PermissionRow(
                                title = "Notifications Permission",
                                usage = "To alert sellers instantly of new 10s sound order alerts",
                                isGranted = notificationPermissionGranted,
                                icon = Icons.Default.Notifications,
                                onRequest = { launchNotificationPermission() }
                            )
                        }
                    }
                }
            }
        }

        // SECTION 4: App Theme Light/Dark Mode (Collapsible)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val isDarkMode by viewModel.isDarkMode.collectAsState()

                Column(modifier = Modifier.padding(16.dp)) {
                    // Header Row with Arrow Toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isThemeExpanded = !isThemeExpanded },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = PrimaryOrange.copy(alpha = 0.15f),
                                shape = CircleShape,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isDarkMode) Icons.Default.DarkMode else Icons.Default.LightMode,
                                        contentDescription = "Theme",
                                        tint = PrimaryOrange,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "4. App Theme (Light / Dark)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isDarkMode) "Currently: Dark Theme Enabled" else "Currently: Light Theme Enabled",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        IconButton(
                            onClick = { isThemeExpanded = !isThemeExpanded },
                            modifier = Modifier.testTag("toggle_theme_section_button")
                        ) {
                            Icon(
                                imageVector = if (isThemeExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = if (isThemeExpanded) "Minimize Section" else "Expand Section",
                                tint = PrimaryOrange,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    // Expandable Theme Details with Toggle
                    AnimatedVisibility(
                        visible = isThemeExpanded,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Column(modifier = Modifier.padding(top = 16.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isDarkMode) "Dark Theme Active" else "Light Theme Active",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Updates all chat rooms, store dashboards, and marketplaces globally.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Switch(
                                    checked = isDarkMode,
                                    onCheckedChange = { viewModel.toggleDarkMode() },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = PrimaryOrange,
                                        uncheckedThumbColor = Color.White,
                                        uncheckedTrackColor = Color.Gray
                                    ),
                                    modifier = Modifier.testTag("dark_mode_switch_profile")
                                )
                            }
                        }
                    }
                }
            }
        }

        // SECTION 5: Privacy Policy & About App
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            color = SecondaryTeal.copy(alpha = 0.15f),
                            shape = CircleShape,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = "About & Privacy",
                                    tint = SecondaryTeal,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "5. Privacy Policy & App Information",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Data protection, terms & platform details",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Privacy Policy Button
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showPrivacyPolicyDialog = true }
                            .testTag("privacy_policy_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Security,
                                    contentDescription = "Privacy Policy",
                                    tint = SecondaryTeal,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text("Privacy Policy & Data Protection", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("Learn how your information is kept private & secure", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = "Open", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // About App Button
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showAboutAppDialog = true }
                            .testTag("about_app_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = "About App",
                                    tint = PrimaryOrange,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text("About Friends N Neighbour", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("App version, mission, features & support", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = "Open", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }

    // Privacy Policy Dialog
    if (showPrivacyPolicyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyPolicyDialog = false },
            icon = { Icon(imageVector = Icons.Default.Security, contentDescription = "Privacy Policy", tint = SecondaryTeal, modifier = Modifier.size(32.dp)) },
            title = { Text("Privacy Policy & Security", fontWeight = FontWeight.Bold, textAlign = androidx.compose.ui.text.style.TextAlign.Center) },
            text = {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Your privacy is our highest priority at Friends N Neighbour.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("1. Zero Data Monetization", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = PrimaryOrange)
                            Text("We never sell, trade, or share your personal phone numbers, chat logs, or addresses with third-party advertisers.", fontSize = 11.sp)

                            Text("2. Encrypted Local Storage", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = PrimaryOrange)
                            Text("Your local cart, draft requests, and settings are stored safely using Room database on your device.", fontSize = 11.sp)

                            Text("3. Hyperlocal Privacy", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = PrimaryOrange)
                            Text("Your location details (Village / District) are used exclusively to connect you with nearby sellers and delivery partners.", fontSize = 11.sp)

                            Text("4. Cloud Synchronization", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = PrimaryOrange)
                            Text("Orders, chat messages, and account details are securely saved in Cloud Firestore to ensure multi-device syncing and real-time delivery alerts.", fontSize = 11.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showPrivacyPolicyDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = SecondaryTeal),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("ACCEPT & CLOSE", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // About App Dialog
    if (showAboutAppDialog) {
        AlertDialog(
            onDismissRequest = { showAboutAppDialog = false },
            icon = {
                Image(
                    painter = painterResource(id = R.drawable.app_logo),
                    contentDescription = "App Logo",
                    modifier = Modifier.size(48.dp).clip(CircleShape)
                )
            },
            title = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Friends N Neighbour", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("Version 1.2.0 • Build 2026", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Friends N Neighbour is a hyperlocal community marketplace empowering village home cooks, small sellers, and neighbors to order fresh food, buy daily essentials, and connect through instant chat and seller sound alerts.",
                        fontSize = 12.sp
                    )

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("✨ Key Features:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = PrimaryOrange)
                            Text("• 🏡 Home Kitchen Rasoi & Thali Order", fontSize = 11.sp)
                            Text("• 🛒 Neighbor Marketplace & Fresh Produce", fontSize = 11.sp)
                            Text("• 🔊 10s Continuous Seller Sound Alert", fontSize = 11.sp)
                            Text("• 📱 Neighbor QR Code & ID Scanner", fontSize = 11.sp)
                            Text("• 💬 In-App Buyer & Seller Messaging", fontSize = 11.sp)
                            Text("• ☁️ Silent Cloud Data Backup & Firestore Sync", fontSize = 11.sp)
                        }
                    }

                    Text("Designed with care for local communities.", fontSize = 11.sp, color = SecondaryTeal, fontWeight = FontWeight.SemiBold)
                }
            },
            confirmButton = {
                Button(
                    onClick = { showAboutAppDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("CLOSE", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // Google Connect Questionnaire Dialog
    if (showGoogleConnectDialog) {
        var dialogEmail by remember { mutableStateOf(currentUser.email) }
        var showGoogleAccountPicker by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showGoogleConnectDialog = false },
            title = {
                Text("Google Account & Profile Settings", fontWeight = FontWeight.Bold)
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Google Account Selector Row/Button
                    Button(
                        onClick = { showGoogleAccountPicker = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                        border = BorderStroke(1.5.dp, Color(0xFF4285F4)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White,
                                    border = BorderStroke(1.dp, Color(0xFFE0E0E0)),
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("G", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = Color(0xFF4285F4))
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = if (dialogEmail.isNotBlank()) dialogEmail else "Select Google Account (Gmail)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Color(0xFF4285F4)
                                )
                            }
                            Text("CHANGE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PrimaryOrange)
                        }
                    }

                    // Google / Gmail Address Input Field
                    OutlinedTextField(
                        value = dialogEmail,
                        onValueChange = { dialogEmail = it },
                        label = { Text("Google / Gmail Address") },
                        placeholder = { Text("e.g. name@gmail.com") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    // Name Input
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Full Name") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    // Phone Number Input
                    OutlinedTextField(
                        value = phoneInput,
                        onValueChange = { phoneInput = it },
                        label = { Text("Phone Number") },
                        placeholder = { Text("+91 9876543210") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    // Village Input
                    OutlinedTextField(
                        value = villageInput,
                        onValueChange = { villageInput = it },
                        label = { Text("Village / Gram Panchayat") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    // Language Selector
                    ExposedDropdownMenuBox(
                        expanded = langExpanded,
                        onExpandedChange = { langExpanded = !langExpanded }
                    ) {
                        OutlinedTextField(
                            value = languageInput,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Language Selector") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = langExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = langExpanded,
                            onDismissRequest = { langExpanded = false }
                        ) {
                            languages.forEach { lang ->
                                DropdownMenuItem(
                                    text = { Text(lang) },
                                    onClick = {
                                        languageInput = lang
                                        langExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // State Selector
                    ExposedDropdownMenuBox(
                        expanded = stateExpanded,
                        onExpandedChange = { stateExpanded = !stateExpanded }
                    ) {
                        OutlinedTextField(
                            value = stateInput,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("State Selector") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = stateExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = stateExpanded,
                            onDismissRequest = { stateExpanded = false }
                        ) {
                            states.forEach { st ->
                                DropdownMenuItem(
                                    text = { Text(st) },
                                    onClick = {
                                        stateInput = st
                                        districtInput = districtsMap[st]?.firstOrNull() ?: "District HQ"
                                        stateExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // District Selector
                    ExposedDropdownMenuBox(
                        expanded = districtExpanded,
                        onExpandedChange = { districtExpanded = !districtExpanded }
                    ) {
                        OutlinedTextField(
                            value = districtInput,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("District Selector") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = districtExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = districtExpanded,
                            onDismissRequest = { districtExpanded = false }
                        ) {
                            availableDistricts.forEach { dist ->
                                DropdownMenuItem(
                                    text = { Text(dist) },
                                    onClick = {
                                        districtInput = dist
                                        districtExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Store Name (if Seller or Both)
                    if (selectedRoleMode == UserRoleMode.SELLER || selectedRoleMode == UserRoleMode.BOTH) {
                        OutlinedTextField(
                            value = storeNameInput,
                            onValueChange = { storeNameInput = it },
                            label = { Text("Store / Kitchen Name") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.loginWithGoogle(
                            email = dialogEmail,
                            name = nameInput,
                            googleId = if (currentUser.googleId.isNotBlank()) currentUser.googleId else "goog_${System.currentTimeMillis()}"
                        )
                        viewModel.updateUserProfile(
                            name = nameInput,
                            village = villageInput,
                            language = languageInput,
                            state = stateInput,
                            district = districtInput,
                            isSeller = selectedRoleMode == UserRoleMode.SELLER || selectedRoleMode == UserRoleMode.BOTH,
                            storeName = storeNameInput,
                            phone = phoneInput
                        )
                        viewModel.updateUserRoleMode(selectedRoleMode)
                        showGoogleConnectDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
                ) {
                    Text("SAVE PROFILE")
                }
            },
            dismissButton = {
                TextButton(onClick = { showGoogleConnectDialog = false }) {
                    Text("Cancel")
                }
            }
        )

        if (showGoogleAccountPicker) {
            var emailInputText by remember { mutableStateOf(dialogEmail) }

            AlertDialog(
                onDismissRequest = { showGoogleAccountPicker = false },
                title = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            border = BorderStroke(1.5.dp, Color(0xFF4285F4)),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("G", fontWeight = FontWeight.ExtraBold, fontSize = 26.sp, color = Color(0xFF4285F4))
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Connect Google Account", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("Sign in with your Gmail account", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        val deviceEmail = if (currentUser.email.isNotBlank() && currentUser.email != "user@gmail.com") currentUser.email else "kmatrixstudio@gmail.com"
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFF4285F4).copy(alpha = 0.08f)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFF4285F4)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    dialogEmail = deviceEmail
                                    showGoogleAccountPicker = false
                                }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xFF4285F4),
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("G", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 18.sp)
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Device Google Account", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(deviceEmail, fontSize = 12.sp, color = Color(0xFF4285F4), fontWeight = FontWeight.SemiBold)
                                }
                                Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Select", tint = Color(0xFF4285F4), modifier = Modifier.size(20.dp))
                            }
                        }

                        Text("Or enter your Gmail address:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)

                        OutlinedTextField(
                            value = emailInputText,
                            onValueChange = { emailInputText = it },
                            label = { Text("Gmail Address") },
                            placeholder = { Text("your.name@gmail.com") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (emailInputText.isNotBlank()) {
                                dialogEmail = emailInputText
                            } else {
                                dialogEmail = "kmatrixstudio@gmail.com"
                            }
                            showGoogleAccountPicker = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4285F4)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("USE THIS GMAIL", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showGoogleAccountPicker = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }

    // Avatar Selection Dialog
    if (showAvatarPickerModal) {
        AlertDialog(
            onDismissRequest = { showAvatarPickerModal = false },
            title = { Text("Select Profile Photo", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Choose from Camera or Media Library:", style = MaterialTheme.typography.bodyMedium)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        avatarOptions.forEach { (url, label) ->
                            AsyncImage(
                                model = url,
                                contentDescription = label,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, PrimaryOrange, CircleShape)
                                    .clickable {
                                        viewModel.updateUserAvatar(url)
                                        showAvatarPickerModal = false
                                    }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAvatarPickerModal = false }) {
                    Text("Close")
                }
            }
        )
    }

    // Quick Update Phone Dialog
    if (showUpdatePhoneDialog) {
        AlertDialog(
            onDismissRequest = { showUpdatePhoneDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Phone, contentDescription = "Phone", tint = PrimaryOrange)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Update Phone Number", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Enter your primary mobile number. This will be used for delivery updates and seller contacts.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = quickPhoneInput,
                        onValueChange = { quickPhoneInput = it },
                        label = { Text("Phone Number") },
                        placeholder = { Text("+91 98765 43210") },
                        leadingIcon = { Icon(imageVector = Icons.Default.Call, contentDescription = null, tint = PrimaryOrange) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("quick_phone_input_field")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updatePhoneNumber(quickPhoneInput)
                        showUpdatePhoneDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                    modifier = Modifier.testTag("save_phone_button")
                ) {
                    Text("SAVE PHONE NUMBER", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showUpdatePhoneDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Unlink Google Confirmation Dialog
    if (showUnlinkGoogleConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showUnlinkGoogleConfirmDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.LinkOff, contentDescription = "Unlink", tint = Color(0xFFD32F2F))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Unlink Google Account?", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Text(
                    text = "Are you sure you want to disconnect ${currentUser.email}? Your profile and local data will remain saved, but cloud sync with Google will be disabled.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.unlinkGoogleAccount()
                        showUnlinkGoogleConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                    modifier = Modifier.testTag("confirm_unlink_google_button")
                ) {
                    Text("UNLINK ACCOUNT", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showUnlinkGoogleConfirmDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (orderToRate != null) {
        OrderRatingDialog(
            order = orderToRate!!,
            onDismiss = { orderToRate = null },
            onSubmitRating = { rating, comment ->
                viewModel.submitOrderReview(orderToRate!!.id, rating, comment)
                orderToRate = null
            }
        )
    }
}

@Composable
fun OrderDetailCard(
    order: Order,
    isBuyerTab: Boolean,
    allUsers: List<com.example.model.User>,
    onChatClick: (String, String) -> Unit,
    onRateOrder: (Order) -> Unit = {}
) {
    val dateFormat = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }
    val formattedDate = remember(order.createdAt) { dateFormat.format(Date(order.createdAt)) }

    val statusBgColor = when (order.status) {
        OrderStatus.PENDING -> PrimaryOrange.copy(alpha = 0.15f)
        OrderStatus.PREPARING -> SecondaryTeal.copy(alpha = 0.15f)
        OrderStatus.OUT_FOR_DELIVERY -> Color(0xFF2196F3).copy(alpha = 0.15f)
        OrderStatus.DELIVERED -> SuccessGreen.copy(alpha = 0.15f)
        OrderStatus.CANCELLED -> Color.Red.copy(alpha = 0.15f)
    }

    val statusTextColor = when (order.status) {
        OrderStatus.PENDING -> PrimaryOrange
        OrderStatus.PREPARING -> SecondaryTeal
        OrderStatus.OUT_FOR_DELIVERY -> Color(0xFF1976D2)
        OrderStatus.DELIVERED -> SuccessGreen
        OrderStatus.CANCELLED -> Color.Red
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row: Order ID & Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ORDER #${order.id}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryOrange
                )

                Surface(
                    color = statusBgColor,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = order.status.name,
                        color = statusTextColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "📅 $formattedDate • ${order.village}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Partner Info
            Text(
                text = if (isBuyerTab) "🏪 Store: ${order.storeName}" else "👤 Buyer: ${order.buyerName} (${order.buyerPhone})",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Items List
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                order.items.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "• ${item.foodItem.title} x${item.quantity}",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "₹${(item.foodItem.price * item.quantity).toInt()}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Total & Chat Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "Total Price", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(text = "₹${order.totalPrice.toInt()}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = PrimaryOrange)
                }

                val partnerId = if (isBuyerTab) order.sellerId else order.buyerId
                val partnerName = if (isBuyerTab) order.storeName else order.buyerName

                Button(
                    onClick = { onChatClick(partnerId, partnerName) },
                    colors = ButtonDefaults.buttonColors(containerColor = SecondaryTeal),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(imageVector = Icons.Default.Chat, contentDescription = "Chat", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isBuyerTab) "Chat Seller" else "Chat Buyer",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (isBuyerTab && order.status == OrderStatus.DELIVERED) {
                Spacer(modifier = Modifier.height(10.dp))
                if (order.isReviewed) {
                    Surface(
                        color = SuccessGreen.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("✓ Rated ", color = SuccessGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text("${order.rating ?: 5} ★", color = Color(0xFFFFB300), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                                if (!order.reviewComment.isNullOrBlank()) {
                                    Text(
                                        text = "\"${order.reviewComment}\"",
                                        fontSize = 12.sp,
                                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            TextButton(onClick = { onRateOrder(order) }) {
                                Text("Edit Review", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    Button(
                        onClick = { onRateOrder(order) },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("rate_order_button_profile_${order.id}")
                    ) {
                        Icon(imageVector = Icons.Default.Star, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("⭐ RATE & REVIEW PROVIDER", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun PermissionRow(
    title: String,
    usage: String,
    isGranted: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onRequest: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = if (isGranted) SuccessGreen else PrimaryOrange,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
            Text(usage, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(modifier = Modifier.width(8.dp))
        if (isGranted) {
            Surface(
                color = SuccessGreen.copy(alpha = 0.15f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "ALLOWED",
                    color = SuccessGreen,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        } else {
            Button(
                onClick = onRequest,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text("GRANT", fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
