# 快速开始指南

## 📋 项目已创建

所有文件已创建在：
```
/Users/zengchanghuan/Desktop/workspace/flutter/nRF/android_ble_scan/
```

## 🚀 3 步运行

### 步骤 1: 在 Android Studio 中打开项目

1. 打开 **Android Studio**
2. 选择 `File` → `Open`
3. 选择目录：`/Users/zengchanghuan/Desktop/workspace/flutter/nRF/android_ble_scan/`
4. 点击 `OK`
5. 等待 Gradle 同步完成（首次可能需要几分钟）

### 步骤 2: 连接设备并运行

1. **连接 Android 设备**（推荐使用真机）
   - 启用 USB 调试
   - 连接设备到电脑
   - 在 Android Studio 中选择你的设备

2. **运行项目**
   - 点击运行按钮（▶️）或按 `Shift+F10`
   - 等待编译和安装

### 步骤 3: 测试功能

1. **授权权限**
   - 首次运行会请求蓝牙权限，点击"允许"

2. **开启蓝牙**
   - 如果蓝牙未开启，应用会提示开启

3. **开始扫描**
   - 点击"开始扫描"按钮
   - 等待几秒，应该能看到附近的 BLE 设备

## ✅ 预期结果

如果一切正常，你应该看到：

1. **应用界面**：
   - 顶部显示状态："准备就绪"
   - 中间有"开始扫描"和"清空列表"按钮
   - 底部是空的设备列表

2. **点击"开始扫描"后**：
   - 按钮变为"停止扫描"
   - 状态显示"正在扫描..."
   - 如果发现设备，列表会显示：
     ```
     设备名称: M302-ABCD
     MAC: D0:B5:C2:B0:B5:C4
     RSSI: -45 dBm (绿色)
     状态: 未连接
     ```

## ⚠️ 重要提示

### 必须使用真机（推荐）

- ❌ 某些模拟器不支持 BLE 扫描
- ✅ 推荐使用真实的 Android 设备

### 权限要求

- **Android 12+**: 需要 `BLUETOOTH_SCAN` 和 `BLUETOOTH_CONNECT` 权限
- **Android 11 及以下**: 需要位置权限（用于扫描）

### 系统版本

- 最低要求：**Android 5.0 (API 21)**
- 推荐：Android 6.0+ 以获得更好的权限处理

## 🐛 如果遇到问题

### Gradle 同步失败

1. 检查网络连接
2. 在 `File` → `Settings` → `Build, Execution, Deployment` → `Gradle` 中配置代理
3. 或使用国内镜像源

### 编译错误

1. 确保 Android Studio 已更新到最新版本
2. 确保已安装 Android SDK 21+
3. 尝试 `File` → `Invalidate Caches / Restart`

### 扫描不到设备

- ✅ 确保使用真机设备
- ✅ 确保设备蓝牙已开启
- ✅ 确保附近有 BLE 设备在广播
- ✅ 确保已授权所有权限
- ✅ 等待几秒钟（扫描需要时间）

## 📚 更多帮助

- 详细文档：查看 `README.md`
- 运行说明：查看 `运行说明.md`

## 🎉 完成！

如果看到设备列表中有设备出现，说明 Demo 运行成功！
