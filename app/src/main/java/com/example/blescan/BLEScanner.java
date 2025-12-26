package com.example.blescan;

import android.Manifest;
import android.annotation.TargetApi;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;
import android.bluetooth.le.BluetoothLeScanner;
import android.bluetooth.le.ScanCallback;
import android.bluetooth.le.ScanFilter;
import android.bluetooth.le.ScanRecord;
import android.bluetooth.le.ScanResult;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.ParcelUuid;
import android.util.Log;

import androidx.core.app.ActivityCompat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * BLE 扫描器 - 封装 Android 原生 BLE 扫描功能
 * 提供简洁的 API 用于扫描 BLE 设备
 */
public class BLEScanner {
    private static final String TAG = "BLEScanner";
    
    private static BLEScanner sInstance;
    private BluetoothManager mBluetoothManager;
    private BluetoothAdapter mBluetoothAdapter;
    private BluetoothLeScanner mScanner;
    private ScanCallback mScanCallback;
    private boolean mScanning = false;
    
    private ArrayList<BLEObject> mDevicesList = new ArrayList<>();
    private BLEScanListener mScanListener;
    
    // 默认服务 UUID（可选，null 表示扫描所有设备）
    private String mServiceUUID = null;
    
    /**
     * 扫描结果监听器
     */
    public interface BLEScanListener {
        /**
         * 扫描结果更新
         * @param devices 设备列表（已按 RSSI 降序排序）
         */
        void onScanResultUpdate(ArrayList<BLEObject> devices);
        
        /**
         * 扫描状态变化
         * @param scanning true 表示正在扫描，false 表示已停止
         */
        void onScanStateChanged(boolean scanning);
    }
    
    /**
     * BLE 事件枚举
     */
    public enum BLEEvent {
        BLE_FIND_DEVICE,
        BLE_DEVICE_CONNECTED,
        BLE_DEVICE_DISCONNECTED,
        BLE_DEVICE_CONNECTING
    }
    
    private BLEScanner() {
        initScanCallback();
    }
    
    /**
     * 获取单例
     */
    public static BLEScanner getInstance() {
        if (sInstance == null) {
            synchronized (BLEScanner.class) {
                if (sInstance == null) {
                    sInstance = new BLEScanner();
                }
            }
        }
        return sInstance;
    }
    
    /**
     * 初始化（必须在开始扫描前调用）
     * @param context 上下文
     */
    public void init(Context context) {
        if (mBluetoothManager == null) {
            mBluetoothManager = (BluetoothManager) context.getSystemService(Context.BLUETOOTH_SERVICE);
            if (mBluetoothManager == null) {
                Log.e(TAG, "BluetoothManager is null");
                return;
            }
        }
        
        mBluetoothAdapter = mBluetoothManager.getAdapter();
        if (mBluetoothAdapter == null) {
            Log.e(TAG, "BluetoothAdapter is null");
            return;
        }
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            mScanner = mBluetoothAdapter.getBluetoothLeScanner();
        }
    }
    
    /**
     * 初始化扫描回调
     */
    @TargetApi(Build.VERSION_CODES.LOLLIPOP)
    private void initScanCallback() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            mScanCallback = new ScanCallback() {
                @Override
                public void onScanResult(int callbackType, ScanResult result) {
                    super.onScanResult(callbackType, result);
                    
                    ScanRecord record = result.getScanRecord();
                    BluetoothDevice device = result.getDevice();
                    int rssi = result.getRssi();
                    
                    // 创建设备对象
                    BLEObject deviceObject = generateBleObject(device, BLEEvent.BLE_FIND_DEVICE, rssi);
                    
                    // 检查是否已存在
                    if (!mDevicesList.contains(deviceObject)) {
                        mDevicesList.add(deviceObject);
                        Log.d(TAG, "发现设备: " + deviceObject.name + ", RSSI: " + rssi + " dBm, MAC: " + deviceObject.address);
                    } else {
                        // 更新已存在设备的 RSSI
                        int index = mDevicesList.indexOf(deviceObject);
                        if (index >= 0) {
                            mDevicesList.get(index).rssi = rssi;
                        }
                    }
                    
                    // 按 RSSI 降序排序（信号强的排在前面）
                    Collections.sort(mDevicesList);
                    
                    // 通知监听器
                    if (mScanListener != null) {
                        mScanListener.onScanResultUpdate(new ArrayList<>(mDevicesList));
                    }
                }
                
                @Override
                public void onScanFailed(int errorCode) {
                    super.onScanFailed(errorCode);
                    Log.e(TAG, "扫描失败，错误码: " + errorCode);
                    mScanning = false;
                    if (mScanListener != null) {
                        mScanListener.onScanStateChanged(false);
                    }
                }
            };
        }
    }
    
    /**
     * 生成 BLE 设备对象
     */
    private BLEObject generateBleObject(BluetoothDevice device, BLEEvent event, int rssi) {
        BLEObject obj = new BLEObject();
        obj.address = device.getAddress();
        obj.name = device.getName();
        if (obj.name == null) {
            obj.name = device.getAddress();
        }
        obj.rssi = rssi;
        obj.event = event;
        obj.isBonded = device.getBondState() == BluetoothDevice.BOND_BONDED;
        return obj;
    }
    
    /**
     * 开始扫描
     * @param serviceUUID 要扫描的服务 UUID，null 表示扫描所有设备
     */
    public void startScan(String serviceUUID) {
        mServiceUUID = serviceUUID;
        startScan();
    }
    
    /**
     * 开始扫描（扫描所有设备）
     */
    public void startScan() {
        if (mBluetoothAdapter == null) {
            Log.e(TAG, "BluetoothAdapter is null, 请先调用 init()");
            return;
        }
        
        if (!mBluetoothAdapter.isEnabled()) {
            Log.e(TAG, "蓝牙未开启");
            return;
        }
        
        if (mScanning) {
            Log.w(TAG, "已在扫描中");
            return;
        }
        
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.LOLLIPOP) {
            Log.e(TAG, "需要 Android 5.0 (API 21) 或更高版本");
            return;
        }
        
        if (mScanner == null) {
            mScanner = mBluetoothAdapter.getBluetoothLeScanner();
        }
        
        if (mScanner == null) {
            Log.e(TAG, "BluetoothLeScanner is null");
            return;
        }
        
        // 清空设备列表
        mDevicesList.clear();
        
        // 构建扫描过滤器（可选）
        List<ScanFilter> filters = null;
        if (mServiceUUID != null && !mServiceUUID.isEmpty()) {
            try {
                ScanFilter filter = new ScanFilter.Builder()
                        .setServiceUuid(ParcelUuid.fromString(mServiceUUID))
                        .build();
                filters = new ArrayList<>();
                filters.add(filter);
            } catch (Exception e) {
                Log.e(TAG, "创建扫描过滤器失败: " + e.getMessage());
            }
        }
        
        // 开始扫描
        if (filters != null && !filters.isEmpty()) {
            mScanner.startScan(filters, null, mScanCallback);
        } else {
            mScanner.startScan(mScanCallback);
        }
        
        mScanning = true;
        Log.d(TAG, "开始扫描 BLE 设备...");
        
        if (mScanListener != null) {
            mScanListener.onScanStateChanged(true);
        }
    }
    
    /**
     * 停止扫描
     */
    public void stopScan() {
        if (!mScanning || mScanner == null) {
            return;
        }
        
        try {
            mScanner.stopScan(mScanCallback);
            mScanning = false;
            Log.d(TAG, "停止扫描");
            
            if (mScanListener != null) {
                mScanListener.onScanStateChanged(false);
            }
        } catch (Exception e) {
            Log.e(TAG, "停止扫描失败: " + e.getMessage());
        }
    }
    
    /**
     * 清空设备列表
     */
    public void clearDevices() {
        mDevicesList.clear();
        if (mScanListener != null) {
            mScanListener.onScanResultUpdate(new ArrayList<>());
        }
    }
    
    /**
     * 设置扫描监听器
     */
    public void setScanListener(BLEScanListener listener) {
        mScanListener = listener;
    }
    
    /**
     * 获取已发现的设备列表
     */
    public ArrayList<BLEObject> getDevices() {
        return new ArrayList<>(mDevicesList);
    }
    
    /**
     * 是否正在扫描
     */
    public boolean isScanning() {
        return mScanning;
    }
    
    /**
     * 蓝牙是否已开启
     */
    public boolean isBluetoothEnabled() {
        return mBluetoothAdapter != null && mBluetoothAdapter.isEnabled();
    }
    
    /**
     * 检查蓝牙权限（Android 12+）
     */
    public boolean checkPermissions(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return ActivityCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED
                    && ActivityCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED;
        } else {
            return ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        }
    }
}
