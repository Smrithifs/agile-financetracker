package com.example.financetracker;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.Calendar;

public class ExpenseFragment extends Fragment {

    private EditText etTitle, etAmount, etDate, etNote;
    private Spinner spinnerCategory;
    private Button btnSave;
    private FirebaseHelper firebaseHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_expense, container, false);

        // 1. Connect all views using findViewById
        etTitle = view.findViewById(R.id.et_expense_title);
        etAmount = view.findViewById(R.id.et_expense_amount);
        spinnerCategory = view.findViewById(R.id.spinner_expense_category);
        etDate = view.findViewById(R.id.et_expense_date);
        etNote = view.findViewById(R.id.et_expense_note);
        btnSave = view.findViewById(R.id.btn_save_expense);

        // 2. Initialize FirebaseHelper object
        firebaseHelper = new FirebaseHelper(requireContext());

        // 3. Initialize Spinner with expense categories
        String[] categories = {"Food", "Travel", "Shopping", "Bills", "Entertainment", "Health", "Other"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);

        // 4. Setup DatePickerDialog for the date field
        etDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePicker();
            }
        });

        // 5. Handle Save Expense button click
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveExpense();
            }
        });

        return view;
    }

    private void showDatePicker() {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(getContext(), new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                // Formatting the date as YYYY-MM-DD
                String selectedDate = year + "-" + (month + 1) + "-" + dayOfMonth;
                etDate.setText(selectedDate);
            }
        }, year, month, day);
        datePickerDialog.show();
    }

    private void saveExpense() {
        // Get values from all fields
        String title = etTitle.getText().toString().trim();
        String amountStr = etAmount.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem().toString();
        String date = etDate.getText().toString().trim();
        String note = etNote.getText().toString().trim();

        // Validate that title, amount, and date are not empty
        if (TextUtils.isEmpty(title) || TextUtils.isEmpty(amountStr) || TextUtils.isEmpty(date)) {
            Toast.makeText(getContext(), "Please fill in all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            // Convert amount to double
            double amount = Double.parseDouble(amountStr);

            // Call FirebaseHelper.insertTransaction with type = "expense"
            firebaseHelper.insertTransaction(
                    title,
                    amount,
                    category,
                    "expense",
                    date,
                    note,
                    new FirebaseHelper.BooleanCallback() {
                        @Override
                        public void onCallback(boolean success) {
                            if (success) {
                                // If success: show Toast and clear all input fields
                                Toast.makeText(getContext(), "Expense saved successfully", Toast.LENGTH_SHORT).show();
                                clearFields();
                            } else {
                                // If failure: show Toast
                                Toast.makeText(getContext(), "Failed to save expense", Toast.LENGTH_SHORT).show();
                            }
                        }
                    }
            );
        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), "Please enter a valid amount", Toast.LENGTH_SHORT).show();
        }
    }

    private void clearFields() {
        etTitle.setText("");
        etAmount.setText("");
        etDate.setText("");
        etNote.setText("");
        spinnerCategory.setSelection(0);
    }
}
