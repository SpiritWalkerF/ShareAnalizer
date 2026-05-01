package com.stockanalyzer.view;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.stockanalyzer.R;
import com.stockanalyzer.network.StockQuote;

import java.util.List;

public class ScreenerAdapter extends RecyclerView.Adapter<ScreenerAdapter.ViewHolder> {

    private List<StockQuote> results;
    private OnResultClickListener listener;

    public interface OnResultClickListener {
        void onResultClick(StockQuote quote);
    }

    public ScreenerAdapter(List<StockQuote> results, OnResultClickListener listener) {
        this.results = results;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_watchlist_stock, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        StockQuote quote = results.get(position);
        holder.tvName.setText(quote.getName());
        holder.tvCode.setText(quote.getCode().substring(2));
        holder.tvPrice.setText(String.format("%.2f", quote.getPrice()));

        String changeText = String.format("%+.2f%%", quote.getChangePercent());
        holder.tvChange.setText(changeText);

        if (quote.getChangePercent() > 0) {
            holder.tvChange.setTextColor(Color.RED);
            holder.tvPrice.setTextColor(Color.RED);
        } else if (quote.getChangePercent() < 0) {
            holder.tvChange.setTextColor(Color.parseColor("#00AA00"));
            holder.tvPrice.setTextColor(Color.parseColor("#00AA00"));
        } else {
            holder.tvChange.setTextColor(Color.GRAY);
            holder.tvPrice.setTextColor(Color.GRAY);
        }

        holder.itemView.setOnClickListener(v -> listener.onResultClick(quote));
    }

    @Override
    public int getItemCount() {
        return results.size();
    }

    public void updateResults(List<StockQuote> results) {
        this.results = results;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvCode, tvPrice, tvChange;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvStockName);
            tvCode = itemView.findViewById(R.id.tvStockCode);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvChange = itemView.findViewById(R.id.tvChange);
        }
    }
}
