package com.stockanalyzer.view;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.stockanalyzer.R;
import com.stockanalyzer.model.WatchlistEntry;
import com.stockanalyzer.network.StockQuote;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WatchlistAdapter extends RecyclerView.Adapter<WatchlistAdapter.ViewHolder> {

    private List<WatchlistEntry> entries;
    private Map<String, StockQuote> quoteMap = new HashMap<>();
    private OnStockClickListener listener;

    public interface OnStockClickListener {
        void onStockClick(WatchlistEntry entry);
    }

    public WatchlistAdapter(List<WatchlistEntry> entries, OnStockClickListener listener) {
        this.entries = entries;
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
        WatchlistEntry entry = entries.get(position);
        holder.tvName.setText(entry.getStockName());
        holder.tvCode.setText(entry.getStockCode().substring(2));

        StockQuote quote = quoteMap.get(entry.getStockCode());
        if (quote != null) {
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
        } else {
            holder.tvPrice.setText("--");
            holder.tvChange.setText("--");
            holder.tvChange.setTextColor(Color.GRAY);
            holder.tvPrice.setTextColor(Color.GRAY);
        }

        holder.itemView.setOnClickListener(v -> listener.onStockClick(entry));
    }

    @Override
    public int getItemCount() {
        return entries.size();
    }

    public void updateData(List<WatchlistEntry> entries, List<StockQuote> quotes) {
        this.entries = entries;
        updateQuotes(quotes);
    }

    public void updateQuotes(List<StockQuote> quotes) {
        quoteMap.clear();
        for (StockQuote q : quotes) {
            quoteMap.put(q.getCode(), q);
        }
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
