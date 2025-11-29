package com.example.budgetapp.ui.main;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.budgetapp.R;
import com.example.budgetapp.data.model.TransactionEntity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TransactionsAdapter extends RecyclerView.Adapter<TransactionsAdapter.ViewHolder> {

    public interface OnTransactionLongClickListener {
        void onLongClick(TransactionEntity transaction);
    }

    private List<TransactionEntity> items = new ArrayList<>();
    private final OnTransactionLongClickListener longClickListener;
    private final SimpleDateFormat dateFormat =
            new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());

    public TransactionsAdapter(List<TransactionEntity> items,
                               OnTransactionLongClickListener longClickListener) {
        if (items != null) {
            this.items = items;
        }
        this.longClickListener = longClickListener;
    }

    public TransactionsAdapter(List<TransactionEntity> items) {
        this(items, null);
    }

    public TransactionsAdapter(OnTransactionLongClickListener longClickListener) {
        this(new ArrayList<TransactionEntity>(), longClickListener);
    }

    public void setItems(List<TransactionEntity> newItems) {
        if (newItems == null) {
            this.items = new ArrayList<>();
        } else {
            this.items = newItems;
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TransactionsAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_transaction, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionsAdapter.ViewHolder holder, int position) {
        TransactionEntity t = items.get(position);

        String sign = "EXPENSE".equals(t.type) ? "-" : "+";
        String typeLabel = "EXPENSE".equals(t.type) ? "Расход" : "Доход";
        String amountText = sign + t.amount;

        holder.tvAmount.setText(amountText);
        holder.tvType.setText(typeLabel);
        holder.tvCategory.setText(t.category != null ? t.category : "Без категории");

        if (t.date != null) {
            holder.tvDate.setText(dateFormat.format(t.date));
        } else {
            holder.tvDate.setText("");
        }

        String note = (t.note != null && !t.note.isEmpty()) ? t.note : "";
        holder.tvNote.setText(note);

        if (longClickListener != null) {
            holder.itemView.setOnLongClickListener(v -> {
                longClickListener.onLongClick(t);
                return true;
            });
        } else {
            holder.itemView.setOnLongClickListener(null);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvAmount;
        TextView tvType;
        TextView tvCategory;
        TextView tvDate;
        TextView tvNote;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAmount = itemView.findViewById(R.id.tvAmount);
            tvType = itemView.findViewById(R.id.tvType);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvNote = itemView.findViewById(R.id.tvNote);
        }
    }
}
