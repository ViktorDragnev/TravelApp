package com.example.travelassistantapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.travelassistantapp.data.database.enums.FilterForTimeFrame
import com.example.travelassistantapp.data.database.enums.SortingOptions
import com.example.travelassistantapp.data.database.enums.TravelType
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneOffset

/**
 * Row of three buttons for the bookings list: category filter, sorting and time-frame filter.
 * Each button opens a dropdown and shows the currently active option as its label.
 */
@Composable
fun BookingFilterButtons(
    modifier: Modifier = Modifier,
    selectedCategory: Int?,
    selectedSort: SortingOptions,
    selectedTimeFrame: FilterForTimeFrame,
    onCategoryChange: (Int?) -> Unit,
    onSortChange: (SortingOptions) -> Unit,
    onTimeFrameChange: (FilterForTimeFrame) -> Unit,
    onCustomRangeSelected: (java.time.LocalDateTime?, java.time.LocalDateTime?) -> Unit
) {
    var showRangeModal by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // 1. Category filter
        DropdownButton(
            modifier = Modifier.weight(1f),
            icon = Icons.Default.Category,
            label = selectedCategory?.let { TravelType.entries[it].name.prettify() } ?: "All types",
            options = listOf<Pair<String, Int?>>("All types" to null) +
                    TravelType.entries.map { it.name.prettify() to it.ordinal },
            selected = selectedCategory,
            onSelect = onCategoryChange
        )

        // 2. Sorting
        DropdownButton(
            modifier = Modifier.weight(1f),
            icon = Icons.AutoMirrored.Filled.Sort,
            label = selectedSort.shortLabel(),
            options = SortingOptions.entries.map { it.longLabel() to it },
            selected = selectedSort,
            onSelect = onSortChange
        )

        // 3. Time frame filter
        DropdownButton(
            modifier = Modifier.weight(1f),
            icon = Icons.Default.DateRange,
            label = selectedTimeFrame.name.prettify(),
            options = FilterForTimeFrame.entries.map { it.name.prettify() to it },
            selected = selectedTimeFrame,
            onSelect = { frame ->
                onTimeFrameChange(frame)
                if (frame == FilterForTimeFrame.CUSTOM) showRangeModal = true
            }
        )
    }

    if (showRangeModal) {
        DateRangePickerModal(
            onDateRangeSelected = { (startMillis, endMillis) ->
                // DatePicker millis are UTC midnight; end is made inclusive (end of that day)
                val start = startMillis?.let {
                    Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate().atStartOfDay()
                }
                val end = endMillis?.let {
                    Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate().atTime(LocalTime.MAX)
                }
                onCustomRangeSelected(start, end)
                showRangeModal = false
            },
            onDismiss = { showRangeModal = false }
        )
    }
}

@Composable
private fun <T> DropdownButton(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    options: List<Pair<String, T>>,
    selected: T,
    onSelect: (T) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = label, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { (text, value) ->
                DropdownMenuItem(
                    text = { Text(text) },
                    trailingIcon = {
                        if (value == selected) {
                            Icon(Icons.Default.Check, contentDescription = "Selected")
                        }
                    },
                    onClick = {
                        onSelect(value)
                        expanded = false
                    }
                )
            }
        }
    }
}

private fun String.prettify(): String =
    lowercase().replace('_', ' ').replaceFirstChar { it.uppercase() }

private fun SortingOptions.shortLabel(): String = when (this) {
    SortingOptions.DATE_DESCENDING -> "Date ↓"
    SortingOptions.DATE_ASCENDING -> "Date ↑"
    SortingOptions.AMOUNT_DESCENDING -> "Price ↓"
    SortingOptions.AMOUNT_ASCENDING -> "Price ↑"
}

private fun SortingOptions.longLabel(): String = when (this) {
    SortingOptions.DATE_DESCENDING -> "Date (newest first)"
    SortingOptions.DATE_ASCENDING -> "Date (oldest first)"
    SortingOptions.AMOUNT_DESCENDING -> "Price (highest first)"
    SortingOptions.AMOUNT_ASCENDING -> "Price (lowest first)"
}
