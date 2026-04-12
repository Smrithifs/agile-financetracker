package com.example.financetracker;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class BudgetFragment extends Fragment {

    private EditText etMonthlyBudget;
    private Button btnSaveBudget, btnEditBudget, btnDeleteBudget;
    private TextView tvSpentAmount, tvRemainingAmount, tvBudgetStatus;
    private ProgressBar pbBudgetUsage;
    private FirebaseHelper firebaseHelper;
    private boolean hasBudget = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_budget, container, false);

        // 1. Connect views using findViewById
        etMonthlyBudget = view.findViewById(R.id.et_monthly_budget);
        btnSaveBudget = view.findViewById(R.id.btn_save_budget);
        btnEditBudget = view.findViewById(R.id.btn_edit_budget);
        btnDeleteBudget = view.findViewById(R.id.btn_delete_budget);
        tvSpentAmount = view.findViewById(R.id.tv_spent_amount);
        tvRemainingAmount = view.findViewById(R.id.tv_remaining_amount);
        pbBudgetUsage = view.findViewById(R.id.pb_budget_usage);
        tvBudgetStatus = view.findViewById(R.id.tv_budget_status);

        // 2. Create FirebaseHelper object
        firebaseHelper = new FirebaseHelper(getContext());

        // 3. Load current budget and expenses on open
        loadBudgetOverview();

        // 4. Handle button clicks
        btnSaveBudget.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveBudget();
            }
        });

        btnEditBudget.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                enableBudgetEditing(true);
            }
        });

        btnDeleteBudget.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDeleteBudgetConfirmation();
            }
        });

        return view;
    }

    private void saveBudget() {
        String budgetStr = etMonthlyBudget.getText().toString().trim();

        if (TextUtils.isEmpty(budgetStr)) {
            Toast.makeText(getContext(), "Please enter a budget amount", Toast.LENGTH_SHORT).show();
            return;
        }

        // Convert to double
        double budget;
        try {
            budget = Double.parseDouble(budgetStr);
            
            // Save to Firebase
            firebaseHelper.saveBudget(budget, new FirebaseHelper.BooleanCallback() {
                @Override
                public void onCallback(boolean success) {
                    if (success) {
                        Toast.makeText(getContext(), "Budget saved successfully", Toast.LENGTH_SHORT).show();
                        hasBudget = true;
                        enableBudgetEditing(false);
                        loadBudgetOverview();
                    } else {
                        Toast.makeText(getContext(), "Failed to save budget", Toast.LENGTH_SHORT).show();
                    }
                }
            });
        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), "Please enter a valid number", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadBudgetOverview() {
        // Fetch current saved budget and total expense from Firebase
        firebaseHelper.getBudget(new FirebaseHelper.DoubleCallback() {
            @Override
            public void onCallback(double budget) {
                firebaseHelper.getTotalExpense(new FirebaseHelper.DoubleCallback() {
                    @Override
                    public void onCallback(double totalExpense) {
                        // Update UI with new method
                        updateBudgetUI(totalExpense, budget);
                        
                        // Update UI state based on whether budget exists
                        if (budget > 0) {
                            etMonthlyBudget.setText(String.format("%.2f", budget));
                            hasBudget = true;
                            enableBudgetEditing(false);
                        } else {
                            etMonthlyBudget.setText("");
                            hasBudget = false;
                            enableBudgetEditing(true);
                        }
                    }
                });
            }
        });
    }

    private void enableBudgetEditing(boolean enable) {
        etMonthlyBudget.setEnabled(enable);
        if (enable) {
            btnSaveBudget.setVisibility(View.VISIBLE);
            btnEditBudget.setVisibility(View.GONE);
            btnDeleteBudget.setVisibility(View.GONE);
        } else {
            btnSaveBudget.setVisibility(View.GONE);
            btnEditBudget.setVisibility(View.VISIBLE);
            btnDeleteBudget.setVisibility(View.VISIBLE);
        }
    }

    private void showDeleteBudgetConfirmation() {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(getContext());
        builder.setTitle("Delete Budget")
        .setMessage("Are you sure you want to delete your budget? This action cannot be undone.")
        .setPositiveButton("Delete", (dialog, which) -> {
            firebaseHelper.deleteBudget(new FirebaseHelper.BooleanCallback() {
                @Override
                public void onCallback(boolean success) {
                    if (success) {
                        Toast.makeText(getContext(), "Budget deleted successfully", Toast.LENGTH_SHORT).show();
                        etMonthlyBudget.setText("");
                        hasBudget = false;
                        enableBudgetEditing(true);
                        loadBudgetOverview();
                    } else {
                        Toast.makeText(getContext(), "Failed to delete budget", Toast.LENGTH_SHORT).show();
                    }
                }
            });
        })
        .setNegativeButton("Cancel", null)
        .show();
    }

    private void checkBudgetNotifications(double spent, double budget) {
        if (budget <= 0) return;

        double percentage = (spent / budget) * 100;
        
        if (percentage >= 100) {
            // Budget exceeded
            tvBudgetStatus.setText("Budget Exceeded!");
            tvBudgetStatus.setTextColor(getResources().getColor(R.color.red_expense));
            showBudgetNotification("Budget Alert", "You have exceeded your monthly budget!");
        } else if (percentage >= 80) {
            // Budget warning
            tvBudgetStatus.setText("Budget Warning: Almost reached!");
            tvBudgetStatus.setTextColor(getResources().getColor(android.R.color.holo_orange_dark));
            showBudgetNotification("Budget Warning", "You have used " + String.format("%.1f", percentage) + "% of your budget.");
        } else if (percentage >= 50) {
            // Budget info
            tvBudgetStatus.setText("Budget: On track");
            tvBudgetStatus.setTextColor(getResources().getColor(R.color.green_income));
        } else {
            // Budget good
            tvBudgetStatus.setText("Budget: Good");
            tvBudgetStatus.setTextColor(getResources().getColor(R.color.green_income));
        }
    }

    private void showBudgetNotification(String title, String message) {
        // Create a simple toast notification for now
        // In a real app, you might want to use a proper notification system
        Toast.makeText(getContext(), title + ": " + message, Toast.LENGTH_LONG).show();
    }

    private void updateBudgetUI(double spent, double budget) {
        if (budget <= 0) {
            // No budget set
            tvSpentAmount.setText("Spent: ₹" + String.format("%.2f", spent));
            tvRemainingAmount.setText("No budget set");
            tvBudgetStatus.setText("No budget set");
            tvBudgetStatus.setTextColor(getResources().getColor(R.color.text_grey));
            pbBudgetUsage.setProgress(0);
            return;
        }
        
        double remaining = budget - spent;
        double percentage = (spent / budget) * 100;
        
        tvSpentAmount.setText("Spent: ₹" + String.format("%.2f", spent));
        tvRemainingAmount.setText("Remaining: ₹" + String.format("%.2f", remaining));
        
        if (percentage > 100) {
            percentage = 100;
        }
        
        pbBudgetUsage.setProgress((int) percentage);
        
        // Check for budget notifications
        checkBudgetNotifications(spent, budget);
    }
}
