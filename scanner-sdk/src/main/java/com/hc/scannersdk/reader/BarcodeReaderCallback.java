package com.hc.scannersdk.reader;

import com.hc.scannersdk.model.DeliveryError;

public interface BarcodeReaderCallback {
    void onConnectionChanged(boolean connected);

    void onBarcodeRead(String rawCode);

    void onError(DeliveryError error);
}
