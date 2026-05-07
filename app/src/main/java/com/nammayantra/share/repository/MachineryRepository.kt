package com.nammayantra.share.repository

import com.nammayantra.share.data.BookingRequest
import com.nammayantra.share.data.BookingStatus
import com.nammayantra.share.data.Machine
import com.nammayantra.share.data.PricingUnit
import kotlinx.coroutines.flow.StateFlow

interface MachineryRepository {
    val machines: StateFlow<List<Machine>>
    val bookingRequests: StateFlow<List<BookingRequest>>

    suspend fun loginWithOtp(phoneNumber: String, otp: String): Result<Unit>
    suspend fun addMachine(machine: Machine): Result<Unit>
    suspend fun createBooking(
        machine: Machine,
        renterPhone: String,
        date: String,
        duration: Int,
        pricingUnit: PricingUnit
    ): Result<BookingRequest>

    suspend fun updateBookingStatus(requestId: String, status: BookingStatus): Result<Unit>
}
