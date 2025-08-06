package com.example.easyloanapp;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

public class DashboardFragment extends Fragment {

    private CardView cardReceipt, cardLoanHistory, cardLoanCalculator, cardRetail;
    private TextView txtTotalDebit, txtTotalLoans, txtNextPayment;
    private FirebaseFirestore db;

    public DashboardFragment() {
        // Required empty public constructor
    }

    @SuppressLint("MissingInflatedId")
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_dashboard, container, false);

        // Find views by ID
        cardReceipt = view.findViewById(R.id.cardReceipt);
        cardLoanHistory = view.findViewById(R.id.cardHistory);
        cardLoanCalculator = view.findViewById(R.id.cardCalculator);
        cardRetail = view.findViewById(R.id.cardRetail);
        txtTotalDebit = view.findViewById(R.id.txtTotalDebit);
        txtTotalLoans = view.findViewById(R.id.txtTotalLoans);
        txtNextPayment = view.findViewById(R.id.txtNextPayment);
        db = FirebaseFirestore.getInstance();

        // Load and show user loans and stats
        loadUserLoansAndStats();

        // Navigation
        cardReceipt.setOnClickListener(v -> startActivity(new Intent(getActivity(), ReceiptActivity.class)));
        cardLoanHistory.setOnClickListener(v -> startActivity(new Intent(getActivity(), LoanHistoryActivity.class)));
        cardLoanCalculator.setOnClickListener(v -> startActivity(new Intent(getActivity(), LoanCalculatorActivity.class)));
        cardRetail.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), MakePaymentActivity.class);
            startActivity(intent);
        });

        return view;
    }

    private void loadUserLoansAndStats() {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        db.collection("loanApplications")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    int totalDebit = 0;
                    int nextPaymentAmount = 0;
                    long nextPaymentTimestamp = Long.MAX_VALUE;
                    LoanModel nextPaymentLoan = null;
                    int totalLoans = queryDocumentSnapshots.size();

                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        LoanModel loan = doc.toObject(LoanModel.class);
                        loan.setId(doc.getId());
                        // Only count approved and pending loans as debit
                        if ("Approved".equalsIgnoreCase(loan.getStatus()) || "Pending".equalsIgnoreCase(loan.getStatus())) {
                            totalDebit += loan.getAmount();
                            // For demo, assume next payment is the earliest approved loan
                            if (loan.getTimestamp() < nextPaymentTimestamp && "Approved".equalsIgnoreCase(loan.getStatus())) {
                                nextPaymentTimestamp = loan.getTimestamp();
                                nextPaymentAmount = loan.getAmount();
                                nextPaymentLoan = loan;
                            }
                        }
                    }
                    txtTotalDebit.setText("Total Debit: Tsh " + totalDebit);
                    txtTotalLoans.setText("Total Loans: " + totalLoans);
                    if (nextPaymentLoan != null) {
                        txtNextPayment.setText("Next Payment: Tsh " + nextPaymentAmount);
                    } else {
                        txtNextPayment.setText("Next Payment: -");
                    }
                })
                .addOnFailureListener(e -> {
                    txtTotalDebit.setText("Total Debit: Tsh -");
                    txtTotalLoans.setText("Total Loans: -");
                    txtNextPayment.setText("Next Payment: -");
                    Toast.makeText(getContext(), "Failed to load loans", Toast.LENGTH_SHORT).show();
                });
    }
}
