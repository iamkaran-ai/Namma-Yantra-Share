package com.nammayantra.share.data

object DummyData {
    val machines = listOf(
        Machine(
            id = "tractor-001",
            name = "Mahindra 575 DI Tractor",
            type = "Tractor",
            price = 650,
            pricingUnit = PricingUnit.Hour,
            distanceKm = 2.4,
            availabilityStatus = AvailabilityStatus.Available,
            condition = MachineCondition.Excellent,
            lastServicedDate = "12 Apr 2026",
            ownerName = "Ramesh Gowda"
        ),
        Machine(
            id = "sprayer-002",
            name = "Battery Boom Sprayer",
            type = "Sprayer",
            price = 1800,
            pricingUnit = PricingUnit.Day,
            distanceKm = 4.1,
            availabilityStatus = AvailabilityStatus.Available,
            condition = MachineCondition.Good,
            lastServicedDate = "22 Mar 2026",
            ownerName = "Lakshmi Farms"
        ),
        Machine(
            id = "harvester-003",
            name = "Paddy Mini Harvester",
            type = "Harvester",
            price = 5200,
            pricingUnit = PricingUnit.Day,
            distanceKm = 6.8,
            availabilityStatus = AvailabilityStatus.Booked,
            condition = MachineCondition.Average,
            lastServicedDate = "02 Feb 2026",
            ownerName = "Shiva Kumar"
        ),
        Machine(
            id = "tiller-004",
            name = "Power Tiller 9 HP",
            type = "Tiller",
            price = 450,
            pricingUnit = PricingUnit.Hour,
            distanceKm = 1.7,
            availabilityStatus = AvailabilityStatus.Available,
            condition = MachineCondition.Good,
            lastServicedDate = "30 Apr 2026",
            ownerName = "Namma Krushi Center"
        )
    )
}
