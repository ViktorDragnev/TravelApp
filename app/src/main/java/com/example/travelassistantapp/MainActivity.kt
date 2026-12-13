package com.example.travelassistantapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.travelassistantapp.navigation.BottomNavigation
import com.example.travelassistantapp.ui.theme.TravelAssistantAppTheme
import com.example.travelassistantapp.navigation.BottomNavItem
import com.example.travelassistantapp.ui.booking.AddBookingScreen
import com.example.travelassistantapp.ui.booking.AddBookingViewModel
import com.example.travelassistantapp.ui.booking.BookingDetailsScreen
import com.example.travelassistantapp.ui.booking.BookingsScreen
//import com.example.travelassistantapp.ui.galleryScreen.CameraScreen
//import com.example.travelassistantapp.ui.galleryScreen.GalleryScreen
import com.example.travelassistantapp.ui.initialScreen.InitialScreen
import com.example.travelassistantapp.ui.mainScreen.MainScreen
//import com.example.travelassistantapp.ui.mapScreen.LocationGallery
import com.example.travelassistantapp.ui.mapScreen.MapScreen
import com.example.travelassistantapp.ui.auth.AuthViewModel
import com.example.travelassistantapp.ui.auth.LoginScreen
import com.example.travelassistantapp.ui.auth.RegisterScreen
import com.example.travelassistantapp.ui.profileScreen.ProfileScreen
import com.example.travelassistantapp.ui.profileScreen.ProfileViewModel
import com.example.travelassistantapp.ui.booking.BookingViewModel
import com.example.travelassistantapp.ui.camera.CameraViewModel
import com.example.travelassistantapp.ui.camera.MainCameraScreen
import com.example.travelassistantapp.ui.gallery.Gallery
import com.example.travelassistantapp.ui.gallery.GalleryViewModel
import com.example.travelassistantapp.ui.gallery.LocationGalleryScreen
import com.example.travelassistantapp.ui.mapScreen.MapViewModel
import com.example.travelassistantapp.vmUtils.vmFactory.createAppViewModelFactory
import org.maplibre.android.MapLibre

private const val LOGIN_ROUTE = "login"
private const val REGISTER_ROUTE = "register"
private val routesWithoutBottomBar = setOf("initial", LOGIN_ROUTE, REGISTER_ROUTE)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val vmFactory by lazy { createAppViewModelFactory(applicationContext) }

        val addBookingViewModel: AddBookingViewModel by viewModels { vmFactory }
        val bookingViewModel: BookingViewModel by viewModels { vmFactory }
        val cameraViewModel: CameraViewModel by viewModels { vmFactory }
        val galleryViewModel: GalleryViewModel by viewModels { vmFactory }
        val mapViewModel: MapViewModel by viewModels { vmFactory }
        val authViewModel: AuthViewModel by viewModels { vmFactory }
        val profileViewModel: ProfileViewModel by viewModels { vmFactory }

        MapLibre.getInstance(this)

        if (checkSelfPermission(android.Manifest.permission.CAMERA) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(android.Manifest.permission.CAMERA), 101)
        }

        if (checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION), 102)
        }

        enableEdgeToEdge()
        setContent {
            TravelAssistantAppTheme {
                val navController = rememberNavController()

                val currentRoute =
                    navController.currentBackStackEntryAsState().value?.destination?.route

                // Logged in -> main (login/register removed from back stack, back goes to initial screen)
                val goToMain: () -> Unit = {
                    navController.navigate(BottomNavItem.MainScreen.route) {
                        popUpTo(BottomNavItem.InitialScreen.route)
                        launchSingleTop = true
                    }
                }

                // Logged out -> login, with every account screen removed from the back stack
                val goToLogin: () -> Unit = {
                    navController.navigate(LOGIN_ROUTE) {
                        popUpTo(BottomNavItem.InitialScreen.route)
                        launchSingleTop = true
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (currentRoute !in routesWithoutBottomBar) {
                            BottomNavigation(navController)
                        }
                    }
                ) { innerPadding ->

                    NavHost(
                        navController = navController,
                        startDestination = BottomNavItem.InitialScreen.route,
                        modifier = Modifier.padding(innerPadding)
                    ) {

                        composable(BottomNavItem.InitialScreen.route) {
                            InitialScreen(
                                onStart = {
                                    if (authViewModel.isLoggedIn()) goToMain() else goToLogin()
                                }
                            )
                        }

                        composable(LOGIN_ROUTE) {
                            LoginScreen(
                                viewModel = authViewModel,
                                onAuthenticated = goToMain,
                                onGoToRegister = {
                                    navController.navigate(REGISTER_ROUTE) {
                                        popUpTo(LOGIN_ROUTE) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(REGISTER_ROUTE) {
                            RegisterScreen(
                                viewModel = authViewModel,
                                onAuthenticated = goToMain,
                                onGoToLogin = {
                                    navController.navigate(LOGIN_ROUTE) {
                                        popUpTo(REGISTER_ROUTE) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(BottomNavItem.MainScreen.route) {
                            MainScreen(
                                modifier = Modifier,
                                bookingViewModel = bookingViewModel,
                                galleryViewModel = galleryViewModel,
                                mapViewModel = mapViewModel
                            )
                        }

                        composable(BottomNavItem.MapScreen.route) {
                            MapScreen(
                                modifier = Modifier,
                                navController = navController,
                                viewModel = mapViewModel
                            )
                        }

                        composable(BottomNavItem.Gallery.route) {
                            Gallery(
                                modifier = Modifier,
                                viewModel = galleryViewModel
                            )
                        }

                        composable(BottomNavItem.Profile.route) {
                            ProfileScreen(
                                viewModel = profileViewModel,
                                onLoggedOut = goToLogin
                            )
                        }

                        composable(BottomNavItem.BookedTravels.route) {
                            BookingsScreen(
                                modifier = Modifier,
                                navController = navController,
                                bookingViewModel = bookingViewModel
                            )
                        }

                        composable("locationGallery/{locationId}"){ backStackEntry ->
                            val locationId = backStackEntry.arguments?.getString("locationId")?.toLongOrNull() ?: 0L
                            LocationGalleryScreen(
                                modifier = Modifier,
                                navController = navController,
                                viewModel = galleryViewModel,
                                locationId = locationId
                            )
                        }

                        composable("newBookingForm") {
                            AddBookingScreen(
                                modifier = Modifier,
                                navController = navController,
                                viewModel = addBookingViewModel
                            )
                        }

                        composable("booking/{bookingId}") { backStackEntry ->
                            val bookingId = backStackEntry.arguments?.getString("bookingId")?.toIntOrNull() ?: 0
                            BookingDetailsScreen(
                                bookingId = bookingId,
                                modifier = Modifier,
                                navController = navController,
                                viewModel = bookingViewModel
                            )
                        }

                        composable("camera/{locationId}") { backStackEntry ->
                            val locationId = backStackEntry.arguments?.getString("locationId")?.toLongOrNull() ?: 0L
                            MainCameraScreen(
                                cameraViewModel = cameraViewModel,
                                locationId = locationId,
                                navController = navController
                            )
                        }
                    }
                }
            }
        }
    }
}