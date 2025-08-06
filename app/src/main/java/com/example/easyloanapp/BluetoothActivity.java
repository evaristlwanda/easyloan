package com.example.easyloanapp;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.annotation.RequiresPermission;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.app.ActivityCompat;

import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.Set;

public class BluetoothActivity extends AppCompatActivity {

    private static final int REQUEST_PERMISSIONS = 1;
    private static final int REQUEST_ENABLE_BT = 100;

    private BluetoothAdapter bluetoothAdapter;
    private ArrayAdapter<String> pairedAdapter;
    private ArrayAdapter<String> availableAdapter;

    private final Set<String> discoveredAddresses = new HashSet<>();

    private final BroadcastReceiver bluetoothReceiver = new BroadcastReceiver() {
        @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();

            if (BluetoothDevice.ACTION_FOUND.equals(action)) {
                BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
                if (device != null && device.getName() != null && !discoveredAddresses.contains(device.getAddress())) {
                    if (device.getBondState() != BluetoothDevice.BOND_BONDED) { // only show unpaired
                        String info = device.getName() + " - " + device.getAddress();
                        availableAdapter.add(info);
                    }
                    discoveredAddresses.add(device.getAddress());
                }
            }

        }
    };

    @RequiresPermission(allOf = {Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bluetooth);

        SwitchCompat bluetoothSwitch = findViewById(R.id.bluetoothSwitch);
        ListView pairedListView = findViewById(R.id.pairedDevicesList);
        ListView availableListView = findViewById(R.id.availableDevicesList);

        pairedAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1);
        availableAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1);

        pairedListView.setAdapter(pairedAdapter);
        availableListView.setAdapter(availableAdapter);

        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();

        if (bluetoothAdapter == null) {
            Toast.makeText(this, "Bluetooth not supported on this device", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Register receivers
        registerReceiver(bluetoothReceiver, new IntentFilter(BluetoothDevice.ACTION_FOUND));
        registerReceiver(bluetoothReceiver, new IntentFilter(BluetoothAdapter.ACTION_DISCOVERY_FINISHED));

        bluetoothSwitch.setChecked(bluetoothAdapter.isEnabled());

        bluetoothSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                if (!hasPermissions()) {
                    requestPermissions();
                } else {
                    enableBluetoothAndScan();
                }
            } else {
                bluetoothAdapter.disable();
                pairedAdapter.clear();
                availableAdapter.clear();
                discoveredAddresses.clear();
                bluetoothAdapter.cancelDiscovery();
            }
        });
        // 👇 Add pairing on click for available devices
        availableListView.setOnItemClickListener((parent, view, position, id) -> {
            String item = availableAdapter.getItem(position);
            if (item == null) return;
            String address = item.substring(item.length() - 17); // MAC address
            BluetoothDevice device = bluetoothAdapter.getRemoteDevice(address);

            try {
                boolean paired = device.createBond();
                if (paired) {
                    Toast.makeText(BluetoothActivity.this, "Pairing with " + device.getName(), Toast.LENGTH_SHORT).show();
                    listPairedDevices();
                    startDiscovery(); // to refresh available list (device will disappear)
                }
            } catch (Exception e) {
                Toast.makeText(BluetoothActivity.this, "Pairing failed", Toast.LENGTH_SHORT).show();
                e.printStackTrace();
            }
        });


        // 👇 Add unpairing on long click for paired devices
        pairedListView.setOnItemLongClickListener(this::onItemLongClick);

        Button refreshButton = findViewById(R.id.refreshButton);
        refreshButton.setOnClickListener(v -> {
            listPairedDevices();
            startDiscovery();
        });

    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    private void listPairedDevices() {
        pairedAdapter.clear();
        Set<BluetoothDevice> devices = bluetoothAdapter.getBondedDevices();
        for (BluetoothDevice device : devices) {
            pairedAdapter.add(device.getName() + " - " + device.getAddress());
        }
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_SCAN)
    private void startDiscovery() {
        availableAdapter.clear();
        discoveredAddresses.clear();

        if (bluetoothAdapter.isDiscovering()) {
            bluetoothAdapter.cancelDiscovery();
        }

        bluetoothAdapter.startDiscovery();
        Toast.makeText(this, "Scanning for devices...", Toast.LENGTH_SHORT).show();
    }

    @RequiresPermission(allOf = {Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.BLUETOOTH_SCAN})
    private void enableBluetoothAndScan() {
        if (!bluetoothAdapter.isEnabled()) {
            Intent enableBtIntent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
            startActivityForResult(enableBtIntent, REQUEST_ENABLE_BT);
        } else {
            listPairedDevices();
            startDiscovery();
        }
    }

    private boolean hasPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED &&
                    ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED;
        } else {
            return ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    private void requestPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ActivityCompat.requestPermissions(this,
                    new String[]{
                            Manifest.permission.BLUETOOTH_SCAN,
                            Manifest.permission.BLUETOOTH_CONNECT
                    }, REQUEST_PERMISSIONS);
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION
                    }, REQUEST_PERMISSIONS);
        }
    }

    @RequiresPermission(allOf = {Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT})
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_PERMISSIONS) {
            if (hasPermissions()) {
                enableBluetoothAndScan();
            } else {
                Toast.makeText(this, "Bluetooth permissions required", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        unregisterReceiver(bluetoothReceiver);
    }

    @RequiresPermission(allOf = {Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT})
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_ENABLE_BT && resultCode == RESULT_OK) {
            listPairedDevices();
            startDiscovery();
        }
    }

    @RequiresPermission(allOf = {Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.BLUETOOTH_SCAN})
    private boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
        String item = pairedAdapter.getItem(position);
        if (item == null) return false;

        String address = item.substring(item.length() - 17);
        BluetoothDevice device = bluetoothAdapter.getRemoteDevice(address);

        try {
            Method method = device.getClass().getMethod("removeBond");
            Object result = method.invoke(device);
            boolean success = result != null && (boolean) result;

            if (success) {
                Toast.makeText(BluetoothActivity.this, "Unpaired " + device.getName(), Toast.LENGTH_SHORT).show();
                listPairedDevices();
                startDiscovery(); // rediscover unpaired device
            } else {
                Toast.makeText(BluetoothActivity.this, "Unpairing failed", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(BluetoothActivity.this, "Unpairing error", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }

        return true;
    }

}
