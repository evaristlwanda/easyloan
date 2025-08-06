package com.example.easyloanapp;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class AdminActivity extends AppCompatActivity {

    private RecyclerView recyclerLoans;
    private LoanAdapter loanAdapter;
    private List<LoanModel> loanList;
    private FirebaseFirestore db;
    private ProgressBar progressBar;
    private TextView txtNoLoans;
    private SwipeRefreshLayout swipeRefreshLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        initializeViews();
        setupRecyclerView();
        fetchLoanApplications();
    }

    private void initializeViews() {
        recyclerLoans = findViewById(R.id.recyclerLoans);
        progressBar = findViewById(R.id.progressBar);
        txtNoLoans = findViewById(R.id.txtNoLoans);
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        
        db = FirebaseFirestore.getInstance();

        swipeRefreshLayout.setOnRefreshListener(this::fetchLoanApplications);
    }

    private void setupRecyclerView() {
        loanList = new ArrayList<>();
        loanAdapter = new LoanAdapter(this, loanList);
        recyclerLoans.setLayoutManager(new LinearLayoutManager(this));
        recyclerLoans.setAdapter(loanAdapter);
    }

    private void fetchLoanApplications() {
        showProgress(true);
        
        db.collection("loanApplications")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnCompleteListener(task -> {
                    showProgress(false);
                    swipeRefreshLayout.setRefreshing(false);
                    
                    if (task.isSuccessful()) {
                        loanList.clear();
                        QuerySnapshot snapshot = task.getResult();
                        
                        if (snapshot != null && !snapshot.isEmpty()) {
                        for (DocumentSnapshot doc : snapshot.getDocuments()) {
                                LoanModel loan = new LoanModel();
                                loan.setId(doc.getId());
                                loan.setAmount(doc.getLong("amount") != null ? doc.getLong("amount").intValue() : 0);
                                loan.setDuration(doc.getString("duration"));
                                loan.setAccountType(doc.getString("accountType"));
                                loan.setAccountNumber(doc.getString("accountNumber"));
                                loan.setStatus(doc.getString("status"));
                                loan.setUserId(doc.getString("userId"));
                                loan.setTimestamp(doc.getLong("timestamp") != null ? doc.getLong("timestamp") : 0);
                                
                            loanList.add(loan);
                            }
                            showLoanList(true);
                        } else {
                            showLoanList(false);
                        }
                        loanAdapter.notifyDataSetChanged();
                    } else {
                        Toast.makeText(this, "Failed to load loan applications: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                        showLoanList(false);
                    }
                });
    }

    private void showProgress(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    private void showLoanList(boolean hasLoans) {
        recyclerLoans.setVisibility(hasLoans ? View.VISIBLE : View.GONE);
        txtNoLoans.setVisibility(hasLoans ? View.GONE : View.VISIBLE);
    }
}
