package com.hc.barcode_scanner_sdk

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun DeliveryExampleScreen(
    viewModel: DeliveryExampleViewModel = viewModel()
) {
    MaterialTheme {
        DeliveryExampleContent(
            uiState = viewModel.uiState,
            onStartClick = viewModel::startSdk,
            onStopClick = viewModel::stopSdk,
            onSimulateScanClick = viewModel::simulateScan
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DeliveryExampleContent(
    uiState: DeliveryExampleUiState,
    onStartClick: () -> Unit,
    onStopClick: () -> Unit,
    onSimulateScanClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("USB Serial Delivery SDK") })
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            StatusSection(uiState = uiState)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    modifier = Modifier.weight(1f),
                    onClick = onStartClick
                ) {
                    Text("Start Auto")
                }
                OutlinedButton(
                    modifier = Modifier.weight(1f),
                    onClick = onStopClick
                ) {
                    Text("Stop")
                }
            }

            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = onSimulateScanClick
            ) {
                Text("Simulate Scan")
            }

            ResultField(label = "Scan Result", value = uiState.lastScan)
            ResultField(label = "Dispatch Result", value = uiState.lastDispatch)
            ResultField(label = "Error", value = uiState.errorText)
        }
    }
}

@Composable
private fun StatusSection(uiState: DeliveryExampleUiState) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.small
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Connected",
                style = MaterialTheme.typography.labelLarge
            )
            Text(
                text = uiState.connected.toString(),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Mode: ${uiState.readerType.name}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Active reader: ${uiState.activeReaderType.name}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "USB serial: 115200 / 8N1",
                style = MaterialTheme.typography.bodyMedium
            )
            if (uiState.detectionDescription.isNotBlank()) {
                Text(
                    text = uiState.detectionDescription,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun ResultField(label: String, value: String) {
    OutlinedTextField(
        modifier = Modifier.fillMaxWidth(),
        value = value,
        onValueChange = {},
        readOnly = true,
        minLines = 2,
        label = { Text(label) }
    )
}
