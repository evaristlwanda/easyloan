package com.example.easyloanapp;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class ApplyLoanActivity extends AppCompatActivity {

    private int loanAmount = 12000;
    private String selectedDuration = "6 months";
    private String selectedAccountType = "Tigo Pesa";

    private TextView txtAmount;
    private Spinner spinnerAccountType;
    private EditText editAccountNumber;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_apply_loan);

        // Initialize Firestore
        db = FirebaseFirestore.getInstance();

        // Link UI
        txtAmount = findViewById(R.id.txtAmount);
        spinnerAccountType = findViewById(R.id.spinnerAccountType);
        editAccountNumber = findViewById(R.id.editAccountNumber);

        // Set initial amount
        txtAmount.setText("TSH " + loanAmount);

        // Handle + and - buttons
        findViewById(R.id.btnPlus).setOnClickListener(v -> updateAmount(1000));
        findViewById(R.id.btnMinus).setOnClickListener(v -> updateAmount(-1000));

        // Duration buttons
        findViewById(R.id.duration6).setOnClickListener(v -> selectDuration("6 months"));
        findViewById(R.id.duration12).setOnClickListener(v -> selectDuration("12 months"));
        findViewById(R.id.duration18).setOnClickListener(v -> selectDuration("18 months"));
        findViewById(R.id.duration24).setOnClickListener(v -> selectDuration("24 months"));
        findViewById(R.id.durationOther).setOnClickListener(v -> selectDuration("Other"));

        setupAccountTypeSpinner();

        // Apply button
        findViewById(R.id.btnApply).setOnClickListener(v -> applyForLoan());
    }

    private void setupAccountTypeSpinner() {
        String[] accountTypes = {"Tigo Pesa", "Airtel Money", "Vodacom M-Pesa", "CRDB Bank", "NMB Bank"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, accountTypes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerAccountType.setAdapter(adapter);
        spinnerAccountType.setSelection(0);
        spinnerAccountType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedAccountType = accountTypes[position];
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void updateAmount(int change) {
        loanAmount += change;
        if (loanAmount < 1000) loanAmount = 1000; // Prevent too low
        txtAmount.setText("TSH " + loanAmount);
    }

    private void selectDuration(String duration) {
        selectedDuration = duration;
        Toast.makeText(this, "Selected: " + duration, Toast.LENGTH_SHORT).show();
    }

    private void applyForLoan() {
        String accountNumber = editAccountNumber.getText().toString().trim();

        if (accountNumber.isEmpty()) {
            Toast.makeText(this, "Enter account or phone number", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create data map
        Map<String, Object> loanData = new HashMap<>();
        loanData.put("amount", loanAmount);
        loanData.put("duration", selectedDuration);
        loanData.put("accountType", selectedAccountType);
        loanData.put("accountNumber", accountNumber);
        loanData.put("status", "Pending");
        loanData.put("timestamp", System.currentTimeMillis()); // Optional: For sorting
        loanData.put("userId", FirebaseAuth.getInstance().getCurrentUser().getUid());

        // Save to Firestore
        db.collection("loanApplications")
                .add(loanData)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Loan application submitted!", Toast.LENGTH_LONG).show();
                    editAccountNumber.setText(""); // Clear form
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to submit: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }
}
