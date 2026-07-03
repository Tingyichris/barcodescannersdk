# Delivery SDK 規畫

## 對外使用方式

市售專案只需要設定掃碼器類型，然後呼叫 `DeliverySdk.start(callback)`。

```java
import com.hc.scannersdk.DeliverySdk;
import com.hc.scannersdk.callback.DeliveryCallback;
import com.hc.scannersdk.model.DeliveryError;
import com.hc.scannersdk.model.DispatchResult;
import com.hc.scannersdk.model.ReaderType;
import com.hc.scannersdk.model.ScanResult;

DeliverySdk.readerType = ReaderType.UART;

DeliverySdk.start(new DeliveryCallback() {
    @Override
    public void onConnectionChanged(boolean connected) {
        // 更新平板上的掃碼器連線狀態
    }

    @Override
    public void onScanReceived(ScanResult result) {
        // 掃到 QRCode / barcode
    }

    @Override
    public void onDispatchSuccess(DispatchResult result) {
        // 呼叫機器人出餐 API 成功
    }

    @Override
    public void onError(DeliveryError error) {
        // 顯示錯誤
    }
});

boolean connected = DeliverySdk.connected;
```

如果既有專案已經 import 舊入口 `BarcodeScannerSdk`，也可以先用轉接 API：

```java
BarcodeScannerSdk.start(callback);
boolean connected = BarcodeScannerSdk.isConnected();
```

若你的出餐 API 已經存在，先用 `DeliveryApiClient` 接入：

```java
import com.hc.scannersdk.model.DispatchResult;

DeliverySdk.apiClient = scanResult -> {
    // 在這裡呼叫你的機器人出餐 API
    return new DispatchResult(
            scanResult.getRawCode(),
            "request-id-from-api",
            "ok",
            System.currentTimeMillis()
    );
};
```

## 掃碼器擴充方式

所有掃碼器都實作同一個 interface：

```java
package com.hc.scannersdk.reader;

public interface BarcodeReader {
    void connect(BarcodeReaderCallback callback);

    void disconnect();

    boolean isConnected();

    ReaderType getReaderType();
}
```

目前先放好這些類型：

- `com.hc.scannersdk.reader.impl.CameraBarcodeReader`
- `com.hc.scannersdk.reader.impl.KeyboardWedgeBarcodeReader`
- `com.hc.scannersdk.reader.impl.UsbHidBarcodeReader`
- `com.hc.scannersdk.reader.impl.UartBarcodeReader`
- `com.hc.scannersdk.reader.impl.BluetoothBarcodeReader`

第一版這些 reader 是 stub，只會建立連線狀態骨架。下一步要把實際硬體讀取邏輯填進對應 reader。

## UART QRCode Reader 接法

UART 實作會放在：

```text
scanner-sdk/src/main/java/com/hc/scannersdk/reader/impl/UartBarcodeReader.java
```

之後要加入的實作重點：

- 開啟 serial port，例如 `/dev/ttyS1`
- 設定 baud rate，例如 `9600` 或 `115200`
- 背景 thread 持續讀 bytes
- 依照換行符、結尾符號或固定長度切出完整 QRCode
- 讀到完整碼後呼叫 `callback.onBarcodeRead(rawCode)`
- 斷線或讀取錯誤時呼叫 `callback.onError(error)`

## 目前邊界

目前已完成 SDK 合約與擴充點，還沒有接實際相機、USB HID、UART serial library，也沒有綁定真實 HTTP API。這樣可以先讓既有專案開始整合 API 形狀，硬體與 API 實作再分段補上。

## Compose Example

Example 放在 `app` module：

```text
app/src/main/java/com/hc/barcode_scanner_sdk/MainActivity.kt
app/src/main/java/com/hc/barcode_scanner_sdk/DeliveryExampleViewModel.kt
app/src/main/java/com/hc/barcode_scanner_sdk/DeliveryExampleScreen.kt
```

畫面提供：

- `AUTO` 掃碼器自動偵測
- `DeliverySdk.start(callback)`
- `DeliverySdk.stop()`
- `DeliverySdk.simulateScan(...)`
- 連線 true/false、實際使用 reader、USB Serial 115200/8N1、偵測描述、掃碼結果、出餐 API 結果、錯誤訊息

如果接上 CP210x 掃碼器，按 `Start Auto` 後應該看到 `Active reader: USB_SERIAL`。USB 權限允許後，掃碼器送出以 `\r` 或 `\n` 結尾的資料時，畫面會更新 `Scan Result` 並觸發 demo dispatch。`Simulate Scan` 仍保留作為不接硬體時的流程測試工具。

## AUTO 自動偵測

預設模式是：

```java
DeliverySdk.readerType = ReaderType.AUTO;
DeliverySdk.start(callback);
```

`AUTO` 目前流程：

```text
1. 檢查 USB-to-Serial 晶片，例如 CP210x / FTDI / PL2303 / CH34x
2. 檢查 USB 裝置是否有 HID interface
3. 檢查常見 UART port 是否存在且可讀
4. 都沒有就 fallback 到 CAMERA
```

USB 偵測需要先初始化 context：

```java
DeliverySdk.initialize(applicationContext);
```

目前偵測結果可以從這兩個欄位看：

```java
DeliverySdk.activeReaderType
DeliverySdk.detectionDescription
```

## 目前分層

```text
com.hc.scannersdk
  DeliverySdk                  // facade，市售專案主要入口

com.hc.scannersdk.callback
  DeliveryCallback             // app 傳入 start() 的 callback，連線只回傳 boolean

com.hc.scannersdk.model
  ReaderType
  ScanResult
  DispatchResult
  DeliveryError
  DeliveryErrorCode

com.hc.scannersdk.api
  DeliveryApiClient            // 出餐 API 抽象

com.hc.scannersdk.reader
  BarcodeReader
  BarcodeReaderCallback        // 掃碼器抽象

com.hc.scannersdk.reader.impl
  CameraBarcodeReader
  KeyboardWedgeBarcodeReader
  UsbHidBarcodeReader
  UsbSerialBarcodeReader
  UartBarcodeReader
  BluetoothBarcodeReader       // 各種硬體實作

com.hc.scannersdk.internal
  BarcodeReaderFactory         // SDK 內部建立 reader

com.hc.scannersdk.detector
  AutoReaderDetector
  UsbSerialBarcodeReaderDetector
  UsbBarcodeReaderDetector
  UartBarcodeReaderDetector    // AUTO 模式偵測 reader
```
