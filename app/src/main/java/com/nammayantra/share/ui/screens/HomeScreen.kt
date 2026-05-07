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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.ReceiptLong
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nammayantra.share.data.DummyData
import com.nammayantra.share.ui.components.EmptyState
import com.nammayantra.share.ui.components.MachineCard
import com.nammayantra.share.ui.theme.NammaYantraTheme
import com.nammayantra.share.viewmodel.AppUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: AppUiState,
    onMachineClick: (String) -> Unit,
    onOwnerDashboardClick: () -> Unit,
    onStatusClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Nearby Machines")
                        Text("Mandya • mock location", style = MaterialTheme.typography.bodySmall)
                    }
                },
                actions = {
                    IconButton(onClick = onStatusClick) {
                        Icon(Icons.Outlined.ReceiptLong, contentDescription = "Booking status")
                    }
                    IconButton(onClick = onOwnerDashboardClick) {
                        Icon(Icons.Outlined.Dashboard, contentDescription = "Owner dashboard")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Machines ready for your farm", style = MaterialTheme.typography.titleMedium)
                Text("${uiState.machines.size} found", color = MaterialTheme.colorScheme.primary)
            }
            if (uiState.machines.isEmpty()) {
                EmptyState("No machines nearby", "Owner machines will appear here when added.")
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.machines, key = { it.id }) { machine ->
                        MachineCard(machine = machine, onClick = { onMachineClick(machine.id) })
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    NammaYantraTheme {
        HomeScreen(AppUiState(machines = DummyData.machines), {}, {}, {})
    }
}
