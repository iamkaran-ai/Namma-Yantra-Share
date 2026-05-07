package com.nammayantra.share.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnerDashboardScreen(
    uiState: AppUiState,
    onBack: () -> Unit,
    onAddMachine: (String, String, String, PricingUnit) -> Unit,
    onUpdateStatus: (String, BookingStatus) -> Unit,
    onErrorShown: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("Tractor") }
    var price by remember { mutableStateOf("") }
    var pricingUnit by remember { mutableStateOf(PricingUnit.Hour) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            onErrorShown()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Owner Dashboard") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Outlined.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    tonalElevation = 1.dp,
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Add Machine", style = MaterialTheme.typography.titleLarge)
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Machine name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = type,
                            onValueChange = { type = it },
                            label = { Text("Machine type") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = price,
                            onValueChange = { price = it.filter(Char::isDigit) },
                            label = { Text("Price") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = pricingUnit == PricingUnit.Hour,
                                onClick = { pricingUnit = PricingUnit.Hour },
                                label = { Text("Hourly") }
                            )
                            FilterChip(
                                selected = pricingUnit == PricingUnit.Day,
                                onClick = { pricingUnit = PricingUnit.Day },
                                label = { Text("Daily") }
                            )
                        }
                        PrimaryActionButton(
                            text = "Add Machine",
                            onClick = {
                                onAddMachine(name, type, price, pricingUnit)
                                name = ""
                                price = ""
                            },
                            enabled = !uiState.isLoading
                        )
                    }
                }
            }

            item {
                Text("Booking Requests", style = MaterialTheme.typography.titleLarge)
            }

            if (uiState.bookingRequests.isEmpty()) {
                item {
                    EmptyState("No booking requests", "New requests will appear here in real time.")
                }
            } else {
                items(uiState.bookingRequests, key = { it.id }) { request ->
                    OwnerRequestCard(request = request, onUpdateStatus = onUpdateStatus)
                }
            }
        }
    }
}

@Composable
private fun OwnerRequestCard(
    request: BookingRequest,
    onUpdateStatus: (String, BookingStatus) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        tonalElevation = 1.dp,
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(request.machineName, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                BookingStatusPill(request.status)
            }
            InfoRow("Renter", request.renterPhone)
            InfoRow("Date", request.date)
            InfoRow("Total", "₹${request.totalPrice}")
            if (request.status == BookingStatus.Pending) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = { onUpdateStatus(request.id, BookingStatus.Declined) }) {
                        Text("Reject")
                    }
                    TextButton(onClick = { onUpdateStatus(request.id, BookingStatus.Accepted) }) {
                        Text("Accept")
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun OwnerDashboardPreview() {
    NammaYantraTheme {
        OwnerDashboardScreen(
            uiState = AppUiState(
                bookingRequests = listOf(
                    BookingRequest(
                        id = "1",
                        machineId = "tractor-001",
                        machineName = "Mahindra 575 DI Tractor",
                        renterPhone = "9999999999",
                        date = "10 May 2026",
                        duration = 2,
                        pricingUnit = PricingUnit.Hour,
                        totalPrice = 1300,
                        status = BookingStatus.Pending
                    )
                )
            ),
            onBack = {},
            onAddMachine = { _, _, _, _ -> },
            onUpdateStatus = { _, _ -> },
            onErrorShown = {}
        )
    }
}
