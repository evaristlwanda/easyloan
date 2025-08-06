package com.example.easyloanapp;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.android.material.card.MaterialCardView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

public class LoanHistoryActivity extends AppCompatActivity {

    private RecyclerView recyclerLoanHistory;
    private LoanHistoryAdapter loanHistoryAdapter;
    private List<LoanHistoryEntry> loanList = new ArrayList<>();
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_loan_history);

        recyclerLoanHistory = findViewById(R.id.recyclerLoanHistory);
        loanHistoryAdapter = new LoanHistoryAdapter(loanList);
        recyclerLoanHistory.setLayoutManager(new LinearLayoutManager(this));
        recyclerLoanHistory.setAdapter(loanHistoryAdapter);

        db = FirebaseFirestore.getInstance();
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        db.collection("loanApplications")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    loanList.clear();
                    if (queryDocumentSnapshots.isEmpty()) {
                        loanList.add(new LoanHistoryEntry("No loan history found.", "", ""));
                    } else {
                        for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                            String amount = String.valueOf(doc.get("amount"));
                            String duration = String.valueOf(doc.get("duration"));
                            String status = String.valueOf(doc.get("status"));
                            loanList.add(new LoanHistoryEntry(amount, duration, status));
                        }
                    }
                    loanHistoryAdapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to load history: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    static class LoanHistoryEntry {
        String amount, duration, status;
        LoanHistoryEntry(String amount, String duration, String status) {
            this.amount = amount;
            this.duration = duration;
            this.status = status;
        }
    }

    static class LoanHistoryAdapter extends RecyclerView.Adapter<LoanHistoryAdapter.HistoryViewHolder> {
        private List<LoanHistoryEntry> entries;
        public LoanHistoryAdapter(List<LoanHistoryEntry> entries) {
            this.entries = entries;
        }
        @NonNull
        @Override
        public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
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
            return new HistoryViewHolder(card, txtMain, txtSub);
        }
        @Override
        public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
            LoanHistoryEntry entry = entries.get(position);
            holder.txtMain.setText("Amount: " + entry.amount + " TSH | Status: " + entry.status);
            holder.txtSub.setText("Duration: " + entry.duration);
        }
        @Override
        public int getItemCount() { return entries.size(); }
        static class HistoryViewHolder extends RecyclerView.ViewHolder {
            TextView txtMain, txtSub;
            public HistoryViewHolder(@NonNull View itemView, TextView txtMain, TextView txtSub) {
                super(itemView);
                this.txtMain = txtMain;
                this.txtSub = txtSub;
            }
        }
    }
}
