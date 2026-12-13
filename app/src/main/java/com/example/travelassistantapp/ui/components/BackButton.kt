package com.example.travelassistantapp.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavController
import com.example.csoftproject.ui.theme.ExtraLargePadding
import com.example.csoftproject.ui.theme.IconButtonSize
import com.example.csoftproject.ui.theme.LargePadding
import com.example.travelassistantapp.R

@Composable
fun BackButton(navController: NavController, modifier: Modifier) {

    IconButton(
        modifier = Modifier
            .size(IconButtonSize),
        onClick = { navController.popBackStack() },
    ) {
        Icon(
            painter = painterResource(R.drawable.back),
            tint = MaterialTheme.colorScheme.primary,
            contentDescription = "back_button"
        )
    }
}

@Composable
fun ButtonTitleComp(
    modifier: Modifier = Modifier,
    navController: NavController,
    title: String
) {

    Box(
        modifier = Modifier.fillMaxWidth().padding(LargePadding),
        contentAlignment = Alignment.CenterStart
    ) {
        BackButton(
            navController = navController,
            modifier = Modifier,
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(ExtraLargePadding).align(Alignment.Center)
        )
    }
}