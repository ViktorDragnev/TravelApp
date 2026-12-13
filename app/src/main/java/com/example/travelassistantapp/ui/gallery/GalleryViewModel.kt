package com.example.travelassistantapp.ui.gallery

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.travelassistantapp.data.database.entity.LocationEntity
import com.example.travelassistantapp.data.database.entity.MediaEntity
import com.example.travelassistantapp.data.repository.ILocationRepository
import com.example.travelassistantapp.data.repository.IMediaRepository
import com.example.travelassistantapp.ui.state.BookingUiState
import com.example.travelassistantapp.ui.camera.DeletePhotoFromDeviceUseCase
import com.example.travelassistantapp.ui.state.GalleryUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GalleryViewModel(
    private val mediaRepository: IMediaRepository,
    private val locationRepository: ILocationRepository,
    private val deletePhotoFromDevice: DeletePhotoFromDeviceUseCase
) : ViewModel() {

    private val _galleryUiState = MutableStateFlow<GalleryUiState>(GalleryUiState.Loading)
    val galleryUiState = _galleryUiState.asStateFlow()

    private val _locations = MutableStateFlow<List<LocationEntity>>(emptyList())
    val locations = _locations.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing = _isRefreshing.asStateFlow()

    val allLocations: StateFlow<List<LocationEntity>> =
        locationRepository.getAllLocations()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    val allMedia: StateFlow<List<MediaEntity>> =
        mediaRepository.getAllMedia()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    fun loadLocationWithImages(locationId: Long){
        viewModelScope.launch {
            try {
                _galleryUiState.value = GalleryUiState.Loading

                delay(1000)

                mediaRepository.getMediaByLocation(locationId)
                    .collect { media ->
                        _galleryUiState.value = when {
                            media.isEmpty() -> GalleryUiState.Empty("No bookings found")
                            else -> GalleryUiState.Success(media)
                        }
                        _isRefreshing.value = false
                    }
            } catch (_: Exception) {
                _galleryUiState.value = GalleryUiState.Error("Error occurred when tried to load images")
            }
        }
    }

    fun getLocationMedia(locationId: Long): StateFlow<GalleryUiState> {
        return mediaRepository
            .getMediaByLocation(locationId)
            .map { mediaList ->
                if (mediaList.isEmpty()) {
                    GalleryUiState.Empty("No memories yet")
                } else {
                    GalleryUiState.Success(mediaList)
                }
            }
            .catch { exception ->
                emit(GalleryUiState.Error("Could not load memories"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = GalleryUiState.Loading
            )
    }

    suspend fun getLocationById(id: Long): LocationEntity? {
        return locationRepository.getLocationById(id)
    }

    fun deleteMedia(mediaEntity: MediaEntity) {
        viewModelScope.launch {
            try {
                mediaRepository.deleteMedia(mediaEntity)
                deletePhotoFromDevice.call(mediaEntity.uri)
            } catch (exception: Exception) {
                Log.e("GalleryViewModel", "Failed to delete photo", exception)
            }
        }
    }
}
