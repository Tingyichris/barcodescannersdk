package com.hc.scannersdk.detector;

import com.hc.scannersdk.model.ReaderType;
import com.hc.scannersdk.reader.BarcodeReader;

public final class DetectionResult {
    private final boolean detected;
    private final ReaderType readerType;
    private final BarcodeReader barcodeReader;
    private final String description;

    public DetectionResult(boolean detected, ReaderType readerType, BarcodeReader barcodeReader, String description) {
        this.detected = detected;
        this.readerType = readerType;
        this.barcodeReader = barcodeReader;
        this.description = description;
    }

    public static DetectionResult detected(ReaderType readerType, BarcodeReader barcodeReader, String description) {
        return new DetectionResult(true, readerType, barcodeReader, description);
    }

    public static DetectionResult notDetected(String description) {
        return new DetectionResult(false, ReaderType.AUTO, null, description);
    }

    public boolean isDetected() {
        return detected;
    }

    public ReaderType getReaderType() {
        return readerType;
    }

    public BarcodeReader getBarcodeReader() {
        return barcodeReader;
    }

    public String getDescription() {
        return description;
    }
}
