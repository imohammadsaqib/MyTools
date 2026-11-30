package com.example.mytools;

import android.content.Context;
import android.content.pm.PackageManager;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

public class Torch extends AppCompatActivity {

    private ImageButton btnTorchToggle;
    private TextView tvTorchStatus;
    private AppCompatButton btnBack;

    private CameraManager cameraManager;
    private String cameraId;
    private boolean isTorchOn = false;

    // Real-time callback to sync with quick settings / hardware state changes
    private final CameraManager.TorchCallback torchCallback = new CameraManager.TorchCallback() {
        @Override
        public void onTorchModeChanged(@NonNull String id, boolean enabled) {
            super.onTorchModeChanged(id, enabled);
            if (id.equals(cameraId)) {
                updateTorchUI(enabled);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_torch);

        initViews();
        setupListeners();
        setupCameraManager();
    }

    private void initViews() {
        btnTorchToggle = findViewById(R.id.btnTorchToggle);
        tvTorchStatus = findViewById(R.id.tvTorchStatus);
        btnBack = findViewById(R.id.btnBack);
    }

    private void setupListeners() {
        btnTorchToggle.setOnClickListener(v -> toggleTorch());
        btnBack.setOnClickListener(v -> finish());
    }

    private void setupCameraManager() {
        boolean hasFlash = getPackageManager().hasSystemFeature(PackageManager.FEATURE_CAMERA_FLASH);
        if (!hasFlash) {
            Toast.makeText(this, "No flash unit detected on this device", Toast.LENGTH_SHORT).show();
            btnTorchToggle.setEnabled(false);
            return;
        }

        cameraManager = (CameraManager) getSystemService(Context.CAMERA_SERVICE);
        if (cameraManager != null) {
            try {
                for (String id : cameraManager.getCameraIdList()) {
                    CameraCharacteristics characteristics = cameraManager.getCameraCharacteristics(id);
                    Boolean flashAvailable = characteristics.get(CameraCharacteristics.FLASH_INFO_AVAILABLE);
                    Integer facing = characteristics.get(CameraCharacteristics.LENS_FACING);

                    if (flashAvailable != null && flashAvailable &&
                            facing != null && facing == CameraCharacteristics.LENS_FACING_BACK) {
                        cameraId = id;
                        break;
                    }
                }
            } catch (CameraAccessException e) {
                Toast.makeText(this, "Failed to access camera: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void toggleTorch() {
        if (cameraManager == null || cameraId == null) {
            Toast.makeText(this, "Torch not available", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            boolean targetState = !isTorchOn;
            cameraManager.setTorchMode(cameraId, targetState);
            updateTorchUI(targetState);
        } catch (CameraAccessException e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void updateTorchUI(boolean enabled) {
        isTorchOn = enabled;
        if (enabled) {
            btnTorchToggle.setImageResource(R.drawable.torchon);
            tvTorchStatus.setText("Torch is ON");
            tvTorchStatus.setTextColor(0xFFEAB308); // Golden amber
        } else {
            btnTorchToggle.setImageResource(R.drawable.torchoff);
            tvTorchStatus.setText("Torch is OFF");
            tvTorchStatus.setTextColor(0xFF64748B); // Slate grey
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (cameraManager != null) {
            cameraManager.registerTorchCallback(torchCallback, null);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (cameraManager != null) {
            cameraManager.unregisterTorchCallback(torchCallback);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Turn torch off when exiting activity to prevent battery drain
        if (isTorchOn && cameraManager != null && cameraId != null) {
            try {
                cameraManager.setTorchMode(cameraId, false);
            } catch (CameraAccessException ignored) {}
        }
    }
}