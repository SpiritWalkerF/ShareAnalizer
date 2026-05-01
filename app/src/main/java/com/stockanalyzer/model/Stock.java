package com.stockanalyzer.model;

/**
 * 股票基础信息
 */
public class Stock {
    private String code;      // 如 "sh600000"
    private String name;
    private double price;     // 最新价
    private double change;    // 涨跌幅(%)
    private double volume;    // 成交量
    private double pe;        // 市盈率
    private double totalMarketCap; // 总市值(亿元)

    public Stock() {}

    public Stock(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public double getChange() { return change; }
    public void setChange(double change) { this.change = change; }
    public double getVolume() { return volume; }
    public void setVolume(double volume) { this.volume = volume; }
    public double getPe() { return pe; }
    public void setPe(double pe) { this.pe = pe; }
    public double getTotalMarketCap() { return totalMarketCap; }
    public void setTotalMarketCap(double totalMarketCap) { this.totalMarketCap = totalMarketCap; }
}
