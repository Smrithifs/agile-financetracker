package com.example.financetracker;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;

import java.util.ArrayList;

public class ReportFragment extends Fragment {

    private TextView tvIncome, tvExpense, tvSavings;
    private TextView tvCatFood, tvCatTransport, tvCatEnt;
    private TextView tvCatFoodAmount, tvCatTransportAmount, tvCatEntAmount;
    private PieChart pieChartExpense;
    private FirebaseHelper firebaseHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_report, container, false);

        // 1. Initialize TextViews and PieChart using findViewById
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

        // 2. Create FirebaseHelper object
        firebaseHelper = new FirebaseHelper(requireContext());

        // 3. Load data
        updateReportData();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh data when user switches to this fragment
        updateReportData();
    }

    private void updateReportData() {
        // Fetch data from FirebaseHelper asynchronously
        firebaseHelper.getTotalIncome(new FirebaseHelper.DoubleCallback() {
            @Override
            public void onCallback(double income) {
                firebaseHelper.getTotalExpense(new FirebaseHelper.DoubleCallback() {
                    @Override
                    public void onCallback(double expense) {
                        double savings = income - expense;

                        // Update Summary Section with currency symbol $
                        tvIncome.setText("+₹" + income);
                        tvExpense.setText("-₹" + expense);
                        tvSavings.setText("₹" + savings);

                        // Category-wise spending using real database values
                        firebaseHelper.getCategoryExpense("Food", new FirebaseHelper.DoubleCallback() {
                            @Override
                            public void onCallback(double foodExpense) {
                                firebaseHelper.getCategoryExpense("Travel", new FirebaseHelper.DoubleCallback() {
                                    @Override
                                    public void onCallback(double transportExpense) {
                                        firebaseHelper.getCategoryExpense("Entertainment", new FirebaseHelper.DoubleCallback() {
                                            @Override
                                            public void onCallback(double entertainmentExpense) {
                                                // Update labels
                                                tvCatFood.setText("Food & Dining");
                                                tvCatTransport.setText("Transport");
                                                tvCatEnt.setText("Entertainment");

                                                // Update amount values with real data
                                                tvCatFoodAmount.setText("₹" + foodExpense);
                                                tvCatTransportAmount.setText("₹" + transportExpense);
                                                tvCatEntAmount.setText("₹" + entertainmentExpense);

                                                // Configure PieChart using MPAndroidChart
                                                setupPieChart(foodExpense, transportExpense, entertainmentExpense);
                                            }
                                        });
                                    }
                                });
                            }
                        });
                    }
                });
            }
        });
    }

    private void setupPieChart(double food, double transport, double entertainment) {
        ArrayList<PieEntry> entries = new ArrayList<>();

        // Add entries only for values > 0
        if (food > 0) entries.add(new PieEntry((float) food, "Food"));
        if (transport > 0) entries.add(new PieEntry((float) transport, "Transport"));
        if (entertainment > 0) entries.add(new PieEntry((float) entertainment, "Entertainment"));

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
}
