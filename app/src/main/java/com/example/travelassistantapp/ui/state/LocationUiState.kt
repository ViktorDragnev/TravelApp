package com.example.travelassistantapp.ui.state

import com.example.travelassistantapp.data.database.entity.LocationEntity

sealed class LocationUiState {
    object Loading : LocationUiState()
    data class Success(val locationEntities: List<LocationEntity>) : LocationUiState()
    data class Error(val exception: Exception) : LocationUiState()
    data class Empty(val message: String) : LocationUiState()
}