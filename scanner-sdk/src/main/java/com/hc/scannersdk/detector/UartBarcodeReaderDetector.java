package com.hc.scannersdk.detector;

import android.content.Context;

import com.hc.scannersdk.model.ReaderType;
import com.hc.scannersdk.reader.impl.UartBarcodeReader;

import java.io.File;

public final class UartBarcodeReaderDetector implements BarcodeReaderDetector {
    private static final String[] DEFAULT_PORTS = {
            "/dev/ttyS0",
            "/dev/ttyS1",
            "/dev/ttyS2",
            "/dev/ttyS3",
            "/dev/ttyUSB0",
            "/dev/ttyUSB1",
            "/dev/ttyACM0",
            "/dev/ttyACM1"
    };

    @Override
    public DetectionResult detect(Context context) {
        for (String port : DEFAULT_PORTS) {
            File file = new File(port);
            if (file.exists() && file.canRead()) {
                return DetectionResult.detected(
                        ReaderType.UART,
                        new UartBarcodeReader(),
                        "UART candidate detected at " + port
                );
            }
        }

        return DetectionResult.notDetected("No readable UART candidate port detected.");
    }
}
