package com.hc.barcode_scanner_sdk

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.hc.scannersdk.DeliverySdk

class MainActivity : ComponentActivity() {
    private val viewModel: DeliveryExampleViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        DeliverySdk.initialize(applicationContext)

        setContent {
            DeliveryExampleScreen(viewModel = viewModel)
        }
    }

    override fun onDestroy() {
        viewModel.stopSdk()
        super.onDestroy()
    }
}
