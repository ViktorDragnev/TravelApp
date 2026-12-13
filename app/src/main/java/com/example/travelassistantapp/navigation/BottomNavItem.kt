package com.example.travelassistantapp.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector


sealed class BottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object InitialScreen : BottomNavItem(
        route = "initial",
        title = "InitialScreen",
        icon = Icons.Default.Map,
    )

    object MainScreen : BottomNavItem(
        route = "main",
        title = "Dashboard",
        icon = Icons.Default.Dashboard
    )

    object MapScreen : BottomNavItem(
        route = "map",
        title = "Maps",
        icon = Icons.Default.Map
    )

    object Gallery : BottomNavItem(
        route = "gallery",
        title = "Gallery",
        icon = Icons.Default.Camera
    )

    object Profile : BottomNavItem(
        route = "profile",
        title = "Profile",
        icon = Icons.Default.Person
    )

    object BookedTravels : BottomNavItem(
        route = "booking",
        title = "Bookings",
        icon = Icons.Default.Flight
    )
}