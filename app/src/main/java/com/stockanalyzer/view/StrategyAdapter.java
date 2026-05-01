package com.stockanalyzer.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.stockanalyzer.R;
import com.stockanalyzer.model.Strategy;

import java.util.List;

public class StrategyAdapter extends RecyclerView.Adapter<StrategyAdapter.ViewHolder> {

    private List<Strategy> strategies;
    private OnDeleteListener listener;

    public interface OnDeleteListener {
        void onDelete(Strategy strategy);
    }

    public StrategyAdapter(List<Strategy> strategies, OnDeleteListener listener) {
        this.strategies = strategies;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_strategy, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Strategy strategy = strategies.get(position);
        holder.tvName.setText(strategy.getName());
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(strategy));
    }

    @Override
    public int getItemCount() {
        return strategies.size();
    }

    public void updateData(List<Strategy> strategies) {
        this.strategies = strategies;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName;
        Button btnDelete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvStrategyName);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
