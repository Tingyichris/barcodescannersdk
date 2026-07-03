package com.hc.scannersdk.model;

public final class DispatchResult {
    private final String rawCode;
    private final String requestId;
    private final String message;
    private final long timestampMillis;

    public DispatchResult(String rawCode, String requestId, String message, long timestampMillis) {
        this.rawCode = rawCode;
        this.requestId = requestId;
        this.message = message;
        this.timestampMillis = timestampMillis;
    }

    public String getRawCode() {
        return rawCode;
    }

    public String getRequestId() {
        return requestId;
    }

    public String getMessage() {
        return message;
    }

    public long getTimestampMillis() {
        return timestampMillis;
    }
}
