package com.hc.barcode_scanner_sdk

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.hc.scannersdk.DeliverySdk
import com.hc.scannersdk.api.DeliveryApiClient
import com.hc.scannersdk.callback.DeliveryCallback
import com.hc.scannersdk.model.DeliveryError
import com.hc.scannersdk.model.DispatchResult
import com.hc.scannersdk.model.ReaderType
import com.hc.scannersdk.model.ScanResult
import java.util.UUID

class DeliveryExampleViewModel : ViewModel() {
    var uiState by mutableStateOf(DeliveryExampleUiState())
        private set

    init {
        DeliverySdk.apiClient = object : DeliveryApiClient {
            override fun dispatch(scanResult: ScanResult): DispatchResult {
                return DispatchResult(
                    scanResult.rawCode,
                    "demo-${UUID.randomUUID()}",
                    "Demo dispatch success",
                    System.currentTimeMillis()
                )
            }
        }
    }

    fun startSdk() {
        DeliverySdk.readerType = ReaderType.AUTO
        DeliverySdk.start(object : DeliveryCallback {
            override fun onConnectionChanged(connected: Boolean) {
                uiState = uiState.copy(
                    connected = connected,
                    activeReaderType = DeliverySdk.activeReaderType,
                    detectionDescription = DeliverySdk.detectionDescription,
                    errorText = ""
                )
            }

            override fun onScanReceived(result: ScanResult) {
                uiState = uiState.copy(
                    lastScan = result.rawCode,
                    lastDispatch = "",
                    errorText = ""
                )
            }

            override fun onDispatchSuccess(result: DispatchResult) {
                uiState = uiState.copy(
                    lastDispatch = "${result.requestId}\n${result.message}",
                    errorText = ""
                )
            }

            override fun onError(error: DeliveryError) {
                uiState = uiState.copy(
                    errorText = "${error.code}: ${error.message}",
                    connected = false
                )
            }
        })
        syncSdkStatus()
    }

    fun stopSdk() {
        DeliverySdk.stop()
        uiState = uiState.copy(
            connected = false,
            activeReaderType = DeliverySdk.activeReaderType,
            detectionDescription = DeliverySdk.detectionDescription
        )
    }

    fun simulateScan() {
        val code = "ORDER-${System.currentTimeMillis()}"
        DeliverySdk.simulateScan(code)
    }

    override fun onCleared() {
        DeliverySdk.stop()
        super.onCleared()
    }

    private fun syncSdkStatus() {
        uiState = uiState.copy(
            connected = DeliverySdk.connected,
            activeReaderType = DeliverySdk.activeReaderType,
            detectionDescription = DeliverySdk.detectionDescription
        )
    }
}

data class DeliveryExampleUiState(
    val readerType: ReaderType = ReaderType.AUTO,
    val activeReaderType: ReaderType = ReaderType.AUTO,
    val detectionDescription: String = "",
    val connected: Boolean = false,
    val lastScan: String = "",
    val lastDispatch: String = "",
    val errorText: String = ""
)
