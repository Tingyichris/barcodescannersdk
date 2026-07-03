package com.hc.scannersdk;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.hc.scannersdk.api.DeliveryApiClient;
import com.hc.scannersdk.callback.DeliveryCallback;
import com.hc.scannersdk.detector.AutoReaderDetector;
import com.hc.scannersdk.detector.DetectionResult;
import com.hc.scannersdk.internal.BarcodeReaderFactory;
import com.hc.scannersdk.model.DeliveryError;
import com.hc.scannersdk.model.DeliveryErrorCode;
import com.hc.scannersdk.model.DispatchResult;
import com.hc.scannersdk.model.ReaderType;
import com.hc.scannersdk.model.ScanResult;
import com.hc.scannersdk.reader.BarcodeReader;
import com.hc.scannersdk.reader.BarcodeReaderCallback;

import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class DeliverySdk {
    public static volatile boolean connected = false;
    public static volatile ReaderType readerType = ReaderType.AUTO;
    public static volatile ReaderType activeReaderType = ReaderType.AUTO;
    public static volatile String detectionDescription = "";
    public static volatile BarcodeReader barcodeReader;
    public static volatile DeliveryApiClient apiClient = new NoOpDeliveryApiClient();

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final ExecutorService API_EXECUTOR = Executors.newSingleThreadExecutor();
    private static volatile DeliveryCallback currentCallback;
    private static volatile Context applicationContext;

    private DeliverySdk() {
    }

    public static void initialize(Context context) {
        if (context != null) {
            applicationContext = context.getApplicationContext();
        }
    }

    public static synchronized void start(DeliveryCallback callback) {
        if (callback == null) {
            throw new IllegalArgumentException("callback must not be null");
        }

        BarcodeReader configuredReader = barcodeReader;
        stop();
        currentCallback = callback;
        BarcodeReader activeReader = resolveReader(configuredReader);

        activeReader.connect(new BarcodeReaderCallback() {
            @Override
            public void onConnectionChanged(boolean connected) {
                updateConnection(connected, callback);
            }

            @Override
            public void onBarcodeRead(String rawCode) {
                handleBarcodeRead(activeReader, rawCode, callback);
            }

            @Override
            public void onError(DeliveryError error) {
                updateConnection(false, callback);
                postError(callback, error);
            }
        });
        barcodeReader = activeReader;
    }

    public static synchronized void stop() {
        if (barcodeReader != null) {
            barcodeReader.disconnect();
            barcodeReader = null;
        }
        connected = false;
        currentCallback = null;
    }

    private static BarcodeReader resolveReader(BarcodeReader configuredReader) {
        if (configuredReader != null) {
            activeReaderType = configuredReader.getReaderType();
            detectionDescription = "Using externally configured reader: " + activeReaderType;
            return configuredReader;
        }

        if (readerType == ReaderType.AUTO) {
            DetectionResult detectionResult = new AutoReaderDetector().detect(applicationContext);
            activeReaderType = detectionResult.getReaderType();
            detectionDescription = detectionResult.getDescription();
            return detectionResult.getBarcodeReader();
        }

        activeReaderType = readerType;
        detectionDescription = "Using manually configured reader: " + readerType;
        return BarcodeReaderFactory.create(readerType, applicationContext);
    }

    public static void simulateScan(String rawCode) {
        DeliveryCallback callback = currentCallback;
        BarcodeReader activeReader = barcodeReader;
        if (callback == null || activeReader == null) {
            return;
        }

        handleBarcodeRead(activeReader, rawCode, callback);
    }

    private static void handleBarcodeRead(BarcodeReader activeReader, String rawCode, DeliveryCallback callback) {
        if (rawCode == null || rawCode.trim().isEmpty()) {
            postError(callback, new DeliveryError(
                    DeliveryErrorCode.INVALID_CODE,
                    "Scanned code is empty.",
                    null,
                    false
            ));
            return;
        }

        ScanResult scanResult = new ScanResult(
                rawCode.trim(),
                activeReader.getReaderType(),
                System.currentTimeMillis()
        );
        postToMain(() -> callback.onScanReceived(scanResult));

        API_EXECUTOR.execute(() -> {
            try {
                DispatchResult dispatchResult = apiClient.dispatch(scanResult);
                postToMain(() -> callback.onDispatchSuccess(dispatchResult));
            } catch (Exception exception) {
                postError(callback, new DeliveryError(
                        DeliveryErrorCode.API_SERVER_ERROR,
                        exception.getMessage() == null ? "Dispatch API failed." : exception.getMessage(),
                        exception,
                        true
                ));
            }
        });
    }

    private static void updateConnection(boolean isConnected, DeliveryCallback callback) {
        connected = isConnected;
        postToMain(() -> callback.onConnectionChanged(connected));
    }

    private static void postError(DeliveryCallback callback, DeliveryError error) {
        postToMain(() -> callback.onError(error));
    }

    private static void postToMain(Runnable runnable) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            runnable.run();
        } else {
            MAIN_HANDLER.post(runnable);
        }
    }

    private static final class NoOpDeliveryApiClient implements DeliveryApiClient {
        @Override
        public DispatchResult dispatch(ScanResult scanResult) {
            return new DispatchResult(
                    scanResult.getRawCode(),
                    UUID.randomUUID().toString(),
                    "No API client configured. Dispatch was simulated.",
                    System.currentTimeMillis()
            );
        }
    }
}
