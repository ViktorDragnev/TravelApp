package com.example.travelassistantapp.ui.booking

import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.travelassistantapp.data.database.enums.TravelType
import com.example.travelassistantapp.ui.components.ButtonTitleComp
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBookingScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
    viewModel: AddBookingViewModel
) {
    val uiState by viewModel.uiState.collectAsState()

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var pendingDateMillis by remember { mutableStateOf<Long?>(null) }

    var showReturnDatePicker by remember { mutableStateOf(false) }
    var showReturnTimePicker by remember { mutableStateOf(false) }
    var pendingReturnDateMillis by remember { mutableStateOf<Long?>(null) }

    val formatter = remember {
        DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm")
    }

    val tomorrow = remember { LocalDate.now().plusDays(1) }
    val tomorrowUtcMillis = remember(tomorrow) {
        tomorrow.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    }

    LaunchedEffect(Unit) {
        val departure = viewModel.uiState.value.departureTime
        if (departure.toLocalDate().isBefore(tomorrow)) {
            viewModel.onDepartureTimeChange(LocalDateTime.of(tomorrow, departure.toLocalTime()))
        }
    }

    LaunchedEffect(uiState.departureTime) {
        val returnTime = uiState.returnDepartureTime
        if (uiState.hasReturnBooking && returnTime != null && !returnTime.isAfter(uiState.departureTime)) {
            viewModel.onReturnDepartureTimeChange(uiState.departureTime.plusDays(1))
        }
    }

    val departureSelectableDates = remember(tomorrowUtcMillis) {
        object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis >= tomorrowUtcMillis
            override fun isSelectableYear(year: Int) = year >= tomorrow.year
        }
    }

    val returnMinDate = maxOf(tomorrow, uiState.departureTime.toLocalDate())
    val returnSelectableDates = remember(returnMinDate) {
        val minMillis = returnMinDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis >= minMillis
            override fun isSelectableYear(year: Int) = year >= returnMinDate.year
        }
    }

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            viewModel.consumeSavedEvent()
            navController.popBackStack()
        }
    }

    if (showDatePicker) {
        val initialMillis = uiState.departureTime
            .toLocalDate()
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()

        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialMillis,
            selectableDates = departureSelectableDates
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    enabled = datePickerState.selectedDateMillis != null,
                    onClick = {
                        pendingDateMillis = datePickerState.selectedDateMillis
                        showDatePicker = false
                        showTimePicker = true
                    }
                ) {
                    Text("Next")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = uiState.departureTime.hour,
            initialMinute = uiState.departureTime.minute,
            is24Hour = true
        )

        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Select Departure Time") },
            text = {
                TimePicker(state = timePickerState)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val chosenDate = pendingDateMillis?.let { millis ->
                            Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                        } ?: uiState.departureTime.toLocalDate()

                        val chosenTime = LocalTime.of(
                            timePickerState.hour,
                            timePickerState.minute
                        )

                        viewModel.onDepartureTimeChange(
                            LocalDateTime.of(chosenDate, chosenTime)
                        )
                        showTimePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showReturnDatePicker) {
        val initialMillis = (uiState.returnDepartureTime ?: uiState.departureTime.plusDays(1))
            .toLocalDate()
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()

        val returnDatePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialMillis,
            selectableDates = returnSelectableDates
        )

        DatePickerDialog(
            onDismissRequest = { showReturnDatePicker = false },
            confirmButton = {
                TextButton(
                    enabled = returnDatePickerState.selectedDateMillis != null,
                    onClick = {
                        pendingReturnDateMillis = returnDatePickerState.selectedDateMillis
                        showReturnDatePicker = false
                        showReturnTimePicker = true
                    }
                ) {
                    Text("Next")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReturnDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = returnDatePickerState)
        }
    }

    if (showReturnTimePicker) {
        val currentReturnTime = uiState.returnDepartureTime ?: uiState.departureTime.plusDays(1)

        val timePickerState = rememberTimePickerState(
            initialHour = currentReturnTime.hour,
            initialMinute = currentReturnTime.minute,
            is24Hour = true
        )

        AlertDialog(
            onDismissRequest = {
                showReturnTimePicker = false
            },
            title = {
                Text("Select Return Time")
            },
            text = {
                TimePicker(state = timePickerState)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val chosenDate = pendingReturnDateMillis?.let { millis ->
                            Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                        } ?: currentReturnTime.toLocalDate()

                        val chosenTime = LocalTime.of(
                            timePickerState.hour,
                            timePickerState.minute
                        )

                        viewModel.onReturnDepartureTimeChange(
                            LocalDateTime.of(chosenDate, chosenTime)
                        )

                        showReturnTimePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showReturnTimePicker = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }


    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ButtonTitleComp(
            modifier = Modifier,
            title = "Add Booking",
            navController = navController
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Trip Details",
                        style = MaterialTheme.typography.titleMedium
                    )

                    OutlinedTextField(
                        value = uiState.from,
                        onValueChange = viewModel::onFromChange,
                        label = { Text("From") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = uiState.to,
                        onValueChange = viewModel::onToChange,
                        label = { Text("To") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = uiState.priceInput,
                        onValueChange = viewModel::onPriceChange,
                        label = { Text("Price (€)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "Departure Date & Time",
                        style = MaterialTheme.typography.labelLarge
                    )

                    OutlinedButton(
                        onClick = { showDatePicker = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = uiState.departureTime.format(formatter))
                    }

                    Text(
                        text = "Travel Type",
                        style = MaterialTheme.typography.labelLarge
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        TravelType.entries.forEach { travelType ->
                            FilterChip(
                                selected = uiState.type == travelType,
                                onClick = { viewModel.onTypeChange(travelType) },
                                label = { Text(travelType.name) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Return Booking",
                            style = MaterialTheme.typography.bodyLarge
                        )

                        Switch(
                            checked = uiState.hasReturnBooking,
                            onCheckedChange = viewModel::onReturnBookingChange
                        )
                    }

                    if (uiState.hasReturnBooking) {
                        Text(
                            text = "Return Date & Time",
                            style = MaterialTheme.typography.labelLarge
                        )

                        OutlinedButton(
                            onClick = { showReturnDatePicker = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = uiState.returnDepartureTime?.format(formatter)
                                    ?: "Select Return Date & Time"
                            )
                        }
                    }
                }
            }

            if (uiState.errorMessage != null) {
                Text(
                    text = uiState.errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Button(
                onClick = viewModel::saveBooking,
                enabled = !uiState.isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                if (uiState.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Saving...")
                } else {
                    Text("Save Booking")
                }
            }
        }
    }
}