package com.example.easyloanapp;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class MakePaymentActivity extends AppCompatActivity {
    private RecyclerView recyclerAvailableLoans;
    private AvailableLoanAdapter availableLoanAdapter;
    private List<LoanModel> availableLoans = new ArrayList<>();
    private FirebaseFirestore db;
    private String userId;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_make_payment);

        recyclerAvailableLoans = findViewById(R.id.recyclerAvailableLoans);
        db = FirebaseFirestore.getInstance();
        userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        availableLoanAdapter = new AvailableLoanAdapter(availableLoans, this::onMakePaymentClicked);
        recyclerAvailableLoans.setLayoutManager(new LinearLayoutManager(this));
        recyclerAvailableLoans.setAdapter(availableLoanAdapter);

        loadAvailableLoans();
    }

    private void loadAvailableLoans() {
        db.collection("loanApplications")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    availableLoans.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        LoanModel loan = doc.toObject(LoanModel.class);
                        loan.setId(doc.getId());
                        // Only show loans that are approved and not completed
                        if ("Approved".equalsIgnoreCase(loan.getStatus()) || "Paid".equalsIgnoreCase(loan.getStatus())) {
                            // We'll treat 'Paid' as not yet completed if balance > 0
                            availableLoans.add(loan);
                        }
                    }
                    availableLoanAdapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Failed to load loans: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void onMakePaymentClicked(LoanModel loan) {
        // Prompt for payment amount
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Enter payment amount");
        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        builder.setView(input);
        builder.setPositiveButton("Pay", (dialog, which) -> {
            String amountStr = input.getText().toString().trim();
            if (amountStr.isEmpty()) {
                Toast.makeText(this, "Enter a valid amount", Toast.LENGTH_SHORT).show();
                return;
            }
            int amountPaid = Integer.parseInt(amountStr);
            if (amountPaid <= 0 || amountPaid > loan.getAmount()) {
                Toast.makeText(this, "Invalid payment amount", Toast.LENGTH_SHORT).show();
                return;
            }
            makePayment(loan, amountPaid);
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void makePayment(LoanModel loan, int amountPaid) {
        // 1. Add payment record
        String paymentId = db.collection("loanPayments").document().getId();
        db.collection("loanPayments").document(paymentId)
                .set(new LoanPayment(
                        loan.getId(),
                        userId,
                        amountPaid,
                        new Date().getTime()
                ))
                .addOnSuccessListener(aVoid -> {
                    // 2. Update loan balance
                    int newBalance = loan.getAmount() - amountPaid;
                    String newStatus = newBalance <= 0 ? "Completed" : "Approved";
                    db.collection("loanApplications").document(loan.getId())
                            .update("amount", newBalance, "status", newStatus)
                            .addOnSuccessListener(aVoid2 -> {
                                Toast.makeText(this, "Payment successful!", Toast.LENGTH_LONG).show();
                                loadAvailableLoans();
                            })
                            .addOnFailureListener(e -> Toast.makeText(this, "Failed to update loan: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Failed to record payment: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    // Payment model for Firestore
    public static class LoanPayment {
        public String loanId, userId;
        public int amountPaid;
        public long paymentDate;
        public LoanPayment() {}
        public LoanPayment(String loanId, String userId, int amountPaid, long paymentDate) {
            this.loanId = loanId;
            this.userId = userId;
            this.amountPaid = amountPaid;
            this.paymentDate = paymentDate;
        }
    }

    // Adapter for available loans
    static class AvailableLoanAdapter extends RecyclerView.Adapter<AvailableLoanAdapter.LoanViewHolder> {
        private List<LoanModel> loans;
        private OnMakePaymentClickListener paymentClickListener;
        interface OnMakePaymentClickListener { void onMakePayment(LoanModel loan); }
        public AvailableLoanAdapter(List<LoanModel> loans, OnMakePaymentClickListener listener) {
            this.loans = loans;
            this.paymentClickListener = listener;
        }
        @NonNull
        @Override
        public LoanViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            // Use a CardView for each item
            MaterialCardView card = new MaterialCardView(parent.getContext());
            card.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            card.setCardElevation(8);
            card.setRadius(18);
            card.setUseCompatPadding(true);
            card.setCardBackgroundColor(0xFFFFFFFF);
            LinearLayout layout = new LinearLayout(parent.getContext());
            layout.setOrientation(LinearLayout.VERTICAL);
            layout.setPadding(32, 32, 32, 32);
            TextView txtAmount = new TextView(parent.getContext());
            txtAmount.setTextSize(18);
            txtAmount.setTextColor(0xFF006400);
            txtAmount.setTypeface(null, android.graphics.Typeface.BOLD);
            TextView txtDetails = new TextView(parent.getContext());
            txtDetails.setTextSize(15);
            txtDetails.setTextColor(0xFF444444);
            txtDetails.setPadding(0, 8, 0, 8);
            Button btnPay = new Button(parent.getContext());
            btnPay.setText("Make Payment");
            btnPay.setBackgroundColor(0xFF388E3C);
            btnPay.setTextColor(0xFFFFFFFF);
            btnPay.setPadding(0, 16, 0, 16);
            btnPay.setTextSize(16);
            layout.addView(txtAmount);
            layout.addView(txtDetails);
            layout.addView(btnPay);
            card.addView(layout);
            return new LoanViewHolder(card, txtAmount, txtDetails, btnPay);
        }
        @Override
        public void onBindViewHolder(@NonNull LoanViewHolder holder, int position) {
            LoanModel loan = loans.get(position);
            holder.txtAmount.setText("Loan: Tsh " + loan.getAmount() + " | Status: " + loan.getStatus());
            holder.txtDetails.setText("Duration: " + loan.getDuration() + "\nAccount: " + loan.getAccountNumber());
            holder.btnPay.setOnClickListener(v -> paymentClickListener.onMakePayment(loan));
            holder.btnPay.setEnabled(!"Completed".equalsIgnoreCase(loan.getStatus()) && loan.getAmount() > 0);
        }
        @Override
        public int getItemCount() { return loans.size(); }
        static class LoanViewHolder extends RecyclerView.ViewHolder {
            TextView txtAmount, txtDetails;
            Button btnPay;
            public LoanViewHolder(@NonNull View itemView, TextView txtAmount, TextView txtDetails, Button btnPay) {
                super(itemView);
                this.txtAmount = txtAmount;
                this.txtDetails = txtDetails;
                this.btnPay = btnPay;
            }
        }
    }
} 