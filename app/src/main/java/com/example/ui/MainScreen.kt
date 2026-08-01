package com.example.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.NotificationType
import com.example.ui.components.InAppNotificationBanner
import com.example.ui.components.NotificationCenterDialog
import com.example.ui.components.SellerAlertBanner
import androidx.compose.material.icons.filled.ShoppingBag
import com.example.ui.screens.MarketplaceScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.FoodOrderingScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SellerDashboardScreen
import com.example.ui.theme.AppTheme
import com.example.ui.theme.PrimaryOrange

import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import com.example.ui.components.NeighborScanDialog

data class NavItem(
    val title: String,
    val icon: ImageVector,
    val testTag: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: MainViewModel = viewModel()
) {
    val isDarkMode by viewModel.isDarkMode.collectAsState()
    val isOnboardingCompleted by viewModel.isOnboardingCompleted.collectAsState()
    val selectedTab by viewModel.selectedTab.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val allUsers = viewModel.repository.sampleUsers

    val isAlertPlaying by viewModel.isAlertPlaying.collectAsState()
    val alertRemainingSeconds by viewModel.alertRemainingSeconds.collectAsState()
    val activeSellerAlertOrder by viewModel.activeSellerAlertOrder.collectAsState()

    val notifications by viewModel.notifications.collectAsState()
    val latestBannerNotification by viewModel.latestBannerNotification.collectAsState()
    val showNotificationCenter by viewModel.showNotificationCenter.collectAsState()
    var showNeighborScanDialog by remember { mutableStateOf(false) }

    val unreadNotifCount = remember(notifications) { notifications.count { !it.isRead } }

    val navItems = listOf(
        NavItem("Home", Icons.Default.Home, "nav_home"),
        NavItem("Marketplace", Icons.Default.ShoppingBag, "nav_marketplace"),
        NavItem("Seller Hub", Icons.Default.Storefront, "nav_seller_hub"),
        NavItem("Friend Chat", Icons.Default.Chat, "nav_friend_chat"),
        NavItem("Profile", Icons.Default.AccountCircle, "nav_profile")
    )

    AppTheme(darkTheme = isDarkMode) {
        if (!isOnboardingCompleted) {
            OnboardingScreen(viewModel = viewModel)
        } else {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    painter = painterResource(id = R.drawable.app_logo),
                                    contentDescription = "Friends N Neighbour Logo",
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = when (selectedTab) {
                                        0 -> "Home & Kitchen Rasoi"
                                        1 -> "Neighbor Marketplace"
                                        2 -> "Seller Dashboard"
                                        3 -> "Friends N Neighbour Chat"
                                        else -> "Profile & Village Settings"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        },
                        actions = {
                            // QR / ID Scan Button next to Notification Bell
                            IconButton(
                                onClick = { showNeighborScanDialog = true },
                                modifier = Modifier.testTag("scan_neighbor_qr_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.QrCodeScanner,
                                    contentDescription = "Scan Neighbor QR / ID",
                                    tint = PrimaryOrange
                                )
                            }

                            // Notification Bell Icon with Badge
                            IconButton(
                                onClick = { viewModel.setShowNotificationCenter(true) },
                                modifier = Modifier.testTag("notification_bell_button")
                            ) {
                                BadgedBox(
                                    badge = {
                                        if (unreadNotifCount > 0) {
                                            Badge(
                                                containerColor = PrimaryOrange,
                                                contentColor = androidx.compose.ui.graphics.Color.White
                                            ) {
                                                Text(
                                                    text = if (unreadNotifCount > 9) "9+" else unreadNotifCount.toString(),
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 10.sp
                                                )
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Notifications,
                                        contentDescription = "Notifications Center",
                                        tint = if (unreadNotifCount > 0) PrimaryOrange else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            IconButton(
                                onClick = { viewModel.toggleDarkMode() },
                                modifier = Modifier.testTag("global_theme_toggle_button")
                            ) {
                                Icon(
                                    imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                                    contentDescription = if (isDarkMode) "Switch to Light Mode" else "Switch to Dark Mode",
                                    tint = PrimaryOrange
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            titleContentColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                },
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        navItems.forEachIndexed { index, item ->
                            NavigationBarItem(
                                selected = selectedTab == index,
                                onClick = { viewModel.setSelectedTab(index) },
                                icon = { Icon(imageVector = item.icon, contentDescription = item.title) },
                                label = { Text(item.title) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = PrimaryOrange,
                                    selectedTextColor = PrimaryOrange,
                                    indicatorColor = PrimaryOrange.copy(alpha = 0.15f)
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    // Seller Continuous Alert Banner overlay
                    SellerAlertBanner(
                        order = activeSellerAlertOrder,
                        isAlertPlaying = isAlertPlaying,
                        remainingSeconds = alertRemainingSeconds,
                        onStopSound = { viewModel.stopSellerAlertSound() }
                    )

                    // In-App Popup Banner Notification
                    InAppNotificationBanner(
                        notification = latestBannerNotification,
                        onDismiss = { viewModel.dismissBannerNotification() },
                        onClickAction = { notif ->
                            viewModel.dismissBannerNotification()
                            viewModel.markNotificationAsRead(notif.id)
                            when (notif.type) {
                                NotificationType.NEW_MESSAGE -> viewModel.setSelectedTab(3)
                                NotificationType.ORDER_STATUS_CHANGED -> viewModel.setSelectedTab(0)
                                NotificationType.NEW_ORDER -> viewModel.setSelectedTab(2)
                                NotificationType.BUYER_REQUEST -> {
                                    if (!notif.relatedId.isNullOrEmpty() && (currentUser.isSeller || currentUser.roleMode != com.example.model.UserRoleMode.BUYER)) {
                                        viewModel.acceptBuyerRequest(notif.relatedId)
                                    } else {
                                        viewModel.setSelectedTab(4)
                                    }
                                }
                                NotificationType.SYSTEM -> {}
                            }
                        }
                    )

                    Box(modifier = Modifier.weight(1f)) {
                        when (selectedTab) {
                            0 -> FoodOrderingScreen(viewModel = viewModel)
                            1 -> MarketplaceScreen(viewModel = viewModel)
                            2 -> {
                                // Check if user is restricted in Buyer mode
                                if (currentUser.roleMode == com.example.model.UserRoleMode.BUYER) {
                                    BuyerRestrictedSellerHub(
                                        onEnableSellerMode = {
                                            viewModel.updateUserRoleMode(com.example.model.UserRoleMode.BOTH)
                                        }
                                    )
                                } else {
                                    SellerDashboardScreen(viewModel = viewModel)
                                }
                            }
                            3 -> ChatScreen(viewModel = viewModel)
                            4 -> ProfileScreen(viewModel = viewModel)
                            else -> FoodOrderingScreen(viewModel = viewModel)
                        }
                    }
                }

                // Notification Center Modal
                if (showNotificationCenter) {
                    NotificationCenterDialog(
                        notifications = notifications,
                        onDismiss = { viewModel.setShowNotificationCenter(false) },
                        onNotificationClick = { notif ->
                            viewModel.setShowNotificationCenter(false)
                            viewModel.markNotificationAsRead(notif.id)
                            when (notif.type) {
                                NotificationType.NEW_MESSAGE -> viewModel.setSelectedTab(3)
                                NotificationType.ORDER_STATUS_CHANGED -> viewModel.setSelectedTab(0)
                                NotificationType.NEW_ORDER -> viewModel.setSelectedTab(2)
                                NotificationType.BUYER_REQUEST -> {
                                    if (!notif.relatedId.isNullOrEmpty() && (currentUser.isSeller || currentUser.roleMode != com.example.model.UserRoleMode.BUYER)) {
                                        viewModel.acceptBuyerRequest(notif.relatedId)
                                    } else {
                                        viewModel.setSelectedTab(4)
                                    }
                                }
                                NotificationType.SYSTEM -> {}
                            }
                        },
                        onMarkAllAsRead = { viewModel.markAllNotificationsAsRead() },
                        onClearAll = { viewModel.clearNotifications() },
                        onSimulateTestNotification = { type ->
                            viewModel.simulateTestNotification(type)
                        }
                    )
                }

                // Neighbor Scan Dialog
                if (showNeighborScanDialog) {
                    NeighborScanDialog(
                        allUsers = allUsers,
                        currentUser = currentUser,
                        onDismiss = { showNeighborScanDialog = false },
                        onChatWithUser = { partner ->
                            viewModel.selectChatPartner(partner)
                            viewModel.setSelectedTab(3) // Switch to Chat tab
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun BuyerRestrictedSellerHub(onEnableSellerMode: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) {
        androidx.compose.material3.Card(
            shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
            colors = androidx.compose.material3.CardDefaults.cardColors(
                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant
            ),
            elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Storefront,
                    contentDescription = "Seller Hub Restricted",
                    tint = PrimaryOrange,
                    modifier = Modifier.size(64.dp)
                )

                Text(
                    text = "Seller Hub Restricted",
                    style = androidx.compose.material3.MaterialTheme.typography.headlineSmall,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                )

                Text(
                    text = "You are currently in 'Buyer Only' mode. Switch to 'Seller' or 'Both' mode to list home-cooked food and view customer orders.",
                    style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                )

                androidx.compose.material3.Button(
                    onClick = onEnableSellerMode,
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
                ) {
                    Text("ENABLE SELLER / BOTH MODE", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                }
            }
        }
    }
}
