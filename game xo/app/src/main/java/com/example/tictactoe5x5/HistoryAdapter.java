package com.example.tictactoe5x5;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {

    private final List<DatabaseHelper.MatchRecord> records;

    public HistoryAdapter(List<DatabaseHelper.MatchRecord> records) {
        this.records = records;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DatabaseHelper.MatchRecord record = records.get(position);

        holder.tvIndex.setText(String.valueOf(position + 1));
        holder.tvMode.setText(record.mode);
        holder.tvResult.setText(record.result);
        holder.tvMoves.setText(record.totalMoves + " nước");
        holder.tvPlayedAt.setText(record.playedAt);

        // Tô màu kết quả để dễ đọc
        String result = record.result;
        if (result.contains("thắng") && (result.startsWith("X") || result.startsWith("Bạn"))) {
            holder.tvResult.setTextColor(Color.parseColor("#E53935")); // đỏ = X / bạn thắng
        } else if (result.contains("thắng")) {
            holder.tvResult.setTextColor(Color.parseColor("#1E88E5")); // xanh = O / máy thắng
        } else {
            holder.tvResult.setTextColor(Color.parseColor("#757575")); // xám = hòa
        }
    }

    @Override
    public int getItemCount() {
        return records.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvIndex, tvMode, tvResult, tvMoves, tvPlayedAt;

        ViewHolder(View itemView) {
            super(itemView);
            tvIndex = itemView.findViewById(R.id.tvIndex);
            tvMode = itemView.findViewById(R.id.tvMode);
            tvResult = itemView.findViewById(R.id.tvResult);
            tvMoves = itemView.findViewById(R.id.tvMoves);
            tvPlayedAt = itemView.findViewById(R.id.tvPlayedAt);
        }
    }
}