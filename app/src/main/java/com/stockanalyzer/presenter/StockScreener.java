package com.stockanalyzer.presenter;

import com.google.gson.Gson;
import com.stockanalyzer.network.StockQuote;

/**
 * 选股器 — 根据条件筛选股票
 */
public class StockScreener {

    private double changeMin = Double.NaN;
    private double changeMax = Double.NaN;
    private double peMin = Double.NaN;
    private double peMax = Double.NaN;
    private double rsiMax = Double.NaN;

    /** 使用 JSON 配置筛选条件 */
    public void setConditionsFromJson(String json) {
        Gson gson = new Gson();
        Conditions conditions = gson.fromJson(json, Conditions.class);
        if (conditions.changeMin != null) changeMin = conditions.changeMin;
        if (conditions.changeMax != null) changeMax = conditions.changeMax;
        if (conditions.peMin != null) peMin = conditions.peMin;
        if (conditions.peMax != null) peMax = conditions.peMax;
        if (conditions.rsiMax != null) rsiMax = conditions.rsiMax;
    }

    /** 对单只股票进行筛选判断 */
    public boolean matches(StockQuote quote, TechnicalAnalyzer.Signal signal) {
        if (!Double.isNaN(changeMin) && quote.getChangePercent() < changeMin) return false;
        if (!Double.isNaN(changeMax) && quote.getChangePercent() > changeMax) return false;
        if (!Double.isNaN(peMin) && quote.getPe() < peMin) return false;
        if (!Double.isNaN(peMax) && quote.getPe() > peMax) return false;
        if (!Double.isNaN(rsiMax) && signal.rsi > rsiMax) return false;
        return true;
    }

    /** 设置单个条件值 */
    public void setCondition(String name, double value) {
        switch (name) {
            case "changeMin": changeMin = value; break;
            case "changeMax": changeMax = value; break;
            case "peMin": peMin = value; break;
            case "peMax": peMax = value; break;
            case "rsiMax": rsiMax = value; break;
        }
    }

    /** 清除筛选条件 */
    public void clearConditions() {
        changeMin = changeMax = peMin = peMax = rsiMax = Double.NaN;
    }

    /** 获取筛选条件的 JSON 配置 */
    public String getConditionsJson() {
        Conditions c = new Conditions();
        if (!Double.isNaN(changeMin)) c.changeMin = changeMin;
        if (!Double.isNaN(changeMax)) c.changeMax = changeMax;
        if (!Double.isNaN(peMin)) c.peMin = peMin;
        if (!Double.isNaN(peMax)) c.peMax = peMax;
        if (!Double.isNaN(rsiMax)) c.rsiMax = rsiMax;
        return new Gson().toJson(c);
    }

    private static class Conditions {
        Double changeMin, changeMax, peMin, peMax, rsiMax;
    }
}
