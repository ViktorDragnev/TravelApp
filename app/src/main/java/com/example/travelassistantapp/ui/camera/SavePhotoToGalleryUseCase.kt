
package com.example.travelassistantapp.ui.camera

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import com.example.travelassistantapp.data.database.dto.SavedPhoto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SavePhotoToGalleryUseCase(
    private val context: Context
) {

    suspend fun call(bitmap: Bitmap): Result<SavedPhoto> =
        withContext(Dispatchers.IO) {

            val resolver = context.applicationContext.contentResolver

            val imageCollection = MediaStore.Images.Media.getContentUri(
                MediaStore.VOLUME_EXTERNAL_PRIMARY
            )

            val nowTimestamp = System.currentTimeMillis()
            val fileName = "IMG_$nowTimestamp.jpg"

            val contentValues = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                put(
                    MediaStore.Images.Media.RELATIVE_PATH,
                    "${Environment.DIRECTORY_DCIM}/TravelAssistant"
                )
                put(MediaStore.MediaColumns.IS_PENDING, 1)
                put(MediaStore.Images.Media.DATE_TAKEN, nowTimestamp)
            }

            val imageUri = resolver.insert(
                imageCollection,
                contentValues
            ) ?: return@withContext Result.failure(
                Exception("Couldn't create gallery image")
            )

            runCatching {
                resolver.openOutputStream(imageUri)?.use { outputStream ->
                    check(
                        bitmap.compress(
                            Bitmap.CompressFormat.JPEG,
                            100,
                            outputStream
                        )
                    ) {
                        "Failed to compress bitmap"
                    }
                } ?: error("MediaStore output stream is null")

                val updatedValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.IS_PENDING, 0)
                }

                check(resolver.update(imageUri, updatedValues, null, null) > 0) {
                    "Failed to publish image"
                }

                SavedPhoto(
                    uri = imageUri,
                    fileName = fileName
                )

            }.fold(
                onSuccess = { Result.success(it) },
                onFailure = { exception ->
                    resolver.delete(imageUri, null, null)
                    Result.failure(exception)
                }
            )
        }
}
