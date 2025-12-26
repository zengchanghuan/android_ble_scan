package com.example.blescan;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;

/**
 * BLE 扫描 Demo - 主界面
 */
public class MainActivity extends AppCompatActivity implements BLEScanner.BLEScanListener {
    
    private static final int REQUEST_ENABLE_BT = 1;
    private static final int REQUEST_PERMISSIONS = 2;
    
    private Button mScanButton;
    private Button mClearButton;
    private TextView mStatusText;
    private ListView mDeviceList;
    private BLEDeviceAdapter mAdapter;
    
    private BLEScanner mScanner;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        initViews();
        initScanner();
        checkPermissions();
    }
    
    private void initViews() {
        mScanButton = findViewById(R.id.btn_scan);
        mClearButton = findViewById(R.id.btn_clear);
        mStatusText = findViewById(R.id.tv_status);
        mDeviceList = findViewById(R.id.lv_devices);
        
        mAdapter = new BLEDeviceAdapter(this, new ArrayList<>());
        mDeviceList.setAdapter(mAdapter);
        
        mScanButton.setOnClickListener(v -> toggleScan());
        mClearButton.setOnClickListener(v -> clearDevices());
        
        updateStatus("准备就绪");
    }
    
    private void initScanner() {
        mScanner = BLEScanner.getInstance();
        mScanner.init(this);
        mScanner.setScanListener(this);
    }
    
    private void checkPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            // Android 12+ 需要新的蓝牙权限
            if (!mScanner.checkPermissions(this)) {
                ActivityCompat.requestPermissions(this,
                        new String[]{
                                Manifest.permission.BLUETOOTH_SCAN,
                                Manifest.permission.BLUETOOTH_CONNECT,
                                Manifest.permission.BLUETOOTH_ADVERTISE
                        },
                        REQUEST_PERMISSIONS);
            }
        } else {
            // Android 11 及以下需要位置权限
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                        REQUEST_PERMISSIONS);
            }
        }
    }
    
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_PERMISSIONS) {
            boolean allGranted = true;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }
            if (!allGranted) {
                Toast.makeText(this, "需要蓝牙权限才能扫描设备", Toast.LENGTH_LONG).show();
            }
        }
    }
    
    private void toggleScan() {
        if (!mScanner.isBluetoothEnabled()) {
            // 请求开启蓝牙
            Intent enableBtIntent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
            startActivityForResult(enableBtIntent, REQUEST_ENABLE_BT);
            return;
        }
        
        if (mScanner.isScanning()) {
            mScanner.stopScan();
        } else {
            // 开始扫描（扫描所有设备，不限制服务 UUID）
            mScanner.startScan(null);
        }
    }
    
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_ENABLE_BT) {
            if (resultCode == RESULT_OK) {
                mScanner.startScan(null);
            } else {
                Toast.makeText(this, "需要开启蓝牙才能扫描", Toast.LENGTH_SHORT).show();
            }
        }
    }
    
    private void clearDevices() {
        mScanner.clearDevices();
    }
    
    private void updateStatus(String text) {
        mStatusText.setText(text);
    }
    
    @Override
    public void onScanResultUpdate(ArrayList<BLEObject> devices) {
        runOnUiThread(() -> {
            mAdapter.updateDevices(devices);
            updateStatus("已发现 " + devices.size() + " 个设备");
        });
    }
    
    @Override
    public void onScanStateChanged(boolean scanning) {
        runOnUiThread(() -> {
            if (scanning) {
                mScanButton.setText("停止扫描");
                updateStatus("正在扫描...");
            } else {
                mScanButton.setText("开始扫描");
                updateStatus("扫描已停止");
            }
        });
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mScanner != null) {
            mScanner.stopScan();
            mScanner.setScanListener(null);
        }
    }
}
