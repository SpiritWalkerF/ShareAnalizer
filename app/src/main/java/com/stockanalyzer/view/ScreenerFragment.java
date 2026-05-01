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

import com.stockanalyzer.R;
import com.stockanalyzer.model.DatabaseHelper;
import com.stockanalyzer.network.StockApiClient;
import com.stockanalyzer.network.StockApiCallback;
import com.stockanalyzer.network.StockQuote;
import com.stockanalyzer.presenter.StockScreener;
import com.stockanalyzer.presenter.TechnicalAnalyzer;

import java.util.ArrayList;
import java.util.List;

public class ScreenerFragment extends Fragment {

    private EditText etChangeMin, etChangeMax, etPeMin, etPeMax, etRsiMax;
    private RecyclerView rvResults;
    private ScreenerAdapter adapter;
    private StockScreener screener;
    private Handler mainHandler = new Handler(Looper.getMainLooper());

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_screener, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        etChangeMin = view.findViewById(R.id.etChangeMin);
        etChangeMax = view.findViewById(R.id.etChangeMax);
        etPeMin = view.findViewById(R.id.etPeMin);
        etPeMax = view.findViewById(R.id.etPeMax);
        etRsiMax = view.findViewById(R.id.etRsiMax);
        rvResults = view.findViewById(R.id.rvResults);

        screener = new StockScreener();
        adapter = new ScreenerAdapter(new ArrayList<>(), this::onResultClick);
        rvResults.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvResults.setAdapter(adapter);

        Button btnExecute = view.findViewById(R.id.btnExecute);
        Button btnSaveFilter = view.findViewById(R.id.btnSaveFilter);

        btnExecute.setOnClickListener(v -> executeScreener());
        btnSaveFilter.setOnClickListener(v -> showSaveFilterDialog());
    }

    private void executeScreener() {
        if (!etChangeMin.getText().toString().isEmpty()) {
            screener.setCondition("changeMin", Double.parseDouble(etChangeMin.getText().toString()));
        }
        if (!etChangeMax.getText().toString().isEmpty()) {
            screener.setCondition("changeMax", Double.parseDouble(etChangeMax.getText().toString()));
        }
        if (!etPeMin.getText().toString().isEmpty()) {
            screener.setCondition("peMin", Double.parseDouble(etPeMin.getText().toString()));
        }
        if (!etPeMax.getText().toString().isEmpty()) {
            screener.setCondition("peMax", Double.parseDouble(etPeMax.getText().toString()));
        }
        if (!etRsiMax.getText().toString().isEmpty()) {
            screener.setCondition("rsiMax", Double.parseDouble(etRsiMax.getText().toString()));
        }

        Toast.makeText(requireContext(), "正在筛选，请稍候...", Toast.LENGTH_SHORT).show();

        String[] sampleStocks = {"sh600519", "sz000001", "sh601318", "sz000858", "sh600036"};
        filterStocks(sampleStocks);
    }

    private void filterStocks(String[] stockCodes) {
        final List<StockQuote> results = new ArrayList<>();
        final int[] remaining = {stockCodes.length};

        for (String code : stockCodes) {
            StockApiClient.getInstance().getStockQuote(code, new StockApiCallback<StockQuote>() {
                @Override
                public void onSuccess(StockQuote quote) {
                    StockApiClient.getInstance().getHistory(code, 120,
                            new StockApiCallback<List<StockQuote.KLinePoint>>() {
                                @Override
                                public void onSuccess(List<StockQuote.KLinePoint> points) {
                                    if (!points.isEmpty()) {
                                        double[] closePrices = new double[points.size()];
                                        double[] volumes = new double[points.size()];
                                        for (int i = 0; i < points.size(); i++) {
                                            closePrices[i] = points.get(i).close;
                                            volumes[i] = points.get(i).volume;
                                        }
                                        TechnicalAnalyzer.Signal signal = TechnicalAnalyzer.analyze(closePrices, volumes);

                                        if (screener.matches(quote, signal)) {
                                            synchronized (results) {
                                                results.add(quote);
                                            }
                                        }
                                    }
                                    checkComplete(remaining, results);
                                }

                                @Override
                                public void onError(String error) {
                                    checkComplete(remaining, results);
                                }
                            });
                }

                @Override
                public void onError(String error) {
                    checkComplete(remaining, results);
                }
            });
        }
    }

    private void checkComplete(int[] remaining, List<StockQuote> results) {
        if (--remaining[0] == 0) {
            mainHandler.post(() -> adapter.updateResults(results));
        }
    }

    private void onResultClick(StockQuote quote) {
        Intent intent = new Intent(requireContext(), StockDetailActivity.class);
        intent.putExtra("stock_code", quote.getCode());
        intent.putExtra("stock_name", quote.getName());
        startActivity(intent);
    }

    private void showSaveFilterDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("保存筛选条件");

        final EditText editText = new EditText(requireContext());
        editText.setHint("筛选条件名称");
        builder.setView(editText);

        builder.setPositiveButton("保存", (dialog, which) -> {
            String name = editText.getText().toString().trim();
            if (name.isEmpty()) return;

            DatabaseHelper dbHelper = new DatabaseHelper(requireContext());
            dbHelper.saveFilter(name, screener.getConditionsJson());
            Toast.makeText(requireContext(), "已保存", Toast.LENGTH_SHORT).show();
        });
        builder.setNegativeButton("取消", null);
        builder.show();
    }
}
