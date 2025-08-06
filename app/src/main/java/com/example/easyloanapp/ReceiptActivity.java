package com.example.easyloanapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.android.material.card.MaterialCardView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReceiptActivity extends AppCompatActivity {
    private RecyclerView recyclerReceipts;
    private ReceiptAdapter receiptAdapter;
    private List<LoanPayment> receipts = new ArrayList<>();
    private FirebaseFirestore db;
    private String userId;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_receipt);

        recyclerReceipts = findViewById(R.id.recyclerReceipts);
        db = FirebaseFirestore.getInstance();
        userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        receiptAdapter = new ReceiptAdapter(receipts);
        recyclerReceipts.setLayoutManager(new LinearLayoutManager(this));
        recyclerReceipts.setAdapter(receiptAdapter);

        loadReceipts();
    }

    private void loadReceipts() {
        db.collection("loanPayments")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    receipts.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        LoanPayment payment = doc.toObject(LoanPayment.class);
                        receipts.add(payment);
                    }
                    receiptAdapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Failed to load receipts: " + e.getMessage(), Toast.LENGTH_SHORT).show());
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

    // Adapter for receipts
    static class ReceiptAdapter extends RecyclerView.Adapter<ReceiptAdapter.ReceiptViewHolder> {
        private List<LoanPayment> receipts;
        private SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault());
        public ReceiptAdapter(List<LoanPayment> receipts) {
            this.receipts = receipts;
        }
        @NonNull
        @Override
        public ReceiptViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            MaterialCardView card = new MaterialCardView(parent.getContext());
            card.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            card.setCardElevation(8);
            card.setRadius(18);
            card.setUseCompatPadding(true);
            card.setCardBackgroundColor(0xFFFFFFFF);
            LinearLayout layout = new LinearLayout(parent.getContext());
            layout.setOrientation(LinearLayout.VERTICAL);
            layout.setPadding(32, 32, 32, 32);
            TextView txtMain = new TextView(parent.getContext());
            txtMain.setTextSize(18);
            txtMain.setTextColor(0xFF006400);
            txtMain.setTypeface(null, android.graphics.Typeface.BOLD);
            TextView txtSub = new TextView(parent.getContext());
            txtSub.setTextSize(15);
            txtSub.setTextColor(0xFF444444);
            txtSub.setPadding(0, 8, 0, 8);
            layout.addView(txtMain);
            layout.addView(txtSub);
            card.addView(layout);
            return new ReceiptViewHolder(card, txtMain, txtSub);
        }
        @Override
        public void onBindViewHolder(@NonNull ReceiptViewHolder holder, int position) {
            LoanPayment payment = receipts.get(position);
            holder.txtMain.setText("Loan ID: " + payment.loanId + " | Amount: Tsh " + payment.amountPaid);
            holder.txtSub.setText("Date: " + dateFormat.format(new Date(payment.paymentDate)));
        }
        @Override
        public int getItemCount() { return receipts.size(); }
        static class ReceiptViewHolder extends RecyclerView.ViewHolder {
            TextView txtMain, txtSub;
            public ReceiptViewHolder(@NonNull View itemView, TextView txtMain, TextView txtSub) {
                super(itemView);
                this.txtMain = txtMain;
                this.txtSub = txtSub;
            }
        }
    }
}