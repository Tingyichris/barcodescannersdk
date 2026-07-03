package com.hc.scannersdk.callback;

import com.hc.scannersdk.model.DeliveryError;
import com.hc.scannersdk.model.DispatchResult;
import com.hc.scannersdk.model.ScanResult;

public interface DeliveryCallback {
    void onConnectionChanged(boolean connected);

    void onScanReceived(ScanResult result);

    void onDispatchSuccess(DispatchResult result);

    void onError(DeliveryError error);
}
