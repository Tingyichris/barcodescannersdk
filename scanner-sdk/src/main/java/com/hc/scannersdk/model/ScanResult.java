package com.hc.scannersdk.model;

public final class ScanResult {
    private final String rawCode;
    private final ReaderType readerType;
    private final long timestampMillis;

    public ScanResult(String rawCode, ReaderType readerType, long timestampMillis) {
        this.rawCode = rawCode;
        this.readerType = readerType;
        this.timestampMillis = timestampMillis;
    }

    public String getRawCode() {
        return rawCode;
    }

    public ReaderType getReaderType() {
        return readerType;
    }

    public long getTimestampMillis() {
        return timestampMillis;
    }
}
