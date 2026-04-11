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
    private Button btnSaveBudget;
    private TextView tvSpentAmount, tvRemainingAmount, tvBudgetStatus;
    private ProgressBar pbBudgetUsage;
    private FirebaseHelper firebaseHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_budget, container, false);

        // 1. Connect views using findViewById
        etMonthlyBudget = view.findViewById(R.id.et_monthly_budget);
        btnSaveBudget = view.findViewById(R.id.btn_save_budget);
        tvSpentAmount = view.findViewById(R.id.tv_spent_amount);
        tvRemainingAmount = view.findViewById(R.id.tv_remaining_amount);
        pbBudgetUsage = view.findViewById(R.id.pb_budget_usage);
        tvBudgetStatus = view.findViewById(R.id.tv_budget_status);

        // 2. Create FirebaseHelper object
        firebaseHelper = new FirebaseHelper(getContext());

        // 3. Load current budget and expenses on open
        loadBudgetOverview();

        // 4. Handle Save Budget button click
        btnSaveBudget.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveBudget();
            }
        });

        return view;
    }

    private void saveBudget() {
        String budgetStr = etMonthlyBudget.getText().toString().trim();

        // Validate that it is not empty
        if (TextUtils.isEmpty(budgetStr)) {
            Toast.makeText(getContext(), "Please enter a budget amount", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            // Convert it to double
            double budgetAmount = Double.parseDouble(budgetStr);

            // Call FirebaseHelper.saveBudget()
            firebaseHelper.saveBudget(budgetAmount, new FirebaseHelper.BooleanCallback() {
                @Override
                public void onCallback(boolean success) {
                    if (success) {
                        // If save is successful: show Toast, clear EditText, refresh overview
                        Toast.makeText(getContext(), "Budget saved successfully", Toast.LENGTH_SHORT).show();
                        etMonthlyBudget.setText("");
                        loadBudgetOverview();
                    } else {
                        // If save fails: show Toast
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
                        // Calculate values
                        double spentAmount = totalExpense;
                        double remainingAmount = budget - totalExpense;

                        // Update TextVews
                        tvSpentAmount.setText("$" + String.format("%.2f", spentAmount));

                        // If expense is more than budget, show remaining as 0 or negative
                        if (remainingAmount < 0) {
                            tvRemainingAmount.setText("$" + String.format("%.2f", remainingAmount));
                            tvRemainingAmount.setTextColor(getResources().getColor(R.color.red_expense));
                        } else {
                            tvRemainingAmount.setText("$" + String.format("%.2f", remainingAmount));
                            tvRemainingAmount.setTextColor(getResources().getColor(R.color.green_income));
                        }

                        // Calculate progress percentage
                        int progress = 0;
                        if (budget > 0) {
                            progress = (int) ((totalExpense / budget) * 100);
                        }

                        // Update progress bar and status text
                        if (progress > 100) {
                            pbBudgetUsage.setProgress(100); // Should not go above 100
                            tvBudgetStatus.setText("Budget exceeded!");
                            tvBudgetStatus.setTextColor(getResources().getColor(R.color.red_expense));
                        } else {
                            pbBudgetUsage.setProgress(progress);
                            tvBudgetStatus.setText("You have used " + progress + "% of your budget");
                            tvBudgetStatus.setTextColor(getResources().getColor(R.color.text_grey));
                        }
                    }
                });
            }
        });
    }
}
