package com.example.mytools;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.SwitchCompat;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class Fourth extends AppCompatActivity {

    private ConstraintLayout layoutFourthRoot;
    private EditText etName, etEmail, etPhone;
    private SwitchCompat switchGender;
    private TextView tvGenderStatus;
    private AppCompatButton btnSave, btnNext;

    private DatabaseReference mDatabase;
    private boolean isDataSaved = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fourth);

        mDatabase = FirebaseDatabase.getInstance().getReference();

        initViews();
        setupGenderSwitch();
        setupListeners();
        prefillEmail();
    }

    private void initViews() {
        layoutFourthRoot = findViewById(R.id.layoutFourthRoot);
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        switchGender = findViewById(R.id.switchGender);
        tvGenderStatus = findViewById(R.id.tvGenderStatus);
        btnSave = findViewById(R.id.btnSave);
        btnNext = findViewById(R.id.btnNext);

        btnNext.setEnabled(false);
        btnNext.setAlpha(0.45f);
    }

    private void prefillEmail() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null && currentUser.getEmail() != null) {
            etEmail.setText(currentUser.getEmail());
        }
    }

    @SuppressLint("SetTextI18n")
    private void setupGenderSwitch() {
        switchGender.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                // Female: Pinkish shade
                tvGenderStatus.setText("Gender: Female");
                layoutFourthRoot.setBackgroundColor(Color.parseColor("#FFF1F2"));
            } else {
                // Male: Bluish shade
                tvGenderStatus.setText("Gender: Male");
                layoutFourthRoot.setBackgroundColor(Color.parseColor("#EBF4FF"));
            }
        });
    }

    private void setupListeners() {
        btnSave.setOnClickListener(v -> saveUserDetails());

        btnNext.setOnClickListener(v -> {
            if (isDataSaved) {
                Intent intent = new Intent(Fourth.this, Fifth.class);
                startActivity(intent);
            } else {
                Toast.makeText(Fourth.this, "Please save your data first.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveUserDetails() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String gender = switchGender.isChecked() ? "Female" : "Male";

        if (TextUtils.isEmpty(name)) {
            etName.setError("Name is required");
            etName.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email is required");
            etEmail.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(phone)) {
            etPhone.setError("Phone number is required");
            etPhone.requestFocus();
            return;
        }

        // Firebase path keys cannot contain '.', '#', '$', '[', or ']'
        String sanitizedPhone = phone.replaceAll("[^0-9+]", "");

        btnSave.setEnabled(false);

        Users user = new Users(name, email, phone, gender);

        // Save entry mapped by phone number under "users" node
        mDatabase.child("users").child(sanitizedPhone).setValue(user)
                .addOnSuccessListener(unused -> {
                    btnSave.setEnabled(true);
                    isDataSaved = true;
                    btnNext.setEnabled(true);
                    btnNext.setAlpha(1.0f);
                    Toast.makeText(Fourth.this, "Details saved successfully!", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    btnSave.setEnabled(true);
                    isDataSaved = false;
                    btnNext.setEnabled(false);
                    btnNext.setAlpha(0.45f);
                    Toast.makeText(Fourth.this, "Failed to save: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}