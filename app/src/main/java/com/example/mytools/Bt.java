package com.example.mytools;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.content.ContextCompat;

public class Bt extends AppCompatActivity {

    private ImageButton btnBtToggle;
    private TextView tvBtStatus;
    private AppCompatButton btnBack;

    private BluetoothAdapter bluetoothAdapter;
    private boolean isBtOn = false;

    // Receiver to monitor Bluetooth hardware state changes
    private final BroadcastReceiver btStateReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            int state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR);
            if (state == BluetoothAdapter.STATE_ON) {
                updateBtUI(true);
            } else if (state == BluetoothAdapter.STATE_OFF) {
                updateBtUI(false);
            }
        }
    };

    // Permission launcher for Android 12+ BLUETOOTH_CONNECT
    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    toggleBluetooth();
                } else {
                    Toast.makeText(this, "Bluetooth permission is required", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bt);

        BluetoothManager manager = (BluetoothManager) getSystemService(Context.BLUETOOTH_SERVICE);
        if (manager != null) {
            bluetoothAdapter = manager.getAdapter();
        }

        initViews();
        setupListeners();
        checkInitialBtState();
    }

    private void initViews() {
        btnBtToggle = findViewById(R.id.btnBtToggle);
        tvBtStatus = findViewById(R.id.tvBtStatus);
        btnBack = findViewById(R.id.btnBack);
    }

    private void setupListeners() {
        btnBtToggle.setOnClickListener(v -> checkPermissionAndToggle());
        btnBack.setOnClickListener(v -> finish());
    }

    private void checkPermissionAndToggle() {
        if (bluetoothAdapter == null) {
            Toast.makeText(this, "Bluetooth is not supported on this device", Toast.LENGTH_SHORT).show();
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                requestPermissionLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT);
                return;
            }
        }
        toggleBluetooth();
    }

    private void toggleBluetooth() {
        try {
            if (!bluetoothAdapter.isEnabled()) {
                // Request the system dialog to turn Bluetooth ON
                Intent enableBtIntent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
                startActivity(enableBtIntent);
            } else {
                // To turn OFF, open device Bluetooth settings
                Intent intent = new Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS);
                startActivity(intent);
                Toast.makeText(this, "Switch Bluetooth off in settings", Toast.LENGTH_SHORT).show();
            }
        } catch (SecurityException e) {
            Toast.makeText(this, "Permission denied: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void checkInitialBtState() {
        if (bluetoothAdapter != null) {
            try {
                isBtOn = bluetoothAdapter.isEnabled();
                updateBtUI(isBtOn);
            } catch (SecurityException ignored) {
                updateBtUI(false);
            }
        }
    }

    private void updateBtUI(boolean enabled) {
        isBtOn = enabled;
        if (enabled) {
            btnBtToggle.setImageResource(R.drawable.bton);
            tvBtStatus.setText("Bluetooth is ON");
            tvBtStatus.setTextColor(0xFF10B981); // Green
        } else {
            btnBtToggle.setImageResource(R.drawable.btoff);
            tvBtStatus.setText("Bluetooth is OFF");
            tvBtStatus.setTextColor(0xFF64748B); // Slate grey
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        registerReceiver(btStateReceiver, new IntentFilter(BluetoothAdapter.ACTION_STATE_CHANGED));
        checkInitialBtState();
    }

    @Override
    protected void onPause() {
        super.onPause();
        unregisterReceiver(btStateReceiver);
    }
}