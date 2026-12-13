
package com.example.travelassistantapp.ui.camera

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.view.LifecycleCameraController
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.travelassistantapp.data.database.entity.MediaEntity
import com.example.travelassistantapp.data.database.enums.MediaType
import com.example.travelassistantapp.data.repository.IMediaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CameraViewModel(
    private val savePhotoToGalleryUseCase: SavePhotoToGalleryUseCase,
    private val mediaRepository: IMediaRepository
) : ViewModel() {

    private val _state = MutableStateFlow(CameraState())
    val state = _state.asStateFlow()

    fun capturePhoto(
        context: Context,
        cameraController: LifecycleCameraController,
        onPhotoCaptured: (Bitmap) -> Unit
    ) {
        cameraController.takePicture(
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageCapturedCallback() {

                override fun onCaptureSuccess(image: ImageProxy) {
                    try {
                        val bitmap = image.toBitmap()
                            .rotateBitmap(image.imageInfo.rotationDegrees)

                        onPhotoCaptured(bitmap)

                    } catch (exception: Exception) {
                        Log.e(
                            "CameraViewModel",
                            "Failed to process captured image",
                            exception
                        )
                    } finally {
                        image.close()
                    }
                }

                override fun onError(exception: ImageCaptureException) {
                    Log.e(
                        "CameraViewModel",
                        "Photo capture failed",
                        exception
                    )
                }
            }
        )
    }

    fun storePhotoInGallery(
        bitmap: Bitmap,
        locationId: Long?
    ) {
        viewModelScope.launch {
            val result = savePhotoToGalleryUseCase.call(bitmap)

            result.onSuccess { photo ->
                val mediaEntity = MediaEntity(
                    locationId = locationId,
                    uri = photo.uri.toString(),
                    type = MediaType.IMAGE,
                    fileName = photo.fileName,
                    capturedAt = System.currentTimeMillis()
                )

                try {
                    mediaRepository.insertMedia(mediaEntity)

                    _state.value = _state.value.copy(
                        capturedImageUri = photo.uri
                    )

                } catch (exception: Exception) {
                    Log.e(
                        "CameraViewModel",
                        "Database insertion failed",
                        exception
                    )
                }

            }.onFailure { exception ->
                Log.e(
                    "CameraViewModel",
                    "Photo saving failed",
                    exception
                )
            }
        }
    }

    fun openGallery(context: Context) {
        val intent = android.content.Intent(
            android.content.Intent.ACTION_MAIN
        ).apply {
            addCategory(android.content.Intent.CATEGORY_APP_GALLERY)
        }

        try {
            context.startActivity(intent)
        } catch (exception: Exception) {
            Log.e("CameraViewModel", "Could not open gallery", exception)
        }
    }
}

private fun Bitmap.rotateBitmap(rotationDegrees: Int): Bitmap {
    if (rotationDegrees == 0) return this

    val matrix = android.graphics.Matrix().apply {
        postRotate(rotationDegrees.toFloat())
    }

    return Bitmap.createBitmap(
        this,
        0,
        0,
        width,
        height,
        matrix,
        true
    )
}