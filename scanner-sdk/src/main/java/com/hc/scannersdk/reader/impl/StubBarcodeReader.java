package com.hc.scannersdk.reader.impl;

import com.hc.scannersdk.model.ReaderType;
import com.hc.scannersdk.reader.BarcodeReader;
import com.hc.scannersdk.reader.BarcodeReaderCallback;

abstract class StubBarcodeReader implements BarcodeReader {
    private final ReaderType readerType;
    private volatile boolean connected = false;

    StubBarcodeReader(ReaderType readerType) {
        this.readerType = readerType;
    }

    @Override
    public void connect(BarcodeReaderCallback callback) {
        connected = true;
        callback.onConnectionChanged(true);
    }

    @Override
    public void disconnect() {
        connected = false;
    }

    @Override
    public boolean isConnected() {
        return connected;
    }

    @Override
    public ReaderType getReaderType() {
        return readerType;
    }
}
