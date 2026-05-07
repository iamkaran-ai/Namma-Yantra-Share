package com.nammayantra.share.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nammayantra.share.data.AvailabilityStatus
import com.nammayantra.share.data.BookingRequest
import com.nammayantra.share.data.BookingStatus
import com.nammayantra.share.data.Machine
import com.nammayantra.share.data.MachineCondition
import com.nammayantra.share.data.PricingUnit
import com.nammayantra.share.repository.LocalMachineryRepository
import com.nammayantra.share.repository.MachineryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class AppUiState(
    val isLoggedIn: Boolean = false,
    val phoneNumber: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val machines: List<Machine> = emptyList(),
    val bookingRequests: List<BookingRequest> = emptyList(),
    val latestBookingRequestId: String? = null
)

class NammaYantraViewModel(
    private val repository: MachineryRepository = LocalMachineryRepository()
) : ViewModel() {
    private val sessionState = MutableStateFlow(AppUiState(isLoading = true))

    val uiState: StateFlow<AppUiState> = combine(
        sessionState,
        repository.machines,
        repository.bookingRequests
    ) { state, machines, requests ->
        state.copy(
            isLoading = false,
            machines = machines,
            bookingRequests = requests
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppUiState(isLoading = true)
    )

    fun clearError() {
        sessionState.update { it.copy(errorMessage = null) }
    }

    fun login(phoneNumber: String, otp: String) {
        viewModelScope.launch {
            sessionState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.loginWithOtp(phoneNumber, otp)
                .onSuccess {
                    sessionState.update {
                        it.copy(isLoggedIn = true, phoneNumber = phoneNumber, isLoading = false)
                    }
                }
                .onFailure { error ->
                    sessionState.update {
                        it.copy(isLoading = false, errorMessage = error.message ?: "Login failed")
                    }
                }
        }
    }

    fun calculatePrice(machine: Machine, duration: Int): Int {
        return machine.price * duration.coerceAtLeast(1)
    }

    fun requestBooking(machine: Machine, date: String, duration: Int) {
        viewModelScope.launch {
            sessionState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.createBooking(
                machine = machine,
                renterPhone = uiState.value.phoneNumber,
                date = date,
                duration = duration,
                pricingUnit = machine.pricingUnit
            ).onSuccess { request ->
                sessionState.update {
                    it.copy(isLoading = false, latestBookingRequestId = request.id)
                }
            }.onFailure { error ->
                sessionState.update {
                    it.copy(isLoading = false, errorMessage = error.message ?: "Could not request booking")
                }
            }
        }
    }

    fun addMachine(name: String, type: String, priceText: String, pricingUnit: PricingUnit) {
        val price = priceText.toIntOrNull()
        if (name.isBlank() || type.isBlank() || price == null || price <= 0) {
            sessionState.update { it.copy(errorMessage = "Enter machine name, type and valid price") }
            return
        }

        viewModelScope.launch {
            sessionState.update { it.copy(isLoading = true, errorMessage = null) }
            val machine = Machine(
                id = UUID.randomUUID().toString(),
                name = name.trim(),
                type = type.trim(),
                price = price,
                pricingUnit = pricingUnit,
                distanceKm = 0.8,
                availabilityStatus = AvailabilityStatus.Available,
                condition = MachineCondition.Good,
                lastServicedDate = "07 May 2026",
                ownerName = "You"
            )
            repository.addMachine(machine)
                .onSuccess { sessionState.update { it.copy(isLoading = false) } }
                .onFailure { error ->
                    sessionState.update {
                        it.copy(isLoading = false, errorMessage = error.message ?: "Could not add machine")
                    }
                }
        }
    }

    fun updateRequestStatus(requestId: String, status: BookingStatus) {
        viewModelScope.launch {
            sessionState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.updateBookingStatus(requestId, status)
                .onSuccess { sessionState.update { it.copy(isLoading = false) } }
                .onFailure { error ->
                    sessionState.update {
                        it.copy(isLoading = false, errorMessage = error.message ?: "Could not update request")
                    }
                }
        }
    }
}
