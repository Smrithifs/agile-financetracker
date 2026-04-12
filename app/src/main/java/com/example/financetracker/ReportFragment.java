package com.example.financetracker;

import android.graphics.Color;
import android.os.Bundle;
import android.os.Environment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;

import com.example.financetracker.models.Transaction;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ReportFragment extends Fragment {

    private TextView tvIncome, tvExpense, tvSavings;
    private TextView tvCatFood, tvCatTransport, tvCatEnt;
    private TextView tvCatFoodAmount, tvCatTransportAmount, tvCatEntAmount;
    private PieChart pieChartExpense;
    private BarChart barChartIncomeExpense;
    private LineChart lineChartSpendingTrends;
    private Spinner spinnerTimePeriod, spinnerCategoryFilter;
    private Button btnExportReport;
    private FirebaseHelper firebaseHelper;
    
    private String currentTimePeriod = "This Month";
    private String currentCategoryFilter = "All Categories";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_report, container, false);

        // 1. Initialize TextViews and Charts using findViewById
        tvIncome = view.findViewById(R.id.tv_report_income);
        tvExpense = view.findViewById(R.id.tv_report_expense);
        tvSavings = view.findViewById(R.id.tv_report_savings);
        
        tvCatFood = view.findViewById(R.id.tv_cat_food);
        tvCatTransport = view.findViewById(R.id.tv_cat_transport);
        tvCatEnt = view.findViewById(R.id.tv_cat_ent);
        
        tvCatFoodAmount = view.findViewById(R.id.tv_cat_food_amount);
        tvCatTransportAmount = view.findViewById(R.id.tv_cat_transport_amount);
        tvCatEntAmount = view.findViewById(R.id.tv_cat_ent_amount);

        pieChartExpense = view.findViewById(R.id.pie_chart_expense);
        barChartIncomeExpense = view.findViewById(R.id.bar_chart_income_expense);
        lineChartSpendingTrends = view.findViewById(R.id.line_chart_spending_trends);
        
        spinnerTimePeriod = view.findViewById(R.id.spinner_time_period);
        spinnerCategoryFilter = view.findViewById(R.id.spinner_category_filter);
        btnExportReport = view.findViewById(R.id.btn_export_report);

        // 2. Create FirebaseHelper object
        firebaseHelper = new FirebaseHelper(requireContext());

        // 3. Setup spinners and filters
        setupSpinners();

        // 4. Setup click listeners
        btnExportReport.setOnClickListener(v -> exportReportToCSV());

        // 5. Load data
        updateReportData();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh data when user switches to this fragment
        updateReportData();
    }

    private void setupSpinners() {
        // Setup time period spinner
        String[] timePeriods = {"Today", "This Week", "This Month", "This Year", "All Time"};
        ArrayAdapter<String> timeAdapter = new ArrayAdapter<>(requireContext(), 
            android.R.layout.simple_spinner_item, timePeriods);
        timeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTimePeriod.setAdapter(timeAdapter);
        
        // Setup category filter spinner
        String[] categories = {"All Categories", "Food", "Travel", "Shopping", "Bills", "Entertainment", "Health", "Other"};
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(requireContext(), 
            android.R.layout.simple_spinner_item, categories);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategoryFilter.setAdapter(categoryAdapter);
        
        // Setup listeners
        spinnerTimePeriod.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentTimePeriod = timePeriods[position];
                updateReportData();
            }
            
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
        
        spinnerCategoryFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentCategoryFilter = categories[position];
                updateReportData();
            }
            
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void updateReportData() {
        // Get date range based on selected time period
        String[] dateRange = getDateRangeForPeriod(currentTimePeriod);
        
        // Fetch data from FirebaseHelper asynchronously
        firebaseHelper.getTransactionsByDateRange(dateRange[0], dateRange[1], new FirebaseHelper.TransactionCallback() {
            @Override
            public void onCallback(ArrayList<Transaction> transactions) {
                double totalIncome = 0;
                double totalExpense = 0;
                Map<String, Double> categoryExpenses = new HashMap<>();
                
                // Process transactions
                for (Transaction transaction : transactions) {
                    if ("income".equals(transaction.getType())) {
                        totalIncome += transaction.getAmount();
                    } else if ("expense".equals(transaction.getType())) {
                        totalExpense += transaction.getAmount();
                        String category = transaction.getCategory();
                        categoryExpenses.put(category, categoryExpenses.getOrDefault(category, 0.0) + transaction.getAmount());
                    }
                }
                
                double savings = totalIncome - totalExpense;
                
                // Update Summary Section
                tvIncome.setText("+₹" + String.format("%.2f", totalIncome));
                tvExpense.setText("-₹" + String.format("%.2f", totalExpense));
                tvSavings.setText("₹" + String.format("%.2f", savings));
                
                // Update category-wise spending
                updateCategorySpending(categoryExpenses);
                
                // Setup charts
                setupPieChart(categoryExpenses);
                setupBarChart(totalIncome, totalExpense);
                setupLineChart(transactions);
            }
        });
    }
    
    private String[] getDateRangeForPeriod(String period) {
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String startDate, endDate;
        
        switch (period) {
            case "Today":
                startDate = endDate = sdf.format(calendar.getTime());
                break;
            case "This Week":
                int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK) - 1;
                calendar.add(Calendar.DAY_OF_MONTH, -dayOfWeek);
                startDate = sdf.format(calendar.getTime());
                calendar.add(Calendar.DAY_OF_MONTH, 6);
                endDate = sdf.format(calendar.getTime());
                break;
            case "This Month":
                calendar.set(Calendar.DAY_OF_MONTH, 1);
                startDate = sdf.format(calendar.getTime());
                calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH));
                endDate = sdf.format(calendar.getTime());
                break;
            case "This Year":
                calendar.set(Calendar.DAY_OF_YEAR, 1);
                startDate = sdf.format(calendar.getTime());
                calendar.set(Calendar.DAY_OF_YEAR, calendar.getActualMaximum(Calendar.DAY_OF_YEAR));
                endDate = sdf.format(calendar.getTime());
                break;
            case "All Time":
            default:
                startDate = "2020-01-01"; // Far past date
                endDate = "2030-12-31"; // Far future date
                break;
        }
        
        return new String[]{startDate, endDate};
    }
    
    private void updateCategorySpending(Map<String, Double> categoryExpenses) {
        // Update specific category TextViews
        double foodExpense = categoryExpenses.getOrDefault("Food", 0.0);
        double travelExpense = categoryExpenses.getOrDefault("Travel", 0.0);
        double entertainmentExpense = categoryExpenses.getOrDefault("Entertainment", 0.0);
        
        tvCatFood.setText("Food & Dining");
        tvCatTransport.setText("Transport");
        tvCatEnt.setText("Entertainment");
        
        tvCatFoodAmount.setText("₹" + String.format("%.2f", foodExpense));
        tvCatTransportAmount.setText("₹" + String.format("%.2f", travelExpense));
        tvCatEntAmount.setText("₹" + String.format("%.2f", entertainmentExpense));
    }

    private void setupPieChart(Map<String, Double> categoryExpenses) {
        ArrayList<PieEntry> entries = new ArrayList<>();

        // Add entries only for values > 0
        for (Map.Entry<String, Double> entry : categoryExpenses.entrySet()) {
            if (entry.getValue() > 0) {
                entries.add(new PieEntry(entry.getValue().floatValue(), entry.getKey()));
            }
        }

        if (entries.isEmpty()) {
            pieChartExpense.setVisibility(View.GONE); // Hide the chart if no data
            return;
        } else {
            pieChartExpense.setVisibility(View.VISIBLE);
        }

        PieDataSet dataSet = new PieDataSet(entries, "Expense Categories");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setValueTextColor(Color.BLACK);
        dataSet.setValueTextSize(12f);

        PieData data = new PieData(dataSet);

        pieChartExpense.setData(data);
        pieChartExpense.setCenterText("Expenses");
        pieChartExpense.setCenterTextSize(18f);
        pieChartExpense.setUsePercentValues(true);
        pieChartExpense.getDescription().setEnabled(false);
        pieChartExpense.getLegend().setEnabled(true);
        pieChartExpense.animateY(1000);
        pieChartExpense.invalidate(); // Refresh the chart
    }
    
    private void setupBarChart(double income, double expense) {
        ArrayList<BarEntry> entries = new ArrayList<>();
        entries.add(new BarEntry(0f, (float) income));
        entries.add(new BarEntry(1f, (float) expense));
        
        BarDataSet dataSet = new BarDataSet(entries, "Income vs Expense");
        dataSet.setColors(new int[]{Color.GREEN, Color.RED});
        dataSet.setValueTextColor(Color.BLACK);
        dataSet.setValueTextSize(12f);
        
        BarData data = new BarData(dataSet);
        
        barChartIncomeExpense.setData(data);
        barChartIncomeExpense.getDescription().setEnabled(false);
        barChartIncomeExpense.getLegend().setEnabled(true);
        barChartIncomeExpense.setFitBars(true);
        
        // Customize X-axis labels
        String[] labels = {"Income", "Expense"};
        barChartIncomeExpense.getXAxis().setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                int index = (int) value;
                return index < labels.length ? labels[index] : "";
            }
        });
        
        barChartIncomeExpense.animateY(1000);
        barChartIncomeExpense.invalidate();
    }
    
    private void setupLineChart(ArrayList<Transaction> transactions) {
        Map<String, Double> dailyExpenses = new HashMap<>();
        SimpleDateFormat sdf = new SimpleDateFormat("MM-dd", Locale.getDefault());
        
        // Process transactions for line chart
        for (Transaction transaction : transactions) {
            if ("expense".equals(transaction.getType())) {
                String date = sdf.format(transaction.getDate());
                dailyExpenses.put(date, dailyExpenses.getOrDefault(date, 0.0) + transaction.getAmount());
            }
        }
        
        ArrayList<Entry> entries = new ArrayList<>();
        int index = 0;
        for (Map.Entry<String, Double> entry : dailyExpenses.entrySet()) {
            entries.add(new Entry(index++, entry.getValue().floatValue()));
        }
        
        if (entries.isEmpty()) {
            lineChartSpendingTrends.setVisibility(View.GONE);
            return;
        } else {
            lineChartSpendingTrends.setVisibility(View.VISIBLE);
        }
        
        LineDataSet dataSet = new LineDataSet(entries, "Daily Expenses");
        dataSet.setColor(Color.BLUE);
        dataSet.setValueTextColor(Color.BLACK);
        dataSet.setValueTextSize(10f);
        dataSet.setCircleColor(Color.BLUE);
        dataSet.setCircleRadius(4f);
        
        LineData data = new LineData(dataSet);
        
        lineChartSpendingTrends.setData(data);
        lineChartSpendingTrends.getDescription().setEnabled(false);
        lineChartSpendingTrends.getLegend().setEnabled(true);
        lineChartSpendingTrends.animateX(1000);
        lineChartSpendingTrends.invalidate();
    }
    
    private void exportReportToCSV() {
        try {
            // Get date range for current period
            String[] dateRange = getDateRangeForPeriod(currentTimePeriod);
            
            // Fetch transactions for export
            firebaseHelper.getTransactionsByDateRange(dateRange[0], dateRange[1], new FirebaseHelper.TransactionCallback() {
                @Override
                public void onCallback(ArrayList<Transaction> transactions) {
                    try {
                        // Create CSV file
                        File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                        File csvFile = new File(downloadsDir, "finance_report_" + 
                            new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date()) + ".csv");
                        
                        FileWriter writer = new FileWriter(csvFile);
                        
                        // Write CSV header
                        writer.append("Date,Title,Category,Type,Amount,Note\n");
                        
                        // Write transaction data
                        for (Transaction transaction : transactions) {
                            writer.append(transaction.getDate()).append(",");
                            writer.append(transaction.getTitle()).append(",");
                            writer.append(transaction.getCategory()).append(",");
                            writer.append(transaction.getType()).append(",");
                            writer.append(String.valueOf(transaction.getAmount())).append(",");
                            writer.append(transaction.getNote() != null ? transaction.getNote() : "").append("\n");
                        }
                        
                        writer.flush();
                        writer.close();
                        
                        Toast.makeText(requireContext(), 
                            "Report exported to " + csvFile.getAbsolutePath(), 
                            Toast.LENGTH_LONG).show();
                            
                    } catch (IOException e) {
                        Toast.makeText(requireContext(), 
                            "Failed to export report: " + e.getMessage(), 
                            Toast.LENGTH_SHORT).show();
                    }
                }
            });
            
        } catch (Exception e) {
            Toast.makeText(requireContext(), 
                "Export failed: " + e.getMessage(), 
                Toast.LENGTH_SHORT).show();
        }
    }
}
