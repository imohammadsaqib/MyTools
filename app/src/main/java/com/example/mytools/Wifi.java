package com.example.mytools;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

public class Wifi extends AppCompatActivity {

    private ImageButton btnWifiToggle;
    private TextView tvWifiStatus;
    private AppCompatButton btnBack;

    private WifiManager wifiManager;
    private boolean isWifiOn = false;

    // Receiver to monitor real-time Wi-Fi state changes
    private final BroadcastReceiver wifiStateReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            int wifiState = intent.getIntExtra(WifiManager.EXTRA_WIFI_STATE, WifiManager.WIFI_STATE_UNKNOWN);
            if (wifiState == WifiManager.WIFI_STATE_ENABLED) {
                updateWifiUI(true);
            } else if (wifiState == WifiManager.WIFI_STATE_DISABLED) {
                updateWifiUI(false);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wifi);

        wifiManager = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);

        initViews();
        setupListeners();
        checkInitialWifiState();
    }

    private void initViews() {
        btnWifiToggle = findViewById(R.id.btnWifiToggle);
        tvWifiStatus = findViewById(R.id.tvWifiStatus);
        btnBack = findViewById(R.id.btnBack);
    }

    private void setupListeners() {
        btnWifiToggle.setOnClickListener(v -> toggleWifi());

        btnBack.setOnClickListener(v -> finish());
    }

    private void checkInitialWifiState() {
        if (wifiManager != null) {
            isWifiOn = wifiManager.isWifiEnabled();
            updateWifiUI(isWifiOn);
        }
    }

    private void toggleWifi() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Android 10+ (API 29+): Launches the Wi-Fi Settings Panel slice
            Intent panelIntent = new Intent(Settings.Panel.ACTION_WIFI);
            startActivity(panelIntent);
            Toast.makeText(this, "Toggle Wi-Fi in the panel", Toast.LENGTH_SHORT).show();
        } else {
            // Legacy Android (API 28 and below)
            if (wifiManager != null) {
                boolean targetState = !isWifiOn;
                wifiManager.setWifiEnabled(targetState);
                updateWifiUI(targetState);
            }
        }
    }

    private void updateWifiUI(boolean enabled) {
        isWifiOn = enabled;
        if (enabled) {
            btnWifiToggle.setImageResource(R.drawable.wifion);
            tvWifiStatus.setText("Wi-Fi is ON");
            tvWifiStatus.setTextColor(0xFF10B981); // Emerald green
        } else {
            btnWifiToggle.setImageResource(R.drawable.wifioff);
            tvWifiStatus.setText("Wi-Fi is OFF");
            tvWifiStatus.setTextColor(0xFF64748B); // Slate grey
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        registerReceiver(wifiStateReceiver, new IntentFilter(WifiManager.WIFI_STATE_CHANGED_ACTION));
        checkInitialWifiState();
    }

    @Override
    protected void onPause() {
        super.onPause();
        unregisterReceiver(wifiStateReceiver);
    }
}