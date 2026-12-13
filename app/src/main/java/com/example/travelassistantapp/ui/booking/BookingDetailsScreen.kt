package com.example.travelassistantapp.ui.booking

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.travelassistantapp.R
import com.example.travelassistantapp.data.database.entity.BookingEntity
import com.example.travelassistantapp.ui.components.ButtonTitleComp
import com.example.travelassistantapp.ui.components.LoadingBar
import com.example.travelassistantapp.ui.state.BookingUiState
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import androidx.compose.ui.platform.LocalLocale

@Composable
fun BookingDetailsScreen(
    bookingId: Int,
    modifier: Modifier = Modifier,
    navController: NavController,
    viewModel: BookingViewModel
) {
    val bookings by viewModel.filteredBookings.collectAsState()
    val booking = bookings.find { it.id == bookingId.toLong() }

    val uiState by viewModel.bookingUiState.collectAsState()

    var showCancelDialog by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        when (val state = uiState) {
            is BookingUiState.Loading -> LoadingBar()

            is BookingUiState.Error -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "Error: ${state.exception}")
                }
            }

            is BookingUiState.Empty -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = state.message)
                }
            }

            is BookingUiState.Success -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ButtonTitleComp(
                            modifier = Modifier.fillMaxWidth(0.7f),
                            title = "Booking Details",
                            navController = navController
                        )

                        IconButton(
                            onClick = {
                                navController.navigate("editBooking/${booking?.id}")
                            }
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.draw),
                                contentDescription = "Edit",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    BookingDetails(
                        booking = booking,
                        onCancelClick = { showCancelDialog = true }
                    )
                }
            }
        }
    }

    if (showCancelDialog) {
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            title = { Text("Cancel booking?") },
            text = {
                Text(
                    "Are you sure you want to cancel this booking " +
                            "from ${booking?.from} to ${booking?.to}? " +
                            "This action cannot be undone."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        booking?.let { viewModel.cancelBooking(it) }
                        showCancelDialog = false
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Yes, cancel")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = false }) {
                    Text("No, keep it")
                }
            }
        )
    }
}

@Composable
fun BookingDetails(
    booking: BookingEntity?,
    onCancelClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BookingDetailsCard(
            booking = booking,
            onCancelClick = onCancelClick
        )
    }
}

@Composable
fun BookingDetailsCard(
    booking: BookingEntity?,
    onCancelClick: () -> Unit
) {
    if (booking == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Loading details...")
        }
        return
    }

    val zone: ZoneId = ZoneId.systemDefault()

    val departureFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("EEE, d MMM yyyy, HH:mm (z)", LocalLocale.current.platformLocale)
    val formattedDeparture = booking.departureTime.atZone(zone).format(departureFormatter)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Booking Details",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            Text(
                text = "€${String.format("%.2f", booking.price)}",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            DetailRow(label = "From", value = booking.from)
            DetailRow(label = "To", value = booking.to)

            DetailRow(
                label = "Departure",
                value = formattedDeparture
            )

            DetailRow(label = "Type", value = booking.type.name)
            DetailRow(
                label = "Status",
                value = if (booking.isCancelled) "Cancelled" else "Active"
            )

            if (!booking.isCancelled) {
                Button(
                    onClick = onCancelClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("Cancel booking")
                }
            }
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}