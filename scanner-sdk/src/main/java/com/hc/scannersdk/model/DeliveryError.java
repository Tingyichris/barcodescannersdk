package com.hc.scannersdk.model;

public final class DeliveryError {
    private final DeliveryErrorCode code;
    private final String message;
    private final Throwable cause;
    private final boolean retryable;

    public DeliveryError(DeliveryErrorCode code, String message, Throwable cause, boolean retryable) {
        this.code = code;
        this.message = message;
        this.cause = cause;
        this.retryable = retryable;
    }

    public DeliveryErrorCode getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public Throwable getCause() {
        return cause;
    }

    public boolean isRetryable() {
        return retryable;
    }
}
