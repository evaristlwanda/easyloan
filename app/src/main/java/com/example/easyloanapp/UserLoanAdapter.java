package com.example.easyloanapp;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class UserLoanAdapter extends RecyclerView.Adapter<UserLoanAdapter.LoanViewHolder> {
    private List<LoanModel> loans;
    private OnMakePaymentClickListener paymentClickListener;

    public interface OnMakePaymentClickListener {
        void onMakePayment(LoanModel loan);
    }

    public UserLoanAdapter(List<LoanModel> loans, OnMakePaymentClickListener listener) {
        this.loans = loans;
        this.paymentClickListener = listener;
    }

    @NonNull
    @Override
    public LoanViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_2, parent, false);
        return new LoanViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LoanViewHolder holder, int position) {
        LoanModel loan = loans.get(position);
        holder.txt1.setText("Amount: Tsh " + loan.getAmount() + " | Status: " + loan.getStatus());
        holder.txt2.setText("Duration: " + loan.getDuration() + ", Account: " + loan.getAccountNumber());
        holder.btnMakePayment.setOnClickListener(v -> {
            // Open MakePaymentActivity with loanId
            Intent intent = new Intent(holder.itemView.getContext(), MakePaymentActivity.class);
            intent.putExtra("loanId", loan.getId());
            holder.itemView.getContext().startActivity(intent);
        });
        holder.btnMakePayment.setEnabled("Approved".equalsIgnoreCase(loan.getStatus()));
    }

    @Override
    public int getItemCount() {
        return loans.size();
    }

    static class LoanViewHolder extends RecyclerView.ViewHolder {
        TextView txt1, txt2;
        Button btnMakePayment;
        public LoanViewHolder(@NonNull View itemView) {
            super(itemView);
            txt1 = itemView.findViewById(android.R.id.text1);
            txt2 = itemView.findViewById(android.R.id.text2);
            btnMakePayment = new Button(itemView.getContext());
            btnMakePayment.setText("Make Payment");
            ((ViewGroup) itemView).addView(btnMakePayment);
        }
    }
} 