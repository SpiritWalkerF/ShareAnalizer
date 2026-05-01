package com.stockanalyzer.view;

import android.app.AlertDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.stockanalyzer.R;
import com.stockanalyzer.model.DatabaseHelper;
import com.stockanalyzer.network.StockApiClient;
import com.stockanalyzer.network.StockApiCallback;
import com.stockanalyzer.network.StockQuote;
import com.stockanalyzer.presenter.AnalysisReport;
import com.stockanalyzer.presenter.TechnicalAnalyzer;
import com.stockanalyzer.presenter.WatchlistManager;

import java.util.List;

public class StockDetailActivity extends AppCompatActivity {

    private TextView tvStockName, tvStockPrice, tvIndicators, tvAnalysisReport;
    private Button btnAddWatchlist, btnRecordAction;
    private String stockCode, stockName;
    private DatabaseHelper dbHelper;
    private Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stock_detail);

        stockCode = getIntent().getStringExtra("stock_code");
        stockName = getIntent().getStringExtra("stock_name");

        tvStockName = findViewById(R.id.tvStockName);
        tvStockPrice = findViewById(R.id.tvStockPrice);
        tvIndicators = findViewById(R.id.tvIndicators);
        tvAnalysisReport = findViewById(R.id.tvAnalysisReport);
        btnAddWatchlist = findViewById(R.id.btnAddWatchlist);
        btnRecordAction = findViewById(R.id.btnRecordAction);

        dbHelper = new DatabaseHelper(this);

        tvStockName.setText(stockName + " (" + stockCode.substring(2) + ")");

        btnAddWatchlist.setOnClickListener(v -> addToWatchlist());
        btnRecordAction.setOnClickListener(v -> showRecordDialog());

        loadStockData();
    }

    private void loadStockData() {
        StockApiClient.getInstance().getStockQuote(stockCode, new StockApiCallback<StockQuote>() {
            @Override
            public void onSuccess(StockQuote quote) {
                mainHandler.post(() -> {
                    tvStockPrice.setText(String.format("%.2f", quote.getPrice()));
                    String changeText = String.format("%+.2f%% (%.2f)",
                            quote.getChangePercent(), quote.getChange());
                    tvStockPrice.append("    " + changeText);

                    if (quote.getChangePercent() > 0) {
                        tvStockPrice.setTextColor(Color.RED);
                    } else if (quote.getChangePercent() < 0) {
                        tvStockPrice.setTextColor(Color.parseColor("#00AA00"));
                    } else {
                        tvStockPrice.setTextColor(Color.GRAY);
                    }
                });
            }

            @Override
            public void onError(String error) {
                mainHandler.post(() -> Toast.makeText(StockDetailActivity.this,
                        "获取行情失败: " + error, Toast.LENGTH_SHORT).show());
            }
        });

        StockApiClient.getInstance().getHistory(stockCode, 120,
                new StockApiCallback<List<StockQuote.KLinePoint>>() {
                    @Override
                    public void onSuccess(List<StockQuote.KLinePoint> points) {
                        mainHandler.post(() -> {
                            if (!points.isEmpty()) {
                                double[] closePrices = new double[points.size()];
                                double[] volumes = new double[points.size()];
                                for (int i = 0; i < points.size(); i++) {
                                    closePrices[i] = points.get(i).close;
                                    volumes[i] = points.get(i).volume;
                                }

                                TechnicalAnalyzer.Signal signal = TechnicalAnalyzer.analyze(closePrices, volumes);

                                StringBuilder sb = new StringBuilder();
                                sb.append(String.format("MA5: %.2f  MA10: %.2f  MA20: %.2f  MA60: %.2f\n",
                                        signal.ma5, signal.ma10, signal.ma20, signal.ma60));
                                sb.append(String.format("MACD: DIF=%.3f  DEA=%.3f  MACD=%.3f\n",
                                        signal.macdDif, signal.macdDea, signal.macdHist));
                                sb.append(String.format("RSI(14): %.1f", signal.rsi));
                                tvIndicators.setText(sb.toString());

                                StockQuote quote = new StockQuote();
                                String report = AnalysisReport.generateReport(stockName, stockCode, null, signal);
                                tvAnalysisReport.setText(report);
                            }
                        });
                    }

                    @Override
                    public void onError(String error) {
                        mainHandler.post(() -> Toast.makeText(StockDetailActivity.this,
                                "获取历史数据失败: " + error, Toast.LENGTH_SHORT).show());
                    }
                });
    }

    private void addToWatchlist() {
        WatchlistManager manager = new WatchlistManager(dbHelper);
        boolean added = manager.addStock(stockCode, stockName, "");
        if (added) {
            Toast.makeText(this, "已添加到自选", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "已在自选列表中", Toast.LENGTH_SHORT).show();
        }
    }

    private void showRecordDialog() {
        final String[] actions = {"观察", "买入", "卖出"};
        new AlertDialog.Builder(this)
                .setTitle("记录操作")
                .setItems(actions, (dialog, which) -> {
                    String action = actions[which];
                    dbHelper.addHistory(stockCode, java.time.LocalDate.now().toString(),
                            action, 0, "");
                    Toast.makeText(this, "已记录" + action + "操作", Toast.LENGTH_SHORT).show();
                })
                .show();
    }
}
