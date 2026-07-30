package com.example.ui.screens

import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.MarketplaceCategory
import com.example.model.MarketplaceItem
import com.example.model.MarketplaceType
import com.example.ui.MainViewModel
import com.example.ui.components.LocationFilterBar
import com.example.ui.theme.PrimaryOrange
import com.example.ui.theme.SecondaryTeal
import com.example.utils.ContextualPermissionDialog
import com.example.utils.DevicePermission
import com.example.utils.PermissionManager

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MarketplaceScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentUser by viewModel.currentUser.collectAsState()
    val marketplaceItems by viewModel.marketplaceItems.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedTabFilter by remember { mutableStateOf(0) } // 0: All, 1: For Sale, 2: Requests, 3: My Posts
    var selectedCategoryFilter by remember { mutableStateOf<MarketplaceCategory?>(null) }
    var selectedLocationFilter by remember { mutableStateOf("VILLAGE") } // "VILLAGE", "DISTRICT", "STATE", "ALL"

    var showCreatePostDialog by remember { mutableStateOf(false) }
    var showContactDialogItem by remember { mutableStateOf<MarketplaceItem?>(null) }

    // Filter Logic
    val filteredList = remember(
        marketplaceItems, searchQuery, selectedTabFilter, selectedCategoryFilter, selectedLocationFilter, currentUser
    ) {
        marketplaceItems.filter { item ->
            // Tab Filter
            val matchesTab = when (selectedTabFilter) {
                1 -> item.type == MarketplaceType.FOR_SALE
                2 -> item.type == MarketplaceType.REQUEST
                3 -> item.userId == currentUser.id
                else -> true
            }

            // Search Query
            val matchesSearch = searchQuery.isBlank() ||
                    item.title.contains(searchQuery, ignoreCase = true) ||
                    item.description.contains(searchQuery, ignoreCase = true) ||
                    item.userName.contains(searchQuery, ignoreCase = true)

            // Category Filter
            val matchesCategory = selectedCategoryFilter == null || item.category == selectedCategoryFilter

            // Location Filter
            val matchesLocation = when (selectedLocationFilter) {
                "VILLAGE" -> currentUser.village.isBlank() || item.village.equals(currentUser.village, ignoreCase = true)
                "DISTRICT" -> currentUser.district.isBlank() || item.district.equals(currentUser.district, ignoreCase = true)
                "STATE" -> currentUser.state.isBlank() || item.state.equals(currentUser.state, ignoreCase = true)
                else -> true
            }

            matchesTab && matchesSearch && matchesCategory && matchesLocation
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreatePostDialog = true },
                containerColor = PrimaryOrange,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.testTag("post_marketplace_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Post Item")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Post / Request", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        },
        modifier = modifier
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 12.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Location Scope Filter Component
            LocationFilterBar(
                currentUser = currentUser,
                selectedFilter = selectedLocationFilter,
                onFilterSelected = { selectedLocationFilter = it },
                matchingCount = filteredList.size,
                onLocationUpdated = { v, d, s ->
                    viewModel.repository.updateUserProfile(
                        name = currentUser.name,
                        village = v,
                        language = currentUser.language,
                        state = s,
                        district = d,
                        isSeller = currentUser.isSeller,
                        storeName = currentUser.storeName,
                        phone = currentUser.phone
                    )
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Search Input
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search items, tools, requests...", fontSize = 13.sp) },
                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = PrimaryOrange) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("marketplace_search_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Filter Tabs (All / For Sale / Requests / My Posts)
            TabRow(
                selectedTabIndex = selectedTabFilter,
                containerColor = Color.Transparent,
                contentColor = PrimaryOrange,
                indicator = { tabPositions ->
                    if (selectedTabFilter < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTabFilter]),
                            color = PrimaryOrange
                        )
                    }
                }
            ) {
                Tab(
                    selected = selectedTabFilter == 0,
                    onClick = { selectedTabFilter = 0 },
                    modifier = Modifier.testTag("tab_all_listings")
                ) {
                    Text("All", fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.padding(vertical = 10.dp))
                }
                Tab(
                    selected = selectedTabFilter == 1,
                    onClick = { selectedTabFilter = 1 },
                    modifier = Modifier.testTag("tab_for_sale")
                ) {
                    Text("🏷️ For Sale", fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.padding(vertical = 10.dp))
                }
                Tab(
                    selected = selectedTabFilter == 2,
                    onClick = { selectedTabFilter = 2 },
                    modifier = Modifier.testTag("tab_requests")
                ) {
                    Text("📢 Requests", fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.padding(vertical = 10.dp))
                }
                Tab(
                    selected = selectedTabFilter == 3,
                    onClick = { selectedTabFilter = 3 },
                    modifier = Modifier.testTag("tab_my_posts")
                ) {
                    Text("👤 My Posts", fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.padding(vertical = 10.dp))
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Category Chips Row
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    FilterChip(
                        selected = selectedCategoryFilter == null,
                        onClick = { selectedCategoryFilter = null },
                        label = { Text("All Categories", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryOrange,
                            selectedLabelColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
                items(MarketplaceCategory.values()) { category ->
                    FilterChip(
                        selected = selectedCategoryFilter == category,
                        onClick = {
                            selectedCategoryFilter = if (selectedCategoryFilter == category) null else category
                        },
                        label = { Text("${category.emoji} ${category.displayName}", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SecondaryTeal,
                            selectedLabelColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Listings List
            if (filteredList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("📦", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No Marketplace listings found",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Be the first neighbor to post an item for sale or request help!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { showCreatePostDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
                        ) {
                            Text("+ Create Post Now")
                        }
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredList, key = { it.id }) { item ->
                        MarketplaceItemCard(
                            item = item,
                            isCurrentUserPost = item.userId == currentUser.id,
                            onChatClick = {
                                val neighborUser = viewModel.repository.sampleUsers.find { it.id == item.userId }
                                if (neighborUser != null) {
                                    viewModel.selectChatPartner(neighborUser)
                                    viewModel.setSelectedTab(3) // Jump to Chat Screen
                                } else {
                                    Toast.makeText(context, "Opening chat with ${item.userName}...", Toast.LENGTH_SHORT).show()
                                    viewModel.setSelectedTab(3)
                                }
                            },
                            onCallClick = { showContactDialogItem = item },
                            onDeleteClick = { viewModel.deleteMarketplaceItem(item.id) }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }
    }

    // Modal Create Post Dialog
    if (showCreatePostDialog) {
        CreateMarketplacePostDialog(
            currentUser = currentUser,
            onDismiss = { showCreatePostDialog = false },
            onPublish = { newPost ->
                viewModel.addMarketplaceItem(newPost)
                showCreatePostDialog = false
            }
        )
    }

    // Contact Neighbor Dialog
    showContactDialogItem?.let { item ->
        AlertDialog(
            onDismissRequest = { showContactDialogItem = null },
            icon = {
                Icon(imageVector = Icons.Default.Call, contentDescription = null, tint = PrimaryOrange)
            },
            title = {
                Text("Contact Neighbor", fontWeight = FontWeight.Bold)
            },
            text = {
                Column {
                    Text("Name: ${item.userName}", fontWeight = FontWeight.SemiBold)
                    Text("Location: ${item.village}, ${item.district}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Phone: ${item.userPhone}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PrimaryOrange)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        Toast.makeText(context, "Calling ${item.userName} at ${item.userPhone}", Toast.LENGTH_SHORT).show()
                        showContactDialogItem = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
                ) {
                    Text("CALL NOW")
                }
            },
            dismissButton = {
                TextButton(onClick = { showContactDialogItem = null }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
fun MarketplaceItemCard(
    item: MarketplaceItem,
    isCurrentUserPost: Boolean,
    onChatClick: () -> Unit,
    onCallClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val isForSale = item.type == MarketplaceType.FOR_SALE
    val badgeColor = if (isForSale) PrimaryOrange else SecondaryTeal
    val badgeText = if (isForSale) "🏷️ FOR SALE" else "📢 NEIGHBOR REQUEST"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("marketplace_card_${item.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row (Badge + Category + Delete)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = badgeColor.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = badgeText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = badgeColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = "${item.category.emoji} ${item.category.displayName}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }

                    if (isCurrentUserPost) {
                        IconButton(
                            onClick = onDeleteClick,
                            modifier = Modifier
                                .size(28.dp)
                                .testTag("delete_marketplace_item_${item.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete Post",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Main Content Row (Image + Details)
            Row(modifier = Modifier.fillMaxWidth()) {
                if (item.imageUriOrUrl.isNotBlank()) {
                    AsyncImage(
                        model = item.imageUriOrUrl,
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(90.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = item.priceOrOffer,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = badgeColor
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = item.description,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Poster User Info & Actions
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        RoundedCornerShape(10.dp)
                    )
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = PrimaryOrange.copy(alpha = 0.2f),
                        modifier = Modifier.size(30.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = item.userName.take(1),
                                fontWeight = FontWeight.Bold,
                                color = PrimaryOrange,
                                fontSize = 12.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = item.userName,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "${item.village}, ${item.district}",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Action Buttons (Chat & Call)
                Row {
                    IconButton(
                        onClick = onCallClick,
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("call_button_${item.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Call,
                            contentDescription = "Call Neighbor",
                            tint = SecondaryTeal,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    Button(
                        onClick = onChatClick,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("chat_button_${item.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Chat,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Chat", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateMarketplacePostDialog(
    currentUser: com.example.model.User,
    onDismiss: () -> Unit,
    onPublish: (MarketplaceItem) -> Unit
) {
    val context = LocalContext.current
    var postType by remember { mutableStateOf(MarketplaceType.FOR_SALE) }
    var titleInput by remember { mutableStateOf("") }
    var priceInput by remember { mutableStateOf("") }
    var descriptionInput by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(MarketplaceCategory.FARM_PRODUCE) }
    var isCategoryDropdownExpanded by remember { mutableStateOf(false) }

    // Camera Capture State
    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var cameraPermissionGranted by remember { mutableStateOf(false) }
    var showPermissionModal by remember { mutableStateOf(false) }

    val permissionManager = remember(context) {
        PermissionManager(context) { _, granted ->
            cameraPermissionGranted = granted
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            capturedBitmap = bitmap
            Toast.makeText(context, "📸 Photo captured successfully!", Toast.LENGTH_SHORT).show()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (postType == MarketplaceType.FOR_SALE) Icons.Default.Sell else Icons.Default.SwapHoriz,
                    contentDescription = null,
                    tint = PrimaryOrange
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Post Item or Request", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Type Selector (For Sale vs Request)
                item {
                    Text("Select Post Type:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    if (postType == MarketplaceType.FOR_SALE) PrimaryOrange.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { postType = MarketplaceType.FOR_SALE }
                                .padding(8.dp)
                        ) {
                            RadioButton(
                                selected = postType == MarketplaceType.FOR_SALE,
                                onClick = { postType = MarketplaceType.FOR_SALE },
                                colors = RadioButtonDefaults.colors(selectedColor = PrimaryOrange)
                            )
                            Text("🏷️ For Sale", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    if (postType == MarketplaceType.REQUEST) SecondaryTeal.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { postType = MarketplaceType.REQUEST }
                                .padding(8.dp)
                        ) {
                            RadioButton(
                                selected = postType == MarketplaceType.REQUEST,
                                onClick = { postType = MarketplaceType.REQUEST },
                                colors = RadioButtonDefaults.colors(selectedColor = SecondaryTeal)
                            )
                            Text("📢 Request", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Camera Photo Capture Section
                item {
                    Text("Item Photo (Device Camera):", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (capturedBitmap != null) {
                                Image(
                                    bitmap = capturedBitmap!!.asImageBitmap(),
                                    contentDescription = "Captured Photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(140.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            if (permissionManager.isPermissionGranted(DevicePermission.CAMERA)) {
                                                try {
                                                    cameraLauncher.launch()
                                                } catch (e: Exception) {
                                                    Toast.makeText(context, "Could not open camera: ${e.message}", Toast.LENGTH_SHORT).show()
                                                }
                                            } else {
                                                showPermissionModal = true
                                            }
                                        }
                                    ) {
                                        Icon(imageVector = Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Retake", fontSize = 11.sp)
                                    }

                                    Button(
                                        onClick = { capturedBitmap = null },
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                                    ) {
                                        Text("Remove", fontSize = 11.sp)
                                    }
                                }
                            } else {
                                Button(
                                    onClick = {
                                        if (permissionManager.isPermissionGranted(DevicePermission.CAMERA)) {
                                            try {
                                                cameraLauncher.launch()
                                            } catch (e: Exception) {
                                                Toast.makeText(context, "Could not open camera: ${e.message}", Toast.LENGTH_SHORT).show()
                                            }
                                        } else {
                                            showPermissionModal = true
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("take_photo_camera_button")
                                ) {
                                    Icon(imageVector = Icons.Default.AddAPhoto, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("TAKE PHOTO WITH CAMERA", fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Captures real-time photo using device camera",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Title Input
                item {
                    OutlinedTextField(
                        value = titleInput,
                        onValueChange = { titleInput = it },
                        label = { Text("Title (e.g. 50kg Organic Wheat, Borrow Ladder)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("mkt_title_input"),
                        shape = RoundedCornerShape(10.dp)
                    )
                }

                // Category Dropdown
                item {
                    ExposedDropdownMenuBox(
                        expanded = isCategoryDropdownExpanded,
                        onExpandedChange = { isCategoryDropdownExpanded = !isCategoryDropdownExpanded }
                    ) {
                        OutlinedTextField(
                            value = "${selectedCategory.emoji} ${selectedCategory.displayName}",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Category") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isCategoryDropdownExpanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )

                        ExposedDropdownMenu(
                            expanded = isCategoryDropdownExpanded,
                            onDismissRequest = { isCategoryDropdownExpanded = false }
                        ) {
                            MarketplaceCategory.values().forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text("${cat.emoji} ${cat.displayName}") },
                                    onClick = {
                                        selectedCategory = cat
                                        isCategoryDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Price or Offer Input
                item {
                    OutlinedTextField(
                        value = priceInput,
                        onValueChange = { priceInput = it },
                        label = { Text(if (postType == MarketplaceType.FOR_SALE) "Price (e.g. ₹500, ₹100/day)" else "Offer / Rent (e.g. Borrow, ₹50 Rent)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("mkt_price_input"),
                        shape = RoundedCornerShape(10.dp)
                    )
                }

                // Description Input
                item {
                    OutlinedTextField(
                        value = descriptionInput,
                        onValueChange = { descriptionInput = it },
                        label = { Text("Description & Details") },
                        minLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("mkt_desc_input"),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (titleInput.isBlank()) {
                        Toast.makeText(context, "Please enter a title!", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    // Create Marketplace Item
                    val sampleImage = if (capturedBitmap != null) {
                        "https://images.unsplash.com/photo-1581092160607-ee22621dd758?w=500&auto=format&fit=crop" // Sample fallback if bitmap URI conversion is needed
                    } else {
                        when (selectedCategory) {
                            MarketplaceCategory.FARM_PRODUCE -> "https://images.unsplash.com/photo-1574323347407-f5e1ad6d020b?w=500&auto=format&fit=crop"
                            MarketplaceCategory.TOOLS_EQUIPMENT -> "https://images.unsplash.com/photo-1581092160607-ee22621dd758?w=500&auto=format&fit=crop"
                            MarketplaceCategory.HOUSEHOLD -> "https://images.unsplash.com/photo-1590736969955-71cc94801759?w=500&auto=format&fit=crop"
                            MarketplaceCategory.VEHICLES -> "https://images.unsplash.com/photo-1485965120184-e220f721d03e?w=500&auto=format&fit=crop"
                            MarketplaceCategory.SERVICES -> "https://images.unsplash.com/photo-1530267981608-bc70a27096ac?w=500&auto=format&fit=crop"
                            else -> "https://images.unsplash.com/photo-1586528116311-ad8dd3c8310d?w=500&auto=format&fit=crop"
                        }
                    }

                    val newPost = MarketplaceItem(
                        userId = currentUser.id,
                        userName = currentUser.name,
                        userPhone = currentUser.phone,
                        type = postType,
                        title = titleInput.trim(),
                        description = descriptionInput.ifBlank { "Available in ${currentUser.village} village." },
                        priceOrOffer = priceInput.ifBlank { if (postType == MarketplaceType.FOR_SALE) "₹100" else "Borrow" },
                        category = selectedCategory,
                        imageUriOrUrl = sampleImage,
                        village = currentUser.village.ifBlank { "Rampur" },
                        district = currentUser.district.ifBlank { "Jaipur" },
                        state = currentUser.state.ifBlank { "Rajasthan" }
                    )

                    onPublish(newPost)
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("publish_marketplace_button")
            ) {
                Text("PUBLISH POST", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )

    // Contextual Permission Modal
    if (showPermissionModal) {
        ContextualPermissionDialog(
            permission = DevicePermission.CAMERA,
            onDismiss = { showPermissionModal = false },
            onGranted = {
                cameraPermissionGranted = true
                try {
                    cameraLauncher.launch()
                } catch (e: Exception) {
                    Toast.makeText(context, "Could not open camera: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }
}
