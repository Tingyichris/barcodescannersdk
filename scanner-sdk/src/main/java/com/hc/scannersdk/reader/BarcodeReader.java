package com.hc.scannersdk.reader;

import com.hc.scannersdk.model.ReaderType;

public interface BarcodeReader {
    void connect(BarcodeReaderCallback callback);

    void disconnect();

    boolean isConnected();

    ReaderType getReaderType();
}
