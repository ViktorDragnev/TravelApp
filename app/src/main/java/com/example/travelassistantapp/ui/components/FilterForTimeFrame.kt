package com.example.travelassistantapp.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.csoftproject.ui.theme.DateRangePickerHeight
import com.example.csoftproject.ui.theme.ExtraLargePadding
import com.example.csoftproject.ui.theme.IconSizeMedium
import com.example.csoftproject.ui.theme.MediumPadding
import com.example.travelassistantapp.data.database.enums.FilterForTimeFrame
import com.example.travelassistantapp.vmUtils.interfaces.IFiltrationByTimeFrame
import java.time.Instant
import java.time.ZoneId

@Composable
fun TimeFrameFilterDropDown(
    modifier: Modifier = Modifier,
    IFiltrationByTimeFrame: IFiltrationByTimeFrame
) {

    var filterExpanded by remember { mutableStateOf(false) }
    var showRangeModal by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .padding(MediumPadding)
            .clickable { filterExpanded = true },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ){
        Image(
            imageVector = Icons.Default.FilterAlt,
            contentDescription = "Time Frame Filter",
            modifier = Modifier.size(IconSizeMedium)
        )

        DropdownMenu(
            expanded = filterExpanded,
            onDismissRequest = { filterExpanded = false }
        ) {

            DropdownMenuItem(
                text = { Text("THIS WEEK") },
                onClick = {
                    IFiltrationByTimeFrame.changeFilterByTimeFrame(FilterForTimeFrame.THIS_WEEK)
                    filterExpanded = false
                }
            )

            DropdownMenuItem(
                text = { Text("THIS MONTH") },
                onClick = {
                    IFiltrationByTimeFrame.changeFilterByTimeFrame(FilterForTimeFrame.THIS_MONTH)
                    filterExpanded = false
                }
            )

            DropdownMenuItem(
                text = { Text("THIS YEAR") },
                onClick = {
                    IFiltrationByTimeFrame.changeFilterByTimeFrame(FilterForTimeFrame.THIS_YEAR)
                    filterExpanded = false
                }
            )

            DropdownMenuItem(
                text = { Text("CUSTOM") },
                onClick = {
                    IFiltrationByTimeFrame.changeFilterByTimeFrame(FilterForTimeFrame.CUSTOM)
                    filterExpanded = false
                    showRangeModal = true
                }
            )
        }

        if (showRangeModal) {
            DateRangePickerModal(
                onDateRangeSelected = { (startMillis, endMillis) ->

                    val start = startMillis?.let {
                        Instant.ofEpochMilli(it)
                            .atZone(ZoneId.systemDefault())
                            .toLocalDateTime()
                    }

                    val end = endMillis?.let {
                        Instant.ofEpochMilli(it)
                            .atZone(ZoneId.systemDefault())
                            .toLocalDateTime()
                    }

                    IFiltrationByTimeFrame.setCustomDateRange(start, end)
                    showRangeModal = false
                },
                onDismiss = { showRangeModal = false }
            )
        }
    }
}

@Composable
fun DateRangePickerModal(
    onDateRangeSelected: (Pair<Long?, Long?>) -> Unit,
    onDismiss: () -> Unit
) {
    val dateRangePickerState = rememberDateRangePickerState()

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    onDateRangeSelected(
                        dateRangePickerState.selectedStartDateMillis to
                                dateRangePickerState.selectedEndDateMillis
                    )
                    onDismiss()
                }
            ) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    ) {
        DateRangePicker(
            state = dateRangePickerState,
            title = { Text("Select date range") },
            showModeToggle = false,
            modifier = Modifier
                .fillMaxWidth()
                .height(DateRangePickerHeight)
                .padding(ExtraLargePadding)
        )
    }
}
