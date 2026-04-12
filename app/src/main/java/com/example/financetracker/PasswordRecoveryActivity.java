package com.example.financetracker;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

public class PasswordRecoveryActivity extends AppCompatActivity {

    private TextInputEditText etEmail;
    private Button btnSendReset;
    private TextView tvBackToLogin;
    private FirebaseHelper firebaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_password_recovery);

        // Initialize FirebaseHelper
        firebaseHelper = new FirebaseHelper(this);

        // Initialize views
        etEmail = findViewById(R.id.et_recovery_email);
        btnSendReset = findViewById(R.id.btn_send_reset);
        tvBackToLogin = findViewById(R.id.tv_back_to_login);

        // Set click listeners
        btnSendReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendPasswordResetEmail();
            }
        });

        tvBackToLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(PasswordRecoveryActivity.this, LoginActivity.class));
                finish();
            }
        });
    }

    private void sendPasswordResetEmail() {
        String email = etEmail.getText().toString().trim();

        // Validate input
        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email is required");
            etEmail.requestFocus();
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Please enter a valid email");
            etEmail.requestFocus();
            return;
        }

        // Send password reset email
        firebaseHelper.resetPassword(email, new FirebaseHelper.AuthCallback() {
            @Override
            public void onCallback(boolean success, String message) {
                if (success) {
                    Toast.makeText(PasswordRecoveryActivity.this, message, Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(PasswordRecoveryActivity.this, LoginActivity.class));
                    finish();
                } else {
                    Toast.makeText(PasswordRecoveryActivity.this, message, Toast.LENGTH_LONG).show();
                }
            }
        });
    }
}
