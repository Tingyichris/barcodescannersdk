package com.hc.scannersdk.reader.impl;

import com.hc.scannersdk.model.ReaderType;

public final class UartBarcodeReader extends StubBarcodeReader {
    public UartBarcodeReader() {
        super(ReaderType.UART);
    }
}
