package com.example.financetracker;

import android.app.DatePickerDialog;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import java.util.Calendar;

public class IncomeFragment extends Fragment {

    EditText etIncomeTitle, etIncomeAmount, etIncomeDate, etIncomeNote;
    Spinner spinnerIncomeCategory;
    Button btnSaveIncome;
    FirebaseHelper firebaseHelper;

    public IncomeFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_income, container, false);

        // Initialize views
        etIncomeTitle = view.findViewById(R.id.et_income_title);
        etIncomeAmount = view.findViewById(R.id.et_income_amount);
        etIncomeDate = view.findViewById(R.id.et_income_date);
        etIncomeNote = view.findViewById(R.id.et_income_note);
        spinnerIncomeCategory = view.findViewById(R.id.spinner_income_category);
        btnSaveIncome = view.findViewById(R.id.btn_save_income);

        // Initialize Firebase helper
        firebaseHelper = new FirebaseHelper(requireContext());

        // Spinner categories
        String[] categories = {"Salary", "Freelance", "Pocket Money", "Gift", "Other"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                categories
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerIncomeCategory.setAdapter(adapter);

        // Date picker
        etIncomeDate.setOnClickListener(v -> showDatePicker());

        // Save button click
        btnSaveIncome.setOnClickListener(v -> saveIncome());

        return view;
    }

    private void showDatePicker() {
        final Calendar calendar = Calendar.getInstance();

        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                requireContext(),
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    String formattedDate = selectedYear + "-" +
                            String.format("%02d", selectedMonth + 1) + "-" +
                            String.format("%02d", selectedDay);
                    etIncomeDate.setText(formattedDate);
                },
                year, month, day
        );

        datePickerDialog.show();
    }

    private void saveIncome() {
        String title = etIncomeTitle.getText().toString().trim();
        String amountText = etIncomeAmount.getText().toString().trim();
        String category = spinnerIncomeCategory.getSelectedItem().toString();
        String date = etIncomeDate.getText().toString().trim();
        String note = etIncomeNote.getText().toString().trim();

        // Validation
        if (TextUtils.isEmpty(title)) {
            etIncomeTitle.setError("Enter title");
            etIncomeTitle.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(amountText)) {
            etIncomeAmount.setError("Enter amount");
            etIncomeAmount.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(date)) {
            etIncomeDate.setError("Select date");
            etIncomeDate.requestFocus();
            return;
        }

        double amount;

        try {
            amount = Double.parseDouble(amountText);
        } catch (NumberFormatException e) {
            Toast.makeText(requireContext(), "Invalid amount", Toast.LENGTH_SHORT).show();
            return;
        }

        firebaseHelper.insertTransaction(
                title,
                amount,
                category,
                "income",
                date,
                note,
                new FirebaseHelper.BooleanCallback() {
                    @Override
                    public void onCallback(boolean success) {
                        if (success) {
                            Toast.makeText(requireContext(), "Income saved successfully", Toast.LENGTH_SHORT).show();
                            clearFields();
                        } else {
                            Toast.makeText(requireContext(), "Failed to save income", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );
    }

    private void clearFields() {
        etIncomeTitle.setText("");
        etIncomeAmount.setText("");
        etIncomeDate.setText("");
        etIncomeNote.setText("");
        spinnerIncomeCategory.setSelection(0);
    }
}