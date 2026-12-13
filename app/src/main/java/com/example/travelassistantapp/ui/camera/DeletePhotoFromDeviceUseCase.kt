package com.example.travelassistantapp.ui.camera

import android.content.Context
import android.util.Log
import androidx.core.net.toUri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Removes a photo file this app saved to the phone's MediaStore (DCIM/TravelAssistant).
 * The app may delete files it created itself without asking for extra permission.
 * If the system refuses (e.g. the app was reinstalled and no longer owns the file),
 * the failure is logged and the photo just stays on the phone.
 */
class DeletePhotoFromDeviceUseCase(
    private val context: Context
) {
    suspend fun call(uri: String): Boolean = withContext(Dispatchers.IO) {
        try {
            context.applicationContext.contentResolver.delete(uri.toUri(), null, null) > 0
        } catch (exception: SecurityException) {
            Log.w("DeletePhoto", "Not allowed to delete $uri from device", exception)
            false
        } catch (exception: Exception) {
            Log.e("DeletePhoto", "Failed to delete $uri from device", exception)
            false
        }
    }
}
