package com.example.financetracker;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.financetracker.models.User;
import com.example.financetracker.utils.SessionManager;
import com.google.android.material.textfield.TextInputEditText;
import androidx.activity.OnBackPressedCallback;

import java.text.SimpleDateFormat;
import java.util.Locale;

public class ProfileActivity extends AppCompatActivity {

    private ImageView ivProfilePicture;
    private TextInputEditText etUsername, etEmail;
    private TextView tvMemberSince;
    private Button btnUpdateProfile, btnChangePassword, btnLogout;
    private FirebaseHelper firebaseHelper;
    private SessionManager sessionManager;
    private User currentUser;

    
    private void loadUserData() {
        // Load from session first
        etUsername.setText(sessionManager.getUsername());
        etEmail.setText(sessionManager.getEmail());

        // Load full user data from Firebase
        firebaseHelper.getCurrentUser(new FirebaseHelper.UserCallback() {
            @Override
            public void onCallback(User user) {
                if (user != null) {
                    currentUser = user;
                    etUsername.setText(user.getUsername());
                    etEmail.setText(user.getEmail());
                    
                    if (user.getCreatedAt() != null) {
                        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
                        String memberSince = "Member since: " + sdf.format(user.getCreatedAt());
                        tvMemberSince.setText(memberSince);
                    }
                }
            }
        });
    }

    private void updateProfile() {
        String newUsername = etUsername.getText().toString().trim();

        // Validate input
        if (TextUtils.isEmpty(newUsername)) {
            etUsername.setError("Username is required");
            etUsername.requestFocus();
            return;
        }

        if (newUsername.length() < 3) {
            etUsername.setError("Username must be at least 3 characters");
            etUsername.requestFocus();
            return;
        }

        // Update profile
        firebaseHelper.updateUserProfile(newUsername, new FirebaseHelper.AuthCallback() {
            @Override
            public void onCallback(boolean success, String message) {
                if (success) {
                    // Update session
                    sessionManager.updateUsername(newUsername);
                    Toast.makeText(ProfileActivity.this, message, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(ProfileActivity.this, message, Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    private void logoutUser() {
        // Logout from Firebase
        firebaseHelper.logoutUser();
        
        // Clear session
        sessionManager.logoutUser();
        
        // Navigate to login
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(ProfileActivity.this, LoginActivity.class));
        finish();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Initialize FirebaseHelper and SessionManager
        firebaseHelper = new FirebaseHelper(this);
        sessionManager = new SessionManager(this);

        // Initialize views
        ivProfilePicture = findViewById(R.id.iv_profile_picture);
        etUsername = findViewById(R.id.et_profile_username);
        etEmail = findViewById(R.id.et_profile_email);
        tvMemberSince = findViewById(R.id.tv_member_since);
        btnUpdateProfile = findViewById(R.id.btn_update_profile);
        btnChangePassword = findViewById(R.id.btn_change_password);
        btnLogout = findViewById(R.id.btn_logout);

        // Setup back press callback
        setupOnBackPressedCallback();

        // Load user data
        loadUserData();

        // Setup click listeners
        setupClickListeners();
    }

    private void setupClickListeners() {
        btnUpdateProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateProfile();
            }
        });

        btnChangePassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(ProfileActivity.this, PasswordRecoveryActivity.class));
            }
        });

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                logoutUser();
            }
        });
    }

    private void setupOnBackPressedCallback() {
        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finish();
            }
        };
        getOnBackPressedDispatcher().addCallback(this, callback);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
