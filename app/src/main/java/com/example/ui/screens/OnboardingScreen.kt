package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Storefront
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel
import com.example.ui.theme.PrimaryOrange
import com.example.ui.theme.SecondaryTeal
import com.example.ui.theme.SuccessGreen

data class OnboardingPage(
    val title: String,
    val description: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val badge: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    viewModel: MainViewModel
) {
    val currentUser by viewModel.currentUser.collectAsState()

    var currentPage by remember { mutableIntStateOf(0) }
    var isSetupFormStep by remember { mutableStateOf(false) }

    // User Form State Fields
    var nameInput by remember { mutableStateOf(currentUser.name) }
    var phoneInput by remember { mutableStateOf(if (currentUser.phone.isNotBlank()) currentUser.phone else "+91 ") }
    var googleEmailInput by remember { mutableStateOf(if (currentUser.email.isNotBlank() && currentUser.email != "user@gmail.com") currentUser.email else "") }
    var villageInput by remember { mutableStateOf(currentUser.village) }
    var languageInput by remember { mutableStateOf(if (currentUser.language.isNotBlank()) currentUser.language else "Hindi (हिंदी)") }
    var stateInput by remember { mutableStateOf(if (currentUser.state.isNotBlank()) currentUser.state else "Rajasthan") }
    var districtInput by remember { mutableStateOf(currentUser.district) }

    var expandedStateDropdown by remember { mutableStateOf(false) }
    var expandedLanguageDropdown by remember { mutableStateOf(false) }

    val indianStates = listOf(
        "Rajasthan", "Uttar Pradesh", "Bihar", "Madhya Pradesh",
        "Maharashtra", "Punjab", "Haryana", "Gujarat",
        "Tamil Nadu", "West Bengal", "Karnataka", "Kerala",
        "Delhi", "Andhra Pradesh", "Telangana", "Assam", "Odisha"
    )

    val languageOptions = listOf(
        "Hindi (हिंदी)", "English", "Bengali (বাংলা)",
        "Marathi (मराठी)", "Telugu (తెలుగు)", "Tamil (தமிழ்)",
        "Gujarati (ગુજરાતી)", "Punjabi (ਪੰਜਾਬੀ)", "Bhojpuri (भोजपुरी)",
        "Kannada (ಕನ್ನಡ)", "Malayalam (മലയാളം)"
    )

    var isFirebaseSavedAlertShown by remember { mutableStateOf(false) }
    var showGoogleAccountPicker by remember { mutableStateOf(false) }

    val onboardingPages = listOf(
        OnboardingPage(
            title = "Welcome to Friends & Neighbours!",
            description = "Connect with trusted friends, local sellers, and neighbours across villages in your district.",
            icon = Icons.Default.People,
            badge = "COMMUNITY FIRST"
        ),
        OnboardingPage(
            title = "Village Marketplace & Food",
            description = "Order home-cooked local meals or list your own rasoi dishes with instant 10s sound order alerts!",
            icon = Icons.Default.Restaurant,
            badge = "FRESH & LOCAL"
        ),
        OnboardingPage(
            title = "Google Auth & Location Profile",
            description = "Quick Google account connection and village setup to match with friends & neighbours nearby.",
            icon = Icons.Default.AccountCircle,
            badge = "EASY SIGN-IN"
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.app_logo),
                            contentDescription = "Friends N Neighbour Logo",
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Friends N Neighbour",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                actions = {
                    // Skip button on top
                    if (!isSetupFormStep) {
                        TextButton(
                            onClick = { isSetupFormStep = true },
                            modifier = Modifier.testTag("onboarding_skip_button")
                        ) {
                            Text(
                                text = "SKIP",
                                color = PrimaryOrange,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            if (!isSetupFormStep) {
                // WALKTHROUGH PAGES
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    val page = onboardingPages[currentPage]

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Surface(
                            color = PrimaryOrange.copy(alpha = 0.12f),
                            shape = CircleShape,
                            modifier = Modifier.size(120.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = page.icon,
                                    contentDescription = page.title,
                                    tint = PrimaryOrange,
                                    modifier = Modifier.size(64.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Surface(
                            color = SecondaryTeal.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = page.badge,
                                color = SecondaryTeal,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = page.title,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = page.description,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // BOTTOM ACTION BAR WITH DOTS & NEXT BUTTON
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Page Dots
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(bottom = 20.dp)
                        ) {
                            onboardingPages.indices.forEach { index ->
                                Box(
                                    modifier = Modifier
                                        .size(if (currentPage == index) 24.dp else 8.dp, 8.dp)
                                        .clip(CircleShape)
                                        .background(if (currentPage == index) PrimaryOrange else Color.Gray.copy(alpha = 0.3f))
                                )
                            }
                        }

                        // DIRECT GOOGLE GMAIL SIGN-IN BUTTON
                        Button(
                            onClick = {
                                showGoogleAccountPicker = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                            border = BorderStroke(1.5.dp, Color(0xFF4285F4)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("direct_google_gmail_button")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White,
                                    border = BorderStroke(1.dp, Color(0xFFE0E0E0)),
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("G", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = Color(0xFF4285F4))
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Sign in with Google Account",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Color(0xFF4285F4)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // NEXT / GET STARTED BUTTON
                        Button(
                            onClick = {
                                if (currentPage < onboardingPages.size - 1) {
                                    currentPage++
                                } else {
                                    isSetupFormStep = true
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("onboarding_next_button")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (currentPage < onboardingPages.size - 1) "NEXT" else "GET STARTED & SETUP DETAILS",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(imageVector = Icons.Default.ArrowForward, contentDescription = "Next")
                            }
                        }
                    }
                }
            } else {
                // STEP 2: GOOGLE AUTH & USER DETAILS FORM
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    color = Color(0xFF4285F4).copy(alpha = 0.15f),
                                    shape = CircleShape,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("G", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = Color(0xFF4285F4))
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text("Google Sign-In Account", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("Select your Gmail account from device", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            if (googleEmailInput.isNotBlank()) {
                                Surface(
                                    color = SuccessGreen.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, SuccessGreen),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Connected", tint = SuccessGreen, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Connected Google Account", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = SuccessGreen)
                                            }
                                            Text(googleEmailInput, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        }

                                        TextButton(onClick = { showGoogleAccountPicker = true }) {
                                            Text("Switch", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF4285F4))
                                        }
                                    }
                                }
                            } else {
                                Button(
                                    onClick = { showGoogleAccountPicker = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4285F4)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(imageVector = Icons.Default.AccountCircle, contentDescription = null, tint = Color.White)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("SELECT GOOGLE ACCOUNT (GMAIL)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = googleEmailInput,
                                onValueChange = { googleEmailInput = it },
                                label = { Text("Gmail Address") },
                                placeholder = { Text("e.g. name@gmail.com") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }

                    // PROFILE QUESTIONS FORM
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text("Tell Us About Yourself", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Please answer these details to connect with neighbours nearby:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                            Spacer(modifier = Modifier.height(16.dp))

                            // 1. Name Question
                            OutlinedTextField(
                                value = nameInput,
                                onValueChange = { nameInput = it },
                                label = { Text("Full Name *") },
                                placeholder = { Text("e.g. Ramesh Kumar") },
                                leadingIcon = { Icon(imageVector = Icons.Default.AccountCircle, contentDescription = null) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("onboarding_name_input"),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // 2. Phone Number Question
                            OutlinedTextField(
                                value = phoneInput,
                                onValueChange = { phoneInput = it },
                                label = { Text("Phone Number *") },
                                placeholder = { Text("e.g. +91 9876543210") },
                                leadingIcon = { Icon(imageVector = Icons.Default.Phone, contentDescription = null) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("onboarding_phone_input"),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // 3. Village Question
                            OutlinedTextField(
                                value = villageInput,
                                onValueChange = { villageInput = it },
                                label = { Text("Village / Gram Panchayat *") },
                                placeholder = { Text("e.g. Rampur, Sundarpur") },
                                leadingIcon = { Icon(imageVector = Icons.Default.LocationOn, contentDescription = null) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("onboarding_village_input"),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // 4. Language Question (Dropdown Selection)
                            ExposedDropdownMenuBox(
                                expanded = expandedLanguageDropdown,
                                onExpandedChange = { expandedLanguageDropdown = !expandedLanguageDropdown },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedTextField(
                                    value = languageInput,
                                    onValueChange = { },
                                    readOnly = true,
                                    label = { Text("Preferred Language *") },
                                    leadingIcon = { Icon(imageVector = Icons.Default.Language, contentDescription = null) },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedLanguageDropdown) },
                                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                                    modifier = Modifier
                                        .menuAnchor()
                                        .fillMaxWidth()
                                        .testTag("onboarding_language_input"),
                                    shape = RoundedCornerShape(12.dp)
                                )

                                ExposedDropdownMenu(
                                    expanded = expandedLanguageDropdown,
                                    onDismissRequest = { expandedLanguageDropdown = false }
                                ) {
                                    languageOptions.forEach { option ->
                                        DropdownMenuItem(
                                            text = { Text(option, fontWeight = if (languageInput == option) FontWeight.Bold else FontWeight.Normal) },
                                            onClick = {
                                                languageInput = option
                                                expandedLanguageDropdown = false
                                            }
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // 5. District Question
                            OutlinedTextField(
                                value = districtInput,
                                onValueChange = { districtInput = it },
                                label = { Text("District *") },
                                placeholder = { Text("e.g. Jaipur, Varanasi, Pune") },
                                leadingIcon = { Icon(imageVector = Icons.Default.LocationOn, contentDescription = null) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("onboarding_district_input"),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // 6. State Question (Dropdown Selection)
                            ExposedDropdownMenuBox(
                                expanded = expandedStateDropdown,
                                onExpandedChange = { expandedStateDropdown = !expandedStateDropdown },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedTextField(
                                    value = stateInput,
                                    onValueChange = { },
                                    readOnly = true,
                                    label = { Text("State *") },
                                    leadingIcon = { Icon(imageVector = Icons.Default.LocationOn, contentDescription = null) },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedStateDropdown) },
                                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                                    modifier = Modifier
                                        .menuAnchor()
                                        .fillMaxWidth()
                                        .testTag("onboarding_state_input"),
                                    shape = RoundedCornerShape(12.dp)
                                )

                                ExposedDropdownMenu(
                                    expanded = expandedStateDropdown,
                                    onDismissRequest = { expandedStateDropdown = false }
                                ) {
                                    indianStates.forEach { option ->
                                        DropdownMenuItem(
                                            text = { Text(option, fontWeight = if (stateInput == option) FontWeight.Bold else FontWeight.Normal) },
                                            onClick = {
                                                stateInput = option
                                                expandedStateDropdown = false
                                            }
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Secure Account & Location Sync Note
                            Surface(
                                color = SecondaryTeal.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(12.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.CloudDone, contentDescription = null, tint = SecondaryTeal)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text("Profile & Location Synchronized", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = SecondaryTeal)
                                        Text("Your details will connect you with nearby sellers, friends, and village orders.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            // SAVE DATA & ENTER APP BUTTON
                            Button(
                                onClick = {
                                    val finalName = if (nameInput.isNotBlank()) nameInput else "Village Friend"
                                    val finalPhone = if (phoneInput.isNotBlank()) phoneInput else "+91 9876543210"
                                    val finalVillage = if (villageInput.isNotBlank()) villageInput else "Rampur"
                                    val finalLanguage = if (languageInput.isNotBlank()) languageInput else "Hindi"
                                    val finalDistrict = if (districtInput.isNotBlank()) districtInput else "Jaipur"
                                    val finalState = if (stateInput.isNotBlank()) stateInput else "Rajasthan"

                                    // Save in Google auth & user profile
                                    viewModel.loginWithGoogle(
                                        email = googleEmailInput.ifBlank { "kmatrixstudio@gmail.com" },
                                        name = finalName,
                                        googleId = "goog_${System.currentTimeMillis()}"
                                    )

                                    viewModel.updateUserProfile(
                                        name = finalName,
                                        village = finalVillage,
                                        language = finalLanguage,
                                        state = finalState,
                                        district = finalDistrict,
                                        phone = finalPhone
                                    )

                                    viewModel.completeOnboarding()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("onboarding_save_enter_app_button")
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("SAVE & ENTER APP", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Google Account Chooser Dialog
    if (showGoogleAccountPicker) {
        var emailInputText by remember { mutableStateOf(googleEmailInput) }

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
                                googleEmailInput = deviceEmail
                                isSetupFormStep = true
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
                        googleEmailInput = if (emailInputText.isNotBlank()) emailInputText else "kmatrixstudio@gmail.com"
                        isSetupFormStep = true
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

private fun String.takeBefore(delimiter: String): String {
    val index = indexOf(delimiter)
    return if (index != -1) substring(0, index) else this
}
