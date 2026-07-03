package com.hc.scannersdk.detector;

import android.content.Context;
import android.hardware.usb.UsbManager;

import com.hc.scannersdk.model.ReaderType;
import com.hc.scannersdk.reader.impl.UsbSerialBarcodeReader;
import com.hoho.android.usbserial.driver.UsbSerialDriver;
import com.hoho.android.usbserial.driver.UsbSerialProber;

import java.util.Locale;
import java.util.List;

public final class UsbSerialBarcodeReaderDetector implements BarcodeReaderDetector {
    @Override
    public DetectionResult detect(Context context) {
        if (context == null) {
            return DetectionResult.notDetected("Context is not initialized; USB serial detection skipped.");
        }

        UsbManager usbManager = (UsbManager) context.getSystemService(Context.USB_SERVICE);
        if (usbManager == null) {
            return DetectionResult.notDetected("UsbManager is not available.");
        }

        List<UsbSerialDriver> drivers = UsbSerialProber.getDefaultProber().findAllDrivers(usbManager);
        if (drivers == null || drivers.isEmpty()) {
            return DetectionResult.notDetected("No USB serial device detected.");
        }

        UsbSerialDriver driver = drivers.get(0);
        return DetectionResult.detected(
                ReaderType.USB_SERIAL,
                new UsbSerialBarcodeReader(context),
                "USB serial device detected: vendorId=" + hex(driver.getDevice().getVendorId())
                        + ", productId=" + hex(driver.getDevice().getProductId())
                        + ", driver=" + driver.getClass().getSimpleName()
        );
    }

    private String hex(int value) {
        return String.format(Locale.US, "0x%04X", value);
    }
}
