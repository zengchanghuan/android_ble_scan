# Android BLE 扫描 Demo

这是一个独立的 Android 蓝牙扫描功能演示项目，展示了如何使用 Android 原生 BLE API 进行设备扫描。

## 📋 功能特性

- ✅ **设备扫描**：扫描附近的 BLE 设备
- ✅ **信号强度**：显示 RSSI 信号强度（dBm）
- ✅ **自动排序**：按信号强度自动排序（信号强的排在前面）
- ✅ **MAC 地址**：显示设备的真实 MAC 地址
- ✅ **设备信息**：显示设备名称、地址、RSSI、连接状态
- ✅ **权限处理**：自动处理 Android 12+ 新权限

## 📁 项目结构

```
android_ble_scan/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/blescan/
│   │   │   ├── BLEScanner.java              # 核心扫描功能
│   │   │   ├── BLEObject.java               # 设备信息封装
│   │   │   ├── MainActivity.java             # 主界面
│   │   │   └── BLEDeviceAdapter.java        # 列表适配器
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   │   ├── activity_main.xml        # 主界面布局
│   │   │   │   └── item_device.xml          # 设备列表项布局
│   │   │   └── values/
│   │   │       └── strings.xml               # 字符串资源
│   │   └── AndroidManifest.xml               # 配置文件
│   └── build.gradle                          # 应用构建配置
├── build.gradle                              # 项目构建配置
├── settings.gradle                           # 项目设置
└── README.md                                 # 本文件
```

## 🚀 快速开始

### 1. 打开项目

使用 Android Studio 打开项目：
- 选择 `File` → `Open`
- 选择 `android_ble_scan` 目录
- 等待 Gradle 同步完成

### 2. 运行项目

1. **连接真机设备**（推荐）
   - 使用 USB 线连接 Android 设备
   - 在设备上启用"USB 调试"
   - 在 Android Studio 中选择你的设备

2. **或使用模拟器**
   - 创建 Android 5.0+ 的模拟器
   - 注意：某些模拟器可能不支持 BLE

3. **运行**
   - 点击运行按钮（▶️）或按 `Shift+F10`
   - 等待编译和安装

### 3. 使用应用

1. **授权权限**
   - 首次运行会请求蓝牙权限
   - Android 12+ 需要 `BLUETOOTH_SCAN` 和 `BLUETOOTH_CONNECT`
   - Android 11 及以下需要位置权限

2. **开启蓝牙**
   - 如果蓝牙未开启，应用会提示开启

3. **开始扫描**
   - 点击"开始扫描"按钮
   - 等待几秒，设备会出现在列表中

## 📖 API 文档

### BLEScanner

#### 单例获取
```java
BLEScanner scanner = BLEScanner.getInstance();
```

#### 初始化
```java
scanner.init(context);
```

#### 开始扫描
```java
// 扫描所有设备
scanner.startScan();

// 扫描特定服务 UUID 的设备
scanner.startScan("0000ffe0-0000-1000-8000-00805f9b34fb");
```

#### 停止扫描
```java
scanner.stopScan();
```

#### 设置监听器
```java
scanner.setScanListener(new BLEScanner.BLEScanListener() {
    @Override
    public void onScanResultUpdate(ArrayList<BLEObject> devices) {
        // 设备列表更新
    }
    
    @Override
    public void onScanStateChanged(boolean scanning) {
        // 扫描状态变化
    }
});
```

#### 其他方法
```java
// 获取设备列表
ArrayList<BLEObject> devices = scanner.getDevices();

// 清空设备列表
scanner.clearDevices();

// 检查是否正在扫描
boolean isScanning = scanner.isScanning();

// 检查蓝牙是否开启
boolean isEnabled = scanner.isBluetoothEnabled();

// 检查权限（Android 12+）
boolean hasPermission = scanner.checkPermissions(context);
```

### BLEObject

#### 属性
- `String address` - MAC 地址
- `String name` - 设备名称
- `int rssi` - 信号强度（dBm）
- `boolean isBonded` - 是否已配对
- `BLEEvent event` - 连接状态事件

## 🔧 配置要求

### 最低系统版本
- **Android 5.0 (API 21)** 或更高版本
- 推荐 Android 6.0+ 以获得更好的权限处理

### 权限配置

#### Android 12+ (API 31+)
需要在 `AndroidManifest.xml` 中声明：
```xml
<uses-permission android:name="android.permission.BLUETOOTH_SCAN" />
<uses-permission android:name="android.permission.BLUETOOTH_CONNECT" />
```

#### Android 11 及以下
需要位置权限（用于扫描）：
```xml
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
```

### 功能声明
```xml
<uses-feature
    android:name="android.hardware.bluetooth_le"
    android:required="true" />
```

## 📊 RSSI 信号强度参考

| RSSI 范围 (dBm) | 信号质量 | 距离估计 | 颜色 |
|----------------|---------|---------|------|
| -30 ~ -50 | 极强 ⭐⭐⭐⭐ | < 1m | 绿色 |
| -50 ~ -70 | 良好 ⭐⭐⭐ | 1-5m | 浅绿 |
| -70 ~ -85 | 一般 ⭐⭐ | 5-10m | 橙色 |
| -85 ~ -100 | 弱 ⭐ | > 10m | 红色 |
| < -100 | 极弱 | > 15m | 红色 |

## 💡 使用示例

### 示例 1: 基本扫描

```java
BLEScanner scanner = BLEScanner.getInstance();
scanner.init(context);
scanner.setScanListener(new BLEScanner.BLEScanListener() {
    @Override
    public void onScanResultUpdate(ArrayList<BLEObject> devices) {
        for (BLEObject device : devices) {
            Log.d("BLE", "设备: " + device.name + 
                  ", MAC: " + device.address + 
                  ", RSSI: " + device.rssi + " dBm");
        }
    }
    
    @Override
    public void onScanStateChanged(boolean scanning) {
        Log.d("BLE", "扫描状态: " + (scanning ? "扫描中" : "已停止"));
    }
});

// 开始扫描
scanner.startScan();
```

### 示例 2: 扫描特定服务

```java
// 扫描特定 UUID 的设备
String serviceUUID = "0000ffe0-0000-1000-8000-00805f9b34fb";
scanner.startScan(serviceUUID);
```

### 示例 3: 权限处理

```java
if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
    if (!scanner.checkPermissions(context)) {
        ActivityCompat.requestPermissions(activity,
            new String[]{
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT
            },
            REQUEST_CODE);
    }
}
```

## ⚠️ 注意事项

1. **真机测试**：推荐使用真实 Android 设备，某些模拟器不支持 BLE
2. **权限处理**：Android 12+ 需要新的蓝牙权限
3. **位置权限**：Android 11 及以下需要位置权限才能扫描
4. **蓝牙状态**：扫描前确保蓝牙已开启
5. **扫描时间**：建议设置扫描超时，避免长时间扫描耗电

## 🆚 与 iOS 对比

| 特性 | Android | iOS |
|------|---------|-----|
| **MAC 地址** | ✅ 可以获取 | ❌ 系统限制，只能获取 UUID |
| **RSSI** | ✅ 原生支持 | ✅ 原生支持 |
| **扫描 API** | `BluetoothLeScanner` | `CBCentralManager` |
| **最低版本** | Android 5.0 (API 21) | iOS 5.0+ |
| **权限** | Android 12+ 需要新权限 | iOS 13+ 需要新权限 |

## 📝 更新日志

- **2025-12-26**: 创建独立的 Android BLE 扫描 Demo

## 🔗 相关资源

- [Android BLE 官方文档](https://developer.android.com/guide/topics/connectivity/bluetooth/ble-overview)
- [BLE 扫描对比文档](../../kkgimbal/docs/BLE_SCAN_COMPARISON_ANDROID_VS_IOS.md)
