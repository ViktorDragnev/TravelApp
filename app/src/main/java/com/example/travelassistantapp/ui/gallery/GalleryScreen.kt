package com.example.travelassistantapp.ui.gallery

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.travelassistantapp.R
import com.example.travelassistantapp.data.database.entity.LocationEntity
import com.example.travelassistantapp.data.database.entity.MediaEntity
import com.example.travelassistantapp.navigation.BottomNavItem

@Composable
fun Gallery(
    modifier: Modifier = Modifier,
    viewModel: GalleryViewModel
) {
    GalleryScreen(
        modifier = modifier,
        viewModel = viewModel
    )
}

@Composable
fun GalleryScreen(
    modifier: Modifier = Modifier,
    viewModel: GalleryViewModel
) {

    val locationsMedia = viewModel.allMedia.collectAsStateWithLifecycle().value
    val locations = viewModel.allLocations.collectAsStateWithLifecycle().value

    Column(
        modifier = modifier
    ) {
        if (locationsMedia.isEmpty()) {
            com.example.travelassistantapp.ui.components.EmptyListState("No photos yet")
        } else {
            MainGallery(
                gallery = locationsMedia,
                locations = locations,
                onDelete = viewModel::deleteMedia,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun MainGallery(
    gallery: List<MediaEntity>,
    locations: List<LocationEntity>,
    onDelete: (MediaEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val locationMap = locations.associateBy { it.id }
    val groupedByLocation = gallery.groupBy { it.locationId }
    val assignedGroups = groupedByLocation.filterKeys { it != null }
    val unassigned = groupedByLocation[null] ?: emptyList()

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        assignedGroups.forEach { (locationId, mediaList) ->
            val locationName = locationMap[locationId]?.name ?: "Location #$locationId"
            galleryGroup(
                key = "location_$locationId",
                title = locationName,
                media = mediaList,
                onDelete = onDelete
            )
        }
        if (unassigned.isNotEmpty()) {
            galleryGroup("unassigned", "Unassigned", unassigned, onDelete)
        }
    }
}

private fun LazyGridScope.galleryGroup(
    key: String,
    title: String,
    media: List<MediaEntity>,
    onDelete: (MediaEntity) -> Unit
) {
    item(key = "header_$key", span = { GridItemSpan(maxLineSpan) }) {
        Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
    }
    items(items = media, key = { "media_${it.id}" }) { m ->
        DeletablePhoto(media = m, onDelete = onDelete)
    }
}


