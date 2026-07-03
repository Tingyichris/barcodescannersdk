package com.hc.scannersdk.api;

import com.hc.scannersdk.model.DispatchResult;
import com.hc.scannersdk.model.ScanResult;

public interface DeliveryApiClient {
    DispatchResult dispatch(ScanResult scanResult) throws Exception;
}
