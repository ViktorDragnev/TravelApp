
package com.example.travelassistantapp.ui.camera

import android.Manifest
import android.graphics.Color
import android.net.Uri
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.widget.LinearLayout
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.travelassistantapp.R
import com.example.travelassistantapp.ui.components.BackButton
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.PermissionState
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun MainCameraScreen(
    cameraViewModel: CameraViewModel,
    locationId: Long,
    navController: NavController
) {
    val cameraPermissionState: PermissionState =
        rememberPermissionState(Manifest.permission.CAMERA)

    MainContent(
        hasPermission = cameraPermissionState.status.isGranted,
        onRequestPermission = cameraPermissionState::launchPermissionRequest,
        cameraViewModel = cameraViewModel,
        navController = navController,
        locationId = locationId
    )
}

@Composable
private fun MainContent(
    hasPermission: Boolean,
    onRequestPermission: () -> Unit,
    cameraViewModel: CameraViewModel,
    navController: NavController,
    locationId: Long
) {
    if (hasPermission) {
        CameraScreen(
            viewModel = cameraViewModel,
            navController = navController,
            locationId = locationId
        )
    } else {
        NoPermissionScreen(onRequestPermission)
    }
}

@Composable
fun NoPermissionScreen(
    onRequestPermissions: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "No Camera Permission")

        IconButton(onClick = onRequestPermissions) {
            Icon(
                painter = painterResource(id = R.drawable.camera),
                contentDescription = "Request Camera Permission"
            )
        }
    }
}

@Composable
fun CameraScreen(
    viewModel: CameraViewModel,
    navController: NavController,
    locationId: Long
) {
    val cameraState by viewModel.state.collectAsStateWithLifecycle()

    CameraContent(
        onPhotoCaptured = { bitmap ->
            viewModel.storePhotoInGallery(bitmap, locationId)
        },
        lastCapturedPhoto = cameraState.capturedImageUri,
        viewModel = viewModel,
        navController = navController
    )
}

@Composable
private fun CameraContent(
    onPhotoCaptured: (android.graphics.Bitmap) -> Unit,
    lastCapturedPhoto: Uri? = null,
    viewModel: CameraViewModel,
    navController: NavController
) {

    val context = LocalContext.current
    val lifecycleOwner: LifecycleOwner = LocalLifecycleOwner.current

    val cameraController = remember {
        LifecycleCameraController(context)
    }

    DisposableEffect(cameraController) {
        onDispose {
            cameraController.unbind()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    viewModel.capturePhoto(
                        context,
                        cameraController,
                        onPhotoCaptured
                    )
                },
                text = {},
                icon = {
                    Icon(
                        painter = painterResource(id = R.drawable.camera),
                        contentDescription = "Camera capture icon"
                    )
                },
                modifier = Modifier.padding(16.dp)
                    .size(64.dp),
            )
        }
    ) { paddingValues ->

        BackButton(
            navController = navController,
            modifier = Modifier.padding(paddingValues)
        )

        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            AndroidView(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                factory = { viewContext ->
                    PreviewView(viewContext).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            MATCH_PARENT,
                            MATCH_PARENT
                        )

                        setBackgroundColor(Color.BLACK)

                        implementationMode =
                            PreviewView.ImplementationMode.COMPATIBLE

                        scaleType =
                            PreviewView.ScaleType.FILL_CENTER

                        controller = cameraController

                        cameraController.bindToLifecycle(lifecycleOwner)
                    }
                }
            )

            if (lastCapturedPhoto != null) {
                LastPhotoPreview(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .clickable {
                            viewModel.openGallery(context)
                        },
                    lastCapturedPhoto = lastCapturedPhoto
                )
            }
        }
    }
}

@Composable
fun LastPhotoPreview(
    modifier: Modifier = Modifier,
    lastCapturedPhoto: Uri
) {
    Card(
        modifier = modifier
            .padding(16.dp)
            .size(128.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 8.dp
        ),
        shape = MaterialTheme.shapes.large
    ) {
        AsyncImage(
            model = lastCapturedPhoto,
            contentDescription = "Open last captured photo",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}
