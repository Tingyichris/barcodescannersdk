package com.hc.scannersdk.reader.impl;

import com.hc.scannersdk.model.ReaderType;

public final class CameraBarcodeReader extends StubBarcodeReader {
    public CameraBarcodeReader() {
        super(ReaderType.CAMERA);
    }
}
