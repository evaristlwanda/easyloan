package com.example.easyloanapp;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class LoanCalculatorActivity extends AppCompatActivity {

    private EditText editAmount;
    private Spinner spinnerDuration;
    private TextView txtMonthly, txtTotal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_loan_calculator);

        editAmount = findViewById(R.id.editAmount);
        spinnerDuration = findViewById(R.id.spinnerDuration);
        txtMonthly = findViewById(R.id.txtMonthlyRepayment);
        txtTotal = findViewById(R.id.txtTotalRepayment);
        Button btnCalculate = findViewById(R.id.btnCalculate);

        // Populate spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{"6", "12", "18", "24"});
        spinnerDuration.setAdapter(adapter);

        btnCalculate.setOnClickListener(v -> calculateRepayment());
    }

    private void calculateRepayment() {
        String amountStr = editAmount.getText().toString();
        if (amountStr.isEmpty()) {
            Toast.makeText(this, "Enter loan amount", Toast.LENGTH_SHORT).show();
            return;
        }

        double amount = Double.parseDouble(amountStr);
        int months = Integer.parseInt(spinnerDuration.getSelectedItem().toString());
        double interestRate = 0.12; // 12% annual interest

        double monthlyInterest = interestRate / 12;
        double monthlyRepayment = (amount * monthlyInterest) / (1 - Math.pow(1 + monthlyInterest, -months));
        double totalRepayment = monthlyRepayment * months;

        txtMonthly.setText(String.format("Monthly: %.2f TSH", monthlyRepayment));
        txtTotal.setText(String.format("Total: %.2f TSH", totalRepayment));
    }
}
