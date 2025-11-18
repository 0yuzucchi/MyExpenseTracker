package com.informatika.myexpensetrackerdwiammar;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder> {

    private List<Transaction> transactionList;
    private OnItemClickListener listener;

    // Interface untuk menangani klik pada item
    public interface OnItemClickListener {
        void onItemClick(Transaction transaction);
    }

    public TransactionAdapter(List<Transaction> transactionList, OnItemClickListener listener) {
        this.transactionList = transactionList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_transaction, parent, false);
        return new TransactionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        Transaction transaction = transactionList.get(position);
        holder.bind(transaction, listener);
    }

    @Override
    public int getItemCount() {
        return transactionList.size();
    }

    // ViewHolder untuk menampung view dari setiap item
    static class TransactionViewHolder extends RecyclerView.ViewHolder {
        private TextView tvCategory, tvDate, tvTransactionName, tvNominal;

        public TransactionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategory = itemView.findViewById(R.id.tv_category);
            tvDate = itemView.findViewById(R.id.tv_date);
            tvTransactionName = itemView.findViewById(R.id.tv_transaction_name);
            tvNominal = itemView.findViewById(R.id.tv_nominal);
        }

        public void bind(final Transaction transaction, final OnItemClickListener listener) {
            tvCategory.setText(transaction.getCategory());
            tvDate.setText(transaction.getDate());
            tvTransactionName.setText(transaction.getName());

            // Format nominal ke format Rupiah
            Locale localeID = new Locale("in", "ID");
            NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(localeID);
            tvNominal.setText(formatRupiah.format(transaction.getNominal()));

            // Set listener untuk klik pada seluruh item
            itemView.setOnClickListener(v -> listener.onItemClick(transaction));
        }
    }
}

