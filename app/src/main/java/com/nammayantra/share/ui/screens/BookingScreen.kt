package com.nammayantra.share.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nammayantra.share.data.DummyData
import com.nammayantra.share.data.Machine
import com.nammayantra.share.ui.components.InfoRow
import com.nammayantra.share.ui.components.LoadingOverlay
import com.nammayantra.share.ui.components.PrimaryActionButton
import com.nammayantra.share.ui.theme.NammaYantraTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(
    machine: Machine?,
    isLoading: Boolean,
    errorMessage: String?,
    calculatePrice: (Machine, Int) -> Int,
    onBack: () -> Unit,
    onErrorShown: () -> Unit,
    onRequestBooking: (Machine, String, Int) -> Unit
) {
    var selectedDate by remember { mutableStateOf("10 May 2026") }
    var duration by remember { mutableIntStateOf(1) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            onErrorShown()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Booking") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Outlined.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (machine == null) {
            Surface(Modifier.fillMaxSize().padding(padding)) {
                Text("Machine not found", modifier = Modifier.padding(24.dp))
            }
            return@Scaffold
        }

        val totalPrice = calculatePrice(machine, duration)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(machine.name, style = MaterialTheme.typography.headlineSmall)
            Text("₹${machine.price}/${machine.pricingUnit.label}", color = MaterialTheme.colorScheme.secondary)
            OutlinedTextField(
                value = selectedDate,
                onValueChange = { selectedDate = it },
                label = { Text("Select date") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Text("Duration (${machine.pricingUnit.label}s)", style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = { duration = (duration - 1).coerceAtLeast(1) }) {
                    Icon(Icons.Outlined.Remove, contentDescription = "Decrease duration")
                }
                OutlinedTextField(
                    value = duration.toString(),
                    onValueChange = { duration = (it.toIntOrNull() ?: 1).coerceIn(1, 30) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { duration = (duration + 1).coerceAtMost(30) }) {
                    Icon(Icons.Outlined.Add, contentDescription = "Increase duration")
                }
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                tonalElevation = 1.dp,
                shape = MaterialTheme.shapes.medium
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    InfoRow("Rate", "₹${machine.price}/${machine.pricingUnit.label}")
                    InfoRow("Duration", "$duration ${machine.pricingUnit.label}(s)")
                    InfoRow("Total", "₹$totalPrice")
                }
            }
            PrimaryActionButton(
                text = "Send Request",
                onClick = { onRequestBooking(machine, selectedDate, duration) },
                enabled = !isLoading && selectedDate.isNotBlank()
            )
            LoadingOverlay(isLoading)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BookingScreenPreview() {
    NammaYantraTheme {
        BookingScreen(
            machine = DummyData.machines.first(),
            isLoading = false,
            errorMessage = null,
            calculatePrice = { machine, duration -> machine.price * duration },
            onBack = {},
            onErrorShown = {},
            onRequestBooking = { _, _, _ -> }
        )
    }
}
