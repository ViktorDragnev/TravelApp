package com.example.travelassistantapp.navigation

fun getBottomItemList(): List<BottomNavItem> {
    return listOf(
        BottomNavItem.MapScreen,
        BottomNavItem.Gallery,
        BottomNavItem.MainScreen,
        BottomNavItem.BookedTravels,
        BottomNavItem.Profile
    )
}