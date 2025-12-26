package com.example.blescan;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.ArrayList;

/**
 * BLE 设备列表适配器
 */
public class BLEDeviceAdapter extends BaseAdapter {
    
    private Context mContext;
    private ArrayList<BLEObject> mDevices;
    private LayoutInflater mInflater;
    
    public BLEDeviceAdapter(Context context, ArrayList<BLEObject> devices) {
        mContext = context;
        mDevices = devices;
        mInflater = LayoutInflater.from(context);
    }
    
    public void updateDevices(ArrayList<BLEObject> devices) {
        mDevices = devices;
        notifyDataSetChanged();
    }
    
    @Override
    public int getCount() {
        return mDevices != null ? mDevices.size() : 0;
    }
    
    @Override
    public BLEObject getItem(int position) {
        return mDevices.get(position);
    }
    
    @Override
    public long getItemId(int position) {
        return position;
    }
    
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        
        if (convertView == null) {
            convertView = mInflater.inflate(R.layout.item_device, parent, false);
            holder = new ViewHolder();
            holder.nameText = convertView.findViewById(R.id.tv_device_name);
            holder.addressText = convertView.findViewById(R.id.tv_device_address);
            holder.rssiText = convertView.findViewById(R.id.tv_device_rssi);
            holder.statusText = convertView.findViewById(R.id.tv_device_status);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }
        
        BLEObject device = getItem(position);
        
        holder.nameText.setText(device.name != null ? device.name : "未知设备");
        holder.addressText.setText("MAC: " + device.address);
        holder.rssiText.setText("RSSI: " + device.rssi + " dBm");
        
        // 根据信号强度设置颜色
        int rssi = device.rssi;
        if (rssi >= -50) {
            holder.rssiText.setTextColor(0xFF4CAF50); // 绿色 - 极强
        } else if (rssi >= -70) {
            holder.rssiText.setTextColor(0xFF8BC34A); // 浅绿 - 良好
        } else if (rssi >= -85) {
            holder.rssiText.setTextColor(0xFFFF9800); // 橙色 - 一般
        } else {
            holder.rssiText.setTextColor(0xFFF44336); // 红色 - 弱
        }
        
        // 连接状态
        if (device.event == BLEScanner.BLEEvent.BLE_DEVICE_CONNECTED) {
            holder.statusText.setText("已连接");
            holder.statusText.setTextColor(0xFF4CAF50);
        } else if (device.event == BLEScanner.BLEEvent.BLE_DEVICE_CONNECTING) {
            holder.statusText.setText("连接中...");
            holder.statusText.setTextColor(0xFFFF9800);
        } else {
            holder.statusText.setText("未连接");
            holder.statusText.setTextColor(0xFF757575);
        }
        
        return convertView;
    }
    
    private static class ViewHolder {
        TextView nameText;
        TextView addressText;
        TextView rssiText;
        TextView statusText;
    }
}
