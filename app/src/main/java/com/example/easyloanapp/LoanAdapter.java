package com.example.easyloanapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class LoanAdapter extends RecyclerView.Adapter<LoanAdapter.LoanViewHolder> {

    private Context context;
    private List<LoanModel> loanList;
    private FirebaseFirestore db;
    private SimpleDateFormat dateFormat;

    public LoanAdapter(Context context, List<LoanModel> loanList) {
        this.context = context;
        this.loanList = loanList;
        this.db = FirebaseFirestore.getInstance();
        this.dateFormat = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault());
    }

    @NonNull
    @Override
    public LoanViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_loan, parent, false);
        return new LoanViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LoanViewHolder holder, int position) {
        LoanModel loan = loanList.get(position);

        holder.txtAmount.setText("Amount: TSH " + loan.getAmount());
        holder.txtDuration.setText("Duration: " + loan.getDuration());
        holder.txtAccountType.setText("Account Type: " + loan.getAccountType());
        holder.txtAccountNumber.setText("Account Number: " + loan.getAccountNumber());
        holder.txtStatus.setText("Status: " + loan.getStatus());
        
        // Format and display timestamp
        if (loan.getTimestamp() > 0) {
            String dateStr = dateFormat.format(new Date(loan.getTimestamp()));
            holder.txtDate.setText("Applied: " + dateStr);
        } else {
            holder.txtDate.setText("Date: N/A");
        }

        // Show/hide approve/reject buttons based on status
        if ("Pending".equalsIgnoreCase(loan.getStatus())) {
            holder.btnApprove.setVisibility(View.VISIBLE);
            holder.btnReject.setVisibility(View.VISIBLE);
            holder.txtStatus.setTextColor(context.getResources().getColor(android.R.color.holo_orange_dark));
        } else if ("Approved".equalsIgnoreCase(loan.getStatus())) {
            holder.btnApprove.setVisibility(View.GONE);
            holder.btnReject.setVisibility(View.GONE);
            holder.txtStatus.setTextColor(context.getResources().getColor(android.R.color.holo_green_dark));
        } else if ("Rejected".equalsIgnoreCase(loan.getStatus())) {
            holder.btnApprove.setVisibility(View.GONE);
            holder.btnReject.setVisibility(View.GONE);
            holder.txtStatus.setTextColor(context.getResources().getColor(android.R.color.holo_red_dark));
        }

        holder.btnApprove.setOnClickListener(v -> showConfirmationDialog(position, loan.getId(), "Approved"));
        holder.btnReject.setOnClickListener(v -> showConfirmationDialog(position, loan.getId(), "Rejected"));
    }

    private void showConfirmationDialog(int position, String docId, String newStatus) {
        String message = "Are you sure you want to " + newStatus.toLowerCase() + " this loan application?";
        new AlertDialog.Builder(context)
                .setTitle("Confirm Action")
                .setMessage(message)
                .setPositiveButton("Yes", (dialog, which) -> updateStatus(position, docId, newStatus))
                .setNegativeButton("No", null)
                .show();
    }

    private void updateStatus(int position, String docId, String newStatus) {
        db.collection("loanApplications")
                .document(docId)
                .update("status", newStatus)
                .addOnSuccessListener(aVoid -> {
                    loanList.get(position).setStatus(newStatus);
                    notifyItemChanged(position);
                    Toast.makeText(context, "Loan application " + newStatus.toLowerCase(), Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Error updating status: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public int getItemCount() {
        return loanList.size();
    }

    public static class LoanViewHolder extends RecyclerView.ViewHolder {
        TextView txtAmount, txtDuration, txtAccountType, txtAccountNumber, txtStatus, txtDate;
        Button btnApprove, btnReject;

        public LoanViewHolder(@NonNull View itemView) {
            super(itemView);
            txtAmount = itemView.findViewById(R.id.txtAmount);
            txtDuration = itemView.findViewById(R.id.txtDuration);
            txtAccountType = itemView.findViewById(R.id.txtAccountType);
            txtAccountNumber = itemView.findViewById(R.id.txtAccountNumber);
            txtStatus = itemView.findViewById(R.id.txtStatus);
            txtDate = itemView.findViewById(R.id.txtDate);
            btnApprove = itemView.findViewById(R.id.btnApprove);
            btnReject = itemView.findViewById(R.id.btnReject);
        }
    }
}
