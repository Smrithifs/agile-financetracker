package com.example.financetracker;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.financetracker.models.Transaction;

import java.util.ArrayList;

public class ExpenseAdapter extends ArrayAdapter<Transaction> {

    private Context context;
    private ArrayList<Transaction> expenses;

    public ExpenseAdapter(Context context, ArrayList<Transaction> expenses) {
        super(context, 0, expenses);
        this.context = context;
        this.expenses = expenses;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View listItem = convertView;
        if (listItem == null) {
            listItem = LayoutInflater.from(context).inflate(R.layout.list_item_expense, parent, false);
        }

        Transaction currentExpense = expenses.get(position);

        TextView tvTitle = listItem.findViewById(R.id.tv_expense_title);
        TextView tvAmount = listItem.findViewById(R.id.tv_expense_amount);
        TextView tvCategory = listItem.findViewById(R.id.tv_expense_category);
        TextView tvDate = listItem.findViewById(R.id.tv_expense_date);
        TextView tvNote = listItem.findViewById(R.id.tv_expense_note);

        tvTitle.setText(currentExpense.getTitle());
        tvAmount.setText("₹" + String.format("%.2f", currentExpense.getAmount()));
        tvCategory.setText(currentExpense.getCategory());
        tvDate.setText(currentExpense.getDate());
        
        // Set note if available
        if (currentExpense.getNote() != null && !currentExpense.getNote().isEmpty()) {
            tvNote.setText(currentExpense.getNote());
            tvNote.setVisibility(View.VISIBLE);
        } else {
            tvNote.setVisibility(View.GONE);
        }

        return listItem;
    }
}
