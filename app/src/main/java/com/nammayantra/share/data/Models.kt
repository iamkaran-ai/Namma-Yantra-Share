package com.nammayantra.share.data

enum class PricingUnit(val label: String) {
    Hour("hour"),
    Day("day")
}

enum class MachineCondition {
    Good,
    Average,
    Excellent
}

enum class AvailabilityStatus {
    Available,
    Booked
}

enum class BookingStatus {
    Pending,
    Accepted,
    Declined
}

data class Machine(
    val id: String,
    val name: String,
    val type: String,
    val price: Int,
    val pricingUnit: PricingUnit,
    val distanceKm: Double,
    val availabilityStatus: AvailabilityStatus,
    val condition: MachineCondition,
    val lastServicedDate: String,
    val ownerName: String
)

data class BookingRequest(
    val id: String,
    val machineId: String,
    val machineName: String,
    val renterPhone: String,
    val date: String,
    val duration: Int,
    val pricingUnit: PricingUnit,
    val totalPrice: Int,
    val status: BookingStatus
)
