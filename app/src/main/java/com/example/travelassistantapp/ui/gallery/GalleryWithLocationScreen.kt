package com.example.travelassistantapp.ui.gallery

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.travelassistantapp.R
import com.example.travelassistantapp.data.database.entity.LocationEntity
import com.example.travelassistantapp.data.database.entity.MediaEntity
import com.example.travelassistantapp.ui.components.ButtonTitleComp
import com.example.travelassistantapp.ui.state.GalleryUiState

@Composable
fun LocationGalleryScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
    viewModel: GalleryViewModel,
    locationId: Long
) {
    val chosenLocation by produceState<LocationEntity?>(initialValue = null, key1 = locationId) {
        value = viewModel.getLocationById(locationId)
    }
    // remember so a new flow isn't created on every recomposition
    val locationMediaFlow = remember(locationId) { viewModel.getLocationMedia(locationId) }
    val galleryUiState by locationMediaFlow.collectAsState()

    Scaffold(
        modifier = modifier,
        floatingActionButton = {
            CameraButton(
                navController = navController,
                locationId = locationId
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(paddingValues)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ButtonTitleComp(
                    navController = navController,
                    title = chosenLocation?.name ?: ""
                )
            }

            when (val state = galleryUiState) {
                is GalleryUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                is GalleryUiState.Empty -> {

                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.camera),
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Text(
                                text = state.message,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold
                            )

                            Text(
                                text = "Capture your first memory at this location!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                }
                is GalleryUiState.Success -> {
                    LocationGallery(
                        mediaEntities = state.images,
                        onDelete = viewModel::deleteMedia,
                        modifier = Modifier.weight(1f)
                    )
                }
                is GalleryUiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = state.exception,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LocationGallery(
    mediaEntities: List<MediaEntity>,
    onDelete: (MediaEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(
            items = mediaEntities,
            key = { it.id }
        ) { media ->
            DeletablePhoto(media = media, onDelete = onDelete)
        }
    }
}

@Composable
fun CameraButton(
    modifier: Modifier = Modifier,
    navController: NavController,
    locationId: Long = 0L
) {
    FloatingActionButton(
        modifier = modifier.size(64.dp),
        onClick = {
            navController.navigate("camera/$locationId")
        },
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary
    ) {
        Icon(
            painter = painterResource(id = R.drawable.camera),
            contentDescription = "Add photo"
        )
    }
}
