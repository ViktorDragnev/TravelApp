package com.example.travelassistantapp.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavController
import com.example.csoftproject.ui.theme.IconButtonSize
import com.example.travelassistantapp.R

@Composable
fun FloatingNavButton(navController: NavController, modifier: Modifier, navigation: String, icon: Int) {

    IconButton(
        modifier = modifier,
        onClick = { navController.navigate(navigation)},
    ) {
        Icon(
            painter = painterResource(icon),
            tint = MaterialTheme.colorScheme.primary,
            contentDescription = navigation
        )
    }
}