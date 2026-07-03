# Barcode Scanner SDK 建置指南

## 專案結構

- `scanner-sdk`: 真正給外部 app 使用的 Android Library module，建置後會產出 `.aar`。
- `app`: 範例或測試用 app，用來驗證 SDK 是否能被 Android app 正常引用。

SDK 的公開 API 請放在 `scanner-sdk/src/main/java/com/hc/scannersdk`。

## 1. 開發 SDK

新增 SDK 功能時，優先修改 `scanner-sdk`。例如目前的公開入口是：

```java
BarcodeScannerSdk sdk = BarcodeScannerSdk.create(context);
String version = sdk.getVersionName();
```

之後若要加入掃描功能，可以在 `scanner-sdk` 裡新增類別，例如 `ScannerActivity`、`BarcodeScanResult`、`BarcodeScannerConfig`，再由 `BarcodeScannerSdk` 或公開的 Activity/Fragment 對外提供使用方式。

## 2. 讓範例 app 使用 SDK

`app/build.gradle.kts` 已加入：

```kotlin
implementation(project(":scanner-sdk"))
```

所以在 `app` module 裡可以直接 import：

```java
import com.hc.scannersdk.BarcodeScannerSdk;
```

## 3. 建置 Debug AAR

如果你在 Windows 的 Android Studio Terminal 或 PowerShell/CMD 執行，使用：

```bat
gradlew.bat :scanner-sdk:assembleDebug
```

如果你在 macOS/Linux/WSL 且有安裝對應平台的 Android SDK，使用：

```bash
./gradlew :scanner-sdk:assembleDebug
```

產物位置：

```text
scanner-sdk/build/outputs/aar/scanner-sdk-debug.aar
```

## 4. 建置 Release AAR

如果你在 Windows 的 Android Studio Terminal 或 PowerShell/CMD 執行，使用：

```bat
gradlew.bat :scanner-sdk:assembleRelease
```

如果你在 macOS/Linux/WSL 且有安裝對應平台的 Android SDK，使用：

```bash
./gradlew :scanner-sdk:assembleRelease
```

產物位置：

```text
scanner-sdk/build/outputs/aar/scanner-sdk-release.aar
```

## 5. 給其他專案使用

最簡單的測試方式是把 `.aar` 放到使用端 app 的 `libs/` 資料夾，然後在使用端 app 的 `build.gradle.kts` 加入：

```kotlin
dependencies {
    implementation(files("libs/scanner-sdk-release.aar"))
}
```

如果 SDK 之後會正式發布，建議改成 Maven repository 發布，使用端就可以用：

```kotlin
implementation("com.hc:scanner-sdk:1.0.0")
```

## 6. 每次交付前檢查

Windows：

```bat
gradlew.bat :scanner-sdk:assembleRelease
gradlew.bat :app:assembleDebug
```

macOS/Linux/WSL：

```bash
./gradlew :scanner-sdk:assembleRelease
./gradlew :app:assembleDebug
```

確認 SDK 能產出 AAR，範例 app 也能正常引用。

## WSL 注意事項

不要在 WSL 裡直接使用 Windows 版 Android SDK，例如 `D:\Android\Sdk` 或 `/mnt/d/Android/Sdk`。Windows 版 build-tools 只有 `aapt.exe`、`aapt2.exe` 等檔案，Linux Gradle 會尋找沒有 `.exe` 的工具，因此會建置失敗。

如果要在 WSL 建置，請在 WSL 裡另外安裝 Linux 版 Android SDK，並在 `local.properties` 設定 Linux 路徑，例如：

```properties
sdk.dir=/home/你的使用者/Android/Sdk
```
