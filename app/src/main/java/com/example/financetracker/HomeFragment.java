package com.example.financetracker;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

public class HomeFragment extends Fragment {

    private TextView tvGreeting, tvTotalBalance, tvTotalIncome, tvTotalExpense;
    private TextView tvBudgetText, tvBudgetPercent;
    private ProgressBar pbBudget;
    private Button btnAddIncome, btnAddExpense;
    private FirebaseHelper firebaseHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // 1. Initialize all views using view.findViewById
        tvGreeting = view.findViewById(R.id.tv_greeting);
        tvTotalBalance = view.findViewById(R.id.tv_total_balance);
        tvTotalIncome = view.findViewById(R.id.tv_total_income);
        tvTotalExpense = view.findViewById(R.id.tv_total_expense);
        tvBudgetText = view.findViewById(R.id.tv_budget_text);
        tvBudgetPercent = view.findViewById(R.id.tv_budget_percent);
        pbBudget = view.findViewById(R.id.pb_budget);
        btnAddIncome = view.findViewById(R.id.btn_add_income);
        btnAddExpense = view.findViewById(R.id.btn_add_expense);

        // 2. Create FirebaseHelper object
        firebaseHelper = new FirebaseHelper(requireContext());

        // 3. Update greeting with username
        updateGreeting();

        // 4. Load data from database
        updateDashboardData();

        // 4. Set click listeners for buttons
        btnAddIncome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Switch to IncomeFragment
                switchFragment(new IncomeFragment());
            }
        });

        btnAddExpense.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Switch to ExpenseFragment
                switchFragment(new ExpenseFragment());
            }
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        // Reload data when user comes back to this fragment
        updateDashboardData();
    }

    private void updateDashboardData() {
        // Fetch data from FirebaseHelper asynchronously
        firebaseHelper.getTotalIncome(new FirebaseHelper.DoubleCallback() {
            @Override
            public void onCallback(double totalIncome) {
                firebaseHelper.getTotalExpense(new FirebaseHelper.DoubleCallback() {
                    @Override
                    public void onCallback(double totalExpense) {
                        firebaseHelper.getBudget(new FirebaseHelper.DoubleCallback() {
                            @Override
                            public void onCallback(double budget) {
                                double balance = totalIncome - totalExpense;

                                // Update UI with currency symbol $
                                tvTotalIncome.setText("+₹" + totalIncome);
                                tvTotalExpense.setText("-₹" + totalExpense);
                                tvTotalBalance.setText("₹" + balance);

                                // Budget logic
                                if (budget == 0) {
                                    tvBudgetText.setText("No budget set");
                                    pbBudget.setProgress(0);
                                    tvBudgetPercent.setText("0%");
                                } else {
                                    // Calculate percentage
                                    double percent = (totalIncome > 0 || totalExpense > 0) ? (totalExpense / budget) * 100 : 0;

                                    if (percent > 100) {
                                        percent = 100;
                                        tvBudgetText.setText("Budget exceeded!");
                                    } else {
                                        tvBudgetText.setText("₹" + totalExpense + " of ₹" + budget + " used");
                                    }

                                    // Update Progress Bar and Percentage Text
                                    pbBudget.setProgress((int) percent);
                                    tvBudgetPercent.setText((int) percent + "₹");
                                }
                            }
                        });
                    }
                });
            }
        });
    }

    private void updateGreeting() {
        com.example.financetracker.utils.SessionManager sessionManager = 
            new com.example.financetracker.utils.SessionManager(requireContext());
        String username = sessionManager.getUsername();
        
        if (username != null && !username.isEmpty()) {
            tvGreeting.setText("Hi " + username);
        } else {
            tvGreeting.setText("Hi User");
        }
    }

    private void switchFragment(Fragment fragment) {
        FragmentTransaction transaction = getParentFragmentManager().beginTransaction();
        transaction.replace(R.id.frame_container, fragment);
        transaction.addToBackStack(null);
        transaction.commit();
    }
}
