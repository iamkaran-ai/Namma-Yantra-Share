package com.nammayantra.share.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nammayantra.share.data.BookingRequest
import com.nammayantra.share.data.BookingStatus
import com.nammayantra.share.data.PricingUnit
import com.nammayantra.share.ui.components.BookingStatusPill
import com.nammayantra.share.ui.components.EmptyState
import com.nammayantra.share.ui.components.InfoRow
import com.nammayantra.share.ui.components.PrimaryActionButton
import com.nammayantra.share.ui.theme.NammaYantraTheme
import com.nammayantra.share.viewmodel.AppUiState

@Composable
fun RequestStatusScreen(uiState: AppUiState, onBackHome: () -> Unit) {
    val latestRequest = uiState.bookingRequests.firstOrNull { it.id == uiState.latestBookingRequestId }
        ?: uiState.bookingRequests.firstOrNull()

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text("Request Status", style = MaterialTheme.typography.headlineMedium)
            if (latestRequest == null) {
                EmptyState("No request yet", "Send a booking request from any available machine.")
            } else {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    tonalElevation = 1.dp,
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        BookingStatusPill(latestRequest.status)
                        Text(latestRequest.machineName, style = MaterialTheme.typography.titleLarge)
                        InfoRow("Date", latestRequest.date)
                        InfoRow("Duration", "${latestRequest.duration} ${latestRequest.pricingUnit.label}(s)")
                        InfoRow("Total", "₹${latestRequest.totalPrice}")
                    }
                }
                Text(
                    text = when (latestRequest.status) {
                        BookingStatus.Pending -> "The owner will accept or decline from their dashboard."
                        BookingStatus.Accepted -> "Booking accepted. Please contact the owner before pickup."
                        BookingStatus.Declined -> "Request declined. Try another nearby machine."
                    },
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            PrimaryActionButton(text = "Back to Home", onClick = onBackHome)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RequestStatusPreview() {
    NammaYantraTheme {
        RequestStatusScreen(
            uiState = AppUiState(
                bookingRequests = listOf(
                    BookingRequest(
                        id = "1",
                        machineId = "tractor-001",
                        machineName = "Mahindra 575 DI Tractor",
                        renterPhone = "9999999999",
                        date = "10 May 2026",
                        duration = 3,
                        pricingUnit = PricingUnit.Hour,
                        totalPrice = 1950,
                        status = BookingStatus.Pending
                    )
                ),
                latestBookingRequestId = "1"
            ),
            onBackHome = {}
        )
    }
}
