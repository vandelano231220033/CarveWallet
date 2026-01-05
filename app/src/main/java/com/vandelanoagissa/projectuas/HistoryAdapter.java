package com.vandelanoagissa.projectuas;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {

    private ArrayList<Transaction> data;
    private boolean isSelectionMode = false;
    private OnItemLongClickListener longClickListener;

    public interface OnItemLongClickListener {
        void onItemLongClick();
    }

    public HistoryAdapter(ArrayList<Transaction> data, OnItemLongClickListener longClickListener) {
        this.data = data;
        this.longClickListener = longClickListener;
    }

    public void setSelectionMode(boolean selectionMode) {
        isSelectionMode = selectionMode;
        if (!selectionMode) {
            for (Transaction t : data) {
                t.isSelected = false;
            }
        }
        notifyDataSetChanged();
    }

    public boolean isSelectionMode() {
        return isSelectionMode;
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvType, tvAmount, tvDate;
        CheckBox cbDelete;

        ViewHolder(View v) {
            super(v);
            tvType = v.findViewById(R.id.tvType);
            tvAmount = v.findViewById(R.id.tvAmount);
            tvDate = v.findViewById(R.id.tvDate);
            cbDelete = v.findViewById(R.id.cbDelete);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_history, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Transaction t = data.get(position);
        holder.tvType.setText(t.type);
        holder.tvAmount.setText("Rp " + t.amount);

        // Convert date format from yyyy-MM-dd to DD/MM/YYYY
        if (t.date != null) {
            try {
                SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                SimpleDateFormat outputFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                Date date = inputFormat.parse(t.date);
                holder.tvDate.setText(outputFormat.format(date));
            } catch (ParseException e) {
                holder.tvDate.setText(t.date); // Fallback if parse fails
            }
        } else {
            holder.tvDate.setText("");
        }

        holder.cbDelete.setVisibility(isSelectionMode ? View.VISIBLE : View.GONE);
        holder.cbDelete.setChecked(t.isSelected);

        holder.itemView.setOnLongClickListener(v -> {
            if (!isSelectionMode) {
                isSelectionMode = true;
                t.isSelected = true;
                longClickListener.onItemLongClick();
                notifyDataSetChanged();
            }
            return true;
        });

        holder.itemView.setOnClickListener(v -> {
            if (isSelectionMode) {
                t.isSelected = !t.isSelected;
                notifyItemChanged(position);
            }
        });

        holder.cbDelete.setOnClickListener(v -> {
            t.isSelected = holder.cbDelete.isChecked();
        });
    }

    @Override
    public int getItemCount() {
        return data.size();
    }
}
