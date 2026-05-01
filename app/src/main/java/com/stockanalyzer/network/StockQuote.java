package com.stockanalyzer.network;

import java.util.List;

/**
 * 股票行情数据模型
 */
public class StockQuote {
    private String code;
    private String name;
    private double price;       // 最新价
    private double change;      // 涨跌额
    private double changePercent; // 涨跌幅(%)
    private double open;        // 开盘价
    private double high;        // 最高价
    private double low;         // 最低价
    private double preClose;    // 昨收价
    private double volume;      // 成交量(手)
    private double turnover;    // 成交额(元)
    private double pe;          // 市盈率
    private double totalMarketCap; // 总市值
    private double turnoverRate;   // 换手率(%)

    /** 历史K线数据点 */
    public static class KLinePoint {
        public String date;
        public double open;
        public double close;
        public double high;
        public double low;
        public double volume;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public double getChange() { return change; }
    public void setChange(double change) { this.change = change; }
    public double getChangePercent() { return changePercent; }
    public void setChangePercent(double changePercent) { this.changePercent = changePercent; }
    public double getOpen() { return open; }
    public void setOpen(double open) { this.open = open; }
    public double getHigh() { return high; }
    public void setHigh(double high) { this.high = high; }
    public double getLow() { return low; }
    public void setLow(double low) { this.low = low; }
    public double getPreClose() { return preClose; }
    public void setPreClose(double preClose) { this.preClose = preClose; }
    public double getVolume() { return volume; }
    public void setVolume(double volume) { this.volume = volume; }
    public double getTurnover() { return turnover; }
    public void setTurnover(double turnover) { this.turnover = turnover; }
    public double getPe() { return pe; }
    public void setPe(double pe) { this.pe = pe; }
    public double getTotalMarketCap() { return totalMarketCap; }
    public void setTotalMarketCap(double totalMarketCap) { this.totalMarketCap = totalMarketCap; }
    public double getTurnoverRate() { return turnoverRate; }
    public void setTurnoverRate(double turnoverRate) { this.turnoverRate = turnoverRate; }
}
