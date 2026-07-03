package com.hc.scannersdk.reader.impl;

import com.hc.scannersdk.model.ReaderType;

public final class BluetoothBarcodeReader extends StubBarcodeReader {
    public BluetoothBarcodeReader() {
        super(ReaderType.BLUETOOTH);
    }
}
