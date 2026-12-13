
package com.example.travelassistantapp.ui.booking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.travelassistantapp.data.database.dto.BookingDto
import com.example.travelassistantapp.data.repository.IBookingRepository
import com.example.travelassistantapp.service.utils.simulateError
import com.example.travelassistantapp.ui.state.AddBookingFormState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime

class AddBookingViewModel(
    private val bookingRepository: IBookingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddBookingFormState())
    val uiState = _uiState.asStateFlow()

    fun onFromChange(newFrom: String) {
        _uiState.update {
            it.copy(from = newFrom, errorMessage = null)
        }
    }

    fun onToChange(newTo: String) {
        _uiState.update {
            it.copy(to = newTo, errorMessage = null)
        }
    }

    fun onDepartureTimeChange(newDepartureTime: LocalDateTime) {
        _uiState.update {
            it.copy(departureTime = newDepartureTime, errorMessage = null)
        }
    }

    fun onPriceChange(newPriceInput: String) {
        _uiState.update {
            it.copy(priceInput = newPriceInput, errorMessage = null)
        }
    }

    fun onTypeChange(newType: com.example.travelassistantapp.data.database.enums.TravelType) {
        _uiState.update {
            it.copy(type = newType, errorMessage = null)
        }
    }

    fun onReturnBookingChange(enabled: Boolean) {
        _uiState.update {
            it.copy(
                hasReturnBooking = enabled,
                returnDepartureTime = if (enabled && it.returnDepartureTime == null) {
                    it.departureTime.plusDays(1)
                } else {
                    it.returnDepartureTime
                },
                errorMessage = null
            )
        }
    }

    fun onReturnDepartureTimeChange(newTime: LocalDateTime) {
        _uiState.update {
            it.copy(
                returnDepartureTime = newTime,
                errorMessage = null
            )
        }
    }

    fun saveBooking() {
        val current = _uiState.value
        val parsedPrice = current.priceInput.trim().toDoubleOrNull()

        if (current.from.isBlank() || current.to.isBlank()) {
            _uiState.update {
                it.copy(errorMessage = "Please enter both origin and destination")
            }
            return
        }

        if (current.departureTime.toLocalDate().isBefore(LocalDate.now().plusDays(1))) {
            _uiState.update {
                it.copy(errorMessage = "Departure must be from tomorrow onwards")
            }
            return
        }

        if (parsedPrice == null || parsedPrice < 0.0) {
            _uiState.update {
                it.copy(errorMessage = "Please enter a valid price")
            }
            return
        }

        if (
            current.hasReturnBooking &&
            (current.returnDepartureTime == null ||
                    !current.returnDepartureTime.isAfter(current.departureTime))
        ) {
            _uiState.update {
                it.copy(errorMessage = "Return date and time must be after departure")
            }
            return
        }

        viewModelScope.launch {
            try {
                _uiState.update {
                    it.copy(
                        isSaving = true,
                        errorMessage = null,
                        isSaved = false
                    )
                }

                delay(1000)

                if (simulateError()) {
                    throw Exception("Simulated error")
                }

                // First booking: original journey
                val departureBooking = BookingDto(
                    from = current.from.trim(),
                    to = current.to.trim(),
                    departureTime = current.departureTime,
                    price = parsedPrice,
                    type = current.type,
                    isCancelled = current.isCancelled
                )

                bookingRepository.insertBooking(departureBooking)

                // Second booking: return journey
                if (current.hasReturnBooking) {
                    val returnBooking = BookingDto(
                        from = current.to.trim(),
                        to = current.from.trim(),
                        departureTime = current.returnDepartureTime!!,
                        price = parsedPrice,
                        type = current.type,
                        isCancelled = current.isCancelled
                    )

                    bookingRepository.insertBooking(returnBooking)
                }

                _uiState.update {
                    it.copy(isSaving = false, isSaved = true)
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = e.message ?: "Unknown error occurred"
                    )
                }
            }
        }
    }

    fun consumeSavedEvent() {
        _uiState.update {
            it.copy(isSaved = false)
        }
    }
}
