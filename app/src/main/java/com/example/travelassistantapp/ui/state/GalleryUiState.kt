package com.example.travelassistantapp.ui.state

import com.example.travelassistantapp.data.database.entity.MediaEntity

sealed class GalleryUiState {
    object Loading : GalleryUiState()
    data class Success(val images: List<MediaEntity>) : GalleryUiState()
    data class Error(val exception: String) : GalleryUiState()
    data class Empty(val message: String) : GalleryUiState()
}