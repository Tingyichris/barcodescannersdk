package com.hc.scannersdk.detector;

import android.content.Context;
import android.hardware.usb.UsbConstants;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbInterface;
import android.hardware.usb.UsbManager;

import com.hc.scannersdk.model.ReaderType;
import com.hc.scannersdk.reader.impl.UsbHidBarcodeReader;

import java.util.Collection;

public final class UsbBarcodeReaderDetector implements BarcodeReaderDetector {
    @Override
    public DetectionResult detect(Context context) {
        if (context == null) {
            return DetectionResult.notDetected("Context is not initialized; USB detection skipped.");
        }

        UsbManager usbManager = (UsbManager) context.getSystemService(Context.USB_SERVICE);
        if (usbManager == null) {
            return DetectionResult.notDetected("UsbManager is not available.");
        }

        Collection<UsbDevice> devices = usbManager.getDeviceList().values();
        for (UsbDevice device : devices) {
            if (looksLikeHidDevice(device)) {
                return DetectionResult.detected(
                        ReaderType.USB_HID,
                        new UsbHidBarcodeReader(),
                        "USB HID device detected: vendorId=" + device.getVendorId()
                                + ", productId=" + device.getProductId()
                );
            }
        }

        return DetectionResult.notDetected("No USB HID scanner-like device detected.");
    }

    private boolean looksLikeHidDevice(UsbDevice device) {
        if (device.getDeviceClass() == UsbConstants.USB_CLASS_HID) {
            return true;
        }

        for (int index = 0; index < device.getInterfaceCount(); index++) {
            UsbInterface usbInterface = device.getInterface(index);
            if (usbInterface.getInterfaceClass() == UsbConstants.USB_CLASS_HID) {
                return true;
            }
        }

        return false;
    }
}
