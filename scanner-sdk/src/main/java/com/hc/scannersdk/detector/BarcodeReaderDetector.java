package com.hc.scannersdk.detector;

import android.content.Context;

public interface BarcodeReaderDetector {
    DetectionResult detect(Context context);
}
