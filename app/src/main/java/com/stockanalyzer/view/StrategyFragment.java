package com.stockanalyzer.view;

import android.app.AlertDialog;
import android.os.Bundle;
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
import com.stockanalyzer.model.Strategy;

import java.util.ArrayList;
import java.util.List;

public class StrategyFragment extends Fragment {

    private RecyclerView rvStrategies;
    private StrategyAdapter adapter;
    private DatabaseHelper dbHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_strategy, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = new DatabaseHelper(requireContext());
        rvStrategies = view.findViewById(R.id.rvStrategies);
        Button btnAdd = view.findViewById(R.id.btnAddStrategy);

        adapter = new StrategyAdapter(new ArrayList<>(), this::onDeleteStrategy);
        rvStrategies.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvStrategies.setAdapter(adapter);

        btnAdd.setOnClickListener(v -> showAddStrategyDialog());
        loadStrategies();
    }

    private void loadStrategies() {
        List<Strategy> strategies = dbHelper.getStrategies();
        adapter.updateData(strategies);
    }

    private void showAddStrategyDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("新增策略");

        final EditText editText = new EditText(requireContext());
        editText.setHint("策略名称");
        builder.setView(editText);

        builder.setPositiveButton("保存", (dialog, which) -> {
            String name = editText.getText().toString().trim();
            if (name.isEmpty()) return;

            String defaultParams = "{\"ma_periods\":[5,10,20,60],\"rsi_period\":14}";
            dbHelper.saveStrategy(name, defaultParams);
            Toast.makeText(requireContext(), "已添加策略: " + name, Toast.LENGTH_SHORT).show();
            loadStrategies();
        });
        builder.setNegativeButton("取消", null);
        builder.show();
    }

    private void onDeleteStrategy(Strategy strategy) {
        new AlertDialog.Builder(requireContext())
                .setTitle("确认删除")
                .setMessage("确定删除策略 \"" + strategy.getName() + "\" 吗？")
                .setPositiveButton("删除", (dialog, which) -> {
                    dbHelper.deleteStrategy(strategy.getId());
                    Toast.makeText(requireContext(), "已删除", Toast.LENGTH_SHORT).show();
                    loadStrategies();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadStrategies();
    }
}
