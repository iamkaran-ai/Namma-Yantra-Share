package com.nammayantra.share.repository

import com.nammayantra.share.data.AvailabilityStatus
import com.nammayantra.share.data.BookingRequest
import com.nammayantra.share.data.BookingStatus
import com.nammayantra.share.data.DummyData
import com.nammayantra.share.data.Machine
import com.nammayantra.share.data.PricingUnit
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

class LocalMachineryRepository : MachineryRepository {
    private val _machines = MutableStateFlow(DummyData.machines)
    override val machines: StateFlow<List<Machine>> = _machines

    private val _bookingRequests = MutableStateFlow<List<BookingRequest>>(emptyList())
    override val bookingRequests: StateFlow<List<BookingRequest>> = _bookingRequests

    override suspend fun loginWithOtp(phoneNumber: String, otp: String): Result<Unit> {
        delay(450)
        return when {
            phoneNumber.length != 10 -> Result.failure(IllegalArgumentException("Enter a valid 10 digit phone number"))
            otp != "1234" -> Result.failure(IllegalArgumentException("Use OTP 1234 for demo login"))
            else -> Result.success(Unit)
        }
    }

    override suspend fun addMachine(machine: Machine): Result<Unit> {
        delay(300)
        _machines.update { current -> listOf(machine) + current }
        return Result.success(Unit)
    }

    override suspend fun createBooking(
        machine: Machine,
        renterPhone: String,
        date: String,
        duration: Int,
        pricingUnit: PricingUnit
    ): Result<BookingRequest> {
        delay(500)
        if (machine.availabilityStatus == AvailabilityStatus.Booked) {
            return Result.failure(IllegalStateException("This machine is already booked"))
        }
        val request = BookingRequest(
            id = UUID.randomUUID().toString(),
            machineId = machine.id,
            machineName = machine.name,
            renterPhone = renterPhone,
            date = date,
            duration = duration,
            pricingUnit = pricingUnit,
            totalPrice = machine.price * duration,
            status = BookingStatus.Pending
        )
        _bookingRequests.update { current -> listOf(request) + current }
        return Result.success(request)
    }

    override suspend fun updateBookingStatus(requestId: String, status: BookingStatus): Result<Unit> {
        delay(300)
        val request = _bookingRequests.value.firstOrNull { it.id == requestId }
            ?: return Result.failure(IllegalArgumentException("Booking request not found"))

        _bookingRequests.update { requests ->
            requests.map { if (it.id == requestId) it.copy(status = status) else it }
        }

        // Accepted bookings reserve the machine. Declined bookings leave it available.
        if (status == BookingStatus.Accepted) {
            _machines.update { machines ->
                machines.map {
                    if (it.id == request.machineId) it.copy(availabilityStatus = AvailabilityStatus.Booked) else it
                }
            }
        }
        return Result.success(Unit)
    }
}
