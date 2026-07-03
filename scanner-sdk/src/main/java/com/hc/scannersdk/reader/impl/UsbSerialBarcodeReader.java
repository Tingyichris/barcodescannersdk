package com.hc.scannersdk.reader.impl;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.hardware.usb.UsbDeviceConnection;
import android.hardware.usb.UsbManager;
import android.os.Build;

import com.hc.scannersdk.model.DeliveryError;
import com.hc.scannersdk.model.DeliveryErrorCode;
import com.hc.scannersdk.model.ReaderType;
import com.hc.scannersdk.reader.BarcodeReader;
import com.hc.scannersdk.reader.BarcodeReaderCallback;
import com.hoho.android.usbserial.driver.UsbSerialDriver;
import com.hoho.android.usbserial.driver.UsbSerialPort;
import com.hoho.android.usbserial.driver.UsbSerialProber;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

public final class UsbSerialBarcodeReader implements BarcodeReader {
    private static final String ACTION_USB_PERMISSION = "com.hc.scannersdk.USB_PERMISSION";
    private static final int BAUD_RATE = 115200;
    private static final int DATA_BITS = 8;
    private static final int READ_WAIT_MILLIS = 200;

    private final Context applicationContext;
    private volatile boolean connected = false;
    private volatile boolean reading = false;
    private BarcodeReaderCallback callback;
    private UsbManager usbManager;
    private UsbSerialPort serialPort;
    private Thread readThread;
    private BroadcastReceiver permissionReceiver;

    public UsbSerialBarcodeReader() {
        this(null);
    }

    public UsbSerialBarcodeReader(Context context) {
        this.applicationContext = context == null ? null : context.getApplicationContext();
    }

    @Override
    public synchronized void connect(BarcodeReaderCallback callback) {
        this.callback = callback;
        if (applicationContext == null) {
            notifyError(DeliveryErrorCode.SCANNER_NOT_CONFIGURED, "UsbSerialBarcodeReader requires a Context.");
            return;
        }

        usbManager = (UsbManager) applicationContext.getSystemService(Context.USB_SERVICE);
        if (usbManager == null) {
            notifyError(DeliveryErrorCode.SCANNER_CONNECTION_FAILED, "UsbManager is not available.");
            return;
        }

        UsbSerialDriver driver = findFirstDriver();
        if (driver == null) {
            notifyError(DeliveryErrorCode.SCANNER_NOT_CONFIGURED, "No supported USB serial device found.");
            return;
        }

        if (!usbManager.hasPermission(driver.getDevice())) {
            requestPermission(driver);
            return;
        }

        openDriver(driver);
    }

    @Override
    public synchronized void disconnect() {
        reading = false;
        connected = false;
        unregisterPermissionReceiver();

        if (readThread != null) {
            readThread.interrupt();
            readThread = null;
        }

        if (serialPort != null) {
            try {
                serialPort.close();
            } catch (IOException ignored) {
                // Closing best-effort; connection state is already false.
            }
            serialPort = null;
        }

        notifyConnection(false);
    }

    @Override
    public boolean isConnected() {
        return connected;
    }

    @Override
    public ReaderType getReaderType() {
        return ReaderType.USB_SERIAL;
    }

    private UsbSerialDriver findFirstDriver() {
        List<UsbSerialDriver> drivers = UsbSerialProber.getDefaultProber().findAllDrivers(usbManager);
        if (drivers == null || drivers.isEmpty()) {
            return null;
        }
        return drivers.get(0);
    }

    private void requestPermission(UsbSerialDriver driver) {
        registerPermissionReceiver(driver);
        Intent intent = new Intent(ACTION_USB_PERMISSION).setPackage(applicationContext.getPackageName());
        int flags = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                ? PendingIntent.FLAG_MUTABLE
                : 0;
        PendingIntent permissionIntent = PendingIntent.getBroadcast(applicationContext, 0, intent, flags);
        usbManager.requestPermission(driver.getDevice(), permissionIntent);
    }

    private void registerPermissionReceiver(UsbSerialDriver driver) {
        unregisterPermissionReceiver();
        permissionReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if (!ACTION_USB_PERMISSION.equals(intent.getAction())) {
                    return;
                }

                boolean granted = intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false);
                unregisterPermissionReceiver();
                if (granted) {
                    openDriver(driver);
                } else {
                    notifyError(DeliveryErrorCode.SCANNER_CONNECTION_FAILED, "USB serial permission denied.");
                }
            }
        };

        IntentFilter filter = new IntentFilter(ACTION_USB_PERMISSION);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            applicationContext.registerReceiver(permissionReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            applicationContext.registerReceiver(permissionReceiver, filter);
        }
    }

    private void unregisterPermissionReceiver() {
        if (permissionReceiver == null || applicationContext == null) {
            return;
        }

        try {
            applicationContext.unregisterReceiver(permissionReceiver);
        } catch (IllegalArgumentException ignored) {
            // Receiver may already be unregistered by the platform lifecycle.
        }
        permissionReceiver = null;
    }

    private synchronized void openDriver(UsbSerialDriver driver) {
        UsbDeviceConnection connection = usbManager.openDevice(driver.getDevice());
        if (connection == null) {
            notifyError(DeliveryErrorCode.SCANNER_CONNECTION_FAILED, "Unable to open USB serial device.");
            return;
        }

        try {
            serialPort = driver.getPorts().get(0);
            serialPort.open(connection);
            serialPort.setParameters(
                    BAUD_RATE,
                    DATA_BITS,
                    UsbSerialPort.STOPBITS_1,
                    UsbSerialPort.PARITY_NONE
            );
            connected = true;
            reading = true;
            notifyConnection(true);
            startReadThread();
        } catch (Exception exception) {
            try {
                connection.close();
            } catch (Exception ignored) {
                // Connection is already unusable.
            }
            connected = false;
            notifyError(DeliveryErrorCode.SCANNER_CONNECTION_FAILED, "Failed to open USB serial port: " + exception.getMessage(), exception);
        }
    }

    private void startReadThread() {
        readThread = new Thread(() -> {
            byte[] buffer = new byte[256];
            StringBuilder frame = new StringBuilder();

            while (reading && serialPort != null) {
                try {
                    int length = serialPort.read(buffer, READ_WAIT_MILLIS);
                    if (length <= 0) {
                        continue;
                    }

                    String chunk = new String(buffer, 0, length, StandardCharsets.UTF_8);
                    appendAndEmitFrames(frame, chunk);
                } catch (IOException exception) {
                    reading = false;
                    connected = false;
                    notifyConnection(false);
                    notifyError(DeliveryErrorCode.SCANNER_DISCONNECTED, "USB serial device disconnected.", exception);
                }
            }
        }, "UsbSerialBarcodeReader");
        readThread.start();
    }

    private void appendAndEmitFrames(StringBuilder frame, String chunk) {
        for (int index = 0; index < chunk.length(); index++) {
            char value = chunk.charAt(index);
            if (value == '\r' || value == '\n') {
                emitFrame(frame);
            } else {
                frame.append(value);
            }
        }
    }

    private void emitFrame(StringBuilder frame) {
        String rawCode = frame.toString().trim();
        frame.setLength(0);
        if (!rawCode.isEmpty() && callback != null) {
            callback.onBarcodeRead(rawCode);
        }
    }

    private void notifyConnection(boolean isConnected) {
        if (callback != null) {
            callback.onConnectionChanged(isConnected);
        }
    }

    private void notifyError(DeliveryErrorCode code, String message) {
        notifyError(code, message, null);
    }

    private void notifyError(DeliveryErrorCode code, String message, Throwable cause) {
        connected = false;
        notifyConnection(false);
        if (callback != null) {
            callback.onError(new DeliveryError(code, message, cause, true));
        }
    }
}
