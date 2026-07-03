package com.hc.scannersdk.internal;

import android.content.Context;

import com.hc.scannersdk.model.ReaderType;
import com.hc.scannersdk.reader.BarcodeReader;
import com.hc.scannersdk.reader.impl.BluetoothBarcodeReader;
import com.hc.scannersdk.reader.impl.CameraBarcodeReader;
import com.hc.scannersdk.reader.impl.KeyboardWedgeBarcodeReader;
import com.hc.scannersdk.reader.impl.UartBarcodeReader;
import com.hc.scannersdk.reader.impl.UsbHidBarcodeReader;
import com.hc.scannersdk.reader.impl.UsbSerialBarcodeReader;

public final class BarcodeReaderFactory {
    private BarcodeReaderFactory() {
    }

    public static BarcodeReader create(ReaderType readerType) {
        return create(readerType, null);
    }

    public static BarcodeReader create(ReaderType readerType, Context context) {
        if (readerType == null) {
            return new CameraBarcodeReader();
        }

        switch (readerType) {
            case AUTO:
                return new CameraBarcodeReader();
            case UART:
                return new UartBarcodeReader();
            case USB_SERIAL:
                return new UsbSerialBarcodeReader(context);
            case USB_HID:
                return new UsbHidBarcodeReader();
            case KEYBOARD_WEDGE:
                return new KeyboardWedgeBarcodeReader();
            case BLUETOOTH:
                return new BluetoothBarcodeReader();
            case CAMERA:
            default:
                return new CameraBarcodeReader();
        }
    }
}
