package com.example.blescan;

/**
 * BLE 设备信息封装类
 * 存储设备地址、名称、RSSI 等信息，支持按信号强度排序
 */
public class BLEObject implements Comparable<BLEObject> {
    public String address;       // MAC 地址
    public String name;          // 设备名称
    public int rssi;             // 信号强度（dBm）
    public boolean isOnGimbal;   // 是否在云台上（可选）
    public boolean isBonded;     // 是否已配对
    public BLEScanner.BLEEvent event;   // 连接状态事件

    @Override
    public boolean equals(Object o) {
        if (o instanceof String) {
            return address.equals(o);
        } else if (o instanceof BLEObject) {
            return address.equals(((BLEObject) o).address);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return address != null ? address.hashCode() : 0;
    }

    /**
     * 按 RSSI 信号强度降序排序（信号强的设备排在前面）
     */
    @Override
    public int compareTo(BLEObject another) {
        if (another == null) {
            return 1;
        }
        Integer mRssi = rssi;
        Integer oRssi = another.rssi;
        return oRssi.compareTo(mRssi);  // 降序：信号强的排在前面
    }
}
