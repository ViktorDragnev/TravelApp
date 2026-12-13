package com.example.travelassistantapp.ui.state

import com.example.travelassistantapp.data.database.entity.BookingEntity

sealed class BookingUiState {
    object Loading : BookingUiState()
    data class Success(val bookingEntities: List<BookingEntity>) : BookingUiState()
    data class Error(val exception: String?) : BookingUiState()
    data class Empty(val message: String) : BookingUiState()
}