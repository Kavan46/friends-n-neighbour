package com.example.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.example.ui.theme.PrimaryOrange

enum class DevicePermission(
    val title: String,
    val description: String,
    val androidPermissions: Array<String>,
    val icon: ImageVector
) {
    LOCATION(
        title = "Location Permission",
        description = "Friends & Neighbours uses your location to discover home-cooked food sellers, friends, and neighbours in your village, district, and state.",
        androidPermissions = arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ),
        icon = Icons.Default.LocationOn
    ),
    CAMERA(
        title = "Camera Permission",
        description = "Allows taking photos of fresh kitchen dishes, seller food items, and profile pictures directly in the app.",
        androidPermissions = arrayOf(Manifest.permission.CAMERA),
        icon = Icons.Default.CameraAlt
    ),
    MEDIA_STORAGE(
        title = "Media & Storage Permission",
        description = "Allows picking dish images from your gallery to attach in buyer-seller chats and list new items in the marketplace.",
        androidPermissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(Manifest.permission.READ_MEDIA_IMAGES)
        } else {
            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        },
        icon = Icons.Default.PhotoLibrary
    ),
    NOTIFICATIONS(
        title = "Notification Permission",
        description = "Ensures instant sound alerts and notification sound when buyers place new food orders or send urgent messages.",
        androidPermissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            emptyArray()
        },
        icon = Icons.Default.Notifications
    )
}

class PermissionManager(
    private val context: Context,
    private val onPermissionResult: (DevicePermission, Boolean) -> Unit
) {
    fun isPermissionGranted(permission: DevicePermission): Boolean {
        if (permission.androidPermissions.isEmpty()) return true
        return permission.androidPermissions.all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
    }
}

@Composable
fun rememberPermissionLauncher(
    permission: DevicePermission,
    onResult: (Boolean) -> Unit
): () -> Unit {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val allGranted = results.values.all { it }
        onResult(allGranted)
    }

    return {
        if (permission.androidPermissions.isNotEmpty()) {
            launcher.launch(permission.androidPermissions)
        } else {
            onResult(true)
        }
    }
}

@Composable
fun ContextualPermissionDialog(
    permission: DevicePermission,
    onDismiss: () -> Unit,
    onGranted: () -> Unit
) {
    val launchPermission = rememberPermissionLauncher(permission = permission) { isGranted ->
        if (isGranted) {
            onGranted()
        }
        onDismiss()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = permission.icon,
                contentDescription = permission.title,
                tint = PrimaryOrange
            )
        },
        title = {
            Text(text = permission.title, style = MaterialTheme.typography.titleMedium)
        },
        text = {
            Text(text = permission.description, style = MaterialTheme.typography.bodyMedium)
        },
        confirmButton = {
            Button(
                onClick = { launchPermission() },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
            ) {
                Text("GRANT PERMISSION")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Not Now")
            }
        }
    )
}
