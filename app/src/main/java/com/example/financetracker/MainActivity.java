package com.example.financetracker;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.example.financetracker.utils.SessionManager;
import com.google.android.material.navigation.NavigationView;
import androidx.activity.OnBackPressedCallback;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Toolbar toolbar;
    private SessionManager sessionManager;
    private FirebaseHelper firebaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_drawer);

        // Initialize
        sessionManager = new SessionManager(this);
        firebaseHelper = new FirebaseHelper(this);

        // Initialize views
        toolbar = findViewById(R.id.toolbar);
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);

        // Set up toolbar
        setSupportActionBar(toolbar);

        // Set up navigation drawer
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView.setNavigationItemSelectedListener(this);

        // Setup back press callback
        setupOnBackPressedCallback();

        // Load user data in navigation header
        loadNavigationHeader();

        // Load default fragment
        loadFragment(new HomeFragment());
    }

    private void loadNavigationHeader() {
        // Get header view
        TextView tvUsername = navigationView.getHeaderView(0).findViewById(R.id.tv_header_username);
        TextView tvEmail = navigationView.getHeaderView(0).findViewById(R.id.tv_header_email);

        // Get user data
        String username = sessionManager.getUsername();
        String email = sessionManager.getEmail();
        
        // Debug logging
        android.util.Log.d("MainActivity", "Loading navigation header - Username: " + username + ", Email: " + email);
        
        // Set user data
        if (username != null && !username.isEmpty()) {
            tvUsername.setText(username);
        } else {
            tvUsername.setText("Username");
        }
        
        if (email != null && !email.isEmpty()) {
            tvEmail.setText(email);
        } else {
            tvEmail.setText("email@example.com");
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_home) {
            loadFragment(new HomeFragment());
        } else if (id == R.id.nav_income) {
            loadFragment(new IncomeFragment());
        } else if (id == R.id.nav_expense) {
            loadFragment(new ExpenseFragment());
        } else if (id == R.id.nav_budget) {
            loadFragment(new BudgetFragment());
        } else if (id == R.id.nav_reports) {
            loadFragment(new ReportFragment());
        } else if (id == R.id.nav_expense_history) {
            startActivity(new Intent(MainActivity.this, ExpenseHistoryActivity.class));
        } else if (id == R.id.nav_profile) {
            startActivity(new Intent(MainActivity.this, ProfileActivity.class));
        } else if (id == R.id.nav_logout) {
            logoutUser();
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.frame_container, fragment)
                .commit();
    }

    private void logoutUser() {
        // Logout from Firebase
        firebaseHelper.logoutUser();
        
        // Clear session
        sessionManager.logoutUser();
        
        // Navigate to login
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(MainActivity.this, LoginActivity.class));
        finish();
    }

    
    private void setupOnBackPressedCallback() {
        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    // Handle back press for fragments or finish activity
                    if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
                        getSupportFragmentManager().popBackStack();
                    } else {
                        finish();
                    }
                }
            }
        };
        getOnBackPressedDispatcher().addCallback(this, callback);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh navigation header when returning from profile
        loadNavigationHeader();
    }

    @Override
    protected void onStart() {
        super.onStart();
        // Check if user is logged in
        if (!sessionManager.isLoggedIn()) {
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
        }
    }
}