package com.example.financetracker;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.financetracker.models.Transaction;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class ExpenseHistoryActivity extends AppCompatActivity {

    private ListView lvExpenses;
    private TextView tvTotalAmount;
    private Button btnFilter;
    private Spinner spinnerFilterType;
    private EditText etStartDate, etEndDate;
    private FirebaseHelper firebaseHelper;
    private ExpenseAdapter expenseAdapter;
    private ArrayList<Transaction> expenseList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expense_history);

        // Initialize views
        lvExpenses = findViewById(R.id.lv_expenses);
        tvTotalAmount = findViewById(R.id.tv_total_amount);
        btnFilter = findViewById(R.id.btn_filter);
        spinnerFilterType = findViewById(R.id.spinner_filter_type);
        etStartDate = findViewById(R.id.et_start_date);
        etEndDate = findViewById(R.id.et_end_date);

        firebaseHelper = new FirebaseHelper(this);
        expenseList = new ArrayList<>();

        // Setup filter spinner
        String[] filterOptions = {"All Time", "Date Range", "This Month", "This Week"};
        ArrayAdapter<String> filterAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, filterOptions);
        filterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFilterType.setAdapter(filterAdapter);

        // Setup expense adapter
        expenseAdapter = new ExpenseAdapter(this, expenseList);
        lvExpenses.setAdapter(expenseAdapter);

        // Load all expenses initially
        loadAllExpenses();

        // Setup listeners
        spinnerFilterType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                handleFilterSelection(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        btnFilter.setOnClickListener(v -> applyFilter());

        // Setup list item click for edit/delete
        lvExpenses.setOnItemClickListener((parent, view, position, id) -> {
            showExpenseOptionsDialog(expenseList.get(position));
        });

        // Setup date pickers
        etStartDate.setOnClickListener(v -> showDatePicker(etStartDate));
        etEndDate.setOnClickListener(v -> showDatePicker(etEndDate));
    }

    private void loadAllExpenses() {
        firebaseHelper.getAllTransactions(new FirebaseHelper.TransactionCallback() {
            @Override
            public void onCallback(ArrayList<Transaction> transactions) {
                // Filter only expenses
                expenseList.clear();
                for (Transaction transaction : transactions) {
                    if ("expense".equals(transaction.getType())) {
                        expenseList.add(transaction);
                    }
                }
                expenseAdapter.notifyDataSetChanged();
                updateTotalAmount();
            }
        });
    }

    private void handleFilterSelection(int position) {
        switch (position) {
            case 0: // All Time
                etStartDate.setVisibility(View.GONE);
                etEndDate.setVisibility(View.GONE);
                btnFilter.setVisibility(View.GONE);
                loadAllExpenses();
                break;
            case 1: // Date Range
                etStartDate.setVisibility(View.VISIBLE);
                etEndDate.setVisibility(View.VISIBLE);
                btnFilter.setVisibility(View.VISIBLE);
                break;
            case 2: // This Month
                etStartDate.setVisibility(View.GONE);
                etEndDate.setVisibility(View.GONE);
                btnFilter.setVisibility(View.GONE);
                loadThisMonthExpenses();
                break;
            case 3: // This Week
                etStartDate.setVisibility(View.GONE);
                etEndDate.setVisibility(View.GONE);
                btnFilter.setVisibility(View.GONE);
                loadThisWeekExpenses();
                break;
        }
    }

    private void loadThisMonthExpenses() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        
        String startDate = String.format("%04d-%02d-01", year, month + 1);
        String endDate = String.format("%04d-%02d-31", year, month + 1);
        
        firebaseHelper.getTransactionsByDateRange(startDate, endDate, new FirebaseHelper.TransactionCallback() {
            @Override
            public void onCallback(ArrayList<Transaction> transactions) {
                expenseList.clear();
                for (Transaction transaction : transactions) {
                    if ("expense".equals(transaction.getType())) {
                        expenseList.add(transaction);
                    }
                }
                expenseAdapter.notifyDataSetChanged();
                updateTotalAmount();
            }
        });
    }

    private void loadThisWeekExpenses() {
        Calendar calendar = Calendar.getInstance();
        int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK) - 1; // 0 = Sunday
        int startDay = calendar.get(Calendar.DAY_OF_MONTH) - dayOfWeek;
        
        String startDate = String.format("%04d-%02d-%02d", 
            calendar.get(Calendar.YEAR), 
            calendar.get(Calendar.MONTH) + 1, 
            startDay);
        String endDate = String.format("%04d-%02d-%02d", 
            calendar.get(Calendar.YEAR), 
            calendar.get(Calendar.MONTH) + 1, 
            startDay + 6);
        
        firebaseHelper.getTransactionsByDateRange(startDate, endDate, new FirebaseHelper.TransactionCallback() {
            @Override
            public void onCallback(ArrayList<Transaction> transactions) {
                expenseList.clear();
                for (Transaction transaction : transactions) {
                    if ("expense".equals(transaction.getType())) {
                        expenseList.add(transaction);
                    }
                }
                expenseAdapter.notifyDataSetChanged();
                updateTotalAmount();
            }
        });
    }

    private void applyFilter() {
        String startDate = etStartDate.getText().toString().trim();
        String endDate = etEndDate.getText().toString().trim();

        if (startDate.isEmpty() || endDate.isEmpty()) {
            Toast.makeText(this, "Please select both start and end dates", Toast.LENGTH_SHORT).show();
            return;
        }

        firebaseHelper.getTransactionsByDateRange(startDate, endDate, new FirebaseHelper.TransactionCallback() {
            @Override
            public void onCallback(ArrayList<Transaction> transactions) {
                expenseList.clear();
                for (Transaction transaction : transactions) {
                    if ("expense".equals(transaction.getType())) {
                        expenseList.add(transaction);
                    }
                }
                expenseAdapter.notifyDataSetChanged();
                updateTotalAmount();
            }
        });
    }

    private void showDatePicker(EditText editText) {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
            (view, year1, month1, dayOfMonth) -> {
                String date = String.format("%04d-%02d-%02d", year1, month1 + 1, dayOfMonth);
                editText.setText(date);
            }, year, month, day);
        datePickerDialog.show();
    }

    private void showExpenseOptionsDialog(Transaction transaction) {
        String[] options = {"Edit", "Delete"};
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(transaction.getTitle())
        .setItems(options, (dialog, which) -> {
            if (which == 0) {
                // Edit
                showEditExpenseDialog(transaction);
            } else {
                // Delete
                showDeleteConfirmationDialog(transaction);
            }
        });
        builder.show();
    }

    private void showEditExpenseDialog(Transaction transaction) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_edit_expense, null);
        
        TextInputEditText etTitle = view.findViewById(R.id.et_edit_title);
        TextInputEditText etAmount = view.findViewById(R.id.et_edit_amount);
        Spinner spinnerCategory = view.findViewById(R.id.spinner_edit_category);
        TextInputEditText etNote = view.findViewById(R.id.et_edit_note);
        
        // Set current values
        etTitle.setText(transaction.getTitle());
        etAmount.setText(String.valueOf(transaction.getAmount()));
        etNote.setText(transaction.getNote());
        
        // Setup categories
        String[] categories = {"Food", "Travel", "Shopping", "Bills", "Entertainment", "Health", "Other"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);
        
        // Set current category
        for (int i = 0; i < categories.length; i++) {
            if (categories[i].equals(transaction.getCategory())) {
                spinnerCategory.setSelection(i);
                break;
            }
        }
        
        builder.setView(view)
        .setPositiveButton("Save", (dialog, which) -> {
            String title = etTitle.getText().toString().trim();
            String amountStr = etAmount.getText().toString().trim();
            String category = spinnerCategory.getSelectedItem().toString();
            String note = etNote.getText().toString().trim();
            
            if (title.isEmpty() || amountStr.isEmpty()) {
                Toast.makeText(this, "Title and amount are required", Toast.LENGTH_SHORT).show();
                return;
            }
            
            double amount;
            try {
                amount = Double.parseDouble(amountStr);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Invalid amount", Toast.LENGTH_SHORT).show();
                return;
            }
            
            // Update transaction
            Transaction updatedTransaction = new Transaction(title, amount, category, "expense", transaction.getDate(), note);
            updatedTransaction.setId(transaction.getId());
            
            firebaseHelper.updateTransaction(transaction.getId(), updatedTransaction, new FirebaseHelper.BooleanCallback() {
                @Override
                public void onCallback(boolean success) {
                    if (success) {
                        Toast.makeText(ExpenseHistoryActivity.this, "Expense updated successfully", Toast.LENGTH_SHORT).show();
                        loadAllExpenses();
                    } else {
                        Toast.makeText(ExpenseHistoryActivity.this, "Failed to update expense", Toast.LENGTH_SHORT).show();
                    }
                }
            });
        })
        .setNegativeButton("Cancel", null)
        .show();
    }

    private void showDeleteConfirmationDialog(Transaction transaction) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Delete Expense")
        .setMessage("Are you sure you want to delete this expense: " + transaction.getTitle() + " (₹" + transaction.getAmount() + ")?")
        .setPositiveButton("Delete", (dialog, which) -> {
            firebaseHelper.deleteTransaction(transaction.getId(), new FirebaseHelper.BooleanCallback() {
                @Override
                public void onCallback(boolean success) {
                    if (success) {
                        Toast.makeText(ExpenseHistoryActivity.this, "Expense deleted successfully", Toast.LENGTH_SHORT).show();
                        loadAllExpenses();
                    } else {
                        Toast.makeText(ExpenseHistoryActivity.this, "Failed to delete expense", Toast.LENGTH_SHORT).show();
                    }
                }
            });
        })
        .setNegativeButton("Cancel", null)
        .show();
    }

    private void updateTotalAmount() {
        double total = 0;
        for (Transaction expense : expenseList) {
            total += expense.getAmount();
        }
        tvTotalAmount.setText(String.format("Total: ₹%.2f", total));
    }
}
