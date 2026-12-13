package com.example.travelassistantapp.ui.booking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.travelassistantapp.data.database.entity.BookingEntity
import com.example.travelassistantapp.data.database.enums.FilterForTimeFrame
import com.example.travelassistantapp.data.database.enums.SortingOptions
import com.example.travelassistantapp.data.repository.IBookingRepository
import com.example.travelassistantapp.service.utils.filterBookingByCategory
import com.example.travelassistantapp.service.utils.filterBookingsByTimeFrame
import com.example.travelassistantapp.service.utils.simulateError
import com.example.travelassistantapp.service.utils.sortBookingByValueOrDate
import com.example.travelassistantapp.ui.state.BookingUiState
import com.example.travelassistantapp.vmUtils.interfaces.IFiltrationByTimeFrame
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime

class BookingViewModel(
    private val bookingRepository: IBookingRepository
) : ViewModel(), IFiltrationByTimeFrame {

    private val _sortByDateOrValue = MutableStateFlow(SortingOptions.DATE_DESCENDING)
    private val _filterByCategory = MutableStateFlow<Int?>(null)
    private val _filterByFilterForTimeFrame = MutableStateFlow(FilterForTimeFrame.THIS_YEAR)
    private val _customDateRange = MutableStateFlow<Pair<LocalDateTime?, LocalDateTime?>>(null to null)

    // Current selections, exposed so the filter/sort buttons can show what is active
    val selectedSort = _sortByDateOrValue.asStateFlow()
    val selectedCategory = _filterByCategory.asStateFlow()
    val selectedTimeFrame = _filterByFilterForTimeFrame.asStateFlow()
    val customDateRange = _customDateRange.asStateFlow()

    private val _bookingUiState = MutableStateFlow<BookingUiState>(BookingUiState.Loading)
    val bookingUiState = _bookingUiState.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing = _isRefreshing.asStateFlow()

    private val _booking = bookingRepository.getAllBookings()

    val filteredBookings =
        combine(
            _booking,
            _filterByCategory,
            _sortByDateOrValue,
            _filterByFilterForTimeFrame,
            _customDateRange
        ) { booking, filter, sort, timeFrame, dateRange ->

            val (startDate, endDate) = dateRange

            booking
                .let { filterBookingByCategory(it, filter) }
                .let { sortBookingByValueOrDate(it, sort) }
                .let { filterBookingsByTimeFrame(timeFrame, it, startDate, endDate) }
        }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                emptyList()
            )

    fun changeFilterByCategory(categoryId: Int?) {
        _filterByCategory.value = categoryId
    }

    fun changeSortType(type: SortingOptions) {
        _sortByDateOrValue.value = type
    }

    override fun changeFilterByTimeFrame(filterForTimeFrame: FilterForTimeFrame) {
        _filterByFilterForTimeFrame.value = filterForTimeFrame
    }

    override fun setCustomDateRange(start: LocalDateTime?, end: LocalDateTime?) {
        _customDateRange.value = start to end
    }

    fun resetFilters() {
        _filterByCategory.value = null
        _sortByDateOrValue.value = SortingOptions.DATE_DESCENDING
        _filterByFilterForTimeFrame.value = FilterForTimeFrame.THIS_YEAR
        _customDateRange.value = null to null
    }

    init {
        observeBookings()
    }

    private fun observeBookings() {
        viewModelScope.launch {
            try {
                _bookingUiState.value = BookingUiState.Loading

                delay(1000)

                bookingRepository.getAllBookings()
                    .collect { bookings ->
                        _bookingUiState.value = when {
                            bookings.isEmpty() -> BookingUiState.Empty("No bookings found")
                            else -> BookingUiState.Success(bookings)
                        }
                        _isRefreshing.value = false
                    }
            }catch (_: Exception) {
                _bookingUiState.value = BookingUiState.Error("Error occurred when tried to load bookings")
            }
        }
    }

    fun loadBookings() {
        viewModelScope.launch {
            try {
                _isRefreshing.value = true

                delay(1000)

                if (simulateError()) {
                    throw Exception("Simulated error")
                }

                val bookingList = _booking.value

                _bookingUiState.value = if (bookingList.isEmpty()) {
                    BookingUiState.Empty("No bookings found")
                } else {
                    BookingUiState.Success(bookingList)
                }
            } catch (_: Exception) {
                _bookingUiState.value = BookingUiState.Error("Error occurred when tried to load bookings")
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    fun cancelBooking(booking: BookingEntity) {
        viewModelScope.launch {
            try {
                bookingRepository.updateBooking(booking.copy(isCancelled = true))
            } catch (_: Exception) {
                _bookingUiState.value =
                    BookingUiState.Error("Error occurred when tried to cancel booking")
            }
        }
    }
}