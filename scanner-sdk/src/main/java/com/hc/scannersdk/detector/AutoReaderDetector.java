package com.hc.scannersdk.detector;

import android.content.Context;

import com.hc.scannersdk.model.ReaderType;
import com.hc.scannersdk.reader.impl.CameraBarcodeReader;

public final class AutoReaderDetector implements BarcodeReaderDetector {
    private final BarcodeReaderDetector[] detectors = {
            new UsbSerialBarcodeReaderDetector(),
            new UsbBarcodeReaderDetector(),
            new UartBarcodeReaderDetector()
    };

    @Override
    public DetectionResult detect(Context context) {
        StringBuilder descriptions = new StringBuilder();
        for (BarcodeReaderDetector detector : detectors) {
            DetectionResult result = detector.detect(context);
            if (result.isDetected()) {
                return result;
            }
            if (descriptions.length() > 0) {
                descriptions.append(" ");
            }
            descriptions.append(result.getDescription());
        }

        return DetectionResult.detected(
                ReaderType.CAMERA,
                new CameraBarcodeReader(),
                descriptions + " Falling back to camera."
        );
    }
}
