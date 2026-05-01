package com.stockanalyzer.view;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.stockanalyzer.R;
import com.stockanalyzer.model.DatabaseHelper;
import com.stockanalyzer.model.WatchlistEntry;
import com.stockanalyzer.network.StockApiClient;
import com.stockanalyzer.network.StockApiCallback;
import com.stockanalyzer.network.StockQuote;
import com.stockanalyzer.presenter.WatchlistManager;

import java.util.ArrayList;
import java.util.List;

public class WatchlistFragment extends Fragment {

    private WatchlistManager watchlistManager;
    private RecyclerView rvWatchlist;
    private WatchlistAdapter adapter;
    private SwipeRefreshLayout swipeRefresh;
    private Handler mainHandler = new Handler(Looper.getMainLooper());

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_watchlist, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        DatabaseHelper dbHelper = new DatabaseHelper(requireContext());
        watchlistManager = new WatchlistManager(dbHelper);

        rvWatchlist = view.findViewById(R.id.rvWatchlist);
        swipeRefresh = view.findViewById(R.id.swipeRefresh);
        EditText etSearch = view.findViewById(R.id.etSearch);
        Button btnSearch = view.findViewById(R.id.btnSearch);
        Button btnRefresh = view.findViewById(R.id.btnRefresh);

        adapter = new WatchlistAdapter(new ArrayList<>(), this::onStockClick);
        rvWatchlist.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvWatchlist.setAdapter(adapter);

        btnSearch.setOnClickListener(v -> {
            String keyword = etSearch.getText().toString().trim();
            if (keyword.isEmpty()) {
                Toast.makeText(requireContext(), "请输入股票代码或名称", Toast.LENGTH_SHORT).show();
                return;
            }
            searchAndAdd(keyword);
        });

        btnRefresh.setOnClickListener(v -> refreshQuotes());
        swipeRefresh.setOnRefreshListener(this::refreshQuotes);

        loadWatchlist();
    }

    private void loadWatchlist() {
        List<WatchlistEntry> entries = watchlistManager.getWatchlist();
        adapter.updateData(entries, new ArrayList<>());
    }

    private void searchAndAdd(String keyword) {
        watchlistManager.searchAndAdd(keyword, new WatchlistManager.SearchAndAddCallback() {
            @Override
            public void onResults(List<StockQuote> results) {
                mainHandler.post(() -> {
                    if (results.isEmpty()) {
                        Toast.makeText(requireContext(), "未找到匹配的股票", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (results.size() == 1) {
                        StockQuote q = results.get(0);
                        boolean added = watchlistManager.addStock(q.getCode(), q.getName(), "");
                        if (added) {
                            Toast.makeText(requireContext(), "已添加 " + q.getName(), Toast.LENGTH_SHORT).show();
                            loadWatchlist();
                        } else {
                            Toast.makeText(requireContext(), "已在自选列表中", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        showSelectionDialog(results);
                    }
                });
            }

            @Override
            public void onError(String error) {
                mainHandler.post(() -> Toast.makeText(requireContext(), "搜索失败: " + error, Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void showSelectionDialog(List<StockQuote> results) {
        String[] items = new String[results.size()];
        for (int i = 0; i < results.size(); i++) {
            StockQuote q = results.get(i);
            items[i] = q.getName() + " (" + q.getCode().substring(2) + ")";
        }

        new AlertDialog.Builder(requireContext())
                .setTitle("选择股票")
                .setItems(items, (dialog, which) -> {
                    StockQuote q = results.get(which);
                    boolean added = watchlistManager.addStock(q.getCode(), q.getName(), "");
                    if (added) {
                        Toast.makeText(requireContext(), "已添加 " + q.getName(), Toast.LENGTH_SHORT).show();
                        loadWatchlist();
                    } else {
                        Toast.makeText(requireContext(), "已在自选列表中", Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private void refreshQuotes() {
        swipeRefresh.setRefreshing(true);
        watchlistManager.refreshWatchlistQuotes(quotes -> {
            mainHandler.post(() -> {
                swipeRefresh.setRefreshing(false);
                adapter.updateQuotes(quotes);
            });
        });
    }

    private void onStockClick(WatchlistEntry entry) {
        Intent intent = new Intent(requireContext(), StockDetailActivity.class);
        intent.putExtra("stock_code", entry.getStockCode());
        intent.putExtra("stock_name", entry.getStockName());
        startActivity(intent);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadWatchlist();
    }
}
