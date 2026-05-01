package com.stockanalyzer.presenter;

import com.stockanalyzer.network.StockQuote;

/**
 * 文字分析建议生成器
 */
public class AnalysisReport {

    public static String generateReport(String stockName, String stockCode,
                                        StockQuote quote,
                                        TechnicalAnalyzer.Signal signal) {
        StringBuilder sb = new StringBuilder();

        sb.append("【").append(stockCode.replaceFirst("^[a-z]{2}", ""))
                .append(" ").append(stockName).append("】");
        sb.append("综合技术分析建议：**").append(getSignalText(signal.type)).append("**。");

        double price = quote != null ? quote.getPrice() : 0;
        if (price > 0) {
            sb.append("当前股价 ").append(String.format("%.2f", price)).append(" 元");
            sb.append(getTrendDescription(signal.type)).append("。\n\n");
        } else {
            sb.append("\n\n");
        }

        sb.append("均线系统：");
        sb.append(generateMAAnalysis(signal));
        sb.append("\n");

        sb.append("MACD 指标：");
        sb.append(generateMACDAnalysis(signal));
        sb.append("\n");

        sb.append("RSI 指标：");
        sb.append(generateRSIAnalysis(signal));
        sb.append("\n");

        sb.append("\n操作建议：");
        sb.append(generateAdvice(signal, price));

        return sb.toString();
    }

    private static String getSignalText(TechnicalAnalyzer.SignalType type) {
        switch (type) {
            case BUY: return "买入";
            case SELL: return "卖出";
            default: return "持有";
        }
    }

    private static String getTrendDescription(TechnicalAnalyzer.SignalType type) {
        switch (type) {
            case BUY: return "，处于上升趋势";
            case SELL: return "，处于下降趋势";
            default: return "，处于震荡整理阶段";
        }
    }

    private static String generateMAAnalysis(TechnicalAnalyzer.Signal signal) {
        if (signal.ma5 > signal.ma20) {
            return String.format("MA5(%.2f) 高于 MA20(%.2f)，短期趋势偏强",
                    signal.ma5, signal.ma20);
        } else {
            return String.format("MA5(%.2f) 低于 MA20(%.2f)，短期趋势偏弱",
                    signal.ma5, signal.ma20);
        }
    }

    private static String generateMACDAnalysis(TechnicalAnalyzer.Signal signal) {
        if (signal.macdDif > signal.macdDea) {
            return String.format("DIF(%.3f) 高于 DEA(%.3f)，MACD金叉，多头占优",
                    signal.macdDif, signal.macdDea);
        } else {
            return String.format("DIF(%.3f) 低于 DEA(%.3f)，MACD死叉，空头占优",
                    signal.macdDif, signal.macdDea);
        }
    }

    private static String generateRSIAnalysis(TechnicalAnalyzer.Signal signal) {
        double rsi = signal.rsi;
        if (rsi > 70) {
            return String.format("RSI(14) 为 %.1f，进入超买区间，注意回调风险", rsi);
        } else if (rsi < 30) {
            return String.format("RSI(14) 为 %.1f，进入超卖区间，可关注反弹机会", rsi);
        } else {
            return String.format("RSI(14) 为 %.1f，处于中性区间，无明显超买超卖信号", rsi);
        }
    }

    private static String generateAdvice(TechnicalAnalyzer.Signal signal, double price) {
        switch (signal.type) {
            case BUY:
                return "技术指标出现买入信号，可考虑适量建仓。建议设置止损位（如跌破MA20），控制仓位风险。";
            case SELL:
                return "技术指标出现卖出信号，建议减仓或离场观望。注意设置止盈/止损位，保护已有收益。";
            default:
                return "当前处于震荡整理阶段，建议继续观望。关注后续成交量变化，若放量突破可作为方向确认信号。";
        }
    }
}
