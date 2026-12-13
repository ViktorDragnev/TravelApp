package com.example.travelassistantapp.vmUtils.vmFactory

import android.content.Context
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.travelassistantapp.data.database.AppDatabase
import com.example.travelassistantapp.data.repository.impl.RoomAuthRepository
import com.example.travelassistantapp.data.repository.impl.RoomBookingRepository
import com.example.travelassistantapp.data.repository.impl.RoomLocationRepository
import com.example.travelassistantapp.data.repository.impl.RoomMediaRepository
import com.example.travelassistantapp.service.auth.SessionManager
import com.example.travelassistantapp.ui.auth.AuthViewModel
import com.example.travelassistantapp.ui.booking.AddBookingViewModel
import com.example.travelassistantapp.ui.booking.BookingViewModel
import com.example.travelassistantapp.ui.camera.CameraViewModel
import com.example.travelassistantapp.ui.camera.DeletePhotoFromDeviceUseCase
import com.example.travelassistantapp.ui.camera.SavePhotoToGalleryUseCase
import com.example.travelassistantapp.ui.gallery.GalleryViewModel
import com.example.travelassistantapp.ui.mapScreen.MapViewModel
import com.example.travelassistantapp.ui.profileScreen.ProfileViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob


fun createAppViewModelFactory(context: Context) : ViewModelProvider.Factory {
    val db = AppDatabase.getInstance(context.applicationContext)
    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val session = SessionManager.getInstance(context.applicationContext)

    val bookingService = RoomBookingRepository(db.bookingDao(), session, applicationScope)
    val mediaService = RoomMediaRepository(db.mediaDao(), session)
    val locationService = RoomLocationRepository(db.locationDao(), session)
    val authService = RoomAuthRepository(db.userDao(), session)

    return viewModelFactory {
        initializer {
            AuthViewModel(authService)
        }
        initializer {
            ProfileViewModel(authService)
        }
        initializer {
            BookingViewModel(
                bookingService
            )
        }
        initializer {
            GalleryViewModel(
                mediaService,
                locationService,
                DeletePhotoFromDeviceUseCase(context)
            )
        }
        initializer {
            MapViewModel(
                locationService
            )
        }
        initializer {
            AddBookingViewModel(
                bookingService
            )
        }
        initializer {
            CameraViewModel(
                savePhotoToGalleryUseCase = SavePhotoToGalleryUseCase(context),
                mediaRepository = mediaService
            )
        }
    }
}