package com.example.easyloanapp;

import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import javax.annotation.Nullable;

public class LoanStatusActivity extends AppCompatActivity {

    private TextView txtLoanStatus;
    private FirebaseFirestore db;
    private FirebaseUser currentUser;
    private ListenerRegistration statusListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_loan_status);

        txtLoanStatus = findViewById(R.id.txtLoanStatus);
        db = FirebaseFirestore.getInstance();
        currentUser = FirebaseAuth.getInstance().getCurrentUser();

        if (currentUser != null) {
            String uid = currentUser.getUid();
            listenToLatestLoanStatus(uid);
        } else {
            txtLoanStatus.setText("User not logged in.");
        }
    }

    private void listenToLatestLoanStatus(String uid) {
        statusListener = db.collection("loanApplications")
                    .whereEqualTo("userId", uid)
                    .orderBy("timestamp", Query.Direction.DESCENDING)
                    .limit(1)
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot snapshots, @Nullable com.google.firebase.firestore.FirebaseFirestoreException e) {
                        if (e != null) {
                            txtLoanStatus.setText("Error loading status: " + e.getMessage());
                            return;
                        }
                        if (snapshots != null && !snapshots.isEmpty()) {
                            DocumentSnapshot doc = snapshots.getDocuments().get(0);
                            String status = doc.getString("status");
                            int amount = doc.getLong("amount") != null ? doc.getLong("amount").intValue() : 0;
                            String duration = doc.getString("duration");
                            String accountType = doc.getString("accountType");
                            String accountNumber = doc.getString("accountNumber");

                            StringBuilder statusMessage = new StringBuilder();
                            statusMessage.append("Loan Status: ").append(status != null ? status : "Unknown").append("\n");
                            statusMessage.append("Amount: TSH ").append(amount).append("\n");
                            statusMessage.append("Duration: ").append(duration != null ? duration : "N/A").append("\n");
                            statusMessage.append("Account Type: ").append(accountType != null ? accountType : "N/A").append("\n");
                            statusMessage.append("Account Number: ").append(accountNumber != null ? accountNumber : "N/A").append("\n");

                            txtLoanStatus.setText(statusMessage.toString());
                        } else {
                            txtLoanStatus.setText("No loan application found.");
                        }
                    }
                });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (statusListener != null) {
            statusListener.remove();
        }
    }
}
