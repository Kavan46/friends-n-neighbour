package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EditLocation
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.User
import com.example.ui.theme.PrimaryOrange
import com.example.ui.theme.SecondaryTeal

/**
 * Reusable location filter bar allowing users to toggle content visibility by:
 * - Village
 * - District
 * - State
 * - All Locations
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LocationFilterBar(
    currentUser: User,
    selectedFilter: String, // "VILLAGE", "DISTRICT", "STATE", "ALL"
    onFilterSelected: (String) -> Unit,
    matchingCount: Int,
    onLocationUpdated: (village: String, district: String, state: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showEditLocationDialog by remember { mutableStateOf(false) }

    val villageName = currentUser.village.ifBlank { "Rampur" }
    val districtName = currentUser.district.ifBlank { "Jaipur" }
    val stateName = currentUser.state.ifBlank { "Rajasthan" }

    val activeScopeText = when (selectedFilter) {
        "VILLAGE" -> "🏡 $villageName Village Only"
        "DISTRICT" -> "🏛️ $districtName District Scope"
        "STATE" -> "🗺️ $stateName State Scope"
        else -> "🌐 All Locations (Unfiltered)"
    }

    val activeScopeColor = when (selectedFilter) {
        "VILLAGE" -> PrimaryOrange
        "DISTRICT" -> SecondaryTeal
        "STATE" -> Color(0xFF1E88E5)
        else -> MaterialTheme.colorScheme.primary
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("location_filter_bar"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        border = BorderStroke(1.dp, activeScopeColor.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Header Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = activeScopeColor.copy(alpha = 0.15f),
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = activeScopeColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "LOCATION VISIBILITY FILTER",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = activeScopeText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = activeScopeColor
                        )
                    }
                }

                IconButton(
                    onClick = { showEditLocationDialog = true },
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("edit_location_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.EditLocation,
                        contentDescription = "Edit Location",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Interactive Filter Toggle Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    FilterChip(
                        selected = selectedFilter == "VILLAGE",
                        onClick = { onFilterSelected("VILLAGE") },
                        label = {
                            Text(
                                text = "🏡 Village ($villageName)",
                                fontSize = 12.sp,
                                fontWeight = if (selectedFilter == "VILLAGE") FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryOrange,
                            selectedLabelColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("filter_chip_village")
                    )
                }
                item {
                    FilterChip(
                        selected = selectedFilter == "DISTRICT",
                        onClick = { onFilterSelected("DISTRICT") },
                        label = {
                            Text(
                                text = "🏛️ District ($districtName)",
                                fontSize = 12.sp,
                                fontWeight = if (selectedFilter == "DISTRICT") FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SecondaryTeal,
                            selectedLabelColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("filter_chip_district")
                    )
                }
                item {
                    FilterChip(
                        selected = selectedFilter == "STATE",
                        onClick = { onFilterSelected("STATE") },
                        label = {
                            Text(
                                text = "🗺️ State ($stateName)",
                                fontSize = 12.sp,
                                fontWeight = if (selectedFilter == "STATE") FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF1E88E5),
                            selectedLabelColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("filter_chip_state")
                    )
                }
                item {
                    FilterChip(
                        selected = selectedFilter == "ALL",
                        onClick = { onFilterSelected("ALL") },
                        label = {
                            Text(
                                text = "🌐 All Locations",
                                fontSize = 12.sp,
                                fontWeight = if (selectedFilter == "ALL") FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("filter_chip_all")
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Sub-status item match counter
            Surface(
                color = activeScopeColor.copy(alpha = 0.1f),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Visibility Match:",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Showing $matchingCount item${if (matchingCount == 1) "" else "s"}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = activeScopeColor
                    )
                }
            }
        }
    }

    // Custom Location Edit Modal Dialog
    if (showEditLocationDialog) {
        var inputVillage by remember { mutableStateOf(currentUser.village) }
        var inputDistrict by remember { mutableStateOf(currentUser.district) }
        var inputState by remember { mutableStateOf(currentUser.state) }

        AlertDialog(
            onDismissRequest = { showEditLocationDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.EditLocation, contentDescription = null, tint = PrimaryOrange)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Change Your Location", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Update your local village, district, and state to filter food items and nearby sellers accurately.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = inputVillage,
                        onValueChange = { inputVillage = it },
                        label = { Text("🏡 Village Name") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("location_dialog_village_input"),
                        shape = RoundedCornerShape(10.dp)
                    )

                    OutlinedTextField(
                        value = inputDistrict,
                        onValueChange = { inputDistrict = it },
                        label = { Text("🏛️ District") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("location_dialog_district_input"),
                        shape = RoundedCornerShape(10.dp)
                    )

                    OutlinedTextField(
                        value = inputState,
                        onValueChange = { inputState = it },
                        label = { Text("🗺️ State") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("location_dialog_state_input"),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onLocationUpdated(
                            inputVillage.ifBlank { "Rampur" },
                            inputDistrict.ifBlank { "Jaipur" },
                            inputState.ifBlank { "Rajasthan" }
                        )
                        showEditLocationDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("save_location_button")
                ) {
                    Text("SAVE LOCATION", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditLocationDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
