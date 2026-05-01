package com.stockanalyzer.presenter;

import com.stockanalyzer.model.DatabaseHelper;
import com.stockanalyzer.model.WatchlistEntry;
import com.stockanalyzer.network.StockApiClient;
import com.stockanalyzer.network.StockApiCallback;
import com.stockanalyzer.network.StockQuote;

import java.util.ArrayList;
import java.util.List;

/**
 * 自选股管理器 — 协调数据库和网络请求
 */
public class WatchlistManager {

    private final DatabaseHelper dbHelper;

    public WatchlistManager(DatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    /** 添加股票到自选 */
    public boolean addStock(String code, String name, String remark) {
        if (dbHelper.isInWatchlist(code)) {
            return false;
        }
        return dbHelper.addWatchlist(code, name, remark) > 0;
    }

    /** 从自选股移除 */
    public boolean removeStock(String code) {
        return dbHelper.removeWatchlist(code);
    }

    /** 获取自选股列表 */
    public List<WatchlistEntry> getWatchlist() {
        return dbHelper.getWatchlist();
    }

    /** 获取自选股的实时行情（异步） */
    public void refreshWatchlistQuotes(WatchlistRefreshCallback callback) {
        List<WatchlistEntry> watchlist = getWatchlist();
        if (watchlist.isEmpty()) {
            callback.onComplete(new ArrayList<>());
            return;
        }

        final List<StockQuote> quotes = new ArrayList<>();
        final int[] remaining = {watchlist.size()};

        StockApiClient client = StockApiClient.getInstance();
        for (WatchlistEntry entry : watchlist) {
            client.getStockQuote(entry.getStockCode(), new StockApiCallback<StockQuote>() {
                @Override
                public void onSuccess(StockQuote result) {
                    synchronized (quotes) {
                        quotes.add(result);
                    }
                    if (--remaining[0] == 0) {
                        callback.onComplete(quotes);
                    }
                }

                @Override
                public void onError(String error) {
                    if (--remaining[0] == 0) {
                        callback.onComplete(quotes);
                    }
                }
            });
        }
    }

    /** 搜索并添加到自选 */
    public void searchAndAdd(String keyword, SearchAndAddCallback callback) {
        StockApiClient.getInstance().searchStock(keyword, new StockApiCallback<List<StockQuote>>() {
            @Override
            public void onSuccess(List<StockQuote> results) {
                callback.onResults(results);
            }

            @Override
            public void onError(String error) {
                callback.onError(error);
            }
        });
    }

    public interface WatchlistRefreshCallback {
        void onComplete(List<StockQuote> quotes);
    }

    public interface SearchAndAddCallback {
        void onResults(List<StockQuote> results);
        void onError(String error);
    }
}
