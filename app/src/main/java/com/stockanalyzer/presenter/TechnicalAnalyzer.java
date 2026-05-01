package com.stockanalyzer.presenter;

import java.util.ArrayList;
import java.util.List;

/**
 * 技术指标计算器 — 纯 Java 实现，无 Android 依赖
 */
public class TechnicalAnalyzer {

    /** 技术分析信号 */
    public enum SignalType { BUY, HOLD, SELL }

    /** 综合分析结果 */
    public static class Signal {
        public SignalType type;
        public List<String> reasons = new ArrayList<>();
        public double rsi;
        public double ma5, ma10, ma20, ma60;
        public double macdDif, macdDea, macdHist;
    }

    /**
     * 计算移动平均线
     */
    public static double[] calculateMA(double[] closePrices, int period) {
        if (closePrices.length < period) return new double[0];
        double[] ma = new double[closePrices.length - period + 1];
        for (int i = 0; i < ma.length; i++) {
            double sum = 0;
            for (int j = 0; j < period; j++) {
                sum += closePrices[i + j];
            }
            ma[i] = sum / period;
        }
        return ma;
    }

    /**
     * 计算 MACD 指标
     */
    public static double[][] calculateMACD(double[] closePrices) {
        int n = closePrices.length;
        double[] ema12 = calculateEMA(closePrices, 12);
        double[] ema26 = calculateEMA(closePrices, 26);

        double[] dif = new double[n];
        for (int i = 0; i < n; i++) {
            dif[i] = ema12[i] - ema26[i];
        }

        double[] dea = calculateEMA(dif, 9);

        double[] macd = new double[n];
        for (int i = 0; i < n; i++) {
            macd[i] = (dif[i] - dea[i]) * 2;
        }

        return new double[][]{dif, dea, macd};
    }

    private static double[] calculateEMA(double[] prices, int period) {
        double[] ema = new double[prices.length];
        double multiplier = 2.0 / (period + 1);
        ema[0] = prices[0];
        for (int i = 1; i < prices.length; i++) {
            ema[i] = (prices[i] - ema[i - 1]) * multiplier + ema[i - 1];
        }
        return ema;
    }

    /**
     * 计算 RSI 相对强弱指标
     */
    public static double[] calculateRSI(double[] closePrices, int period) {
        if (closePrices.length < period + 1) return new double[0];
        double[] rsi = new double[closePrices.length - period];

        double gainSum = 0, lossSum = 0;
        for (int i = 1; i <= period; i++) {
            double change = closePrices[i] - closePrices[i - 1];
            if (change > 0) gainSum += change;
            else lossSum -= change;
        }

        double avgGain = gainSum / period;
        double avgLoss = lossSum / period;

        rsi[0] = avgLoss == 0 ? 100 : 100 - (100 / (1 + avgGain / avgLoss));

        for (int i = period + 1; i < closePrices.length; i++) {
            double change = closePrices[i] - closePrices[i - 1];
            double gain = Math.max(change, 0);
            double loss = Math.max(-change, 0);
            avgGain = (avgGain * (period - 1) + gain) / period;
            avgLoss = (avgLoss * (period - 1) + loss) / period;
            rsi[i - period] = avgLoss == 0 ? 100 : 100 - (100 / (1 + avgGain / avgLoss));
        }

        return rsi;
    }

    /**
     * 综合分析 — 基于所有指标给出买卖信号
     */
    public static Signal analyze(double[] closePrices, double[] volumes) {
        Signal signal = new Signal();

        double[] ma5 = calculateMA(closePrices, 5);
        double[] ma10 = calculateMA(closePrices, 10);
        double[] ma20 = calculateMA(closePrices, 20);
        double[] ma60 = calculateMA(closePrices, 60);
        double[][] macd = calculateMACD(closePrices);
        double[] rsi = calculateRSI(closePrices, 14);

        signal.ma5 = ma5.length > 0 ? ma5[ma5.length - 1] : 0;
        signal.ma10 = ma10.length > 0 ? ma10[ma10.length - 1] : 0;
        signal.ma20 = ma20.length > 0 ? ma20[ma20.length - 1] : 0;
        signal.ma60 = ma60.length > 0 ? ma60[ma60.length - 1] : 0;
        signal.macdDif = macd[0].length > 0 ? macd[0][macd[0].length - 1] : 0;
        signal.macdDea = macd[1].length > 0 ? macd[1][macd[1].length - 1] : 0;
        signal.macdHist = macd[2].length > 0 ? macd[2][macd[2].length - 1] : 0;
        signal.rsi = rsi.length > 0 ? rsi[rsi.length - 1] : 50;

        int buyScore = 0;
        int sellScore = 0;

        if (signal.ma5 > signal.ma20) {
            buyScore++;
            signal.reasons.add("MA5站上MA20，短期趋势偏强");
        } else {
            sellScore++;
            signal.reasons.add("MA5低于MA20，短期趋势偏弱");
        }

        if (signal.macdDif > signal.macdDea) {
            buyScore++;
            signal.reasons.add("MACD金叉，多头占优");
        } else {
            sellScore++;
            signal.reasons.add("MACD死叉，空头占优");
        }

        if (signal.rsi > 70) {
            sellScore += 2;
            signal.reasons.add("RSI=" + String.format("%.1f", signal.rsi) + "，进入超买区");
        } else if (signal.rsi < 30) {
            buyScore += 2;
            signal.reasons.add("RSI=" + String.format("%.1f", signal.rsi) + "，进入超卖区");
        } else {
            signal.reasons.add("RSI=" + String.format("%.1f", signal.rsi) + "，处于中性区间");
        }

        if (buyScore > sellScore + 1) {
            signal.type = SignalType.BUY;
        } else if (sellScore > buyScore + 1) {
            signal.type = SignalType.SELL;
        } else {
            signal.type = SignalType.HOLD;
        }

        return signal;
    }
}
