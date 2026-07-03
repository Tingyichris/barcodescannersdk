package com.hc.scannersdk.reader.impl;

import com.hc.scannersdk.model.ReaderType;

public final class UsbHidBarcodeReader extends StubBarcodeReader {
    public UsbHidBarcodeReader() {
        super(ReaderType.USB_HID);
    }
}
