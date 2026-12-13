
package com.example.travelassistantapp.ui.mapScreen

import android.content.Context
import android.location.Location
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.travelassistantapp.data.database.entity.LocationEntity
import com.example.travelassistantapp.data.repository.ILocationRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.maplibre.android.MapLibre.getApplicationContext

class MapViewModel(
    private val locationRepository: ILocationRepository
) : ViewModel() {

    companion object {
        private const val MIN_DISTANCE_METERS = 10_000f
    }

    val locations: StateFlow<List<LocationEntity>> =
        locationRepository.getAllLocations()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    suspend fun saveCurrentLocation(
        latitude: Double,
        longitude: Double
    ): Boolean {
        return try {
            val existingLocations = locations.value

            val tooClose = existingLocations.any { existingLocation ->
                val results = FloatArray(1)

                Location.distanceBetween(
                    latitude,
                    longitude,
                    existingLocation.latitude,
                    existingLocation.longitude,
                    results
                )

                results[0] < MIN_DISTANCE_METERS
            }

            if (tooClose) {
                return false
            }

            locationRepository.insertLocation(
                LocationEntity(
                    name = getCityName(latitude = latitude, longitude = longitude, context = getApplicationContext()),
                    latitude = latitude,
                    longitude = longitude
                )
            )

            true

        } catch (exception: Exception) {
            Log.e("MapViewModel", "Failed to save location", exception)
            false
        }
    }

    private fun getCityName(context: Context, latitude: Double, longitude: Double): String {
        return try {
            val geocoder = android.location.Geocoder(context, java.util.Locale.getDefault())
            val addresses = geocoder.getFromLocation(latitude, longitude, 1)
            val address = addresses?.firstOrNull()

            address?.locality
                ?: address?.subAdminArea
                ?: address?.adminArea
                ?: "Current location"
        } catch (_: Exception) {
            "Current location"
        }
    }

    fun toastMessage(location: Location) {
        viewModelScope.launch {
            val saved = saveCurrentLocation(
                latitude = location.latitude,
                longitude = location.longitude
            )

            val message = if (saved) {
                "Location saved successfully!"
            } else {
                "Another location already exists in this area"
            }

            Toast.makeText(
                getApplicationContext(),
                message,
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
