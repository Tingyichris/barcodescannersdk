package com.hc.scannersdk;

import android.content.Context;

import com.hc.scannersdk.callback.DeliveryCallback;

/**
 * Public entry point for apps that integrate this SDK.
 */
public final class BarcodeScannerSdk {
    private final Context applicationContext;

    private BarcodeScannerSdk(Context context) {
        this.applicationContext = context.getApplicationContext();
    }

    public static BarcodeScannerSdk create(Context context) {
        if (context == null) {
            throw new IllegalArgumentException("context must not be null");
        }
        return new BarcodeScannerSdk(context);
    }

    public String getVersionName() {
        return SdkInfo.VERSION_NAME;
    }

    public static void start(DeliveryCallback callback) {
        DeliverySdk.start(callback);
    }

    public static void stop() {
        DeliverySdk.stop();
    }

    public static boolean isConnected() {
        return DeliverySdk.connected;
    }

    public Context getApplicationContext() {
        return applicationContext;
    }
}
