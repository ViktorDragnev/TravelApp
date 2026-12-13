package com.example.travelassistantapp.ui.booking

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.travelassistantapp.R
import com.example.travelassistantapp.data.database.entity.BookingEntity
import com.example.travelassistantapp.ui.components.BookingFilterButtons
import com.example.travelassistantapp.ui.components.ButtonTitleComp
import com.example.travelassistantapp.ui.components.EmptyListState
import com.example.travelassistantapp.ui.components.FloatingNavButton
import com.example.travelassistantapp.ui.components.LoadingBar
import com.example.travelassistantapp.ui.state.BookingUiState

@Composable
fun BookingsScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
    bookingViewModel: BookingViewModel
) {
    val isRefreshing = bookingViewModel.isRefreshing.collectAsState().value
    val selectedCategory = bookingViewModel.selectedCategory.collectAsState().value
    val selectedSort = bookingViewModel.selectedSort.collectAsState().value
    val selectedTimeFrame = bookingViewModel.selectedTimeFrame.collectAsState().value

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { bookingViewModel.loadBookings() },
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
            ) {
                ButtonTitleComp(
                    modifier = Modifier.fillMaxWidth(),
                    title = "Booking Page",
                    navController = navController
                )

                BookingFilterButtons(
                    selectedCategory = selectedCategory,
                    selectedSort = selectedSort,
                    selectedTimeFrame = selectedTimeFrame,
                    onCategoryChange = bookingViewModel::changeFilterByCategory,
                    onSortChange = bookingViewModel::changeSortType,
                    onTimeFrameChange = bookingViewModel::changeFilterByTimeFrame,
                    onCustomRangeSelected = bookingViewModel::setCustomDateRange
                )

                BookingList(
                    bookingViewModel,
                    onClick = {id -> navController.navigate("booking/$id")}
                )
            }
        }

        FloatingNavButton(
            navController = navController,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .size(64.dp),
            navigation = "newBookingForm",
            icon = R.drawable.plus_png75
        )
    }
}

@Composable
fun BookingList(
    bookingViewModel: BookingViewModel,
    onClick: (Int) -> Unit
) {

    val filteredBookings = bookingViewModel.filteredBookings.collectAsState().value

    when (val bookingState = bookingViewModel.bookingUiState.collectAsState().value) {

        is BookingUiState.Loading -> {
            LoadingBar()
        }

        is BookingUiState.Success -> {

            if (filteredBookings.isEmpty()) {
                EmptyListState("No bookings match the selected filters")
            } else LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                items(
                    filteredBookings,
                    key = { it.id }
                ) { booking ->

                    BookingCard(
                        bookingEntity = booking,
                        onClick = onClick,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        is BookingUiState.Error -> {
            Text(text = "Error: ${bookingState.exception}")
        }

        is BookingUiState.Empty -> {
            EmptyListState(bookingState.message)
        }
    }
}

@Composable
fun BookingCard(
    bookingEntity: BookingEntity,
    modifier: Modifier = Modifier,
    onClick: (Int) -> Unit,
) {

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable(
                onClick = {
                    onClick(bookingEntity.id.toInt())
                }
            ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 6.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                text = "${bookingEntity.from} → ${bookingEntity.to}",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Type: ${bookingEntity.type}"
            )

            Text(
                text = "Price: ${bookingEntity.price} €"
            )

            Text(
                text = "DEP: ${bookingEntity.departureTime}"
            )
        }
    }
}