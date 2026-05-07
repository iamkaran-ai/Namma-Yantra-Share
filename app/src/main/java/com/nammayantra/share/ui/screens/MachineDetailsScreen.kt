package com.nammayantra.share.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nammayantra.share.data.AvailabilityStatus
import com.nammayantra.share.data.DummyData
import com.nammayantra.share.data.Machine
import com.nammayantra.share.ui.components.InfoRow
import com.nammayantra.share.ui.components.MachineIcon
import com.nammayantra.share.ui.components.PrimaryActionButton
import com.nammayantra.share.ui.components.StatusPill
import com.nammayantra.share.ui.theme.Cream
import com.nammayantra.share.ui.theme.NammaYantraTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MachineDetailsScreen(
    machine: Machine?,
    onBack: () -> Unit,
    onRequestBooking: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Machine Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Outlined.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (machine == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Machine not found")
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Cream),
                contentAlignment = Alignment.Center
            ) {
                MachineIcon(type = machine.type, modifier = Modifier)
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(machine.name, style = MaterialTheme.typography.headlineSmall)
                Text(machine.type, color = MaterialTheme.colorScheme.secondary)
                StatusPill(
                    text = machine.availabilityStatus.name,
                    positive = machine.availabilityStatus == AvailabilityStatus.Available
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                InfoRow("Price", "₹${machine.price}/${machine.pricingUnit.label}")
                InfoRow("Distance", "${machine.distanceKm} km")
                InfoRow("Condition", machine.condition.name)
                InfoRow("Last serviced", machine.lastServicedDate)
                InfoRow("Owner", machine.ownerName)
            }
            Spacer(Modifier.height(8.dp))
            PrimaryActionButton(
                text = "Request Booking",
                onClick = onRequestBooking,
                enabled = machine.availabilityStatus == AvailabilityStatus.Available
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MachineDetailsPreview() {
    NammaYantraTheme {
        MachineDetailsScreen(DummyData.machines.first(), {}, {})
    }
}
